package dev.jsinco.brewery.api.event.step;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.math.RangeD;
import net.kyori.adventure.key.Key;

public record Damage(RangeD damage, boolean percent, boolean includeAbsorption, Key damageType) implements EventStepProperty {

    public static final Key DEFAULT_DAMAGE_TYPE = Key.key("minecraft", "indirect_magic");

    public Damage {
        Preconditions.checkArgument(damage.min() >= 0.0, "Damage amount must be non-negative");
        Preconditions.checkArgument(Double.isFinite(damage.max()), "Damage amount must be finite");
        Preconditions.checkNotNull(damageType);
    }

}
