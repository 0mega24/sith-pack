package com.direwolf20.justdirethings.common.items.datacomponents;

import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.ToolRecords;
import com.direwolf20.justdirethings.util.NBTHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * Forge 1.20.1 has no data components. Each entry is an {@link NBTComponent} on the item stack tag.
 * The entry holds the only copy of its NBT key. Keys are the 1.21 registered names, or the key that
 * ref-1.20.4 used for the same value.
 * <ul>
 * <li>FLUID_CONTAINER uses the key of Forge's FluidHandlerItemStack, so the item fluid capability and
 * this entry share one value.</li>
 * <li>ITEMSTACK_HANDLER and TOOL_CONTENTS hold item handler NBT in ContainerHelper format ("Items" list
 * with "Slot"). Read and write them through ComponentItemHandler.</li>
 * <li>POTION_CONTENTS holds vanilla potion NBT ("Potion", "CustomPotionEffects", "CustomPotionColor").
 * Read it with PotionUtils.getPotion(tag) / PotionUtils.getAllEffects(tag).</li>
 * <li>BOUND_GLOBAL_POS (wrench) and BOUND_GLOBAL_VEC3 (totem) share "boundTo" as in ref-1.20.4; they are
 * never on the same item.</li>
 * </ul>
 */
public class JustDireDataComponents {
    public static final NBTComponent<String> ENTITIYTYPE = new NBTComponent<>("entityType", CompoundTag::getString, CompoundTag::putString);
    public static final NBTComponent<CompoundTag> ENTITY_DATA = new NBTComponent<>("entityData", CompoundTag::getCompound, CompoundTag::put);
    public static final NBTComponent<Integer> FLOATINGTICKS = new NBTComponent<>("floatingTicks", CompoundTag::getInt, CompoundTag::putInt);
    public static final NBTComponent<BlockPos> LAVAREPAIR_LAVAPOS = new NBTComponent<>("lavaBlockLoc", JustDireDataComponents::readBlockPos, JustDireDataComponents::writeBlockPos);
    public static final NBTComponent<List<ToolRecords.AbilityCooldown>> ABILITY_COOLDOWNS = compoundList("cooldowns", ToolRecords.AbilityCooldown::fromNBT, ToolRecords.AbilityCooldown::toNBT);
    public static final NBTComponent<NBTHelpers.BoundInventory> BOUND_INVENTORY = new NBTComponent<>("boundinventory", (tag, key) -> NBTHelpers.BoundInventory.fromNBT(tag.getCompound(key)), (tag, key, value) -> tag.put(key, NBTHelpers.BoundInventory.toNBT(value)));
    public static final NBTComponent<Boolean> TOOL_ENABLED = new NBTComponent<>("enabled", CompoundTag::getBoolean, CompoundTag::putBoolean);
    public static final NBTComponent<NBTHelpers.GlobalVec3> BOUND_GLOBAL_VEC3 = new NBTComponent<>("boundTo", (tag, key) -> NBTHelpers.nbtToGlobalVec3(tag.getCompound(key)), (tag, key, value) -> tag.put(key, NBTHelpers.globalVec3ToNBT(value)));
    public static final NBTComponent<GlobalPos> BOUND_GLOBAL_POS = new NBTComponent<>("boundTo", (tag, key) -> NBTHelpers.nbtToGlobalPos(tag.getCompound(key)), (tag, key, value) -> tag.put(key, NBTHelpers.globalPosToNBT(value)));
    public static final NBTComponent<List<String>> LEFT_CLICK_ABILITIES = new NBTComponent<>("leftClickAbilities", JustDireDataComponents::readStringList, JustDireDataComponents::writeStringList);
    public static final NBTComponent<List<ToolRecords.AbilityBinding>> ABILITY_BINDINGS = compoundList("ability_bindings", ToolRecords.AbilityBinding::fromNBT, ToolRecords.AbilityBinding::toNBT);
    public static final NBTComponent<Integer> POCKETGEN_COUNTER = new NBTComponent<>("counter", CompoundTag::getInt, CompoundTag::putInt);
    public static final NBTComponent<Integer> POCKETGEN_FUELMULT = new NBTComponent<>("fuelmultiplier", CompoundTag::getInt, CompoundTag::putInt);
    public static final NBTComponent<Integer> POCKETGEN_MAXBURN = new NBTComponent<>("maxburn", CompoundTag::getInt, CompoundTag::putInt);
    public static final NBTComponent<Integer> FUELCANISTER_FUELLEVEL = new NBTComponent<>("FuelLevel", CompoundTag::getInt, CompoundTag::putInt);
    public static final NBTComponent<Double> FUELCANISTER_BURNSPEED = new NBTComponent<>("BurnSpeed", CompoundTag::getDouble, CompoundTag::putDouble);

