package dev.jsinco.brewery.bukkit.effect.step;

import dev.jsinco.brewery.api.event.EventPropertyExecutable;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.event.step.Oxygen;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class OxygenExecutable implements EventPropertyExecutable {

    private final Oxygen oxygen;

    public OxygenExecutable(Oxygen oxygen) {
        this.oxygen = oxygen;
    }

    @Override
    public ExecutionResult execute(UUID contextPlayer, List<EventStepProperty> remaining) {
        Player player = Bukkit.getPlayer(contextPlayer);
        if (player == null) {
            return ExecutionResult.CONTINUE;
        }
        player.setRemainingAir(player.getRemainingAir() + oxygen.oxygen());
        return ExecutionResult.CONTINUE;
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public EventStepProperty toProperty() {
        return oxygen;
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
