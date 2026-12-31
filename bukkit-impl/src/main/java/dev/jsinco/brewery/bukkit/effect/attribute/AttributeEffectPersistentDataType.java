package dev.jsinco.brewery.bukkit.effect.attribute;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.effect.attribute.AttributeEffect;
import dev.jsinco.brewery.api.effect.attribute.AttributeEffectInstance;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierId;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierOperation;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.ListPersistentDataType;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.NonNull;

import java.util.StringJoiner;

public class AttributeEffectPersistentDataType implements PersistentDataType<String, AttributeEffect> {

    public static final AttributeEffectPersistentDataType INSTANCE = new AttributeEffectPersistentDataType();
    public static final ListPersistentDataType<String, AttributeEffect> LIST = ListPersistentDataType.LIST.listTypeFrom(INSTANCE);

    private static final String DELIMITER = ";"; // must use character that cannot appear in NamespacedKey

    @Override
    public @NonNull Class<String> getPrimitiveType() {
        return String.class;
    }

    @Override
    public @NonNull Class<AttributeEffect> getComplexType() {
        return AttributeEffect.class;
    }

    @Override
    public @NonNull String toPrimitive(@NonNull AttributeEffect complex, @NonNull PersistentDataAdapterContext context) {
        StringJoiner sj = new StringJoiner(DELIMITER);
        sj.add(complex.attributeKey().asString());
        sj.add(complex.modifierKey().asString());
        sj.add(complex.operation().name());
        AttributeEffectInstance currentInstance = complex.instance();
        do {
            sj.add(String.valueOf(currentInstance.amount()));
            sj.add(String.valueOf(currentInstance.duration()));
            currentInstance = currentInstance.hidden();
        } while (currentInstance != null);
        return sj.toString();
    }

    @Override
    public @NonNull AttributeEffect fromPrimitive(@NonNull String primitive, @NonNull PersistentDataAdapterContext context) {
        String[] parts = primitive.split(DELIMITER);
        Preconditions.checkArgument(parts.length >= 5, "Invalid attribute effect data: " + primitive);
        Preconditions.checkArgument(parts.length % 2 == 1, "Invalid attribute effect data: " + primitive);
        AttributeEffectInstance currentInstance = null;
        for (int i = parts.length - 1; i > 2; i -= 2) {
            long duration = Long.parseLong(parts[i]);
            double amount = Double.parseDouble(parts[i - 1]);
            currentInstance = new AttributeEffectInstance(amount, duration, currentInstance);
        }
        AttributeModifierOperation operation = AttributeModifierOperation.valueOf(parts[2]);
        NamespacedKey modifierKey = NamespacedKey.fromString(parts[1]);
        Preconditions.checkArgument(modifierKey != null, "Modifier key can not be null");
        NamespacedKey attributeKey = NamespacedKey.fromString(parts[0]);
        Preconditions.checkArgument(attributeKey != null, "Attribute key can not be null");
        return new AttributeEffect(new AttributeModifierId(attributeKey, modifierKey), operation, currentInstance);
    }
}
