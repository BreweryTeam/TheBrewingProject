package dev.jsinco.brewery.api.effect.attribute;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface AttributesManager {

    Map<AttributeModifierId, AttributeEffect> getActiveEffects(UUID playerUuid);

    /**
     * Applies attribute effects to a player for their duration, adding the incoming effects to the player's
     * existing effects.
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
     * @param playerUuid The UUID of the player to apply the effects to
     * @param effects The attribute effects to apply
     */
    void apply(UUID playerUuid, Collection<? extends AttributeEffect> effects);

    void remove(UUID playerUuid, AttributeModifierId attributeModifierId);

    void clear(UUID playerUuid);

    void clearAll();
}
