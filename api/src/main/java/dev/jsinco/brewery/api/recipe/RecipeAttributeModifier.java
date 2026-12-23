package dev.jsinco.brewery.api.recipe;

import dev.jsinco.brewery.api.math.RangeD;
import dev.jsinco.brewery.api.moment.Interval;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

public interface RecipeAttributeModifier {

    /**
     * @return The key of the attribute to modify
     */
    @NonNull Key attributeKey();

    /**
     * @return The attribute modifier's operation to perform
     */
    @NonNull AttributeModifierOperation operation();

    /**
     * @return Range of possible attribute values, picked at random
     */
    @NonNull RangeD amountRange();

    /**
     * @return Range of possible times, in ticks, to apply the attribute modifier for, picked at random
     */
    @NonNull Interval durationRange();

    /**
     * The unique key of the attribute modifier. If a player already has an attribute modifier with the same key,
     * applying this modifier will overwrite the old modifier.
     *
     * @return The key of the modifier
     */
    @NonNull Key modifierKey();

    @NonNull Component displayName();
}