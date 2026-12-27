package dev.omega.sithcompanion.item;

import dev.omega.sithcompanion.Config;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/** A sword that jumps its owner forward. The strong one also lands on the block that a crouching owner looks at. */
public class AspectItem extends SwordItem {
    private final boolean strong;

    public AspectItem(Tier tier, boolean strong) {
        super(tier, strong ? 5 : 4, -2.4F, new Properties().rarity(strong ? Rarity.EPIC : Rarity.RARE).fireResistant());
        this.strong = strong;
    }

    /** It runs on power and never wears out. */
    @Override
    public int getMaxDamage(ItemStack s) {
        return 0;
    }

    @Override
    public boolean canBeDepleted() {
        return false;
    }

    private int most() {
        return strong ? 4_000_000 : 400_000;
    }

    /** A new one is full. */
    private int energy(ItemStack s) {
        CompoundTag t = s.getTag();
        return t != null && t.contains("Energy") ? Mth.clamp(t.getInt("Energy"), 0, most()) : most();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (!(level instanceof ServerLevel world)) return InteractionResultHolder.success(s);
        boolean far = strong && p.isShiftKeyDown();
        int cost = Config.JUMP_COST.get() * (far ? 4 : 1);
        if (!p.getAbilities().instabuild && energy(s) < cost) return no(p, s, "empty");
        Vec3 from = p.position(), to = far ? onto(world, p) : ahead(world, p, strong ? Config.JUMP_STRONG.get() : Config.JUMP.get());
        if (to == null) return no(p, s, "blocked");
        if (!p.getAbilities().instabuild) s.getOrCreateTag().putInt("Energy", energy(s) - cost);
        p.stopRiding();
        p.teleportTo(to.x, to.y, to.z);
        p.resetFallDistance();
        for (Vec3 at : new Vec3[] {from, to}) world.sendParticles(ParticleTypes.PORTAL, at.x, at.y + 1, at.z, 12, 0.3, 0.6, 0.3, 0.2);
        world.playSound(null, to.x, to.y, to.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5F, strong ? 0.8F : 1.1F);
        return InteractionResultHolder.consume(s);
    }

    private static InteractionResultHolder<ItemStack> no(Player p, ItemStack s, String why) {
        p.displayClientMessage(Component.translatable("sithcompanion.aspect." + why).withStyle(ChatFormatting.RED), true);
        return InteractionResultHolder.fail(s);
    }

    /** As far as there is room for the whole player. A step of one block is no wall, so it also works on a hill. */
    @Nullable
    public static Vec3 ahead(ServerLevel level, Player p, int blocks) {
        Vec3 start = p.position(), way = p.getLookAngle(), best = null;
        double up = 0;
        for (double d = 0.5; d <= blocks; d += 0.5) {
            Vec3 to = start.add(way.scale(d)).add(0, up, 0);
            if (!fits(level, p, to)) {
                if (!fits(level, p, to = to.add(0, 1, 0))) break;
                up++;
            }
            if (d >= 1) best = to;
        }
        return best;
    }

    @Nullable
    public static Vec3 onto(ServerLevel level, Player p) {
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(Config.JUMP_FAR.get())), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.MISS) return null;
        double top = level.getBlockState(hit.getBlockPos()).getCollisionShape(level, hit.getBlockPos()).max(Direction.Axis.Y);
        Vec3 to = Vec3.atBottomCenterOf(hit.getBlockPos()).add(0, top + 0.001, 0);
        return fits(level, p, to) ? to : null;
    }

    private static boolean fits(ServerLevel level, Player p, Vec3 to) {
        return level.isLoaded(net.minecraft.core.BlockPos.containing(to)) && level.getWorldBorder().isWithinBounds(to.x, to.z) && level.noCollision(p, p.getBoundingBox().move(to.subtract(p.position())).deflate(0.01));
    }

    @Override
    public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("sithcompanion.aspect.jump", strong ? Config.JUMP_STRONG.get() : Config.JUMP.get()).withStyle(ChatFormatting.AQUA));
        if (strong) tip.add(Component.translatable("sithcompanion.aspect.far", Config.JUMP_FAR.get()).withStyle(ChatFormatting.LIGHT_PURPLE));
        tip.add(Component.translatable("sithcompanion.aspect.energy", String.format("%,d", energy(s)), String.format("%,d", most()), Config.JUMP_COST.get()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return energy(s) < most();
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return Math.round(13F * energy(s) / most());
    }

    @Override
    public int getBarColor(ItemStack s) {
        return 0xB45CFF;
    }

    @Override
    public boolean isEnchantable(ItemStack s) {
        return true;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) {
        return slotChanged || !old.is(now.getItem());
    }

    /** Any charger of the pack fills it. */
    @Override
    public ICapabilityProvider initCapabilities(ItemStack s, @Nullable CompoundTag nbt) {
        LazyOptional<IEnergyStorage> store = LazyOptional.of(() -> new Store(s));
        return new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
                return ForgeCapabilities.ENERGY.orEmpty(c, store);
            }
        };
    }

    private final class Store implements IEnergyStorage {
        private final ItemStack stack;

        private Store(ItemStack stack) {
            this.stack = stack;
        }

        @Override
        public int receiveEnergy(int n, boolean simulate) {
            int in = Mth.clamp(n, 0, most() - energy(stack));
            if (!simulate && in > 0) stack.getOrCreateTag().putInt("Energy", energy(stack) + in);
            return in;
        }

        @Override
        public int extractEnergy(int n, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return energy(stack);
        }

        @Override
        public int getMaxEnergyStored() {
            return most();
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    }
}
