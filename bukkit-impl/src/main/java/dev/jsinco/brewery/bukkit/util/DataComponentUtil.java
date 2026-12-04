package dev.jsinco.brewery.bukkit.util;

import dev.jsinco.brewery.api.recipe.component.BrewConsumeAnimation;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import org.bukkit.NamespacedKey;

public final class DataComponentUtil {
    private DataComponentUtil() {}

    public static final NamespacedKey EMPTY_SOUND = NamespacedKey.minecraft("intentionally_empty");
    public static final NamespacedKey DEFAULT_CONSUME_SOUND = NamespacedKey.minecraft("entity.generic.eat");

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

}
