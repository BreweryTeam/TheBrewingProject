package dev.jsinco.brewery.api.event.step;

import dev.jsinco.brewery.api.event.EventStepProperty;

public record Heal(double heal, Reason reason) implements EventStepProperty {
    public enum Reason {
        EATING, MAGIC, MAGIC_REGEN, CUSTOM
    }
}
