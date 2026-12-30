package dev.jsinco.brewery.bukkit.recipe;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.effect.attribute.*;
import dev.jsinco.brewery.api.math.RangeD;
import dev.jsinco.brewery.api.moment.Interval;
import dev.jsinco.brewery.api.moment.Moment;
import dev.jsinco.brewery.api.recipe.RecipeAttributeModifier;
import dev.jsinco.brewery.bukkit.TheBrewingProject;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.jetbrains.annotations.VisibleForTesting;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.Random;

public record RecipeAttributeModifierImpl(
        @NonNull AttributeModifierId attributeModifierId,
        @NonNull AttributeModifierOperation operation,
        @NonNull RangeD amountRange,
        @NonNull Interval durationRange
) implements RecipeAttributeModifier {

    private static final Map<String, AttributeModifierOperation> OPERATION_ALIASES = Map.ofEntries(

            Map.entry("add_number", AttributeModifierOperation.ADD_NUMBER),
            Map.entry("add_value", AttributeModifierOperation.ADD_NUMBER),
            Map.entry("addition", AttributeModifierOperation.ADD_NUMBER),
            Map.entry("add", AttributeModifierOperation.ADD_NUMBER),
            Map.entry("value", AttributeModifierOperation.ADD_NUMBER),
            Map.entry("0", AttributeModifierOperation.ADD_NUMBER),

            Map.entry("add_scalar", AttributeModifierOperation.ADD_SCALAR),
            Map.entry("add_multiplied_base", AttributeModifierOperation.ADD_SCALAR),
            Map.entry("multiply_base", AttributeModifierOperation.ADD_SCALAR),
            Map.entry("base", AttributeModifierOperation.ADD_SCALAR),
            Map.entry("1", AttributeModifierOperation.ADD_SCALAR),

            Map.entry("multiply_scalar_1", AttributeModifierOperation.MULTIPLY_SCALAR_1),
            Map.entry("multiply_scalar", AttributeModifierOperation.MULTIPLY_SCALAR_1),
            Map.entry("add_scalar_1", AttributeModifierOperation.MULTIPLY_SCALAR_1),
            Map.entry("add_multiplied_total", AttributeModifierOperation.MULTIPLY_SCALAR_1),
            Map.entry("multiply_total", AttributeModifierOperation.MULTIPLY_SCALAR_1),
            Map.entry("multiply", AttributeModifierOperation.MULTIPLY_SCALAR_1),
            Map.entry("total", AttributeModifierOperation.MULTIPLY_SCALAR_1),
            Map.entry("2", AttributeModifierOperation.MULTIPLY_SCALAR_1)
    );

    private static Key defaultKey(@NonNull String recipeId, Key attributeKey, AttributeModifierOperation operation) {
        return TheBrewingProject.key("brew/" + sanitizeKeyPart(recipeId)
                + "/" + attributeKey.namespace() + "/" + attributeKey.value()
                + "/" + operation.name().toLowerCase(Locale.ROOT));
    }

    private static @NonNull NamespacedKey parseKey(@NonNull String string) {
        String normalized = string.trim().toLowerCase(Locale.ROOT);
        Preconditions.checkArgument(!normalized.isEmpty(), "Attribute modifier key can not be empty");
        return TheBrewingProject.key(normalized);
    }

    private static String sanitizeKeyPart(String string) {
        return string.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
    }

    @Override
    public @NonNull Component displayName() {
        return attributeTypeDisplayName()
                .append(Component.text(" "))
                .append(Component.text(operationName(operation)))
                .append(Component.text(" "))
                .append(Component.text(amountRange.toString()))
                .append(Component.text(" "))
                .append(durationRange.displayName())
                .append(Component.text("t"));
    }

    private Component attributeTypeDisplayName() {
        Attribute attribute = Registry.ATTRIBUTE.get(attributeKey());
        return attribute != null ? Component.translatable(attribute.translationKey()) : Component.text(attributeKey().asString());
    }

    // <attribute>/<amount>/<duration in seconds>[/<operation>[/<key>]]
    public static RecipeAttributeModifierImpl parseConfig(@NonNull String string, @NonNull String recipeId, @Nullable String context) throws IllegalArgumentException {
        String[] parts = string.trim().split("/");
        Preconditions.checkArgument(parts.length >= 3 && parts.length <= 5,
                "Expected attribute modifier with format <attribute>/<amount>/<duration>[/<operation>[/<key>]], got: " + string);
        Attribute attribute = parseAttribute(parts[0]);
        RangeD amount;
        try {
            amount = RangeD.fromString(parts[1]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(String.format("Invalid double range for amount in attribute-modifier at '%s'", context), e);
        }
        Interval duration = Interval.parseString(parts[2].trim()).multiply(Moment.SECOND);
        Preconditions.checkArgument(duration.start() >= 0 && duration.stop() >= duration.start(),
                "Invalid duration for attribute modifier: " + parts[2]);
        AttributeModifierOperation operation = parts.length >= 4 ? parseOperation(parts[3]) : AttributeModifierOperation.ADD_NUMBER;
        Key modifierKey = parts.length == 5 ? parseKey(parts[4]) : defaultKey(recipeId, attribute.key(), operation);
        return new RecipeAttributeModifierImpl(new AttributeModifierId(attribute.key(), modifierKey), operation, amount, duration);
    }

    @VisibleForTesting
    public static @NonNull Attribute parseAttribute(@NonNull String string) {
        String normalized = string.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        Attribute attribute = lookupAttribute(normalized);
        if (attribute != null) {
            return attribute;
        }
        String namespace = "minecraft";
        String value = normalized;
        int colonIndex = normalized.indexOf(':');
        if (colonIndex >= 0) {
            namespace = normalized.substring(0, colonIndex);
            value = normalized.substring(colonIndex + 1);
        }
        for (String prefix : new String[]{"generic.", "player.", "zombie.", "horse.", "generic_", "player_", "zombie_", "horse_"}) {
            if (value.startsWith(prefix)) {
                attribute = lookupAttribute(namespace + ":" + value.substring(prefix.length()));
                if (attribute != null) {
                    return attribute;
                }
            }
        }
        throw new IllegalArgumentException("Unknown attribute: " + string);
    }

    private static @Nullable Attribute lookupAttribute(String key) {
        NamespacedKey namespacedKey = NamespacedKey.fromString(key);
        return namespacedKey == null ? null : Registry.ATTRIBUTE.get(namespacedKey);
    }

    @VisibleForTesting
    public static @NonNull AttributeModifierOperation parseOperation(@NonNull String string) {
        String normalized = string.trim().toLowerCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');
        int colonIndex = normalized.indexOf(':');
        if (colonIndex >= 0) {
            normalized = normalized.substring(colonIndex + 1);
        }
        AttributeModifierOperation operation = OPERATION_ALIASES.get(normalized);
        Preconditions.checkArgument(operation != null, "Unknown attribute modifier operation: " + string
                + ", expected one of add_value, add_multiplied_base, add_multiplied_total");
        return operation;
    }

    private static String operationName(AttributeModifierOperation operation) {
        return switch (operation) {
            case ADD_NUMBER -> "add_value";
            case ADD_SCALAR -> "add_multiplied_base";
            case MULTIPLY_SCALAR_1 -> "add_multiplied_total";
        };
    }

    @Override
    public @NonNull AttributeEffect sample(Random random) {
        return new AttributeEffect(
                attributeModifierId,
                operation,
                new AttributeEffectInstance(
                        amountRange.getRandom(random),
                        random.nextLong(durationRange.start(), durationRange.stop() + 1)
                )
        );
    }
}