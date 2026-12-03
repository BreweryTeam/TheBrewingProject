package dev.jsinco.brewery.api.event.step;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.event.EventStepProperty;
import net.kyori.adventure.key.Key;

public record Damage(double damage, Key damageType) implements EventStepProperty {

    public static final Key DEFAULT_DAMAGE_TYPE = Key.key("minecraft", "indirect_magic");

    public Damage(double damage) {
        this(damage, DEFAULT_DAMAGE_TYPE);
    }

    public Damage {
        Preconditions.checkArgument(Double.isFinite(damage) && damage >= 0, "Damage amount must be non-negative");
        Preconditions.checkNotNull(damageType);
    }

}
