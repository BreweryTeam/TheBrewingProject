package dev.jsinco.brewery.bukkit.recipe;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierId;
import dev.jsinco.brewery.api.math.RangeD;
import dev.jsinco.brewery.api.moment.Interval;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierOperation;
import dev.jsinco.brewery.api.recipe.RecipeAttributeModifier;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.ListPersistentDataType;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NonNull;

public class RecipeAttributeModifierPersistentDataType implements PersistentDataType<String, RecipeAttributeModifier> {

    private static final RecipeAttributeModifierPersistentDataType SINGLETON_INSTANCE = new RecipeAttributeModifierPersistentDataType();
    public static final ListPersistentDataType<String, RecipeAttributeModifier> INSTANCE = ListPersistentDataType.LIST.listTypeFrom(SINGLETON_INSTANCE);

    @Override
    public @NonNull Class<String> getPrimitiveType() {
        return String.class;
    }

    @Override
    public @NonNull Class<RecipeAttributeModifier> getComplexType() {
        return RecipeAttributeModifier.class;
    }

    @Override
    public @NonNull String toPrimitive(@NonNull RecipeAttributeModifier complex, @NonNull PersistentDataAdapterContext context) {
        return complex.attributeKey().asString() + "/" + complex.operation().name() + "/"
                + complex.amountRange() + "/" + complex.durationRange().asString() + "/" + complex.modifierKey().asString();
    }

    @Override
    public @NonNull RecipeAttributeModifier fromPrimitive(@NonNull String primitive, @NonNull PersistentDataAdapterContext context) {
        String[] split = primitive.split("/", 5);
        Preconditions.checkArgument(split.length == 5, "Invalid attribute modifier data: " + primitive);
        NamespacedKey attributeKey = NamespacedKey.fromString(split[0]);
        Preconditions.checkArgument(attributeKey != null, "Attribute key can not be null");
        AttributeModifierOperation operation = RecipeAttributeModifierImpl.parseOperation(split[1]);
        RangeD amount;
        try {
            amount = RangeD.fromString(split[2]);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid double range for amount in attribute-modifier at 'pdc#read'", e);
        }
        Interval duration = Interval.parseString(split[3]);
        NamespacedKey modifierKey = NamespacedKey.fromString(split[4]);
        Preconditions.checkArgument(modifierKey != null, "Invalid attribute modifier key: " + split[4]);
        return new RecipeAttributeModifierImpl(new AttributeModifierId(attributeKey, modifierKey), operation, amount, duration);
    }
}