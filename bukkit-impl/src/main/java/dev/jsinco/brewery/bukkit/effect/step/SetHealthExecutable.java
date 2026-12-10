package dev.jsinco.brewery.bukkit.effect.step;

import dev.jsinco.brewery.api.event.EventPropertyExecutable;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.event.step.SetHealth;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class SetHealthExecutable implements EventPropertyExecutable {

    private final SetHealth setHealth;

    public SetHealthExecutable(SetHealth setHealth) {
        this.setHealth = setHealth;
    }

    @Override
    public ExecutionResult execute(UUID contextPlayer, List<EventStepProperty> remaining) {
        Player player = Bukkit.getPlayer(contextPlayer);
        if (player == null) {
            return ExecutionResult.CONTINUE;
        }
        double maxHealth = Objects.requireNonNull(player.getAttribute(Attribute.MAX_HEALTH)).getValue();
        if (setHealth.percent()) {
            double absorption = Objects.requireNonNull(player.getAttribute(Attribute.MAX_ABSORPTION)).getValue();
            double totalHealth = setHealth.includeAbsorption() ? maxHealth + absorption : maxHealth;
            player.setHealth(Math.min(setHealth.health() * totalHealth, maxHealth));
        } else {
            player.setHealth(Math.min(setHealth.health(), maxHealth));
        }
        return ExecutionResult.CONTINUE;
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public EventStepProperty toProperty() {
        return setHealth;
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
