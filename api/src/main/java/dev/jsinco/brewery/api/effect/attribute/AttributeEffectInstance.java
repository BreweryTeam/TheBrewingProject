package dev.jsinco.brewery.api.effect.attribute;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * The amount and duration of an {@link AttributeEffect}, and any hidden effects.
 */
public record AttributeEffectInstance(
        double amount,
        long duration,
        @Nullable AttributeEffectInstance hidden
) {

    public AttributeEffectInstance(double amount, long ticksLeft) {
        this(amount, ticksLeft, null);
    }

    public AttributeEffectInstance {
        Preconditions.checkArgument(Double.isFinite(amount), "amount must be finite");
        Preconditions.checkArgument(duration > 0, "ticksLeft must be positive but was " + duration);
    }

    public @Nullable AttributeEffectInstance tick() {
        AttributeEffectInstance hiddenTicked = hidden != null ? hidden.tick() : null;
        if (duration == 1) {
            return hiddenTicked;
        }
        return new AttributeEffectInstance(amount, duration - 1, hiddenTicked);
    }

    public @NonNull AttributeEffectInstance combine(double amount, long duration) {
        if (compareAmounts(amount, this.amount) > 0) {
            if (duration < this.duration) {
                // Incoming is stronger, this effect will take over after incoming expires
                return new AttributeEffectInstance(amount, duration, this);
            } else {
                // Incoming is stronger and is at least the duration of this effect, meaning
                // this effect will expire before it can take over
                return new AttributeEffectInstance(amount, duration, this.hidden);
            }
        } else if (this.duration < duration) {
            if (amount == this.amount) {
                // Incoming is longer with same amount, extend duration
                return new AttributeEffectInstance(this.amount, duration, this.hidden);
            } else {
                // Incoming is longer with lower amount, will be hidden
                AttributeEffectInstance incomingHidden = this.hidden == null
                        ? new AttributeEffectInstance(amount, duration)
                        : this.hidden.combine(amount, duration);
                return new AttributeEffectInstance(this.amount, this.duration, incomingHidden);
            }
        } else {
            // Otherwise, incoming effect does not change this effect
            return this;
        }
    }

    private static int compareAmounts(double first, double second) {
        int compare = Double.compare(Math.abs(first), Math.abs(second));
        if (compare != 0) {
            return compare;
        }
        return Double.compare(first, second);
    }
}
