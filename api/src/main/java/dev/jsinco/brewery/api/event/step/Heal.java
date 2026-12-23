package dev.jsinco.brewery.api.event.step;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.math.RangeD;

public record Heal(RangeD heal, boolean percent, boolean includeAbsorption, Reason reason) implements EventStepProperty {

    public Heal {
        Preconditions.checkArgument(heal.min() >= 0, "Heal amount must be non-negative");
        Preconditions.checkArgument(Double.isFinite(heal.max()), "Heal amount must be finite");
        Preconditions.checkNotNull(reason);
    }

    public enum Reason {
        EATING, MAGIC, MAGIC_REGEN, CUSTOM
    }

}
