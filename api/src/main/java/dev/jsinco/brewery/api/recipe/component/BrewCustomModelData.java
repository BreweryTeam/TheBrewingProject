package dev.jsinco.brewery.api.recipe.component;

import java.util.Collections;
import java.util.List;
import java.awt.Color;
import java.util.OptionalInt;

/**
 * The {@code custom_model_data} item data component introduced in Minecraft 1.21.4
 */
public record BrewCustomModelData(
        List<Float> floats,
        List<Boolean> flags,
        List<String> strings,
        List<Color> colors
) {
    /**
     * Creates a custom model data component with a single float value.
     * If {@code data} is an integer, then {@link #legacyCustomModelData()} will return {@code data}.
     */
    public BrewCustomModelData(float data) {
        this(
                List.of(data),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }

    /**
     * Gets the pre-1.21.4 custom model data, if it exists.
     * @return If this custom model data contains <strong>only</strong> a single float and nothing else,
     * and that float is equal to an integer, returns that value. Otherwise, returns empty.
     */
    public OptionalInt legacyCustomModelData() {
        if (floats.size() == 1 && flags.isEmpty() && strings.isEmpty() && colors.isEmpty()) {
            float value = floats.getFirst();
            return value == (int) value ? OptionalInt.of((int) value) : OptionalInt.empty();
        }
        return OptionalInt.empty();
    }

}
