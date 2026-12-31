package dev.jsinco.brewery.api.effect.attribute;

import net.kyori.adventure.key.Key;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AttributesManager {

    /**
     * Gets a player's active attribute effects.
     * @param playerUuid The player's UUID
     * @return An unmodifiable list
     * @throws IllegalStateException if the UUID does not belong to an online player,
     * or the player is not owned by the current region (Folia only)
     */
    List<AttributeEffect> getActiveEffects(UUID playerUuid);

    /**
     * <p>
     *     Applies an attribute effect to a player for its duration, adding to the player's existing effects.
     * </p>
     * <ul>
     *     <li>If two effects have different {@link AttributeEffect#attributeModifierId() attributeModifierId()},
     *     the effects will apply in parallel and the attribute modifiers will stack:
     *     (+2 health for 60s and +1 health for 120s --> +3 health for 60s, then +1 health for 60s).</li>
     *     <li>If two effects have the same {@link AttributeEffect#attributeModifierId() attributeModifierId()}
     *     and same {@link AttributeEffect#operation() operation()}, then the effects will be combined
     *     ({@link AttributeEffect#combine(AttributeEffect) AttributeEffect.combine()}) into a single effect:
     *     (+2 health for 60s and +1 health for 120s --> +2 health for 60s, then +1 health for 60s)</li>
     *     <li>If two effects have the same {@link AttributeEffect#attributeModifierId() attributeModifierId()}
     *     but different {@link AttributeEffect#operation() operation()}, then only the first effect stays:
     *     (+2 health for 60s and +50% health for 120s --> +2 health for 60s)</li>
     * </ul>
     * <p>
     *     Any effects that cannot be applied (due to the attribute not existing) are skipped.
     * </p>
     * @param playerUuid The UUID of the player to apply the effects to
     * @param effect The attribute effect to apply
     * @throws IllegalStateException if the UUID does not belong to an online player
     */
    void apply(UUID playerUuid, AttributeEffect effect);

    /**
     * @see #apply(UUID, AttributeEffect)
     */
    void apply(UUID playerUuid, Collection<? extends AttributeEffect> effects);

    /**
     * Removes an attribute effect from a player.
     * @param playerUuid The player's UUID
     * @param attributeModifierId The ID of the attribute effect to remove
     * @throws IllegalStateException if the UUID does not belong to an online player
     */
    void remove(UUID playerUuid, AttributeModifierId attributeModifierId);

    /**
     * Removes all attribute effects for a specific attribute from a player.
     * @param playerUuid The player's UUID
     * @param attributeKey The key of the attribute to remove effects for
     * @throws IllegalStateException if the UUID does not belong to an online player
     */
    void removeAll(UUID playerUuid, Key attributeKey);

    /**
     * Clears all attribute effects from a player.
     * @param playerUuid The player's UUID
     * @throws IllegalStateException if the UUID does not belong to an online player
     */
    void clear(UUID playerUuid);

    /**
     * Clears all attribute effects from all online players.
     */
    void clearAll();
}
