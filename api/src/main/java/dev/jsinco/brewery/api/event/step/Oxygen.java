package dev.jsinco.brewery.api.event.step;

import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.math.RangeI;

public record Oxygen(RangeI oxygen) implements EventStepProperty {
}
