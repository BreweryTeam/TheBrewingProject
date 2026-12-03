package dev.jsinco.brewery.api.event.step;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.event.EventStepProperty;

public record Heal(double heal, Reason reason) implements EventStepProperty {

    public Heal(double heal) {
        this(heal, Reason.CUSTOM);
    }

    public Heal {
        Preconditions.checkArgument(Double.isFinite(heal) && heal >= 0, "Heal amount must be non-negative");
        Preconditions.checkNotNull(reason);
    }

    public enum Reason {
        EATING, MAGIC, MAGIC_REGEN, CUSTOM
    }

}
