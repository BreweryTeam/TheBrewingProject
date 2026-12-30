package dev.jsinco.brewery.api.effect.attribute;

import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NonNull;

/**
 * A unique ID for an attribute modifier. A player cannot have two attribute modifiers with the same ID
 * (same attribute and same modifier key).
 * @param attributeKey The attribute to modify
 * @param modifierKey The key identifying the specific modifier
 */
public record AttributeModifierId(@NonNull Key attributeKey, @NonNull Key modifierKey) {
}
