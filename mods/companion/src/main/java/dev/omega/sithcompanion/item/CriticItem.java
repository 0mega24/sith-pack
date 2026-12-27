package dev.omega.sithcompanion.item;

import dev.omega.sithcompanion.Scrapbook;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

/** Rates the room you stand in from 1 to 10, complains, and pays once a day. Size does not count. */
public class CriticItem extends Item {
    private static final int ROOM = 4000;
    private static final int COMPLAINTS = 12;

    public CriticItem() {
        super(new Properties().stacksTo(1));
    }

    /** -1 when the room has a hole to the outside or is larger than a hall. */
    public static int rate(ServerLevel level, BlockPos start) {
        Set<BlockPos> air = new HashSet<>();
        Set<Block> kinds = new HashSet<>();
        Deque<BlockPos> todo = new ArrayDeque<>();
        todo.add(start.immutable());
        air.add(start.immutable());
        AABB box = new AABB(start);
        int dark = 0, plants = 0, beds = 0;
        while (!todo.isEmpty()) {
            BlockPos p = todo.poll();
            box = box.minmax(new AABB(p));
            if (level.getMaxLocalRawBrightness(p) < 8) dark++;
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (air.contains(n)) continue;
                BlockState s = level.getBlockState(n);
                if (!s.isAir()) {
                    if (kinds.size() < 200) kinds.add(s.getBlock());
                    if (s.is(BlockTags.FLOWERS) || s.getBlock() instanceof FlowerPotBlock) plants++;
                    if (s.getBlock() instanceof BedBlock) beds++;
                }
                if (s.isAir() || !s.isCollisionShapeFullBlock(level, n) && !s.is(BlockTags.DOORS) && !s.is(BlockTags.TRAPDOORS) && s.getCollisionShape(level, n).isEmpty()) {
                    if (air.size() >= ROOM) return -1;
                    air.add(n);
                    todo.add(n);
                }
            }
        }
        int art = level.getEntitiesOfClass(HangingEntity.class, box.inflate(1)).size();
        int pets = level.getEntitiesOfClass(Animal.class, box).size();
        double score = 1 + Math.min(3, kinds.size() / 5.0) + Math.min(1.5, plants / 4.0) + Math.min(1.5, art / 2.0) + (beds > 0 ? 1 : 0) + Math.min(1, pets)
            + (dark == 0 ? 1.5 : dark < air.size() / 4 ? 0.7 : 0);
        return (int) Math.min(10, Math.round(score));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player by, InteractionHand hand) {
        ItemStack stack = by.getItemInHand(hand);
        if (by instanceof ServerPlayer p && l instanceof ServerLevel level) {
            p.getCooldowns().addCooldown(this, 40);
            int n = rate(level, BlockPos.containing(p.getEyePosition()));
            level.playSound(null, p.blockPosition(), n >= 6 ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1, 1);
            if (n < 0) {
                p.displayClientMessage(Component.translatable("sithcompanion.critic.outside"), false);
                return InteractionResultHolder.success(stack);
            }
            p.displayClientMessage(Component.translatable("sithcompanion.critic.score", n, Component.translatable("sithcompanion.critic." + level.random.nextInt(COMPLAINTS))), false);
            long day = level.getDayTime() / 24000 + 1;
            CompoundTag kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG); // the rest is lost with a death
            if (kept.getLong("SithCritic") != day) {
                kept.putLong("SithCritic", day);
                p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
                Item coin = ForgeRegistries.ITEMS.getValue(new ResourceLocation("kubejs", "bronze_coin"));
                if (coin != null) ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(coin, n));
            }
            if (n == 10) Scrapbook.of(level).once("critic" + p.getUUID(), p, Scrapbook.Kind.FIRST, "item:sithcompanion:house_critic", Component.translatable("sithcompanion.scrap.critic", p.getName()));
        }
        return InteractionResultHolder.sidedSuccess(stack, l.isClientSide);
    }
}
