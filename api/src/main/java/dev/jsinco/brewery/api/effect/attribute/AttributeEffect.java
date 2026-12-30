package dev.jsinco.brewery.api.effect.attribute;

import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * An active attribute modifier that is applied to a player for a specified duration and ticks down over time.
 * Similar to potion/mob effects, attribute effects can "hide" a weaker effect that will take over when the more
 * potent effect runs out of time.
 */
public record AttributeEffect(
        @NonNull AttributeModifierId attributeModifierId,
        @NonNull AttributeModifierOperation operation,
        @NonNull AttributeEffectInstance instance
) {

    /**
     * @return The key of the attribute to modify
     */
    public @NonNull Key attributeKey() {
        return attributeModifierId().attributeKey();
    }

    /**
     * @return The unique key (per attribute) of the attribute modifier.
     */
    public @NonNull Key modifierKey() {
        return attributeModifierId().modifierKey();
    }

    /**
     * @return The attribute modifier's value
     */
    public double amount() {
        return instance.amount();
    }

    /**
     * @return Duration in ticks the attribute modifier will be active for
     */
    public long duration() {
        return instance.duration();
    }

    /**
     * Returns the result of ticking this effect.
     * @return A new effect, or null if the effect expires
     */
    public @Nullable AttributeEffect tick() {
        AttributeEffectInstance ticked = instance.tick();
        if (ticked == null) {
            return null;
        }
        return new AttributeEffect(attributeModifierId, operation, ticked);
    }

    /**
     * <p>
     *     Combines this effect with an incoming effect using the same logic as combining Minecraft potion effects.
     *     The effects are combined such that applying the new effect is the same as applying both this effect and the incoming effect.
     * </p>
     * <p>
     *     Unlike potion effects, attribute effects can have negative and fractional "amplifiers" ({@link #amount()}).
     *     The effect amount with the largest absolute value is considered the stronger effect, preferring positive numbers if tied.
     *     Note that amplifier comparison uses floating-point comparison without epsilon, be mindful of floating-point error.
     * </p>
     * <p>
     *     If the effects have different operations, then they do not combine and this effect is returned.
     * </p>
     * @return A new effect
     */
    public AttributeEffect combine(AttributeEffect other) {
        if (this.operation != other.operation) {
            return this;
        }
        AttributeEffectInstance output;
        AttributeEffectInstance input = other.instance;
        do {
            output = this.instance.combine(other.amount(), other.duration());
            input = input.hidden();
        } while (input != null);
        return new AttributeEffect(this.attributeModifierId, this.operation, output);
    }

}
