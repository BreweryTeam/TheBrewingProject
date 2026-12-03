package dev.jsinco.brewery.configuration.serializers;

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

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KeySerializerTest {

    private static final InMemoryConfigurer configurer = new InMemoryConfigurer();
    private static final ObjectSerializer<Key> serializer = new KeySerializer();
    private static final SerdesContext serdesContext = SerdesContext.of(configurer);
    private static final SerializationData serializationData = new SerializationData(configurer, serdesContext);

    @BeforeAll
    public static void setup() {
        configurer.register(BrewerySerdes.SERDES);
    }

    @Test
    void serializeSimpleKey() {
        Key key = Key.key("minecraft:dragon_breath");
        serializer.serialize(key, serializationData, GenericsDeclaration.of(Key.class));
        assertEquals("minecraft:dragon_breath", serializationData.asMap().get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeCustomNamespaceKey() {
        Key key = Key.key("brewery:custom_item");
        serializer.serialize(key, serializationData, GenericsDeclaration.of(Key.class));
        assertEquals("brewery:custom_item", serializationData.asMap().get(ObjectSerializer.VALUE));
    }

    @Test
    void deserializeSimpleKey() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "minecraft:dragon_breath");
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        Key key = serializer.deserialize(deserializationData, GenericsDeclaration.of(Key.class));
        assertEquals(Key.key("minecraft:dragon_breath"), key);
    }

    @Test
    void deserializeCustomNamespaceKey() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "brewery:custom_item");
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        Key key = serializer.deserialize(deserializationData, GenericsDeclaration.of(Key.class));
        assertEquals(Key.key("brewery:custom_item"), key);
    }

    @Test
    void deserializeNullReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, null);
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        Key key = serializer.deserialize(deserializationData, GenericsDeclaration.of(Key.class));
        assertNull(key);
    }

    @Test
    void deserializeInvalid() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "minecraft:!");
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        assertThrows(Exception.class, () -> serializer.deserialize(deserializationData, GenericsDeclaration.of(Key.class)));
    }

    @Test
    void roundTrip() {
        Key original = Key.key("minecraft:diamond_sword");
        serializer.serialize(original, serializationData, GenericsDeclaration.of(Key.class));
        String serialized = (String) serializationData.asMap().get(ObjectSerializer.VALUE);

        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, serialized);
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        Key deserialized = serializer.deserialize(deserializationData, GenericsDeclaration.of(Key.class));

        assertEquals(original, deserialized);
    }

}