    public static final NBTComponent<Boolean> COPY_AREA_SETTINGS = new NBTComponent<>("copy_area_settings", CompoundTag::getBoolean, CompoundTag::putBoolean);
    public static final NBTComponent<Boolean> COPY_OFFSET_SETTINGS = new NBTComponent<>("copy_offset_settings", CompoundTag::getBoolean, CompoundTag::putBoolean);
    public static final NBTComponent<Boolean> COPY_FILTER_SETTINGS = new NBTComponent<>("copy_filter_settings", CompoundTag::getBoolean, CompoundTag::putBoolean);
    public static final NBTComponent<Boolean> COPY_REDSTONE_SETTINGS = new NBTComponent<>("copy_redstone_settings", CompoundTag::getBoolean, CompoundTag::putBoolean);
    public static final NBTComponent<CompoundTag> COPIED_MACHINE_DATA = new NBTComponent<>("copied_machine_data", CompoundTag::getCompound, CompoundTag::put);

    public static final NBTComponent<UUID> PORTALGUN_UUID = new NBTComponent<>("portalgun_uuid", CompoundTag::getUUID, CompoundTag::putUUID);
    public static final NBTComponent<Integer> PORTALGUN_FAVORITE = new NBTComponent<>("portalgun_favorite", CompoundTag::getInt, CompoundTag::putInt);
    public static final NBTComponent<List<NBTHelpers.PortalDestination>> PORTAL_GUN_FAVORITES = compoundList("portal_gun_favorites", NBTHelpers.PortalDestination::fromNBT, NBTHelpers.PortalDestination::toNBT);
    public static final NBTComponent<NBTHelpers.PortalDestination> PORTAL_GUN_PREVIOUS = new NBTComponent<>("portal_gun_previous", (tag, key) -> NBTHelpers.PortalDestination.fromNBT(tag.getCompound(key)), (tag, key, value) -> tag.put(key, NBTHelpers.PortalDestination.toNBT(value)));
    public static final NBTComponent<Boolean> PORTAL_GUN_STAY_OPEN = new NBTComponent<>("portal_gun_stay_open", CompoundTag::getBoolean, CompoundTag::putBoolean);
    public static final NBTComponent<FluidStack> FLUID_CONTAINER = new NBTComponent<>(FluidHandlerItemStack.FLUID_NBT_KEY, (tag, key) -> FluidStack.loadFluidStackFromNBT(tag.getCompound(key)), (tag, key, value) -> tag.put(key, value.writeToNBT(new CompoundTag())));

    public static final NBTComponent<Integer> FORGE_ENERGY = new NBTComponent<>("forge_energy", CompoundTag::getInt, CompoundTag::putInt);

    public static final NBTComponent<Integer> FLUID_CANISTER_MODE = new NBTComponent<>("fluid_canister_mode", CompoundTag::getInt, CompoundTag::putInt);

    public static final NBTComponent<List<String>> STUPEFY_TARGETS = new NBTComponent<>("stupefy_targets", JustDireDataComponents::readStringList, JustDireDataComponents::writeStringList);

