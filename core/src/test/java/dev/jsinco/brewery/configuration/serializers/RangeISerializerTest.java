package dev.jsinco.brewery.configuration.serializers;

import dev.jsinco.brewery.api.math.RangeI;
import dev.jsinco.brewery.configuration.BrewerySerdes;
import eu.okaeri.configs.configurer.InMemoryConfigurer;
import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import eu.okaeri.configs.serdes.SerdesContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RangeISerializerTest {

    private static final InMemoryConfigurer configurer = new InMemoryConfigurer();
    private static final ObjectSerializer<RangeI> serializer = new RangeISerializer();
    private static final SerdesContext serdesContext = SerdesContext.of(configurer);
    private static final SerializationData serializationData = new SerializationData(configurer, serdesContext);

    @BeforeAll
    public static void setup() {
        configurer.register(BrewerySerdes.SERDES);
    }

    @Test
    void supports() {
        assertTrue(serializer.supports(RangeI.class));
        assertFalse(serializer.supports(String.class));
    }

    @Test
    void serializeFiniteRange() {
        RangeI range = new RangeI(1, 5);
        Map<String, Object> serialized = serialize(range);

        assertEquals("1;5", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeScalar() {
        RangeI range = new RangeI(3);
        Map<String, Object> serialized = serialize(range);

        assertEquals("3", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void deserializeFiniteRange() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 1);
        map.put("max", 5);
        RangeI range = deserialize(map);

        assertEquals(new RangeI(1, 5), range);
    }

    @Test
    void deserializeMissingMaxThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 1);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void deserializeMissingMinThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("max", 5);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void deserializeMinGreaterThanMaxThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 5);
        map.put("max", 1);
        assertThrows(IllegalArgumentException.class, () -> deserialize(map));
    }

    @Test
    void deserializeScalarInteger() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, 3);
        RangeI range = deserialize(map);

        assertEquals(new RangeI(3), range);
    }

    @Test
    void deserializeStringSingle() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "3");
        RangeI range = deserialize(map);

        assertEquals(new RangeI(3), range);
    }

    @Test
    void deserializeStringRange() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "3;5");
        RangeI range = deserialize(map);

        assertEquals(new RangeI(3, 5), range);
    }

    @Test
    void deserializeStringInvalidThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "a;b");
        assertThrows(IllegalArgumentException.class, () -> deserialize(map));
    }

    @Test
    void roundTrip() {
        RangeI original = new RangeI(-2, 10);
        Map<String, Object> serialized = serialize(original);
        RangeI deserialized = deserialize(serialized);

        assertEquals(original, deserialized);
    }

    @Test
    void roundTripScalar() {
        RangeI original = new RangeI(3);
        serializationData.clear();
        serializer.serialize(original, serializationData, GenericsDeclaration.of(RangeI.class));
        Map<String, Object> serialized = serializationData.asMap();

        RangeI deserialized = deserialize(serialized);
        assertEquals(original, deserialized);
    }

    private static Map<String, Object> serialize(RangeI range) {
        serializationData.clear();
        serializer.serialize(range, serializationData, GenericsDeclaration.of(RangeI.class));
        return serializationData.asMap();
    }

    private static RangeI deserialize(Map<String, Object> map) {
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        return serializer.deserialize(deserializationData, GenericsDeclaration.of(RangeI.class));
    }

}
