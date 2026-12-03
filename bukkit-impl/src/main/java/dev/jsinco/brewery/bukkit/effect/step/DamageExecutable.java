package dev.jsinco.brewery.bukkit.effect.step;

import dev.jsinco.brewery.api.event.EventPropertyExecutable;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.event.step.Damage;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Bukkit;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class DamageExecutable implements EventPropertyExecutable {

    private final Damage damage;

    public DamageExecutable(Damage damage) {
        this.damage = damage;
    }

    @Override
    public ExecutionResult execute(UUID contextPlayer, List<EventStepProperty> remaining) {
        Player player = Bukkit.getPlayer(contextPlayer);
        if (player == null) {
            return ExecutionResult.CONTINUE;
        }
        player.damage(damage.damage(), DamageSource.builder(damageType()).build());
        return ExecutionResult.CONTINUE;
    }

    private DamageType damageType() {
        DamageType type = RegistryAccess.registryAccess().getRegistry(RegistryKey.DAMAGE_TYPE).get(damage.damageType());
        if (type != null) {
            return type;
        }
        throw new IllegalArgumentException("damage type '" + damage.damageType() + "' does not exist");
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public EventStepProperty toProperty() {
        return damage;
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
