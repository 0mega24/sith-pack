package dev.omega.sithcompanion;

import com.mojang.authlib.GameProfile;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.reward.ItemReward;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.omega.sithcompanion.block.FountainBlock;
import dev.omega.sithcompanion.block.MailboxBlock;
import dev.omega.sithcompanion.item.CompactorItem;
import dev.omega.sithcompanion.item.CompassItem;
import dev.omega.sithcompanion.item.CriticItem;
import dev.omega.sithcompanion.item.OopsItem;
import dev.shadowsoffire.apotheosis.ench.asm.EnchHooks;
import dev.shadowsoffire.apotheosis.ench.library.EnchLibraryTile;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;
import org.apache.commons.lang3.tuple.Pair;

@GameTestHolder(Companion.ID)
@PrefixGameTestTemplate(false)
public class CompanionTests {
    private static final BlockPos MID = new BlockPos(4, 2, 4); // the floor of the box is at 1

    private static void check(GameTestHelper h, boolean ok, String what) {
        if (!ok) h.fail(what);
    }

    private static int count(GameTestHelper h, Item i) {
        int n = 0;
        for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(MID)).inflate(6))) if (e.getItem().is(i)) n += e.getItem().getCount();
        return n;
    }

    private static void drop(GameTestHelper h, Item i, int n) {
        ItemEntity e = new ItemEntity(h.getLevel(), h.absoluteVec(new Vec3(4.5, 2.1, 4.5)).x, h.absoluteVec(new Vec3(4.5, 2.1, 4.5)).y, h.absoluteVec(new Vec3(4.5, 2.1, 4.5)).z, new ItemStack(i, n), 0, 0, 0);
        h.getLevel().addFreshEntity(e);
    }

    private static ServerPlayer player(GameTestHelper h) {
        UUID id = UUID.randomUUID();
        ServerPlayer p = new FakePlayer(h.getLevel(), new GameProfile(id, "t" + id.toString().substring(0, 8)));
        p.setPos(h.absoluteVec(new Vec3(4.5, 2, 4.5)));
        return p;
    }

    // ---- crafting in the world

    @GameTest(template = "box")
    public static void lightningCraftsAndKeepsTheRest(GameTestHelper h) {
        drop(h, Items.CLAY_BALL, 9);
        drop(h, Items.BRICK, 8);
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(h.getLevel());
        b.moveTo(h.absoluteVec(new Vec3(4.5, 2, 4.5)));
        h.getLevel().addFreshEntity(b);
        h.runAfterDelay(20, () -> {
            check(h, count(h, Items.GOLD_NUGGET) == 16, "16 nuggets, got " + count(h, Items.GOLD_NUGGET));
            check(h, count(h, Items.CLAY_BALL) == 1 && count(h, Items.BRICK) == 0, "one clay ball stays");
            h.succeed();
        });
    }

    @GameTest(template = "box")
    public static void anvilCrafts(GameTestHelper h) {
        drop(h, Items.CLAY_BALL, 5);
        h.runAfterDelay(5, () -> FallingBlockEntity.fall(h.getLevel(), h.absolutePos(MID.above(4)), Blocks.ANVIL.defaultBlockState()));
        h.succeedWhen(() -> check(h, count(h, Items.BRICK) == 5 && count(h, Items.CLAY_BALL) == 0, "5 bricks: " + count(h, Items.BRICK) + " " + h.getBlockState(MID)));
    }

    @GameTest(template = "box")
    public static void pistonCrafts(GameTestHelper h) {
        h.setBlock(MID.west(), Blocks.PISTON.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
        h.setBlock(MID.east(), Blocks.OBSIDIAN);
        drop(h, Items.COAL_BLOCK, 9);
        h.runAfterDelay(5, () -> h.setBlock(MID.west().above(), Blocks.REDSTONE_BLOCK));
        h.runAfterDelay(6, () -> h.setBlock(MID.west().west(), Blocks.REDSTONE_BLOCK));
        h.succeedWhen(() -> check(h, count(h, Items.DIAMOND) == 2 && count(h, Items.COAL_BLOCK) == 1, "2 diamonds from 9 blocks of coal: " + count(h, Items.DIAMOND) + ", " + count(h, Items.COAL_BLOCK) + " " + h.getBlockState(MID.west()) + h.getBlockState(MID)));
    }

    @GameTest(template = "box")
    public static void voidReturnsAtLodestone(GameTestHelper h) {
        h.setBlock(MID, Blocks.LODESTONE);
        Vec3 at = h.absoluteVec(new Vec3(4.5, 2, 4.5));
        ItemEntity e = new ItemEntity(h.getLevel(), at.x + 3, h.getLevel().getMinBuildHeight() - 60, at.z, new ItemStack(Items.END_STONE, 16));
        h.getLevel().addFreshEntity(e);
        h.succeedWhen(() -> check(h, count(h, Items.CHORUS_FLOWER) == 2, "2 flowers on the lodestone: " + count(h, Items.CHORUS_FLOWER) + " y " + e.getY() + e.isRemoved()));
    }

    @GameTest(template = "box", timeoutTicks = 200)
    public static void cowEatsAndGives(GameTestHelper h) {
        h.spawnWithNoFreeWill(EntityType.COW, MID);
        h.spawnWithNoFreeWill(EntityType.PIG, MID.east(3));
        drop(h, Items.GLOW_BERRIES, 6);
        h.succeedWhen(() -> check(h, count(h, Items.HONEY_BOTTLE) == 6 && count(h, Items.GLOW_BERRIES) == 0, "6 bottles"));
    }

    @GameTest(template = "box")
    public static void danceMultiplies(GameTestHelper h) {
        ServerPlayer a = player(h), b = player(h);
        h.getLevel().addFreshEntity(a);
        h.getLevel().addFreshEntity(b);
        drop(h, Items.BEETROOT_SEEDS, 3);
        long t = h.getLevel().getGameTime();
        WorldCrafting.crouched(b, t);
        for (int i = 0; i < 4; i++) WorldCrafting.crouched(a, t + i);
        check(h, count(h, Items.BEETROOT_SEEDS) == 3, "four crouches are not a dance");
        WorldCrafting.crouched(a, t + 4);
        int n = count(h, Items.BEETROOT_SEEDS);
        a.discard();
        b.discard();
        check(h, n == 24, "3 x 4 x two dancers = 24, got " + n);
        h.succeed();
    }

    @GameTest(template = "box", timeoutTicks = 260)
    public static void jukeboxDances(GameTestHelper h) {
        h.setBlock(MID.east(), Blocks.JUKEBOX);
        ((JukeboxBlockEntity) h.getBlockEntity(MID.east())).setFirstItem(new ItemStack(Items.MUSIC_DISC_CAT));
        drop(h, Items.BEETROOT_SEEDS, 1);
        h.succeedWhen(() -> check(h, count(h, Items.BEETROOT_SEEDS) >= 4, "seeds grow near music"));
    }

    // ---- enchantments and experience

    @GameTest(template = "box")
    public static void capsHoldAgainstApothicInfinite(GameTestHelper h) {
        check(h, Enchantments.MENDING.getMaxLevel() == 1, "Mending " + Enchantments.MENDING.getMaxLevel());
        check(h, EnchHooks.getMaxLevel(Enchantments.MENDING) == 1, "Mending on an anvil " + EnchHooks.getMaxLevel(Enchantments.MENDING));
        check(h, EnchHooks.getMaxLootLevel(Enchantments.SILK_TOUCH) == 1, "Silk Touch in loot");
        check(h, EnchHooks.getMaxLevel(Enchantments.ALL_DAMAGE_PROTECTION) == 9, "Protection " + EnchHooks.getMaxLevel(Enchantments.ALL_DAMAGE_PROTECTION));
        check(h, EnchHooks.getMaxLevel(Enchantments.SHARPNESS) > 9, "Sharpness stays high: " + EnchHooks.getMaxLevel(Enchantments.SHARPNESS));
        h.succeed();
    }

    @GameTest(template = "box")
    public static void enderLibraryHolds64(GameTestHelper h) {
        h.setBlock(MID, BuiltInRegistries.BLOCK.get(new ResourceLocation("apotheosis:ender_library")));
        EnchLibraryTile t = (EnchLibraryTile) h.getBlockEntity(MID);
        t.depositBook(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(Enchantments.SHARPNESS, 64)));
        check(h, t.getMax(Enchantments.SHARPNESS) == 64, "level 64 goes in");
        ItemStack out = new ItemStack(Items.ENCHANTED_BOOK);
        check(h, t.canExtract(Enchantments.SHARPNESS, 64, 0), "level 64 comes out");
        t.extractEnchant(out, Enchantments.SHARPNESS, 64);
        check(h, t.getPointsMap().getInt(Enchantments.SHARPNESS) == 0, "and costs what it gave");
        for (int l = 1; l <= 64; l++) {
            check(h, Library.points(l) > Library.points(l - 1), "cost grows at " + l);
            check(h, Library.level(Library.points(l)) == l, "level of points at " + l);
        }
        h.succeed();
    }

    @GameTest(template = "box")
    public static void levelsAreFlatAndFountainKeepsPoints(GameTestHelper h) {
        ServerPlayer p = player(h);
        p.giveExperiencePoints(31600);
        check(h, p.experienceLevel > 280 && p.experienceLevel < 320, "31,600 points are about 300 levels, got " + p.experienceLevel);
        long worth = FountainBlock.points(p);
        check(h, Math.abs(worth - 31600) <= 2, "worth " + worth);
        h.succeed();
    }

    // ---- quests

    /** Two tests share one quest file, so each wants its own item. */
    private static net.minecraft.world.item.Item wanted(dev.ftb.mods.ftblibrary.config.Tristate consumes) {
        return consumes.isTrue() ? Items.APPLE : Items.BREAD;
    }

    private static void withQuest(GameTestHelper h, dev.ftb.mods.ftblibrary.config.Tristate consumes, Consumer<Object[]> then) {
        ServerQuestFile f = ServerQuestFile.INSTANCE;
        ServerPlayer p = player(h);
        var team = FTBTeamsAPI.api().getManager().getTeamForPlayerID(p.getUUID()).orElse(null);
        if (team == null) {
            // a fake player never logs in, so give it the team that the login makes
            ((dev.ftb.mods.ftbteams.data.TeamManagerImpl) FTBTeamsAPI.api().getManager()).playerLoggedIn(p, p.getUUID(), p.getScoreboardName());
            team = FTBTeamsAPI.api().getManager().getTeamForPlayerID(p.getUUID()).orElseThrow();
        }
        Chapter c = new Chapter(f.newID(), f, f.getDefaultChapterGroup());
        c.onCreated();
        Quest q = new Quest(f.newID(), c);
        q.onCreated();
        ItemTask t = new ItemTask(f.newID(), q);
        t.setStackAndCount(new ItemStack(wanted(consumes)), 5);
        t.setConsumeItems(consumes);
        t.onCreated();
        q.addReward(new ItemReward(f.newID(), q, new ItemStack(Items.EMERALD), 3));
        f.clearCachedData();
        try {
            then.accept(new Object[] {p, f.getOrCreateTeamData(team), q});
        } finally {
            f.deleteObject(c.id); // the file is saved, and the next run would find it
        }
    }

    @GameTest(template = "box")
    public static void mailboxHandsInAndPaysOnce(GameTestHelper h) {
        mailbox(h, dev.ftb.mods.ftblibrary.config.Tristate.TRUE);
    }

    /** Most quests only look into the pockets. A pipe has none, so the mailbox takes the items. */
    @GameTest(template = "box")
    public static void mailboxHandsInForQuestsThatOnlyLook(GameTestHelper h) {
        mailbox(h, dev.ftb.mods.ftblibrary.config.Tristate.FALSE);
    }

    private static void mailbox(GameTestHelper h, dev.ftb.mods.ftblibrary.config.Tristate consumes) {
        withQuest(h, consumes, o -> {
            ServerPlayer p = (ServerPlayer) o[0];
            for (BlockPos b : new BlockPos[] {MID, MID.east()}) {
                h.setBlock(b, Companion.MAILBOX.get());
                ((MailboxBlock.Tile) h.getBlockEntity(b)).setOwner(p.getUUID());
            }
            IItemHandler a = h.getBlockEntity(MID).getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
            check(h, a.insertItem(0, new ItemStack(Items.DIRT, 5), false).getCount() == 5, "refuses what no quest wants");
            check(h, a.insertItem(0, new ItemStack(wanted(consumes), 8), true).getCount() == 3, "simulation: " + a.insertItem(0, new ItemStack(wanted(consumes), 8), true));
            check(h, a.insertItem(0, new ItemStack(wanted(consumes), 8), false).getCount() == 3, "takes 5 of 8 items");
            check(h, ((TeamData) o[1]).isCompleted((Quest) o[2]), "the quest is done");
            ((MailboxBlock.Tile) h.getBlockEntity(MID)).collect();
            ((MailboxBlock.Tile) h.getBlockEntity(MID.east())).collect();
            ((MailboxBlock.Tile) h.getBlockEntity(MID)).collect();
            int n = 0;
            for (BlockPos b : new BlockPos[] {MID, MID.east()}) {
                IItemHandler i = h.getBlockEntity(b).getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
                for (int s = 1; s < i.getSlots(); s++) if (i.getStackInSlot(s).is(Items.EMERALD)) n += i.getStackInSlot(s).getCount();
            }
            check(h, n == 3, "3 emeralds from two mailboxes, got " + n);
            h.succeed();
        });
    }

    // ---- guns

    @GameTest(template = "box")
    public static void anvilTunesGun(GameTestHelper h) {
        ItemStack gun = GunItemBuilder.create().setId(new ResourceLocation("tacz:ak47")).build();
        // the pack's materials are not in this test, so set one that is
        Config.GUN_TIERS.set(java.util.List.of("minecraft:copper_ingot", "minecraft:diamond"));
        AnvilUpdateEvent wrong = new AnvilUpdateEvent(gun, new ItemStack(Items.DIAMOND), "", 0, player(h));
        MinecraftForge.EVENT_BUS.post(wrong);
        check(h, GunTuning.level(wrong.getOutput()) == 0, "tiers go in order");
        AnvilUpdateEvent e = new AnvilUpdateEvent(gun, new ItemStack(Items.COPPER_INGOT, 5), "", 0, player(h));
        MinecraftForge.EVENT_BUS.post(e);
        check(h, GunTuning.level(e.getOutput()) == 1 && e.getMaterialCost() == 1, "level 1 for one ingot");
        ServerPlayer p = player(h);
        p.setItemInHand(InteractionHand.MAIN_HAND, e.getOutput());
        var src = h.getLevel().damageSources().playerAttack(p);
        var hit = new EntityHurtByGunEvent.Pre(p, h.spawn(EntityType.COW, MID), p, new ResourceLocation("tacz:ak47"), new ResourceLocation("tacz:ak47"), 10, Pair.of(src, src), false, 1, LogicalSide.SERVER);
        MinecraftForge.EVENT_BUS.post(hit);
        check(h, Math.abs(hit.getBaseAmount() - 17) < 0.01F, "10 damage becomes 17, got " + hit.getBaseAmount());
        h.succeed();
    }

    // ---- fun

    @GameTest(template = "box")
    public static void scrapbookKeepsPages(GameTestHelper h) {
        ServerPlayer p = player(h);
        Scrapbook b = new Scrapbook();
        b.once("a", p, Scrapbook.Kind.FRIEND, "entity:minecraft:cat", net.minecraft.network.chat.Component.literal("a cat"));
        b.once("a", p, Scrapbook.Kind.FRIEND, "entity:minecraft:cat", net.minecraft.network.chat.Component.literal("a cat"));
        ItemStack book = new ItemStack(Companion.SCRAPBOOK.get());
        Scrapbook.read(b.save(new net.minecraft.nbt.CompoundTag())).writeTo(book);
        var pages = book.getTag().getList("Pages", 10);
        check(h, pages.size() == 1 && pages.getCompound(0).getString("Photo").equals("entity:minecraft:cat"), "one page after a save and a load: " + pages);
        h.succeed();
    }

    @GameTest(template = "box")
    public static void oopsNeverMakesASecondOne(GameTestHelper h) {
        ServerPlayer p = player(h);
        BlockPos at = h.absolutePos(MID);
        h.setBlock(MID, Blocks.OAK_LOG);
        MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(h.getLevel(), at, h.getBlockState(MID), p));
        h.setBlock(MID, Blocks.AIR);
        check(h, OopsItem.undo(p).equals("drops"), "no log, no undo");
        p.getInventory().add(new ItemStack(Items.OAK_LOG, 1));
        check(h, OopsItem.undo(p).equals("done"), "undo with the log");
        h.assertBlockPresent(Blocks.OAK_LOG, MID);
        check(h, p.getInventory().countItem(Items.OAK_LOG) == 0, "the log is paid");
        check(h, OopsItem.undo(p).equals("nothing"), "only once");
        h.setBlock(MID, Blocks.CHEST);
        MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(h.getLevel(), at, h.getBlockState(MID), p));
        check(h, OopsItem.undo(p).equals("nothing"), "not for chests");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void pattedPetGoesHome(GameTestHelper h) {
        ServerPlayer p = player(h);
        Wolf w = h.spawn(EntityType.WOLF, MID);
        w.tame(p);
        Wolf other = h.spawn(EntityType.WOLF, MID.east());
        other.tame(p);
        Fun.pat(h.getLevel(), p, w);
        w.kill();
        other.kill();
        check(h, w.isAlive() && w.getHealth() == w.getMaxHealth(), "the patted one lives");
        check(h, !other.isAlive(), "the other one does not");
        h.runAfterDelay(5, () -> {
            check(h, w.distanceToSqr(Vec3.atCenterOf(h.getLevel().getSharedSpawnPos())) < 16 || w.isRemoved(), "and is at home");
            w.discard();
            h.succeed();
        });
    }

    @GameTest(template = "box")
    public static void criticLikesFurniture(GameTestHelper h) {
        for (int x = 1; x <= 7; x++) for (int y = 1; y <= 5; y++) for (int z = 1; z <= 7; z++) {
            boolean wall = x == 1 || x == 7 || z == 1 || z == 7 || y == 1 || y == 5;
            h.setBlock(new BlockPos(x, y, z), wall ? Blocks.OAK_PLANKS : Blocks.AIR);
        }
        int bare = CriticItem.rate(h.getLevel(), h.absolutePos(MID));
        Block[] nice = {Blocks.TORCH, Blocks.POTTED_POPPY, Blocks.BOOKSHELF, Blocks.CRAFTING_TABLE, Blocks.RED_CARPET, Blocks.POTTED_FERN, Blocks.LANTERN, Blocks.BARREL, Blocks.POTTED_CACTUS, Blocks.FURNACE};
        for (int i = 0; i < nice.length; i++) h.setBlock(new BlockPos(2 + i % 5, 2, i < 5 ? 2 : 6), nice[i]);
        int full = CriticItem.rate(h.getLevel(), h.absolutePos(MID));
        check(h, bare > 0 && full >= bare + 2, "bare " + bare + ", furnished " + full);
        h.setBlock(new BlockPos(4, 5, 4), Blocks.AIR);
        check(h, CriticItem.rate(h.getLevel(), h.absolutePos(MID)) == -1, "a hole in the roof");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void duplicatorKeepsItsTnt(GameTestHelper h) {
        h.setBlock(MID.above(3), Companion.DUPLICATOR.get());
        h.setBlock(MID.above(4), Blocks.TNT);
        h.setBlock(MID.above(3).east(), Blocks.LEVER.defaultBlockState());
        h.setBlock(MID.above(3).west(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(2, () -> {
            var lit = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.PrimedTnt.class, new AABB(h.absolutePos(MID)).inflate(4));
            lit.forEach(t -> t.discard());
            check(h, lit.size() == 1, "one lit TNT, got " + lit.size());
            h.assertBlockPresent(Blocks.TNT, MID.above(4));
            h.succeed();
        });
    }

    @GameTest(template = "box")
    public static void compassPoints(GameTestHelper h) {
        Vec3 o = Vec3.ZERO; // yaw 0 looks south, +z
        check(h, CompassItem.arrow(o, 0, new Vec3(0, 0, 9)).equals("\u2191"), "ahead");
        check(h, CompassItem.arrow(o, 0, new Vec3(-9, 0, 0)).equals("\u2192"), "west is right of south");
        check(h, CompassItem.arrow(o, 90, new Vec3(0, 0, 9)).equals("\u2190"), "south is left of west");
        check(h, CompassItem.arrow(o, 180, new Vec3(0, 0, 9)).equals("\u2193"), "behind");
        h.succeed();
    }

    private static Item cobble(int tier) {
        return tier == 0 ? Items.COBBLESTONE : BuiltInRegistries.ITEM.get(Companion.id("cobblestone_" + tier));
    }

    private static IItemHandler press(GameTestHelper h) {
        h.setBlock(MID, Companion.PRESS_BLOCK.get());
        return h.getBlockEntity(MID).getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
    }

    @GameTest(template = "box")
    public static void pressCountsAndKeepsTheRest(GameTestHelper h) {
        IItemHandler p = press(h);
        for (int i = 0; i < 5; i++) check(h, p.insertItem(0, new ItemStack(Items.COBBLESTONE, 62), false).isEmpty(), "takes cobblestone");
        var tag = h.getBlockEntity(MID).saveWithoutMetadata();
        h.getBlockEntity(MID).load(tag); // 150 wait inside, more than a saved stack can hold
        check(h, p.getStackInSlot(1).is(cobble(1)) && p.getStackInSlot(1).getCount() == 1, "310 make one, got " + p.getStackInSlot(1));
        ItemStack named = new ItemStack(Items.COBBLESTONE).setHoverName(net.minecraft.network.chat.Component.literal("Rocky"));
        check(h, p.insertItem(0, named, false).getCount() == 1, "leaves Rocky alone");
        h.setBlock(MID, Blocks.AIR);
        check(h, count(h, Items.COBBLESTONE) == 150 && count(h, cobble(1)) == 1, "drops " + count(h, Items.COBBLESTONE) + " and " + count(h, cobble(1)));
        h.succeed();
    }

    @GameTest(template = "box")
    public static void pressOpensWithRedstone(GameTestHelper h) {
        IItemHandler p = press(h);
        h.setBlock(MID.east(), Blocks.REDSTONE_BLOCK);
        check(h, p.insertItem(0, new ItemStack(cobble(3)), false).getCount() == 1, "the last tier stays closed");
        check(h, p.insertItem(0, new ItemStack(cobble(2)), false).isEmpty(), "takes a dense one");
        int n = 0;
        for (ItemStack s = p.extractItem(1, 64, false); !s.isEmpty(); s = p.extractItem(1, 64, false)) n += s.is(cobble(1)) ? s.getCount() : 1000;
        check(h, n == 160, "160 pressed, got " + n);
        h.succeed();
    }

    @GameTest(template = "box")
    public static void compactorKeepsAStack(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        CompactorItem small = (CompactorItem) Companion.COMPACTOR.get(), large = (CompactorItem) Companion.COMPACTOR_2.get();
        ItemStack a = new ItemStack(small), b = new ItemStack(large);
        check(h, small.choose(a, h.getLevel(), new ItemStack(Items.COBBLESTONE)), "chooses");
        check(h, !small.choose(a, h.getLevel(), new ItemStack(cobble(1))), "one filter, first tier only");
        check(h, large.choose(b, h.getLevel(), new ItemStack(Items.COBBLESTONE)) && !large.choose(b, h.getLevel(), new ItemStack(Items.STICK)), "a stick has no tiers");
        for (int i = 0; i < 4; i++) p.getInventory().add(new ItemStack(Items.COBBLESTONE, 60));
        for (int i = 0; i < 3; i++) p.getInventory().add(new ItemStack(cobble(1), i < 2 ? 64 : 31));
        small.run(p, a);
        check(h, p.getInventory().countItem(Items.COBBLESTONE) == 80 && p.getInventory().countItem(cobble(1)) == 160, "presses 160 of 240, got " + p.getInventory().countItem(cobble(1)));
        large.run(p, b);
        check(h, p.getInventory().countItem(cobble(1)) == 0 && p.getInventory().countItem(cobble(2)) == 1, "then a dense one");
        large.run(p, b);
        check(h, p.getInventory().countItem(Items.COBBLESTONE) == 80 && p.getInventory().countItem(cobble(2)) == 1, "never the one-way step");
        h.succeed();
    }

    @GameTest(template = "box")
    public static void fountainEatsCompressedItems(GameTestHelper h) {
        h.setBlock(MID, Companion.FOUNTAIN.get());
        IItemHandler f = h.getBlockEntity(MID).getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(IllegalStateException::new);
        check(h, f.insertItem(0, new ItemStack(Items.COBBLESTONE), false).getCount() == 1, "no plain cobblestone");
        f.insertItem(0, new ItemStack(BuiltInRegistries.ITEM.get(Companion.id("rotten_flesh_2")), 2), false);
        f.insertItem(0, new ItemStack(Items.EXPERIENCE_BOTTLE, 3), false);
        long n = ((FountainBlock.Tile) h.getBlockEntity(MID)).points();
        check(h, n == 2 * 160 * 160 + 21, "points " + n);
        h.succeed();
    }
}
