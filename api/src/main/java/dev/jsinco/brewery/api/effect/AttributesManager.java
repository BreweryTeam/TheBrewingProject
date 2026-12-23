package dev.jsinco.brewery.api.effect;

import dev.jsinco.brewery.api.recipe.RecipeAttributeModifier;

import java.util.List;
import java.util.UUID;

public interface AttributesManager {

    void apply(UUID uuid, List<RecipeAttributeModifier> modifiers);

    void clear(UUID uuid);

    void clearAll();
}
