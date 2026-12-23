package dev.jsinco.brewery.configuration.serializers;

import dev.jsinco.brewery.api.event.EventStep;
import dev.jsinco.brewery.api.event.EventStepProperty;
import dev.jsinco.brewery.api.event.step.Damage;
import dev.jsinco.brewery.api.event.step.Heal;
import dev.jsinco.brewery.api.event.step.Oxygen;
import dev.jsinco.brewery.api.event.step.SendCommand;
import dev.jsinco.brewery.api.event.step.SetHealth;
import dev.jsinco.brewery.api.event.step.SetOxygen;
import dev.jsinco.brewery.api.event.step.Teleport;
import dev.jsinco.brewery.api.math.RangeD;
import dev.jsinco.brewery.api.math.RangeI;
import dev.jsinco.brewery.api.vector.BreweryLocation;
import dev.jsinco.brewery.configuration.DrunkenModifierSection;
import dev.jsinco.brewery.configuration.BrewerySerdes;
import eu.okaeri.configs.configurer.InMemoryConfigurer;
import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import eu.okaeri.configs.serdes.SerdesContext;
import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class EventStepSerializerTest {

    private static final InMemoryConfigurer configurer = new InMemoryConfigurer();
    private static final ObjectSerializer<EventStep> serializer = new EventStepSerializer();
    private static final SerdesContext serdesContext = SerdesContext.of(configurer);
    private static final SerializationData serializationData = new SerializationData(configurer, serdesContext);

    @BeforeAll
    public static void setup() throws IOException {
        configurer.register(BrewerySerdes.SERDES);

        File tempDir = Files.createTempDirectory("TBP_test").toFile();
        tempDir.deleteOnExit();
        DrunkenModifierSection.load(tempDir, BrewerySerdes.SERDES);
    }

    @Test
    void multipleEvents() {
        Map<String, Object> map = new HashMap<>();
        map.put("command", "ping");
        map.put("as", "player");
        map.put("location", "world, 1, 2, 3");
        EventStep eventStep = deserialize(map);

        assertEquals(2, eventStep.properties().size());
        assertEvent(eventStep, SendCommand.class, event -> {
            assertEquals("ping", event.command());
            assertEquals(SendCommand.CommandSenderType.PLAYER, event.senderType());
        });
        assertEvent(eventStep, Teleport.class, event -> {
            assertEquals(new BreweryLocation.Uncompiled(1, 2, 3, "world"), event.location());
        });
    }

    @Test
    void serialize_damage() {
        Damage damage = new Damage(new RangeD(1.5), false, true, Damage.DEFAULT_DAMAGE_TYPE);
        Map<String, Object> serialized = serialize(damage);

        assertEquals("1.5", serialized.get("damage"));
        assertEquals(false, serialized.get("percent"));
        assertEquals(true, serialized.get("include-absorption"));
        assertEquals(Damage.DEFAULT_DAMAGE_TYPE.toString(), serialized.get("damage-type"));
    }

    @Test
    void damage() {
        Map<String, Object> map = new HashMap<>();
        map.put("damage", 1.5);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, Damage.class, event -> {
            assertEquals(new RangeD(1.5), event.damage());
            assertFalse(event.percent());
            assertEquals(Damage.DEFAULT_DAMAGE_TYPE, event.damageType());
        });
    }

    @Test
    void damage_withType() {
        Map<String, Object> map = new HashMap<>();
        map.put("damage", 1.5);
        map.put("damage-type", "minecraft:dragon_breath");
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, Damage.class, event -> {
            assertEquals(new RangeD(1.5), event.damage());
            assertFalse(event.percent());
            assertEquals(Key.key("minecraft:dragon_breath"), event.damageType());
        });
    }

    @Test
    void damage_percent() {
        Map<String, Object> map = new HashMap<>();
        map.put("damage", 1.5);
        map.put("percent", true);
        map.put("include-absorption", false);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, Damage.class, event -> {
            assertEquals(new RangeD(1.5), event.damage());
            assertTrue(event.percent());
            assertFalse(event.includeAbsorption());
        });
    }

    @Test
    void damage_invalid_negative() {
        Map<String, Object> map = new HashMap<>();
        map.put("damage", -1);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void damage_invalid_type() {
        Map<String, Object> map = new HashMap<>();
        map.put("damage", 1);
        map.put("damage-type", "minecraft:!");
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void serialize_heal() {
        Heal heal = new Heal(new RangeD(2.5), false, true, Heal.Reason.EATING);
        Map<String, Object> serialized = serialize(heal);

        assertEquals("2.5", serialized.get("heal"));
        assertEquals(false, serialized.get("percent"));
        assertEquals(true, serialized.get("include-absorption"));
        assertEquals(Heal.Reason.EATING.toString(), serialized.get("reason"));
    }

    @Test
    void heal() {
        Map<String, Object> map = new HashMap<>();
        map.put("heal", 2.5);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, Heal.class, event -> {
            assertEquals(new RangeD(2.5), event.heal());
            assertEquals(Heal.Reason.CUSTOM, event.reason());
        });
    }

    @Test
    void heal_withReason() {
        Map<String, Object> map = new HashMap<>();
        map.put("heal", 2.5);
        map.put("reason", "magic");
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, Heal.class, event -> {
            assertEquals(new RangeD(2.5), event.heal());
            assertEquals(Heal.Reason.MAGIC, event.reason());
        });
    }

    @Test
    void heal_percent() {
        Map<String, Object> map = new HashMap<>();
        map.put("heal", 2.5);
        map.put("percent", true);
        map.put("include-absorption", false);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, Heal.class, event -> {
            assertEquals(new RangeD(2.5), event.heal());
            assertTrue(event.percent());
            assertFalse(event.includeAbsorption());
        });
    }

    @Test
    void heal_invalid_negative() {
        Map<String, Object> map = new HashMap<>();
        map.put("heal", -1);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void heal_invalid_reason() {
        Map<String, Object> map = new HashMap<>();
        map.put("heal", 1);
        map.put("reason", "NONE");
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void serialize_setHealth() {
        SetHealth setHealth = new SetHealth(new RangeD(10.0), false, true);
        Map<String, Object> serialized = serialize(setHealth);

        assertEquals("10.0", serialized.get("set-health"));
        assertEquals(false, serialized.get("percent"));
        assertEquals(true, serialized.get("include-absorption"));
    }

    @Test
    void setHealth() {
        Map<String, Object> map = new HashMap<>();
        map.put("set-health", 10.0);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, SetHealth.class, event -> {
            assertEquals(new RangeD(10.0), event.health());
        });
    }

    @Test
    void setHealth_percent() {
        Map<String, Object> map = new HashMap<>();
        map.put("set-health", 10.0);
        map.put("percent", true);
        map.put("include-absorption", false);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, SetHealth.class, event -> {
            assertEquals(new RangeD(10.0), event.health());
            assertTrue(event.percent());
            assertFalse(event.includeAbsorption());
        });
    }

    @Test
    void setHealth_invalid_negative() {
        Map<String, Object> map = new HashMap<>();
        map.put("set-health", -1);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void serialize_oxygen() {
        Oxygen oxygen = new Oxygen(new RangeI(5));
        Map<String, Object> serialized = serialize(oxygen);

        assertEquals("5", serialized.get("oxygen"));
    }

    @Test
    void oxygen() {
        Map<String, Object> map = new HashMap<>();
        map.put("oxygen", 5);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, Oxygen.class, event -> {
            assertEquals(new RangeI(5), event.oxygen());
        });
    }

    @Test
    void serialize_setOxygen() {
        SetOxygen setOxygen = new SetOxygen(new RangeI(10));
        Map<String, Object> serialized = serialize(setOxygen);

        assertEquals("10", serialized.get("set-oxygen"));
    }

    @Test
    void setOxygen() {
        Map<String, Object> map = new HashMap<>();
        map.put("set-oxygen", 10);
        EventStep eventStep = deserialize(map);

        assertEquals(1, eventStep.properties().size());
        assertEvent(eventStep, SetOxygen.class, event -> {
            assertEquals(new RangeI(10), event.oxygen());
        });
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> serialize(EventStepProperty... events) {
        EventStep.Builder builder = new EventStep.Builder();
        for (EventStepProperty event : events) {
            builder.addProperty(event);
        }
        EventStep eventStep = builder.build();
        serializer.serialize(eventStep, serializationData, GenericsDeclaration.of(EventStep.class));
        Object value = serializationData.asMap().get(ObjectSerializer.VALUE);
        assertInstanceOf(Map.class, value);
        return (Map<String, Object>) value;
    }

    private static EventStep deserialize(Map<String, Object> map) {
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        return serializer.deserialize(deserializationData, GenericsDeclaration.of(EventStep.class));
    }

    @SuppressWarnings("unchecked")
    private static <T extends EventStepProperty> void assertEvent(EventStep eventStep, Class<T> propertyType, Consumer<T> assertions) {
        boolean found = false;
        for (EventStepProperty property : eventStep.properties()) {
            if (propertyType.isAssignableFrom(property.getClass())) {
                if (!found) {
                    found = true;
                    assertions.accept((T) property);
                } else {
                    fail("Found duplicate event step property " + propertyType.getSimpleName());
                }
            }
        }
    }
}
