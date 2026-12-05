package dev.jsinco.brewery.bukkit.util;

import de.tr7zw.nbtapi.NBT;
import org.bukkit.inventory.ItemStack;

/**
 * Must only be loaded if NBT-API is present
 */
public final class NBTUtil {
    private NBTUtil() {}

    public static void mergeCustomData(ItemStack itemStack, String customData) {
        NBT.modifyComponents(itemStack, nbt -> {
            nbt.getOrCreateCompound("minecraft:custom_data").mergeCompound(NBT.parseNBT(customData));
        });
    }

}
