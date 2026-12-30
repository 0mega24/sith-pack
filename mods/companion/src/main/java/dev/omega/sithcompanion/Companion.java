package dev.omega.sithcompanion;

import com.mojang.serialization.Codec;
import dev.omega.sithcompanion.block.CannonBlock;
import dev.omega.sithcompanion.block.DuplicatorBlock;
import dev.omega.sithcompanion.block.FountainBlock;
import dev.omega.sithcompanion.block.MailboxBlock;
import dev.omega.sithcompanion.block.PressBlock;
import dev.omega.sithcompanion.item.CompactorItem;
import dev.omega.sithcompanion.item.CompassItem;
import dev.omega.sithcompanion.item.CookieItem;
import dev.omega.sithcompanion.item.CriticItem;
import dev.omega.sithcompanion.item.HolocronItem;
import dev.omega.sithcompanion.item.OopsItem;
import dev.omega.sithcompanion.compat.Hatches;
import dev.omega.sithcompanion.item.AspectItem;
import dev.omega.sithcompanion.item.BladeItem;
import dev.omega.sithcompanion.item.ScrapbookItem;
import dev.omega.sithcompanion.machine.Design;
import dev.omega.sithcompanion.machine.FieldBlock;
import dev.omega.sithcompanion.machine.FrameBlock;
import dev.omega.sithcompanion.curio.Abilities;
import dev.omega.sithcompanion.curio.CurioItem;
import dev.omega.sithcompanion.curio.Kind;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Companion.ID)
public class Companion {
    public static final String ID = "sithcompanion";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    /** Blocks that a piston can squeeze items against. */
    public static final TagKey<Block> SQUISH = TagKey.create(Registries.BLOCK, id("piston_anvil"));

