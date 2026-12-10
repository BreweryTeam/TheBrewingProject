package dev.jsinco.brewery.api.event.step;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.event.EventStepProperty;

public record Heal(double heal, boolean percent, boolean includeAbsorption, Reason reason) implements EventStepProperty {

    public Heal {
        Preconditions.checkArgument(Double.isFinite(heal) && heal >= 0, "Heal amount must be non-negative");
        Preconditions.checkNotNull(reason);
    }

    public enum Reason {
        EATING, MAGIC, MAGIC_REGEN, CUSTOM
    }

}
