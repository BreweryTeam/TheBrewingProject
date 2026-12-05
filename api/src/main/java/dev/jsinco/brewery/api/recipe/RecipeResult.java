package dev.jsinco.brewery.api.recipe;

import com.google.errorprone.annotations.Immutable;
import dev.jsinco.brewery.api.brew.Brew;
import dev.jsinco.brewery.api.brew.BrewScore;
import dev.jsinco.brewery.api.ingredient.UncheckedIngredient;
import dev.jsinco.brewery.api.recipe.component.BrewConsumeAnimation;
import dev.jsinco.brewery.api.recipe.component.BrewCustomModelData;
import dev.jsinco.brewery.api.recipe.component.BrewRarity;
import dev.jsinco.brewery.api.util.Tri;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.util.TriState;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.util.List;

/**
 * @param <I> An item stack type
 */
@Immutable
public interface RecipeResult<I> {

    /**
     *
     * @param score The score of the brew
     * @param brew  The brew
     * @param state The state of the brew
     * @return A new item from this recipe result
     * @deprecated Use {@link RecipeMatcherResult} instead
     */
    @Deprecated(forRemoval = true)
    I newBrewItem(BrewScore score, Brew brew, Brew.State state);

    /**
     * @return The recipe item without any extra lore
     */
    I newLorelessItem();

    /**
     * @return The effects of this recipe result
     */
    RecipeEffects effects();

    /**
     * Note that this might be unused for custom items
     *
     * @return The color linked to this brew.
     */
    Color brewColor();

    /**
     * @return The display name of the output item
     */
    Component displayName();

    /**
     * @return The name of the brew in serialized mini message format
     */
    String name();

    /**
     * @return The lore specified in the config
     */
    List<Component> staticLore();

    /**
     *
     * @return The lore of the brew as defined in the recipe in mini message format.
     */
    List<String> lore();

    /**
     * @return True if the output item will have glint effect
     */
    boolean glint();

    /**
     * @return The custom model data for the output item, or -1 if no integer custom model data exists
     * @deprecated Use {@link #customModelDataComponent()} instead. This returns a value only if the
     * custom model data component is a single integer in the {@code floats} field.
     */
    @Deprecated
    int customModelData();

    /**
     * @return The custom model data, or null if no custom model data was specified
     */
    @Nullable BrewCustomModelData customModelDataComponent();

    /**
     * @return The item model for the item, or null if none is specified
     */
    @Nullable Key itemModel();

    /**
     * @return The output item override, or null if none is specified
     */
    @Nullable UncheckedIngredient itemOutputOverride();

    /**
     * @return Time to consume the brew in seconds, or null for default
     */
    @Nullable Float consumeSeconds();

    /**
     * @return The animation type to play when consuming the brew, or null for default
     */
    @Nullable BrewConsumeAnimation consumeAnimation();

    /**
     * The sound the brew makes when the player is consuming it.
     * @return the consume sound, empty for no sound, or unset for default sound
     */
    @Nullable Tri<? extends Key> consumeSound();

    /**
     * @return Whether the brew makes particles when consuming, or {@link TriState#NOT_SET} for default
     */
    TriState consumeParticles();

    /**
     * @return Whether players can sprint while consuming, or {@link TriState#NOT_SET} for default
     */
    TriState canSprint();

    /**
     * @return Speed multiplier applied to players while consuming, or null for default
     */
    @Nullable Float speedMultiplier();

    /**
     * @return Whether consuming the brew causes sculk vibrations, or {@link TriState#NOT_SET} for default
     */
    TriState interactVibrations();

    /**
     * @return The brew's vanilla item rarity, controls default formatting, though some mods may use rarity for
     * custom tooltips or effects
     */
    BrewRarity rarity();

    /**
     * @return The brew's tooltip style
     */
    @Nullable Key tooltipStyle();

    /**
     * @return Cooldown after consuming the brew in seconds
     */
    @Nullable Float cooldownSeconds();

    /**
     * @return Identifier of the brew's cooldown group, all items with the same cooldown group share cooldowns,
     * does nothing if {@link #cooldownSeconds()} is null
     */
    @Nullable Key cooldownGroup();

    /**
     * @return Contents of the {@code minecraft:custom_data} component in SNBT format
     */
    @Nullable String customData();

    /**
     * @return The recipe effects of the recipe result
     */
    RecipeEffects recipeEffects();

    /**
     * @return True if more lore should be appended to the brew other than the one specified in the recipe
     */
    boolean appendBrewInfoLore();
}
