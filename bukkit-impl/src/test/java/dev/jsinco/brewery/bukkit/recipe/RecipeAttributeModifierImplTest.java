package dev.jsinco.brewery.bukkit.recipe;

import dev.jsinco.brewery.api.math.RangeD;
import dev.jsinco.brewery.api.moment.Interval;
import dev.jsinco.brewery.api.effect.attribute.AttributeModifierOperation;
import dev.jsinco.brewery.bukkit.testutil.TBPServerMock;
import net.kyori.adventure.key.Key;
import org.bukkit.attribute.Attribute;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockbukkit.mockbukkit.MockBukkit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RecipeAttributeModifierImplTest {

    @BeforeEach
    void setup() {
        MockBukkit.mock(new TBPServerMock());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @ParameterizedTest
    @ValueSource(strings = {"scale", "minecraft:scale", "SCALE", "generic.scale", "GENERIC_SCALE", "minecraft:generic.scale"})
    void parseAttribute(String name) {
        assertEquals(Attribute.SCALE, RecipeAttributeModifierImpl.parseAttribute(name));
    }

    @Test
    void parseAttribute_unknown() {
        assertThrows(IllegalArgumentException.class, () -> RecipeAttributeModifierImpl.parseAttribute("not_an_attribute"));
    }

    @Test
    void parseOperation() {
        assertEquals(AttributeModifierOperation.ADD_VALUE, RecipeAttributeModifierImpl.parseOperation("add_value"));
        assertEquals(AttributeModifierOperation.ADD_VALUE, RecipeAttributeModifierImpl.parseOperation("ADD_NUMBER"));
        assertEquals(AttributeModifierOperation.ADD_MULTIPLIED_BASE, RecipeAttributeModifierImpl.parseOperation("add_multiplied_base"));
        assertEquals(AttributeModifierOperation.ADD_MULTIPLIED_BASE, RecipeAttributeModifierImpl.parseOperation("add-scalar"));
        assertEquals(AttributeModifierOperation.ADD_MULTIPLIED_TOTAL, RecipeAttributeModifierImpl.parseOperation("multiply_scalar_1"));
        assertEquals(AttributeModifierOperation.ADD_MULTIPLIED_TOTAL, RecipeAttributeModifierImpl.parseOperation("add_scalar_1"));
        assertEquals(AttributeModifierOperation.ADD_MULTIPLIED_TOTAL, RecipeAttributeModifierImpl.parseOperation("minecraft:add_multiplied_total"));
        assertThrows(IllegalArgumentException.class, () -> RecipeAttributeModifierImpl.parseOperation("nonsense"));
    }

    @Test
    void parseConfig() {
        RecipeAttributeModifierImpl modifier = RecipeAttributeModifierImpl.parseConfig("gravity/-0.08;-0.04/30-60/add_value", "Moon Juice", "test");
        assertEquals(Key.key("minecraft", "gravity"), modifier.attributeKey());
        assertEquals(AttributeModifierOperation.ADD_VALUE, modifier.operation());
        assertEquals(new RangeD(-0.08, -0.04), modifier.amountRange());
        assertEquals(new Interval(600, 1200), modifier.durationRange());
        assertEquals(Key.key("brewery", "brew/moon_juice/minecraft/gravity/add_number"), modifier.modifierKey());

        RecipeAttributeModifierImpl defaultOperation = RecipeAttributeModifierImpl.parseConfig("minecraft:scale/0.5/10", "tiny", "test");
        assertEquals(AttributeModifierOperation.ADD_VALUE, defaultOperation.operation());
        assertEquals(new Interval(200, 200), defaultOperation.durationRange());

        assertThrows(IllegalArgumentException.class, () -> RecipeAttributeModifierImpl.parseConfig("scale/0.5", "tiny", "test"));

        RecipeAttributeModifierImpl manualKey = RecipeAttributeModifierImpl.parseConfig("scale/0.5/10/add_value/low_gravity", "tiny", "test");
        assertEquals(Key.key("brewery", "low_gravity"), manualKey.modifierKey());
        RecipeAttributeModifierImpl manualNamespacedKey = RecipeAttributeModifierImpl.parseConfig("scale/0.5/10/add_value/myserver:Low_Gravity", "tiny", "test");
        assertEquals(Key.key("myserver", "low_gravity"), manualNamespacedKey.modifierKey());

        assertEquals(
                RecipeAttributeModifierImpl.parseConfig("scale/0.5/10", "tiny", "test").modifierKey(),
                RecipeAttributeModifierImpl.parseConfig("scale/0.2/20", "tiny", "test").modifierKey()
        );
        assertNotEquals(
                RecipeAttributeModifierImpl.parseConfig("scale/0.5/10", "tiny", "test").modifierKey(),
                RecipeAttributeModifierImpl.parseConfig("scale/0.5/10", "huge", "test").modifierKey()
        );
    }

    @Test
    void pdcRoundTrip() {
        RecipeAttributeModifierImpl modifier = RecipeAttributeModifierImpl.parseConfig("gravity/-0.08;-0.04/30-60/add_multiplied_base/shared", "moon_juice", "test");
        RecipeAttributeModifierPersistentDataType type = new RecipeAttributeModifierPersistentDataType();
        PersistentDataAdapterContext context = () -> null;
        assertEquals(modifier, type.fromPrimitive(type.toPrimitive(modifier, context), context));
    }
}
