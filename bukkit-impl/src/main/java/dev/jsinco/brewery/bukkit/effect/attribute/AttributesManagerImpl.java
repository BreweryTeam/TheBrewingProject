package dev.jsinco.brewery.bukkit.effect.attribute;

import dev.jsinco.brewery.api.effect.attribute.*;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.api.util.Logger;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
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

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AttributesManagerImpl implements AttributesManager, Listener {

    private final ConcurrentHashMap<UUID, Map<AttributeModifierId, AttributeEffect>> activeEffects = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, ScheduledTask> tickTasks = new ConcurrentHashMap<>();

    @Override
    public Map<AttributeModifierId, AttributeEffect> getActiveEffects(UUID playerUuid) {
        return Collections.unmodifiableMap(activeEffects.getOrDefault(playerUuid, Collections.emptyMap()));
    }

    @Override
    public void apply(UUID playerUuid, Collection<? extends AttributeEffect> effects) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            return;
        }
        apply(player, effects);
    }

    public void apply(Player player, Collection<? extends AttributeEffect> effects) {
        if (effects.isEmpty()) {
            return;
        }
        if (!Bukkit.isOwnedByCurrentRegion(player)) {
            player.getScheduler().run(TheBrewingProject.getInstance(), ignored -> apply(player, effects), null);
            return;
        }
        Map<AttributeModifierId, AttributeEffect> playerEffects = activeEffects.computeIfAbsent(player.getUniqueId(), ignored -> new ConcurrentHashMap<>());
        for (AttributeEffect effect : effects) {
            Attribute attribute = Registry.ATTRIBUTE.get(effect.attributeKey());
            if (attribute == null) {
                continue;
            }
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            long duration = effect.duration();
            if (duration <= 0) {
                continue;
            }
            removeFrom(player, effect);
            AttributeEffect mergedEffect = playerEffects.merge(effect.attributeModifierId(), effect, AttributeEffect::combine);
            addTo(player, mergedEffect);
        }
        if (playerEffects.isEmpty()) {
            activeEffects.remove(player.getUniqueId());
            return;
        }
        ensureTicking(player);
    }

    @Override
    public void remove(UUID playerUuid, AttributeModifierId attributeModifierId) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            return;
        }
        remove(player, attributeModifierId);
    }

    public void remove(Player player, AttributeModifierId attributeModifierId) {
        if (!Bukkit.isOwnedByCurrentRegion(player)) {
            player.getScheduler().run(TheBrewingProject.getInstance(), ignored -> remove(player, attributeModifierId), null);
            return;
        }
        Map<AttributeModifierId, AttributeEffect> playerEffects = activeEffects.get(player.getUniqueId());
        AttributeEffect removedEffect = playerEffects.remove(attributeModifierId);
        if (removedEffect != null) {
            removeFrom(player, removedEffect);
        }
    }

    @Override
    public void clear(UUID playerUuid) {
        Player player = Bukkit.getPlayer(playerUuid);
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
        Map<AttributeModifierId, AttributeEffect> playerEffects = activeEffects.remove(player.getUniqueId());
        if (playerEffects == null) {
            return;
        }
        playerEffects.values().forEach(effect -> removeFrom(player, effect));
    }

    public void clearAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                clear(player);
            } catch (Throwable e) {
                Logger.logErr(e);
            }
        }
        activeEffects.clear();
        tickTasks.clear();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Map<AttributeModifierId, AttributeEffect> playerEffects = activeEffects.get(player.getUniqueId());
        if (playerEffects == null || playerEffects.isEmpty()) {
            return;
        }
        playerEffects.values().forEach(activeEffect -> addTo(player, activeEffect));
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
        Map<AttributeModifierId, AttributeEffect> playerEffects = activeEffects.get(uuid);
        if (playerEffects == null) {
            return;
        }
        Map<AttributeModifierId, AttributeEffect> tickedEffects = new HashMap<>();
        Iterator<AttributeEffect> iterator = playerEffects.values().iterator();
        while (iterator.hasNext()) {
            AttributeEffect activeEffect = iterator.next();
            AttributeEffect ticked = activeEffect.tick();
            if (ticked == null) {
                iterator.remove();
                removeFrom(player, activeEffect);
            } else {
                tickedEffects.put(ticked.attributeModifierId(), ticked);
            }
        }
        if (playerEffects.isEmpty()) {
            activeEffects.remove(uuid, playerEffects);
            task.cancel();
            tickTasks.remove(uuid, task);
        } else {
            playerEffects.putAll(tickedEffects);
        }
    }

    private static void addTo(Player player, AttributeEffect effect) {
        Attribute attribute = Registry.ATTRIBUTE.get(effect.attributeKey());
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(effect.modifierKey());
        NamespacedKey modifierKey = new NamespacedKey(effect.modifierKey().namespace(), effect.modifierKey().value());
        AttributeModifier modifier = new AttributeModifier(modifierKey, effect.amount(), toBukkitOperation(effect.operation()));
        instance.addTransientModifier(modifier);
    }

    private static void removeFrom(Player player, AttributeEffect effect) {
        Attribute attribute = Registry.ATTRIBUTE.get(effect.attributeKey());
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(effect.modifierKey());
    }

    private static AttributeModifier.Operation toBukkitOperation(AttributeModifierOperation operation) {
        return switch (operation) {
            case ADD_NUMBER -> AttributeModifier.Operation.ADD_NUMBER;
            case ADD_SCALAR -> AttributeModifier.Operation.ADD_SCALAR;
            case MULTIPLY_SCALAR_1 -> AttributeModifier.Operation.MULTIPLY_SCALAR_1;
        };
    }
}
