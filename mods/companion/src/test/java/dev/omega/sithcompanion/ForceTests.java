package dev.omega.sithcompanion;

import com.mojang.authlib.GameProfile;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import dev.omega.sithcompanion.Force.Power;
import dev.omega.sithcompanion.item.BladeItem;
import dev.omega.sithcompanion.item.BladeItem.Kind;
import java.util.List;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.apache.commons.lang3.tuple.Pair;

@GameTestHolder(Companion.ID)
@PrefixGameTestTemplate(false)
public class ForceTests {
    private static final BlockPos NEAR = new BlockPos(1, 2, 4), FAR = new BlockPos(7, 2, 4);

    private static ServerPlayer player(GameTestHelper h, LivingEntity at) {
        UUID id = UUID.randomUUID();
        ServerPlayer p = new FakePlayer(h.getLevel(), new GameProfile(id, "f" + id.toString().substring(0, 8)));
        p.setPos(h.absoluteVec(Vec3.atBottomCenterOf(NEAR)));
        h.getLevel().addFreshEntity(p);
        p.lookAt(EntityAnchorArgument.Anchor.EYES, at.getEyePosition());
        return p;
    }

    @GameTest(template = "box")
    public static void aHeldUpBladeSendsTheArrowBack(GameTestHelper h) {
        LivingEntity husk = h.spawnWithNoFreeWill(EntityType.HUSK, FAR);
        ServerPlayer p = player(h, husk);
        p.setItemInHand(InteractionHand.MAIN_HAND, Kyber.BLUE.fit(new ItemStack(Companion.BLADES.get(0).get())));
        p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND); // on
        p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND); // up
        Arrow a = new Arrow(h.getLevel(), husk);
        Vec3 to = p.getEyePosition().subtract(a.position());
        a.shoot(to.x, to.y, to.z, 1.6F, 0);
        h.getLevel().addFreshEntity(a);
        h.succeedWhen(() -> h.assertTrue(husk.getHealth() < husk.getMaxHealth() && husk.getLastHurtByMob() == p, "the arrow hits its shooter, owner " + a.getOwner() + " at " + h.relativeVec(a.position())));
    }

    @GameTest(template = "box")
    public static void aPowerCostsForceAndNeedsRest(GameTestHelper h) {
        LivingEntity husk = h.spawnWithNoFreeWill(EntityType.HUSK, FAR);
        ServerPlayer p = player(h, husk);
        long now = h.getLevel().getGameTime();
        h.assertFalse(Force.use(p, Power.LIGHTNING), "an unknown power does nothing");
        Force.learn(p, List.of(Power.LIGHTNING));
        h.assertTrue(Force.use(p, Power.LIGHTNING) && husk.getHealth() < husk.getMaxHealth(), "a known one strikes");
        h.assertTrue(Force.meter(Force.data(p), now) == 100 - Power.LIGHTNING.cost, "it costs " + Power.LIGHTNING.cost);
        h.assertFalse(Force.use(p, Power.LIGHTNING), "not twice in a row");
        Force.data(p).putLong("lightning", 0);
        Force.data(p).putFloat("Meter", 10);
        h.assertFalse(Force.use(p, Power.LIGHTNING), "not with an empty meter");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void friendsAndPetsAreSafe(GameTestHelper h) {
        Wolf mine = h.spawn(EntityType.WOLF, FAR.west(2)), stray = h.spawn(EntityType.WOLF, FAR.west(2).north());
        LivingEntity husk = h.spawnWithNoFreeWill(EntityType.HUSK, FAR);
        ServerPlayer p = player(h, mine), mate = player(h, husk);
        mate.setPos(h.absoluteVec(Vec3.atBottomCenterOf(FAR.west(3))));
        mine.setTame(true);
        mine.setOwnerUUID(mate.getUUID());
        var board = h.getLevel().getScoreboard();
        var team = board.addPlayerTeam("t" + p.getScoreboardName());
        for (ServerPlayer x : List.of(p, mate)) board.addPlayerToTeam(x.getScoreboardName(), team);
        for (Entity e : List.of(mine, mate, stray, husk)) e.setDeltaMovement(Vec3.ZERO);
        Force.learn(p, List.of(Power.LIGHTNING));
        Force.learn(p, List.of(Power.PUSH));
        h.assertTrue(Force.use(p, Power.LIGHTNING) && Force.use(p, Power.PUSH), "both powers work");
        board.removePlayerTeam(team);
        h.assertTrue(husk.getHealth() < husk.getMaxHealth() && husk.getDeltaMovement().length() > 0.5, "the monster is struck and thrown");
        h.assertTrue(stray.getHealth() == stray.getMaxHealth() && stray.getDeltaMovement().length() > 0.5, "a stray wolf is thrown, not struck");
        h.assertTrue(mine.getHealth() == mine.getMaxHealth() && mine.getDeltaMovement().length() == 0, "the pet of a team mate is safe");
        h.assertTrue(mate.getDeltaMovement().length() == 0, "a team mate is safe");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void aBulletHurtsTheOneWhoShotIt(GameTestHelper h) {
        LivingEntity husk = h.spawnWithNoFreeWill(EntityType.HUSK, FAR);
        ServerPlayer p = player(h, husk);
        p.setItemInHand(InteractionHand.OFF_HAND, Kyber.RED.fit(new ItemStack(Companion.BLADES.get(3).get())));
        for (int i = 0; i < 2; i++) p.getOffhandItem().use(h.getLevel(), p, InteractionHand.OFF_HAND);
        var gun = new ResourceLocation("tacz:ak47");
        var src = h.getLevel().damageSources().mobAttack(husk);
        var hit = new EntityHurtByGunEvent.Pre(new Arrow(h.getLevel(), husk), p, husk, gun, gun, 6, Pair.of(src, src), false, 1, LogicalSide.SERVER);
        h.assertTrue(MinecraftForge.EVENT_BUS.post(hit), "the player is not hit");
        h.assertTrue(husk.getHealth() < husk.getMaxHealth(), "the shooter is");
        h.succeed();
    }

    /** Neither a new color nor the smithing table may cost a player what is already in the kyber weapon. */
    @GameTest(template = "box")
    public static void aWeaponKeepsWhatItHas(GameTestHelper h) {
        ItemStack blade = Kyber.BLUE.fit(new ItemStack(Companion.BLADES.get(0).get()));
        blade.enchant(Enchantments.SHARPNESS, 3);
        ItemStack better = CompanionTests.smith(h, blade, Items.NETHERITE_INGOT);
        var grid = new TransientCraftingContainer(new CraftingMenu(0, player(h, h.spawnWithNoFreeWill(EntityType.HUSK, FAR)).getInventory()), 2, 2);
        grid.setItem(0, better);
        grid.setItem(3, new ItemStack(Companion.CRYSTALS.get(Kyber.RED).get()));
        var recipe = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, h.getLevel()).orElseThrow();
        ItemStack out = recipe.assemble(grid, h.getLevel().registryAccess());
        h.assertTrue(Kyber.in(out) == Kyber.RED && Blades.level(out) == 1 && out.getEnchantmentLevel(Enchantments.SHARPNESS) == 3, "red, stronger and still sharp: " + out.getTag());
        h.assertTrue(Kyber.of(recipe.getRemainingItems(grid).get(0)) == Kyber.BLUE, "the blue crystal comes back");
        h.succeed();
    }

    /** The strongest one stays under the best sword of Draconic Evolution, which does 17.5. */
    @GameTest(template = "box")
    public static void theLastFocusIsNotTooStrong(GameTestHelper h) {
        for (var b : Companion.BLADES) {
            ItemStack s = new ItemStack(b.get());
            s.getOrCreateTag().putInt("Focus", Config.BLADE_TIERS.get().size());
            h.assertTrue(Blades.damage(s) <= 14.01, b.getId() + " does " + Blades.damage(s));
        }
        h.succeed();
    }

    @GameTest(template = "box")
    public static void aMoveNeedsAHeldUpWeapon(GameTestHelper h) {
        LivingEntity husk = h.spawnWithNoFreeWill(EntityType.HUSK, FAR.west(2));
        ServerPlayer p = player(h, husk);
        for (var b : Companion.BLADES) {
            husk.setHealth(20);
            husk.invulnerableTime = 0;
            husk.setPos(h.absoluteVec(Vec3.atBottomCenterOf(FAR.west(2))));
            p.setItemInHand(InteractionHand.MAIN_HAND, Kyber.RED.fit(new ItemStack(b.get())));
            p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            Blades.move(p);
            h.assertTrue(husk.getHealth() == 20, b.getId() + " does nothing while it is only on");
            p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            Blades.move(p);
            h.assertTrue(b.get().kind == Kind.COMETLANCE ? BladeItem.away(p.getMainHandItem()) : husk.getHealth() < 20, b.getId() + " strikes while it is up");
        }
        h.succeed();
    }

    @GameTest(template = "box")
    public static void theCometComesBack(GameTestHelper h) {
        LivingEntity husk = h.spawnWithNoFreeWill(EntityType.HUSK, FAR);
        ServerPlayer p = player(h, husk);
        p.setItemInHand(InteractionHand.MAIN_HAND, Kyber.RED.fit(new ItemStack(Companion.BLADES.get(Kind.COMETLANCE.ordinal()).get())));
        for (int i = 0; i < 2; i++) p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        Blades.move(p);
        h.assertTrue(BladeItem.away(p.getMainHandItem()), "the hand is empty");
        h.succeedWhen(() -> h.assertTrue(husk.getHealth() < husk.getMaxHealth() && BladeItem.lit(p.getMainHandItem()), "it struck and it is back, still on"));
    }
}