    public static final RegistryObject<RecipeType<WorldRecipe>> WORLD = TYPES.register("world", () -> RecipeType.simple(id("world")));
    public static final RegistryObject<RecipeSerializer<WorldRecipe>> WORLD_SERIALIZER = SERIALIZERS.register("world", WorldRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<PressRecipe>> PRESS = TYPES.register("press", () -> RecipeType.simple(id("press")));
    public static final RegistryObject<RecipeSerializer<PressRecipe>> PRESS_SERIALIZER = SERIALIZERS.register("press", PressRecipe.Serializer::new);

    public static final RegistryObject<Block> MAILBOX = block("quest_mailbox", () -> new MailboxBlock(solid(SoundType.WOOD)));
    public static final RegistryObject<Block> FOUNTAIN = block("experience_fountain", () -> new FountainBlock(solid(SoundType.STONE).lightLevel(s -> 12)));
    public static final RegistryObject<Block> CANNON = block("party_cannon", () -> new CannonBlock(solid(SoundType.METAL)));
    public static final RegistryObject<Block> DUPLICATOR = block("honest_duplicator", () -> new DuplicatorBlock(solid(SoundType.METAL)));
    public static final RegistryObject<Block> PRESS_BLOCK = block("matter_press", () -> new PressBlock(solid(SoundType.METAL)));

    /** No item: only a big machine places it. */
    public static final RegistryObject<Block> FIELD = BLOCKS.register("field", FieldBlock::new);

    /** What the big machines are built from. The list comes from the same place as their plans. */
    private record Casing(String id, boolean frame, boolean clear, boolean cut, boolean light, String sound) {
        private static final Map<String, SoundType> SOUNDS = Map.of("wood", SoundType.WOOD, "grass", SoundType.GRASS, "bone", SoundType.BONE_BLOCK, "glass", SoundType.GLASS, "crystal", SoundType.AMETHYST, "slime", SoundType.SLIME_BLOCK, "stone", SoundType.STONE, "metal", SoundType.METAL);

        Block make() {
            BlockBehaviour.Properties p = BlockBehaviour.Properties.of().strength(2, 6).sound(SOUNDS.get(sound));
            if (clear || cut) p.noOcclusion().isViewBlocking((s, l, b) -> false).isSuffocating((s, l, b) -> false);
            if (light) p.lightLevel(s -> !frame || s.getValue(FrameBlock.LOOK) > 0 ? 8 : 0);
            return frame ? new FrameBlock(p, clear) : clear || cut && "glass".equals(sound) ? new GlassBlock(p) : new Block(p);
        }
    }

    static {
        for (Casing c : Design.json("/data/sithcompanion/machines/blocks.json", Casing[].class)) block(c.id, c::make);
    }

    public static final RegistryObject<Item> COOKIE = ITEMS.register("fortune_cookie", CookieItem::new);
    public static final RegistryObject<Item> COMPASS = ITEMS.register("friend_compass", CompassItem::new);
    public static final RegistryObject<Item> OOPS = ITEMS.register("oops_button", OopsItem::new);
    public static final RegistryObject<Item> CRITIC = ITEMS.register("house_critic", CriticItem::new);
    public static final RegistryObject<Item> SCRAPBOOK = ITEMS.register("scrapbook", ScrapbookItem::new);
    public static final RegistryObject<Item> COMPACTOR = ITEMS.register("compactor", () -> new CompactorItem(1, 1));
    public static final RegistryObject<Item> COMPACTOR_2 = ITEMS.register("compactor_2", () -> new CompactorItem(3, 2));
    public static final RegistryObject<Item> COMPACTOR_3 = ITEMS.register("compactor_3", () -> new CompactorItem(7, 2));

    public static final Map<Kyber, RegistryObject<Item>> CRYSTALS = new EnumMap<>(Kyber.class);
    public static final Map<Kyber, RegistryObject<Block>> CLUSTERS = new EnumMap<>(Kyber.class);

    static {
        for (Kyber k : Kyber.values()) CRYSTALS.put(k, ITEMS.register("kyber_" + k.id(), () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON))));
        for (Kyber k : Kyber.values()) {
            CLUSTERS.put(k, block("kyber_cluster_" + k.id(), () -> new AmethystClusterBlock(12, 3, solid(SoundType.AMETHYST_CLUSTER).strength(1.5F, 3).requiresCorrectToolForDrops().lightLevel(s -> 9).pushReaction(PushReaction.DESTROY))));
        }
    }

    public static final List<RegistryObject<BladeItem>> BLADES = Stream.of(BladeItem.Kind.values()).map(k -> ITEMS.register(k.id(), () -> new BladeItem(k))).toList();
    public static final RegistryObject<EntityType<Comet>> COMET = ENTITIES.register("cometlance",
        () -> EntityType.Builder.<Comet>of(Comet::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noSave().build("cometlance"));
    public static final RegistryObject<Item> HOLOCRON_LIGHT = ITEMS.register("holocron_light", () -> new HolocronItem(false));
    public static final RegistryObject<Item> HOLOCRON_DARK = ITEMS.register("holocron_dark", () -> new HolocronItem(true));
    public static final RegistryObject<RecipeSerializer<KyberRecipe>> KYBER_SERIALIZER = SERIALIZERS.register("kyber", () -> new SimpleCraftingRecipeSerializer<>(KyberRecipe::new));

    public static final RegistryObject<RecipeSerializer<TuneRecipe>> TUNE_SERIALIZER = SERIALIZERS.register("tuning", TuneRecipe.Serializer::new);
    public static final RegistryObject<Item> ASPECT_END = ITEMS.register("aspect_of_the_end", () -> new AspectItem(Tiers.DIAMOND, false));
    public static final RegistryObject<Item> ASPECT_VOID = ITEMS.register("aspect_of_the_void", () -> new AspectItem(Tiers.NETHERITE, true));

    /** Machine: what it sounds like while it waits, and while it works. */
    public static final Map<String, List<RegistryObject<SoundEvent>>> MACHINE_SOUNDS = Stream.of("storm", "horizon", "core", "wringer", "crown", "maw", "lotus", "spire", "conf")
        .collect(Collectors.toMap(m -> m, m -> List.of(sound("machine_" + m + "_idle"), sound("machine_" + m + "_work"))));
    public static final RegistryObject<SoundEvent> BLADE_ON = sound("blade_on");
    public static final RegistryObject<SoundEvent> BLADE_OFF = sound("blade_off");
    public static final Map<Kind, RegistryObject<CurioItem>> CURIOS = new EnumMap<>(Kind.class);

    static {
        for (Kind k : Kind.values()) CURIOS.put(k, ITEMS.register("curio_" + k.id(), () -> new CurioItem(k)));
    }

    public static final RegistryObject<SoundEvent> BLADE_HUM = sound("blade_hum");
    public static final RegistryObject<SoundEvent> BLADE_SWING = sound("blade_swing");
    public static final RegistryObject<SoundEvent> BLADE_CLASH = sound("blade_clash");
    public static final RegistryObject<SoundEvent> BLADE_MOVE = sound("blade_move");
    public static final RegistryObject<SoundEvent> FORCE_PUSH = sound("force_push");
    public static final RegistryObject<SoundEvent> FORCE_PULL = sound("force_pull");
    public static final RegistryObject<SoundEvent> FORCE_SENSE = sound("force_sense");
    public static final RegistryObject<SoundEvent> FORCE_HEAL = sound("force_heal");
    public static final RegistryObject<SoundEvent> FORCE_LIGHTNING = sound("force_lightning");
    public static final RegistryObject<SoundEvent> HOLOCRON = sound("holocron");

    public static final RegistryObject<BlockEntityType<MailboxBlock.Tile>> MAILBOX_TILE = tile("quest_mailbox", MailboxBlock.Tile::new, MAILBOX);
    public static final RegistryObject<BlockEntityType<FountainBlock.Tile>> FOUNTAIN_TILE = tile("experience_fountain", FountainBlock.Tile::new, FOUNTAIN);
    public static final RegistryObject<BlockEntityType<CannonBlock.Tile>> CANNON_TILE = tile("party_cannon", CannonBlock.Tile::new, CANNON);
    public static final RegistryObject<BlockEntityType<PressBlock.Tile>> PRESS_TILE = tile("matter_press", PressBlock.Tile::new, PRESS_BLOCK);

    static {
        LOOT.register("tools", () -> ToolTuning.Drops.CODEC);
        TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.sithcompanion"))
            .icon(() -> COOKIE.get().getDefaultInstance())
            .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> {
                out.accept(i.get());
                if (i.get() instanceof BladeItem) for (Kyber k : Kyber.values()) out.accept(k.fit(i.get().getDefaultInstance()));
            }))
            .build());
    }

    public Companion() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Compression.register(ITEMS);
        if (ModList.get().isLoaded("botania") && ModList.get().isLoaded("ars_nouveau")) Hatches.register(BLOCKS, ITEMS, TILES);
        for (DeferredRegister<?> r : List.of(BLOCKS, ITEMS, TILES, TYPES, SERIALIZERS, SOUNDS, ENTITIES, LOOT, TABS)) r.register(bus);
        HighFive.register();
        bus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(Abilities::setup));
        bus.addListener((RegisterEvent e) -> e.register(ForgeRegistries.Keys.RECIPE_SERIALIZERS, h -> CraftingHelper.register(id("at_least"), AtLeast.SERIALIZER)));
        bus.addListener((FMLLoadCompleteEvent e) -> {
            Quiet.report();
            e.enqueueWork(JarDiet::close);
            e.enqueueWork(EventDiet::share);
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) -> Quiet.report());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.CLIENT);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ID, path);
    }

    private static BlockBehaviour.Properties solid(SoundType sound) {
        return BlockBehaviour.Properties.of().strength(2, 6).sound(sound).noOcclusion();
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> make) {
        RegistryObject<Block> b = BLOCKS.register(name, make);
        ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
        return b;
    }

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id(name)));
    }

    private static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> tile(String name, BlockEntityType.BlockEntitySupplier<T> make, Supplier<Block> of) {
        return TILES.register(name, () -> BlockEntityType.Builder.of(make, of.get()).build(null));
    }
}
