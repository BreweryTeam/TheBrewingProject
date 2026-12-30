package dev.jsinco.brewery.api.recipe;

import dev.jsinco.brewery.api.effect.attribute.AttributeEffect;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierId;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierOperation;
import dev.jsinco.brewery.api.math.RangeD;
import dev.jsinco.brewery.api.moment.Interval;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NonNull;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public interface RecipeAttributeModifier {

    @NonNull AttributeModifierId attributeModifierId();

    /**
     * @return The key of the attribute to modify
     */
    default @NonNull Key attributeKey() {
        return attributeModifierId().attributeKey();
    }

    /**
     * @return The unique key (per attribute) of the attribute modifier.
     */
    default @NonNull Key modifierKey() {
        return attributeModifierId().modifierKey();
    }

    @NonNull AttributeModifierOperation operation();

    /**
     * @return Range of possible attribute values, picked at random
     */
    @NonNull RangeD amountRange();

    /**
     * @return Range of possible times, in ticks, to apply the attribute modifier for, picked at random
     */
    @NonNull Interval durationRange();

    @NonNull Component displayName();

    @NonNull AttributeEffect sample(Random random);

    default @NonNull AttributeEffect sample() {
        return sample(ThreadLocalRandom.current());
    }
}