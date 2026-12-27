package dev.omega.sithcompanion;

import dev.omega.sithcompanion.block.CannonBlock;
import dev.omega.sithcompanion.block.DuplicatorBlock;
import dev.omega.sithcompanion.block.FountainBlock;
import dev.omega.sithcompanion.block.MailboxBlock;
import dev.omega.sithcompanion.block.PressBlock;
import dev.omega.sithcompanion.item.CompactorItem;
import dev.omega.sithcompanion.item.CompassItem;
import dev.omega.sithcompanion.item.CookieItem;
import dev.omega.sithcompanion.item.CriticItem;
import dev.omega.sithcompanion.item.OopsItem;
import dev.omega.sithcompanion.item.ScrapbookItem;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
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

    public static final RegistryObject<Item> COOKIE = ITEMS.register("fortune_cookie", CookieItem::new);
    public static final RegistryObject<Item> COMPASS = ITEMS.register("friend_compass", CompassItem::new);
    public static final RegistryObject<Item> OOPS = ITEMS.register("oops_button", OopsItem::new);
    public static final RegistryObject<Item> CRITIC = ITEMS.register("house_critic", CriticItem::new);
    public static final RegistryObject<Item> SCRAPBOOK = ITEMS.register("scrapbook", ScrapbookItem::new);
    public static final RegistryObject<Item> COMPACTOR = ITEMS.register("compactor", () -> new CompactorItem(1, 1));
    public static final RegistryObject<Item> COMPACTOR_2 = ITEMS.register("compactor_2", () -> new CompactorItem(3, 2));
    public static final RegistryObject<Item> COMPACTOR_3 = ITEMS.register("compactor_3", () -> new CompactorItem(7, 2));

    public static final RegistryObject<BlockEntityType<MailboxBlock.Tile>> MAILBOX_TILE = tile("quest_mailbox", MailboxBlock.Tile::new, MAILBOX);
    public static final RegistryObject<BlockEntityType<FountainBlock.Tile>> FOUNTAIN_TILE = tile("experience_fountain", FountainBlock.Tile::new, FOUNTAIN);
    public static final RegistryObject<BlockEntityType<CannonBlock.Tile>> CANNON_TILE = tile("party_cannon", CannonBlock.Tile::new, CANNON);
    public static final RegistryObject<BlockEntityType<PressBlock.Tile>> PRESS_TILE = tile("matter_press", PressBlock.Tile::new, PRESS_BLOCK);

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.sithcompanion"))
            .icon(() -> COOKIE.get().getDefaultInstance())
            .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
            .build());
    }

    public Companion() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Compression.register(ITEMS);
        for (DeferredRegister<?> r : List.of(BLOCKS, ITEMS, TILES, TYPES, SERIALIZERS, TABS)) r.register(bus);
        HighFive.register();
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

    private static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> tile(String name, BlockEntityType.BlockEntitySupplier<T> make, Supplier<Block> of) {
        return TILES.register(name, () -> BlockEntityType.Builder.of(make, of.get()).build(null));
    }
}
