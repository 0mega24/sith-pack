package dev.omega.sithcompanion.client;

import dev.omega.sithcompanion.Companion;
import dev.omega.sithcompanion.Compression;
import dev.omega.sithcompanion.item.CompressedItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

/** A compressed item borrows the model and the tint of its first item. The number says the tier without colour. */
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
            String mark = MARK[Math.min(((CompressedItem) i.get()).tier, MARK.length) - 1];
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

    private static final class Borrowed extends BakedModelWrapper<BakedModel> {
        private static final ItemOverrides LOOK = new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel m, ItemStack s, @Nullable ClientLevel l, @Nullable LivingEntity by, int seed) {
                ItemStack base = new ItemStack(((CompressedItem) s.getItem()).base());
                return Minecraft.getInstance().getItemRenderer().getModel(base, l, by, seed);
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
