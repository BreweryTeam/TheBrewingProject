package dev.jsinco.brewery.bukkit.effect;

import dev.jsinco.brewery.api.effect.AttributesManager;
import dev.jsinco.brewery.api.moment.Interval;
import dev.jsinco.brewery.api.recipe.RecipeAttributeModifier;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.api.recipe.AttributeModifierOperation;
import dev.jsinco.brewery.api.util.Logger;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class AttributesManagerImpl implements AttributesManager, Listener {

    private final Map<UUID, Map<ModifierId, ActiveModifier>> activeModifiers = new ConcurrentHashMap<>();
    private final Map<UUID, ScheduledTask> tickTasks = new ConcurrentHashMap<>();

    @Override
    public void apply(UUID uuid, List<RecipeAttributeModifier> modifiers) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) {
            return;
        }
        apply(player, modifiers);
    }

    public void apply(Player player, List<RecipeAttributeModifier> modifiers) {
        if (modifiers.isEmpty()) {
            return;
        }
        if (!Bukkit.isOwnedByCurrentRegion(player)) {
            player.getScheduler().run(TheBrewingProject.getInstance(), ignored -> apply(player, modifiers), null);
            return;
        }
        Map<ModifierId, ActiveModifier> playerModifiers = activeModifiers.computeIfAbsent(player.getUniqueId(), ignored -> new ConcurrentHashMap<>());
        for (RecipeAttributeModifier recipeModifier : modifiers) {
            Attribute attribute = Registry.ATTRIBUTE.get(recipeModifier.attributeKey());
            if (attribute == null) {
                continue;
            }
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            long duration = randomDuration(recipeModifier.durationRange());
            if (duration <= 0) {
                continue;
            }
            AttributeModifier attributeModifier = new AttributeModifier(
                    new NamespacedKey(recipeModifier.attributeKey().namespace(), recipeModifier.attributeKey().value()),
                    recipeModifier.amountRange().getRandom(),
                    toBukkitOperation(recipeModifier.operation())
            );
            instance.removeModifier(recipeModifier.modifierKey());
            instance.addTransientModifier(attributeModifier);
            playerModifiers.put(new ModifierId(attribute, recipeModifier.modifierKey()),
                    new ActiveModifier(attribute, attributeModifier, duration));
        }
        if (playerModifiers.isEmpty()) {
            activeModifiers.remove(player.getUniqueId());
            return;
        }
        ensureTicking(player);
    }

    private static long randomDuration(Interval durationRange) {
        return ThreadLocalRandom.current().nextLong(durationRange.start(), durationRange.stop() + 1);
    }

    private static AttributeModifier.Operation toBukkitOperation(AttributeModifierOperation operation) {
        return switch (operation) {
            case ADD_NUMBER -> AttributeModifier.Operation.ADD_NUMBER;
            case ADD_SCALAR -> AttributeModifier.Operation.ADD_SCALAR;
            case MULTIPLY_SCALAR_1 -> AttributeModifier.Operation.MULTIPLY_SCALAR_1;
        };
    }

    @Override
    public void clear(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) {
            return;
        }
        clear(player);
    }

    public void clear(Player player) {
        ScheduledTask task = tickTasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
        Map<ModifierId, ActiveModifier> playerModifiers = activeModifiers.remove(player.getUniqueId());
        if (playerModifiers == null) {
            return;
        }
        playerModifiers.values().forEach(activeModifier -> activeModifier.removeFrom(player));
    }

    public void clearAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                clear(player);
            } catch (Throwable e) {
                Logger.logErr(e);
            }
        }
        activeModifiers.clear();
        tickTasks.clear();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Map<ModifierId, ActiveModifier> playerModifiers = activeModifiers.get(player.getUniqueId());
        if (playerModifiers == null || playerModifiers.isEmpty()) {
            return;
        }
        playerModifiers.values().forEach(activeModifier -> activeModifier.addTo(player));
        ensureTicking(player);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        clear(event.getPlayer());
    }

    private void ensureTicking(Player player) {
        UUID uuid = player.getUniqueId();
        ScheduledTask existing = tickTasks.get(uuid);
        if (existing != null && !existing.isCancelled()) {
            return;
        }
        ScheduledTask task = player.getScheduler().runAtFixedRate(
                TheBrewingProject.getInstance(),
                scheduledTask -> tick(player, scheduledTask),
                () -> tickTasks.remove(uuid),
                1, 1
        );
        if (task != null) {
            tickTasks.put(uuid, task);
        }
    }

    private void tick(Player player, ScheduledTask task) {
        UUID uuid = player.getUniqueId();
        Map<ModifierId, ActiveModifier> playerModifiers = activeModifiers.get(uuid);
        if (playerModifiers != null) {
            Iterator<ActiveModifier> iterator = playerModifiers.values().iterator();
            while (iterator.hasNext()) {
                ActiveModifier activeModifier = iterator.next();
                if (--activeModifier.remainingTicks <= 0) {
                    activeModifier.removeFrom(player);
                    iterator.remove();
                }
            }
        }
        if (playerModifiers == null || playerModifiers.isEmpty()) {
            activeModifiers.remove(uuid, playerModifiers);
            task.cancel();
            tickTasks.remove(uuid, task);
        }
    }

    private record ModifierId(Attribute attribute, Key key) {
    }

    private static final class ActiveModifier {
        private final Attribute attribute;
        private final AttributeModifier modifier;
        private long remainingTicks;

        private ActiveModifier(Attribute attribute, AttributeModifier modifier, long remainingTicks) {
            this.attribute = attribute;
            this.modifier = modifier;
            this.remainingTicks = remainingTicks;
        }

        private void addTo(Player player) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                return;
            }
            instance.removeModifier(modifier.getKey());
            instance.addTransientModifier(modifier);
        }

        private void removeFrom(Player player) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.removeModifier(modifier.getKey());
            }
        }
    }
}
