package dev.jsinco.brewery.bukkit.util;

import dev.jsinco.brewery.api.recipe.component.BrewConsumeAnimation;
import dev.jsinco.brewery.api.util.Logger;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.util.ClassUtil;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;

public final class DataComponentUtil {
    private DataComponentUtil() {}

    private static final boolean NBT_API_ENABLED = ClassUtil.exists("de.tr7zw.nbtapi.NBT");

    public static final NamespacedKey EMPTY_SOUND_KEY = NamespacedKey.minecraft("intentionally_empty");
    public static final NamespacedKey DEFAULT_CONSUME_SOUND = NamespacedKey.minecraft("entity.generic.eat");

    private static boolean sentCustomDataWarning = false;

    public static Consumable.Builder defaultConsumable() {
        return TheBrewingProject.getInstance().getServerVersion().isAtLeast(Version.V26_4)
                ? withSound(Consumable.consumable(), DEFAULT_CONSUME_SOUND)
                : Consumable.consumable();
    }

    public static Consumable.Builder withSound(Consumable.Builder consumable, @Nullable Key soundKey) {
        try {
            if (TheBrewingProject.getInstance().getServerVersion().isAtLeast(Version.V26_4)) {
                Sound sound = soundKey != null ? createSound(soundKey) : null;
                // consumable.sound(sound);
                Method soundMethod = Consumable.Builder.class.getMethod("sound", Sound.class);
                soundMethod.invoke(consumable, sound);
            } else {
                Key possiblyEmptySoundKey = soundKey != null ? soundKey : EMPTY_SOUND_KEY;
                // consumable.sound(possiblyEmptySoundKey);
                Method soundMethod = Consumable.Builder.class.getMethod("sound", Key.class);
                soundMethod.invoke(consumable, possiblyEmptySoundKey);
            }
        } catch (ReflectiveOperationException e) {
            Logger.logWarn("Failed to apply sound");
            Logger.logAndTrackErr(e);
        }
        return consumable;
    }

    private static Sound createSound(Key soundKey) throws ReflectiveOperationException {
        // Sound.create(soundKey, null)
        Method soundCreate = Sound.class.getMethod("create", Key.class, Float.class);
        return (Sound) soundCreate.invoke(null, soundKey, null);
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
