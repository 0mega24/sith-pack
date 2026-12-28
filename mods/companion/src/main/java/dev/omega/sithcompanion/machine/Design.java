package dev.omega.sithcompanion.machine;

import com.google.gson.Gson;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** The plan of one big machine. Places are counted from the controller of a machine that faces north. */
public final class Design {
    /** Blocks of one kind. b: one block, or one for each tier. p: places, x y z in a row. k: hatch, part, frame, world, upgrade or nothing. l: the look of a frame in each tier. alt: what else may stand there, without an effect. */
    public record Role(String[] b, int[] p, String k, int[] l, String[] alt) {
        public Block[] blocks() {
            return find(b);
        }

        private static Block[] find(String[] names) {
            return Arrays.stream(names).map(n -> BuiltInRegistries.BLOCK.getOptional(new ResourceLocation(n)).orElseThrow(() -> new IllegalStateException("No block " + n))).toArray(Block[]::new);
        }
    }

    private static final Map<String, Design> ALL = new ConcurrentHashMap<>();
    public String id;
    public int tiers;
    public List<Role> roles;
    /** Places that the moving parts fill, x y z in a row. */
    public int[] field;
    /** Middle of the machine, and how far its corners are from there. */
    public float[] mid;
    public float reach;
    private transient Block[] parts;

    public static Design of(String id) {
        return ALL.computeIfAbsent(id, n -> json("/data/sithcompanion/machines/" + n + ".json", Design.class));
    }

    public static <T> T json(String path, Class<T> type) {
        try (Reader r = new InputStreamReader(Design.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(r, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Role role(String kind) {
        return roles.stream().filter(r -> kind.equals(r.k)).findFirst().orElse(null);
    }

    /** The part of each tier, the weakest first. */
    public Block[] parts() {
        if (parts == null) parts = role("part") == null ? new Block[1] : role("part").blocks();
        return parts;
    }

    /** The preview of a machine: one page for each tier, with the parts and the light of that tier. */
    public List<MultiblockShapeInfo> pages(MultiblockMachineDefinition d) {
        BlockPattern plan = d.getPatternFactory().get();
        int[] once = new int[plan.aisleRepetitions.length];
        Arrays.fill(once, 1);
        BlockInfo[][][] first = plan.getPreview(once);
        int[] at = null;
        for (int x = 0; x < first.length; x++)
            for (int y = 0; y < first[x].length; y++)
                for (int z = 0; z < first[x][y].length; z++) if (first[x][y][z].getBlockState().getBlock() == d.get()) at = new int[] {x, y, z};
        List<MultiblockShapeInfo> out = new ArrayList<>();
        for (int tier = 1; tier <= tiers; tier++) {
            BlockInfo[][][] page = Arrays.stream(first).map(a -> Arrays.stream(a).map(BlockInfo[]::clone).toArray(BlockInfo[][]::new)).toArray(BlockInfo[][][]::new);
            for (Role r : roles) {
                boolean part = "part".equals(r.k);
                if (!part && !"frame".equals(r.k)) continue;
                Block b = r.blocks()[part ? tier - 1 : 0];
                BlockInfo now = BlockInfo.fromBlockState(part ? b.defaultBlockState() : b.defaultBlockState().setValue(FrameBlock.LOOK, r.l[tier - 1]));
                for (int i = 0; i < r.p.length; i += 3) page[at[0] + r.p[i]][at[1] + r.p[i + 1]][at[2] + r.p[i + 2]] = now;
            }
            out.add(new MultiblockShapeInfo(page));
        }
        return out;
    }

    /** The auto-builder and the preview would show these too: without candidates they do not. */
    private static TraceabilityPredicate quiet(TraceabilityPredicate p) {
        p.limited.forEach(q -> {
            q.candidates = null;
            q.previewCount = 0;
        });
        return p;
    }

    /** What GregTech checks. hatches: what may stand in place of the plain casing. */
    public BlockPattern pattern(MultiblockMachineDefinition d, TraceabilityPredicate hatches, int most) {
        int[] lo = {0, 0, 0}, hi = {0, 0, 0};
        for (Role r : roles)
            for (int i = 0; i < r.p.length; i++) {
                lo[i % 3] = Math.min(lo[i % 3], r.p[i]);
                hi[i % 3] = Math.max(hi[i % 3], r.p[i]);
            }
        char[][][] all = new char[hi[1] - lo[1] + 1][hi[2] - lo[2] + 1][hi[0] - lo[0] + 1];
        for (char[][] layer : all) for (char[] row : layer) Arrays.fill(row, ' ');
        all[-lo[1]][-lo[2]][-lo[0]] = '@';
        for (int k = 0; k < roles.size(); k++) {
            int[] p = roles.get(k).p;
            for (int i = 0; i < p.length; i += 3) all[p[i + 1] - lo[1]][p[i + 2] - lo[2]][p[i] - lo[0]] = (char) ('A' + k);
        }
        FactoryBlockPattern f = FactoryBlockPattern.start(RelativeDirection.RIGHT, RelativeDirection.BACK, RelativeDirection.UP);
        for (char[][] layer : all) f.aisle(Arrays.stream(layer).map(String::new).toArray(String[]::new));
        f.where(' ', Predicates.any()).where('@', Predicates.controller(Predicates.blocks(d.get())));
        for (int k = 0; k < roles.size(); k++) {
            Role r = roles.get(k);
            TraceabilityPredicate p = Predicates.blocks(r.blocks());
            if (r.alt != null) p = p.or(quiet(Predicates.blocks(Role.find(r.alt)).setMaxGlobalLimited(r.p.length / 3)));
            f.where((char) ('A' + k), "hatch".equals(r.k) ? p.setMinGlobalLimited(r.p.length / 3 - most).or(hatches) : p);
        }
        return f.build();
    }
}
