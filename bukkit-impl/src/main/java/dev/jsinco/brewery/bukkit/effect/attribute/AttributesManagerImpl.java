package dev.jsinco.brewery.bukkit.effect.attribute;

import dev.jsinco.brewery.api.effect.attribute.*;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import dev.jsinco.brewery.api.util.Logger;
import dev.jsinco.brewery.configuration.Config;
import net.kyori.adventure.key.Key;
import org.bukkit.Bukkit;
import org.bukkit.Material;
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
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.*;
import java.util.function.Predicate;

public class AttributesManagerImpl implements AttributesManager, Listener {

    private static final NamespacedKey ATTRIBUTE_EFFECTS = TheBrewingProject.key("attribute_effects");

    @Override
    public List<AttributeEffect> getActiveEffects(UUID playerUuid) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            throw new IllegalStateException("UUID " + playerUuid + " is not an online player");
        }
        if (!Bukkit.isOwnedByCurrentRegion(player)) {
            throw new IllegalStateException("Player " + player + " is not owned by current region");
        }
        return getActiveEffects(player);
    }

    public List<AttributeEffect> getActiveEffects(Player player) {
        return player.getPersistentDataContainer().getOrDefault(ATTRIBUTE_EFFECTS, AttributeEffectPersistentDataType.LIST, List.of());
    }

    @Override
    public void apply(UUID playerUuid, AttributeEffect effect) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            throw new IllegalStateException("UUID " + playerUuid + " is not an online player");
        }
        apply(player, effect);
    }

    @Override
    public void apply(UUID playerUuid, Collection<? extends AttributeEffect> effects) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            throw new IllegalStateException("UUID " + playerUuid + " is not an online player");
        }
        apply(player, effects);
    }

    public void apply(Player player, AttributeEffect effect) {
        apply(player, List.of(effect));
    }

    public void apply(Player player, Collection<? extends AttributeEffect> effects) {
        if (effects.isEmpty()) {
            return;
        }
        if (!Bukkit.isOwnedByCurrentRegion(player)) {
            player.getScheduler().run(TheBrewingProject.getInstance(), ignored -> apply(player, effects), null);
            return;
        }

        List<AttributeEffect> currentEffects = getActiveEffects(player);
        Map<AttributeModifierId, AttributeEffect> mergedEffects = new HashMap<>();
        currentEffects.forEach(effect -> mergedEffects.put(effect.attributeModifierId(), effect));
        for (AttributeEffect effect : effects) {
            AttributeEffect combinedEffect = mergedEffects.merge(effect.attributeModifierId(), effect, AttributeEffect::combine);
            removeModifier(player, effect.attributeModifierId());
            addModifier(player, combinedEffect);
        }

        List<AttributeEffect> effectsToApply = mergedEffects.values().stream().toList();
        setEffects(player, effectsToApply);
    }

    @Override
    public void remove(UUID playerUuid, AttributeModifierId attributeModifierId) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            throw new IllegalStateException("UUID " + playerUuid + " is not an online player");
        }
        remove(player, attributeModifierId);
    }

    public void remove(Player player, AttributeModifierId attributeModifierId) {
        removeWhere(player, effect -> effect.attributeModifierId().equals(attributeModifierId));
    }

    @Override
    public void removeAll(UUID playerUuid, Key attributeKey) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            throw new IllegalStateException("UUID " + playerUuid + " is not an online player");
        }
        removeAll(player, attributeKey);
    }

    public void removeAll(Player player, Key attributeKey) {
        removeWhere(player, effect -> effect.attributeKey().equals(attributeKey));
    }

    private void removeWhere(Player player, Predicate<AttributeEffect> predicate) {
        if (!Bukkit.isOwnedByCurrentRegion(player)) {
            player.getScheduler().run(TheBrewingProject.getInstance(), ignored -> removeWhere(player, predicate), null);
            return;
        }

        List<AttributeEffect> currentEffects = getActiveEffects(player);
        if (currentEffects == null || currentEffects.isEmpty()) {
            return;
        }
        List<AttributeEffect> keptEffects = new ArrayList<>();
        for (AttributeEffect effect : currentEffects) {
            if (predicate.test(effect)) {
                removeModifier(player, effect.attributeModifierId());
            } else {
                keptEffects.add(effect);
            }
        }
        setEffects(player, keptEffects);
    }

    @Override
    public void clear(UUID playerUuid) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player == null) {
            throw new IllegalStateException("UUID " + playerUuid + " is not an online player");
        }
        clear(player);
    }

    public void clear(Player player) {
        if (!Bukkit.isOwnedByCurrentRegion(player)) {
            player.getScheduler().run(TheBrewingProject.getInstance(), ignored -> clear(player), null);
            return;
        }
        List<AttributeEffect> effects = getActiveEffects(player);
        effects.forEach(effect -> removeModifier(player, effect.attributeModifierId()));
        clearEffects(player);
    }

    public void clearAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                clear(player);
            } catch (Throwable e) {
                Logger.logErr(e);
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        List<AttributeEffect> effects = null;
        try {
            // PDC evaluation is lazy, create a new list to force deserialization
            // Necessary so errors occur here instead of outside the try/catch scope
            effects = new ArrayList<>(getActiveEffects(player));
        } catch (IllegalArgumentException | NullPointerException e) {
            Logger.logAndTrackErr(e);
            Logger.logErr("Exception occurred while reading player attribute effects PDC, resetting!");
            clearEffects(player);
        }
        if (effects != null) {
            effects.forEach(effect -> addModifier(player, effect));
        }

        player.getScheduler().runAtFixedRate(
                TheBrewingProject.getInstance(),
                ignored -> tick(player),
                null,
                1, 1
        );
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        clear(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        if (Config.config().clearAttributeModifiersWhenDrinkingMilk() && event.getItem().getType() == Material.MILK_BUCKET) {
            clear(event.getPlayer());
        }
    }

    private void tick(Player player) {
        List<AttributeEffect> effects = getActiveEffects(player);
        if (effects == null) {
            return;
        }

        List<AttributeEffect> tickedEffects = new ArrayList<>();
        for (AttributeEffect effect : effects) {
            AttributeEffect ticked = effect.tick();
            if (ticked != null) {
                tickedEffects.add(ticked);
                if (ticked.amount() != effect.amount()) {
                    removeModifier(player, effect.attributeModifierId());
                    addModifier(player, ticked);
                }
            } else {
                removeModifier(player, effect.attributeModifierId());
            }
        }
        setEffects(player, tickedEffects);
    }

    private static void setEffects(Player player, List<AttributeEffect> effects) {
        if (effects.isEmpty()) {
            player.getPersistentDataContainer().remove(ATTRIBUTE_EFFECTS);
        } else {
            player.getPersistentDataContainer().set(ATTRIBUTE_EFFECTS, AttributeEffectPersistentDataType.LIST, effects);
        }
    }

    private static void clearEffects(Player player) {
        player.getPersistentDataContainer().remove(ATTRIBUTE_EFFECTS);
    }

    private static void addModifier(Player player, AttributeEffect effect) {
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

    private static void removeModifier(Player player, AttributeModifierId id) {
        Attribute attribute = Registry.ATTRIBUTE.get(id.attributeKey());
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id.modifierKey());
    }

    private static AttributeModifier.Operation toBukkitOperation(AttributeModifierOperation operation) {
        return switch (operation) {
            case ADD_VALUE -> AttributeModifier.Operation.ADD_NUMBER;
            case ADD_MULTIPLIED_BASE -> AttributeModifier.Operation.ADD_SCALAR;
            case ADD_MULTIPLIED_TOTAL -> AttributeModifier.Operation.MULTIPLY_SCALAR_1;
        };
    }
}
