package dev.jsinco.brewery.bukkit.effect.attribute;

import dev.jsinco.brewery.api.effect.attribute.AttributeEffect;
import dev.jsinco.brewery.api.effect.attribute.AttributeEffectInstance;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierId;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierOperation;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockbukkit.mockbukkit.persistence.PersistentDataContainerMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AttributeEffectPersistentDataTypeTest {

    @ParameterizedTest
    @MethodSource("effectSource")
    void testRoundTrip(AttributeEffect input) {
        PersistentDataContainer pdc = new PersistentDataContainerMock();
        NamespacedKey key = new NamespacedKey("test", "effect");

        pdc.set(key, AttributeEffectPersistentDataType.INSTANCE, input);
        AttributeEffect retrievedEffect = pdc.get(key, AttributeEffectPersistentDataType.INSTANCE);
        assertEquals(input, retrievedEffect);
    }

    static List<AttributeEffect> effectSource() {
        return List.of(
                new AttributeEffect(
                        new AttributeModifierId(Key.key("test", "attribute"), Key.key("test", "modifier")),
                        AttributeModifierOperation.ADD_VALUE,
                        new AttributeEffectInstance(1.0, 1)
                ),
                new AttributeEffect(
                        new AttributeModifierId(Key.key("test", "attribute"), Key.key("test", "modifier")),
                        AttributeModifierOperation.ADD_MULTIPLIED_BASE,
                        new AttributeEffectInstance(2.0, 2,
                                new AttributeEffectInstance(1.0, 1))
                ),
                new AttributeEffect(
                        new AttributeModifierId(Key.key("test", "attribute"), Key.key("test", "modifier")),
                        AttributeModifierOperation.ADD_MULTIPLIED_TOTAL,
                        new AttributeEffectInstance(3.0, 3,
                                new AttributeEffectInstance(2.0, 2,
                                        new AttributeEffectInstance(1.0, 1)))
                )
        );
    }

}