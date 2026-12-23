package dev.jsinco.brewery.api.event.step;

import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.math.RangeI;

public record SetOxygen(RangeI oxygen) implements EventStepProperty {
}
