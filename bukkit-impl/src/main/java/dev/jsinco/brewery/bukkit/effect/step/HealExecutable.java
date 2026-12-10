package dev.jsinco.brewery.bukkit.effect.step;

import dev.jsinco.brewery.api.event.EventPropertyExecutable;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.event.step.Heal;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class HealExecutable implements EventPropertyExecutable {

    private final Heal heal;

    public HealExecutable(Heal heal) {
        this.heal = heal;
    }

    @Override
    public ExecutionResult execute(UUID contextPlayer, List<EventStepProperty> remaining) {
        Player player = Bukkit.getPlayer(contextPlayer);
        if (player == null) {
            return ExecutionResult.CONTINUE;
        }
        if (heal.percent()) {
            double maxHealth = Objects.requireNonNull(player.getAttribute(Attribute.MAX_HEALTH)).getValue();
            if (heal.includeAbsorption()) {
                maxHealth += Objects.requireNonNull(player.getAttribute(Attribute.MAX_ABSORPTION)).getValue();
            }
            player.heal(heal.heal() * maxHealth, reason());
        } else {
            player.heal(heal.heal(), reason());
        }
        return ExecutionResult.CONTINUE;
    }

    private EntityRegainHealthEvent.RegainReason reason() {
        return switch (heal.reason()) {
            case EATING -> EntityRegainHealthEvent.RegainReason.EATING;
            case MAGIC -> EntityRegainHealthEvent.RegainReason.MAGIC;
            case MAGIC_REGEN -> EntityRegainHealthEvent.RegainReason.MAGIC_REGEN;
            case CUSTOM -> EntityRegainHealthEvent.RegainReason.CUSTOM;
        };
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public EventStepProperty toProperty() {
        return heal;
    }

    @Override
    public ExecutionContext context() {
        return ExecutionContext.PLAYER;
    }

    @Override
    public EventPropertyExecutable withSkipPoint(@Nullable EventPropertyExecutable point) {
        return this; // NO-OP
    }

}
