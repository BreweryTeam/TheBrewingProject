package dev.jsinco.brewery.api.event.step;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.event.EventStepProperty;

public record SetHealth(double health, boolean percent, boolean includeAbsorption) implements EventStepProperty {

    public SetHealth {
        Preconditions.checkArgument(Double.isFinite(health) && health >= 0, "Health amount must be non-negative");
    }

}
