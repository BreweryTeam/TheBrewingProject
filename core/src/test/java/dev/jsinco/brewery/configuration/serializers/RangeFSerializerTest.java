package dev.jsinco.brewery.configuration.serializers;

import dev.jsinco.brewery.api.math.RangeF;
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

class RangeFSerializerTest {

    private static final InMemoryConfigurer configurer = new InMemoryConfigurer();
    private static final ObjectSerializer<RangeF> serializer = new RangeFSerializer();
    private static final SerdesContext serdesContext = SerdesContext.of(configurer);
    private static final SerializationData serializationData = new SerializationData(configurer, serdesContext);

    @BeforeAll
    public static void setup() {
        configurer.register(BrewerySerdes.SERDES);
    }

    @Test
    void supports() {
        assertTrue(serializer.supports(RangeF.class));
        assertFalse(serializer.supports(String.class));
    }

    @Test
    void serializeFiniteRange() {
        RangeF range = new RangeF(1.0f, 5.0f);
        Map<String, Object> serialized = serialize(range);

        assertEquals("1.0;5.0", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeOnlyMin() {
        RangeF range = RangeF.atLeast(3.0f);
        Map<String, Object> serialized = serialize(range);

        assertEquals("3.0;INF", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeOnlyMax() {
        RangeF range = RangeF.atMost(7.0f);
        Map<String, Object> serialized = serialize(range);

        assertEquals("-INF;7.0", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeUnbounded() {
        RangeF range = new RangeF(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY);
        Map<String, Object> serialized = serialize(range);

        assertEquals("-INF;INF", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeScalar() {
        RangeF range = new RangeF(3.0f);
        Map<String, Object> serialized = serialize(range);

        assertEquals("3.0", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void deserializeFiniteRange() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 1.0f);
        map.put("max", 5.0f);
        RangeF range = deserialize(map);

        assertEquals(new RangeF(1.0f, 5.0f), range);
    }

    @Test
    void deserializeMissingMaxThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 1.0f);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void deserializeMissingMinThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("max", 5.0f);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void deserializeMinGreaterThanMaxThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 5.0f);
        map.put("max", 1.0f);
        assertThrows(IllegalArgumentException.class, () -> deserialize(map));
    }

    @Test
    void deserializeNaNThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", Float.NaN);
        map.put("max", 5.0f);
        assertThrows(IllegalArgumentException.class, () -> deserialize(map));
    }

    @Test
    void deserializeScalarDouble() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, 3.0f);
        RangeF range = deserialize(map);

        assertEquals(new RangeF(3.0f), range);
    }

    @Test
    void deserializeScalarInteger() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, 3);
        RangeF range = deserialize(map);

        assertEquals(new RangeF(3.0f), range);
    }

    @Test
    void deserializeStringSingle() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "3.0");
        RangeF range = deserialize(map);

        assertEquals(new RangeF(3.0f), range);
    }

    @Test
    void deserializeStringRange() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "3.0;5.0");
        RangeF range = deserialize(map);

        assertEquals(new RangeF(3.0f, 5.0f), range);
    }

    @Test
    void deserializeStringInfinity() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "-INF;INF");
        RangeF range = deserialize(map);

        assertEquals(new RangeF(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY), range);
    }

    @Test
    void roundTrip() {
        RangeF original = new RangeF(-2.5f, 10.0f);
        Map<String, Object> serialized = serialize(original);
        RangeF deserialized = deserialize(serialized);

        assertEquals(original, deserialized);
    }

    @Test
    void roundTripScalar() {
        RangeF original = new RangeF(3.0f);
        serializationData.clear();
        serializer.serialize(original, serializationData, GenericsDeclaration.of(RangeF.class));
        Map<String, Object> serialized = serializationData.asMap();

        RangeF deserialized = deserialize(serialized);
        assertEquals(original, deserialized);
    }

    private static Map<String, Object> serialize(RangeF range) {
        serializationData.clear();
        serializer.serialize(range, serializationData, GenericsDeclaration.of(RangeF.class));
        return serializationData.asMap();
    }

    private static RangeF deserialize(Map<String, Object> map) {
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        return serializer.deserialize(deserializationData, GenericsDeclaration.of(RangeF.class));
    }

}
