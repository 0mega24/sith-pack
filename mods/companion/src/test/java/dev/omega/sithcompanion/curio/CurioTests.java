package dev.omega.sithcompanion.curio;

import com.mojang.authlib.GameProfile;
import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.ToolTuning;
import dev.shadowsoffire.apotheosis.adventure.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.adventure.loot.LootCategory;
import dev.shadowsoffire.apotheosis.adventure.loot.LootController;
import dev.shadowsoffire.apotheosis.adventure.loot.LootRarity;
import dev.shadowsoffire.apotheosis.adventure.loot.RarityRegistry;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Companion.ID)
@PrefixGameTestTemplate(false)
public class CurioTests {
    private static void check(GameTestHelper h, boolean ok, String what) {
        if (!ok) h.fail(what);
    }

    private static void near(GameTestHelper h, double want, double got, String what) {
        check(h, Math.abs(want - got) < 0.02, what + ": want " + want + ", got " + got);
    }

    private static FakePlayer player(GameTestHelper h, String name) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name)) {
            @Override
            public boolean isInvulnerableTo(DamageSource s) {
                return false;
            }
        };
        p.setGameMode(GameType.SURVIVAL);
        var crit = p.getAttribute(net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValue(new net.minecraft.resources.ResourceLocation("attributeslib:crit_chance")));
        if (crit != null) crit.setBaseValue(0); // no luck in a test
        Vec3 at = Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3, 2, 3)));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        return p;
    }

    private static ItemStack wear(FakePlayer p, Kind k, int grade) {
        ItemStack s = new ItemStack(Companion.CURIOS.get(k).get());
        s.getOrCreateTag().putInt("Grade", grade);
        if (k.tech()) CurioItem.setEnergy(s, CurioItem.room(s));
        Worn.State st = Worn.state(p);
        st.worn.clear();
        st.worn.put(k, s);
        return s;
    }

    private static float hurt(LivingEntity who, DamageSource from, float n) {
        return ForgeHooks.onLivingHurt(who, from, n);
    }

    @GameTest(template = "box")
    public static void curiosRoll(GameTestHelper h) {
        check(h, Kind.values().length == 38, "38 curios");
        for (Kind k : Kind.values()) {
            ItemStack s = new ItemStack(Companion.CURIOS.get(k).get());
            LootCategory c = LootCategory.forItem(s);
            check(h, c == (k.tech() ? CurioItem.TECH : CurioItem.MAGIC), k + " is " + c);
            for (LootRarity r : RarityRegistry.INSTANCE.getValues()) if (r.ordinal() < 5) for (int i = 0; i < 10; i++) {
                s.getOrCreateTag().putInt("Grade", 3);
                ItemStack out = LootController.createLootItem(s.copy(), r, h.getLevel().random);
                var on = AffixHelper.getAffixes(out);
                check(h, !on.isEmpty() && CurioItem.grade(out) == 3, k + " has affixes and keeps its grade");
                on.forEach((a, n) -> {
                    check(h, a.get() instanceof CurioAffix, "only its own: " + a.getId());
                    check(h, !n.getDescription().getString().contains("%s"), "text of " + a.getId());
                });
            }
        }
        for (LootRarity r : RarityRegistry.INSTANCE.getValues()) if (r.ordinal() < 5) for (int i = 0; i < 20; i++)
            AffixHelper.getAffixes(LootController.createLootItem(new ItemStack(Items.DIAMOND_SWORD), r, h.getLevel().random)).keySet().forEach(a -> check(h, !(a.get() instanceof CurioAffix), "not on a sword"));
        h.succeed();
    }

    @GameTest(template = "box")
    public static void curiosRise(GameTestHelper h) {
        FakePlayer p = player(h, "riser");
        BlockPos at = new BlockPos(3, 1, 3), table = h.absolutePos(at);
        h.setBlock(at, Blocks.SMITHING_TABLE);
        ItemStack s = new ItemStack(Companion.CURIOS.get(Kind.LOUPE).get());
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        check(h, !ToolTuning.change(p, table, ToolTuning.UPGRADE), "no part, no grade");
        for (int g = 1; g < 5; g++) {
            p.getInventory().add(new ItemStack(CurioItem.next(s), 1));
            check(h, ToolTuning.change(p, table, ToolTuning.UPGRADE) && CurioItem.grade(s) == g + 1, "grade " + (g + 1));
        }
        check(h, !ToolTuning.change(p, table, ToolTuning.UPGRADE) && !ToolTuning.change(p, table, 0) && !ToolTuning.change(p, table, ToolTuning.RESET), "5 is the top, and no perks");
        ItemStack b = new ItemStack(Companion.CURIOS.get(Kind.GYRO).get());
        var fe = b.getCapability(ForgeCapabilities.ENERGY).resolve().get();
        for (int i = 0; i < 300; i++) fe.receiveEnergy(1_000_000, false);
        check(h, fe.getEnergyStored() == 1_000_000 && fe.extractEnergy(100, false) == 0, "fills to 1M and gives nothing back");
        CurioItem.raise(b);
        check(h, fe.getMaxEnergyStored() == 2_000_000 && fe.getEnergyStored() == 1_000_000, "a grade doubles the room and keeps the energy");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void techFights(GameTestHelper h) {
        FakePlayer p = player(h, "tech");
        ItemStack s = wear(p, Kind.PIEZO, 3);
        CurioItem.setEnergy(s, 0);
        near(h, 4, hurt(p, p.damageSources().fall(), 10), "piezo takes 60% of a fall");
        check(h, CurioItem.energy(s) == 12000, "and makes energy, got " + CurioItem.energy(s));

        s = wear(p, Kind.BADGE, 3);
        CurioItem.setEnergy(s, 0);
        near(h, 5, hurt(p, p.damageSources().wither(), 10), "badge takes 50% of wither");
        near(h, 10, hurt(p, p.damageSources().lava(), 10), "and nothing of lava");
        check(h, CurioItem.energy(s) == 10000, "and makes energy, got " + CurioItem.energy(s));

        Zombie z = h.spawn(EntityType.ZOMBIE, 3, 2, 5);
        var arrow = new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), p);
        s = wear(p, Kind.RANGE, 5);
        near(h, 10 * (1 + p.distanceTo(z) / 100), hurt(z, p.damageSources().arrow(arrow, p), 10), "range");
        CurioItem.setEnergy(s, 0);
        near(h, 10, hurt(z, p.damageSources().arrow(arrow, p), 10), "nothing without energy");

        wear(p, Kind.BALANCER, 1);
        p.setHealth(20);
        near(h, 10, ForgeHooks.onLivingDamage(p, p.damageSources().mobAttack(z), 16), "balancer keeps half of the health");
        Worn.State st = Worn.state(p);
        check(h, st.debts.size() == 1 && st.debts.get(0).left == 6, "and owes the rest in 6 pieces");
        near(h, 1, st.debts.get(0).piece, "of 1");
        st.debts.clear();

        s = wear(p, Kind.DYNAMO, 1);
        CurioItem.setEnergy(s, 0);
        z.setHealth(1);
        z.hurt(p.damageSources().playerAttack(p), 50);
        check(h, CurioItem.energy(s) == 4000, "dynamo: 200 for each of 20 health, got " + CurioItem.energy(s));

        wear(p, Kind.ARC, 1);
        Zombie a = h.spawn(EntityType.ZOMBIE, 2, 2, 5), b = h.spawn(EntityType.ZOMBIE, 4, 2, 5), c = h.spawn(EntityType.ZOMBIE, 5, 2, 5);
        a.setHealth(1);
        a.hurt(p.damageSources().playerAttack(p), 30);
        check(h, (b.isAlive() ? 0 : 1) + (c.isAlive() ? 0 : 1) == 1, "arc kills exactly one more");

        wear(p, Kind.HANDLER, 1);
        h.setBlock(1, 2, 1, Blocks.DIRT);
        BlockPos dirt = h.absolutePos(new BlockPos(1, 2, 1));
        h.getLevel().explode(null, dirt.getX() + 0.5, dirt.getY() + 1.2, dirt.getZ() + 0.5, 2, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        h.assertBlockPresent(Blocks.AIR, 1, 2, 1); // a fake player is not on the list of the level
        h.succeed();
    }

    @GameTest(template = "box")
    public static void techHands(GameTestHelper h) {
        FakePlayer p = player(h, "hands");
        h.setBlock(1, 2, 3, Blocks.CHEST);
        ChestBlockEntity chest = (ChestBlockEntity) h.getBlockEntity(new BlockPos(1, 2, 3));
        chest.setItem(0, new ItemStack(Items.COAL));
        p.getInventory().setItem(0, ItemStack.EMPTY);
        p.getInventory().setItem(9, new ItemStack(Items.COAL, 20));
        p.getInventory().setItem(10, new ItemStack(Items.BREAD, 5));
        p.getInventory().setItem(1, new ItemStack(Items.COAL, 3));
        wear(p, Kind.SORTER, 1);
        Tech.sort(p);
        check(h, chest.getItem(0).getCount() == 1, "not without crouching");
        p.setShiftKeyDown(true);
        Tech.sort(p);
        check(h, chest.getItem(0).getCount() == 21 && p.getInventory().getItem(9).isEmpty() && p.getInventory().getItem(10).getCount() == 5 && p.getInventory().getItem(1).getCount() == 3, "coal goes in, bread and hotbar stay");
        p.setShiftKeyDown(false);

        ItemStack s = wear(p, Kind.CONDENSER, 2);
        CurioItem.setEnergy(s, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        var stone = Blocks.STONE.defaultBlockState();
        check(h, Block.getDrops(stone, h.getLevel(), h.absolutePos(BlockPos.ZERO), null, p, p.getMainHandItem()).isEmpty() && CurioItem.energy(s) == 200, "cobble becomes 200 FE, got " + CurioItem.energy(s));
        check(h, Block.getDrops(Blocks.COAL_ORE.defaultBlockState(), h.getLevel(), h.absolutePos(BlockPos.ZERO), null, p, p.getMainHandItem()).size() == 1, "coal stays");
        p.setShiftKeyDown(true);
        check(h, Block.getDrops(stone, h.getLevel(), h.absolutePos(BlockPos.ZERO), null, p, p.getMainHandItem()).size() == 1, "crouching keeps it");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void magicFights(GameTestHelper h) {
        FakePlayer p = player(h, "magic");
        Zombie z = h.spawn(EntityType.ZOMBIE, 3, 2, 5);
        DamageSource mine = p.damageSources().playerAttack(p), its = p.damageSources().mobAttack(z);
        wear(p, Kind.AMBUSH, 5);
        near(h, 16, hurt(z, mine, 10), "ambush at full health");
        z.setHealth(10);
        near(h, 10, hurt(z, mine, 10), "and not later");
        wear(p, Kind.STILLNESS, 5);
        Worn.state(p).lastHit = h.getLevel().getGameTime() - 60;
        near(h, 14.5, hurt(z, mine, 10), "three quiet seconds");
        near(h, 10, hurt(z, mine, 10), "none right after");
        wear(p, Kind.CROWD, 5);
        near(h, 9.4, hurt(p, its, 10), "one monster near");
        wear(p, Kind.TABLES, 5);
        check(h, Magic.levels(p, 30) == 15 && Magic.levels(p, 1) == 1, "half the levels");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void magicWorld(GameTestHelper h) {
        FakePlayer p = player(h, "farmer");
        h.setBlock(3, 4, 3, Blocks.SEA_LANTERN);
        for (int x = 1; x < 6; x++) {
            h.setBlock(x, 1, 3, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
            h.getLevel().setBlock(h.absolutePos(new BlockPos(x, 2, 3)), ((CropBlock) Blocks.WHEAT).getStateForAge(x == 5 ? 3 : 7), 18); // no update: it is dark in here
        }
        h.runAfterDelay(20, () -> harvest(h, p)); // crops need light
    }

    private static void harvest(GameTestHelper h, FakePlayer p) {
        wear(p, Kind.HARVEST, 2);
        BlockPos at = h.absolutePos(new BlockPos(3, 2, 3));
        ForgeHooks.onRightClickBlock(p, InteractionHand.MAIN_HAND, at, new BlockHitResult(Vec3.atCenterOf(at), net.minecraft.core.Direction.UP, at, false));
        for (int x = 1; x < 6; x++) {
            int age = h.getBlockState(new BlockPos(x, 2, 3)).getValue(CropBlock.AGE);
            check(h, age == (x == 5 ? 3 : 0), "wheat at " + x + " has age " + age);
        }
        check(h, !h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(4), i -> i.getItem().is(Items.WHEAT)).isEmpty(), "wheat on the ground");
        h.succeed();
    }
}
