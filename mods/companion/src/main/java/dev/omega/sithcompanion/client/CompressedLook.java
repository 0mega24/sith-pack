package dev.omega.sithcompanion.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Compression;
import dev.omega.sithcompanion.item.CompressedItem;
import dev.omega.sithcompanion.mixin.FixedBuffers;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

/** A compressed item borrows the model and the tint of its first item. Each tier is darker, and has a shine of its own color. The number says the tier without colour. */
@Mod.EventBusSubscriber(modid = Companion.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CompressedLook {
    private static final String[] MARK = {"I", "II", "III"};

    @SubscribeEvent
    public static void models(ModelEvent.ModifyBakingResult e) {
        for (RegistryObject<Item> i : Compression.ITEMS) {
            e.getModels().computeIfPresent(new ModelResourceLocation(i.getId(), "inventory"), (k, m) -> new Borrowed(m));
        }
    }

    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item e) {
        for (RegistryObject<Item> i : Compression.ITEMS) {
            e.register((s, layer) -> e.getItemColors().getColor(new ItemStack(((CompressedItem) s.getItem()).base()), layer), i.get());
        }
    }

    @SubscribeEvent
    public static void marks(RegisterItemDecorationsEvent e) {
        for (RegistryObject<Item> i : Compression.ITEMS) {
            String mark = MARK[tier((CompressedItem) i.get())];
            e.register(i.get(), (g, font, stack, x, y) -> {
                g.pose().pushPose();
                g.pose().translate(x, y, 200);
                g.pose().scale(0.75F, 0.75F, 1);
                g.drawString(font, mark, 0, 0, 0xFFFFFF, true);
                g.pose().popPose();
                return false;
            });
        }
    }

    private static int tier(CompressedItem i) {
        return Math.min(i.tier, MARK.length) - 1;
    }

    /** The glint of the game in the colors of the tiers: silver, blue, gold. */
    private static final RenderType[] SHINE = new RenderType[MARK.length];
    private static final Map<BakedModel, Dense[]> DENSE = new WeakHashMap<>();

    /** Drawn after the items, because a glint only lands on what is already there. */
    private static void shine() {
        if (SHINE[0] != null) return;
        var buffers = ((FixedBuffers) Minecraft.getInstance().renderBuffers()).sithcompanion$fixed();
        for (int i = 0; i < SHINE.length; i++) buffers.put(SHINE[i] = Shine.of(i + 1), new BufferBuilder(SHINE[i].bufferSize()));
    }

    private static final class Shine extends RenderType {
        private Shine() {
            super("", DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
        }

        private static RenderType of(int tier) {
            return create("sithcompanion_shine_" + tier, DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256, false, false, CompositeState.builder().setShaderState(RENDERTYPE_GLINT_SHADER)
                .setTextureState(new TextureStateShard(Companion.id("textures/misc/shine_" + tier + ".png"), true, false)).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).setDepthTestState(EQUAL_DEPTH_TEST)
                .setTransparencyState(GLINT_TRANSPARENCY).setTexturingState(GLINT_TEXTURING).createCompositeState(false));
        }
    }

    private static final class Dense extends BakedModelWrapper<BakedModel> {
        private static final float[] DARK = {0.92F, 0.78F, 0.62F};
        private final int tier;
        private final Map<Direction, List<BakedQuad>> quads = new HashMap<>();

        private Dense(BakedModel m, int tier) {
            super(m);
            this.tier = tier;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState s, @Nullable Direction side, RandomSource r) {
            return quads.computeIfAbsent(side, k -> super.getQuads(s, side, r).stream().map(this::darker).toList());
        }

        private BakedQuad darker(BakedQuad q) {
            int[] v = q.getVertices().clone();
            int step = v.length / 4, dark = (int) (255 * DARK[tier]);
            for (int i = 3; i < v.length; i += step) {
                int c = v[i];
                v[i] = c & 0xFF000000 | (c >> 16 & 255) * dark / 255 << 16 | (c >> 8 & 255) * dark / 255 << 8 | (c & 255) * dark / 255;
            }
            return new BakedQuad(v, q.getTintIndex(), q.getDirection(), q.getSprite(), q.isShade(), q.hasAmbientOcclusion());
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext c, PoseStack p, boolean left) {
            super.applyTransform(c, p, left);
            return this;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack s, boolean fabulous) {
            return List.of(this);
        }

        @Override
        public List<RenderType> getRenderTypes(ItemStack s, boolean fabulous) {
            shine();
            List<RenderType> all = new ArrayList<>(super.getRenderTypes(new ItemStack(((CompressedItem) s.getItem()).base()), fabulous));
            all.add(SHINE[tier]);
            return all;
        }
    }

    private static final class Borrowed extends BakedModelWrapper<BakedModel> {
        private static final ItemOverrides LOOK = new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel m, ItemStack s, @Nullable ClientLevel l, @Nullable LivingEntity by, int seed) {
                CompressedItem item = (CompressedItem) s.getItem();
                BakedModel look = Minecraft.getInstance().getItemRenderer().getModel(new ItemStack(item.base()), l, by, seed);
                if (look.isCustomRenderer()) return look;
                Dense[] dense = DENSE.computeIfAbsent(look, k -> new Dense[MARK.length]);
                int tier = tier(item);
                return dense[tier] == null ? dense[tier] = new Dense(look, tier) : dense[tier];
            }
        };

        private Borrowed(BakedModel m) {
            super(m);
        }

        @Override
        public ItemOverrides getOverrides() {
            return LOOK;
        }
    }

    private CompressedLook() {}
}
