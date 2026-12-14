package dev.jsinco.brewery.bukkit.util;

import dev.jsinco.brewery.api.recipe.component.BrewConsumeAnimation;
import dev.jsinco.brewery.api.util.Logger;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.util.ClassUtil;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

public final class DataComponentUtil {
    private DataComponentUtil() {}

    private static final boolean NBT_API_ENABLED = ClassUtil.exists("de.tr7zw.nbtapi.NBT");

    public static final NamespacedKey EMPTY_SOUND = NamespacedKey.minecraft("intentionally_empty");
    public static final NamespacedKey DEFAULT_CONSUME_SOUND = NamespacedKey.minecraft("entity.generic.eat");

    private static boolean sentCustomDataWarning = false;

    public static Consumable.Builder defaultConsumable() {
        return TheBrewingProject.getInstance().getServerVersion().isAtLeast(Version.V26_4)
                ? Consumable.consumable().sound(DEFAULT_CONSUME_SOUND)
                : Consumable.consumable();
    }

    public static Consumable.Builder makeSilent(Consumable.Builder consumable) {
        return TheBrewingProject.getInstance().getServerVersion().isAtLeast(Version.V26_4)
                ? consumable.sound(null)
                : consumable.sound(EMPTY_SOUND);
    }

    public static ItemUseAnimation toItemUseAnimation(BrewConsumeAnimation animation) {
        return switch (animation) {
            case NONE -> ItemUseAnimation.NONE;
            case EAT -> ItemUseAnimation.EAT;
            case DRINK -> ItemUseAnimation.DRINK;
            case BLOCK -> ItemUseAnimation.BLOCK;
            case BOW -> ItemUseAnimation.BOW;
            case TRIDENT -> TheBrewingProject.getInstance().getServerVersion().isAtLeast(Version.V1_21_11)
                    ? ItemUseAnimation.TRIDENT
                    : ItemUseAnimation.SPEAR;
            case CROSSBOW -> ItemUseAnimation.CROSSBOW;
            case SPYGLASS -> ItemUseAnimation.SPYGLASS;
            case TOOT_HORN -> ItemUseAnimation.TOOT_HORN;
            case BRUSH -> ItemUseAnimation.BRUSH;
            case BUNDLE -> ItemUseAnimation.BUNDLE;
            case SPEAR -> ItemUseAnimation.SPEAR;
        };
    }

    /**
     * Merges the provided custom data with any custom data currently on the item.
     * Does nothing if NBT-API is not present.
     * @param itemStack non-air item
     * @param customData The minecraft:custom_daa component in SNBT format
     */
    public static void mergeCustomData(ItemStack itemStack, String customData) {
        if (!NBT_API_ENABLED) {
            if (!sentCustomDataWarning) {
                Logger.logWarn("Setting custom_data requires the NBT-API plugin");
                Logger.logWarn("https://modrinth.com/plugin/nbtapi");
                sentCustomDataWarning = true;
            }
            return;
        }
        NBTUtil.mergeCustomData(itemStack, customData);
    }

}