    public static final NBTComponent<CompoundTag> ITEMSTACK_HANDLER = new NBTComponent<>("itemstack_handler", CompoundTag::getCompound, CompoundTag::put);
    public static final NBTComponent<CompoundTag> TOOL_CONTENTS = new NBTComponent<>("tool_contents", CompoundTag::getCompound, CompoundTag::put);
    public static final NBTComponent<CompoundTag> POTION_CONTENTS = new NBTComponent<>("potion_contents", CompoundTag::getCompound, CompoundTag::put);
    public static final NBTComponent<Integer> POTION_AMOUNT = new NBTComponent<>("potion_amount", CompoundTag::getInt, CompoundTag::putInt);
    public static final NBTComponent<Boolean> EPIC_ARROW = new NBTComponent<>("epic_arrow", CompoundTag::getBoolean, CompoundTag::putBoolean);

    public static final NBTComponent<CompoundTag> CUSTOM_DATA_1 = new NBTComponent<>("JustDiresBEData", CompoundTag::getCompound, CompoundTag::put);

    public static final Map<Ability, NBTComponent<Boolean>> ABILITY_TOGGLES = new HashMap<>();
    public static final Map<Ability, NBTComponent<Integer>> ABILITY_CUSTOM_SETTINGS = new HashMap<>();
    public static final Map<Ability, NBTComponent<Boolean>> ABILITY_UPGRADE_INSTALLS = new HashMap<>();
    public static final Map<Ability, NBTComponent<Integer>> ABILITY_VALUES = new HashMap<>();
    public static final Map<Ability, NBTComponent<Integer>> ABILITY_BINDING_MODES = new HashMap<>();

    public static void genAbilityData() {
        for (Ability ability : Ability.values()) {
            ABILITY_TOGGLES.put(ability, new NBTComponent<>(ability.getName(), CompoundTag::getBoolean, CompoundTag::putBoolean));
            ABILITY_VALUES.put(ability, new NBTComponent<>(ability.getName() + "_value", CompoundTag::getInt, CompoundTag::putInt));
            ABILITY_BINDING_MODES.put(ability, new NBTComponent<>("bindingMode_" + ability.getName(), CompoundTag::getInt, CompoundTag::putInt));
            if (ability.hasCustomSetting())
                ABILITY_CUSTOM_SETTINGS.put(ability, new NBTComponent<>(ability.getName() + "_custom_setting", CompoundTag::getInt, CompoundTag::putInt));
            if (ability.requiresUpgrade())
                ABILITY_UPGRADE_INSTALLS.put(ability, new NBTComponent<>(ability.getName() + "_upgrade_installed", CompoundTag::getBoolean, CompoundTag::putBoolean));
        }
    }

    private static BlockPos readBlockPos(CompoundTag tag, String key) {
        return NbtUtils.readBlockPos(tag.getCompound(key));
    }

    private static void writeBlockPos(CompoundTag tag, String key, BlockPos pos) {
        tag.put(key, NbtUtils.writeBlockPos(pos));
    }

    private static List<String> readStringList(CompoundTag tag, String key) {
        ListTag listTag = tag.getList(key, Tag.TAG_STRING);
        List<String> list = new ArrayList<>(listTag.size());
        for (int i = 0; i < listTag.size(); i++)
            list.add(listTag.getString(i));
        return list;
    }

    private static void writeStringList(CompoundTag tag, String key, List<String> list) {
        ListTag listTag = new ListTag();
        for (String s : list)
            listTag.add(StringTag.valueOf(s));
        tag.put(key, listTag);
    }

    private static <T> NBTComponent<List<T>> compoundList(String key, Function<CompoundTag, T> fromNBT, Function<T, CompoundTag> toNBT) {
        return new NBTComponent<>(key, (tag, k) -> {
            ListTag listTag = tag.getList(k, Tag.TAG_COMPOUND);
            List<T> list = new ArrayList<>(listTag.size());
            for (int i = 0; i < listTag.size(); i++)
                list.add(fromNBT.apply(listTag.getCompound(i)));
            return list;
        }, (tag, k, list) -> {
            ListTag listTag = new ListTag();
            for (T value : list)
                listTag.add(toNBT.apply(value));
            tag.put(k, listTag);
        });
    }
}
