package dev.jsinco.brewery.api.event.step;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.math.RangeD;

public record SetHealth(RangeD health, boolean percent, boolean includeAbsorption) implements EventStepProperty {

    public SetHealth {
        Preconditions.checkArgument(health.min() >= 0, "Health amount must be non-negative");
        Preconditions.checkArgument(Double.isFinite(health.max()), "Health amount must be finite");
    }

}
