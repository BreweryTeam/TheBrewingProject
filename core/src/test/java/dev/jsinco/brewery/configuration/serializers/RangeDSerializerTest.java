package dev.jsinco.brewery.configuration.serializers;

import dev.jsinco.brewery.api.math.RangeD;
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

class RangeDSerializerTest {

    private static final InMemoryConfigurer configurer = new InMemoryConfigurer();
    private static final ObjectSerializer<RangeD> serializer = new RangeDSerializer();
    private static final SerdesContext serdesContext = SerdesContext.of(configurer);
    private static final SerializationData serializationData = new SerializationData(configurer, serdesContext);

    @BeforeAll
    public static void setup() {
        configurer.register(BrewerySerdes.SERDES);
    }

    @Test
    void supports() {
        assertTrue(serializer.supports(RangeD.class));
        assertFalse(serializer.supports(String.class));
    }

    @Test
    void serializeFiniteRange() {
        RangeD range = new RangeD(1.0, 5.0);
        Map<String, Object> serialized = serialize(range);

        assertEquals("1.0;5.0", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeOnlyMin() {
        RangeD range = RangeD.atLeast(3.0);
        Map<String, Object> serialized = serialize(range);

        assertEquals("3.0;INF", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeOnlyMax() {
        RangeD range = RangeD.atMost(7.0);
        Map<String, Object> serialized = serialize(range);

        assertEquals("-INF;7.0", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeUnbounded() {
        RangeD range = new RangeD(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        Map<String, Object> serialized = serialize(range);

        assertEquals("-INF;INF", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void serializeScalar() {
        RangeD range = new RangeD(3.0);
        Map<String, Object> serialized = serialize(range);

        assertEquals("3.0", serialized.get(ObjectSerializer.VALUE));
    }

    @Test
    void deserializeFiniteRange() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 1.0);
        map.put("max", 5.0);
        RangeD range = deserialize(map);

        assertEquals(new RangeD(1.0, 5.0), range);
    }

    @Test
    void deserializeMissingMaxThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 1.0);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void deserializeMissingMinThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("max", 5.0);
        assertThrows(Exception.class, () -> deserialize(map));
    }

    @Test
    void deserializeMinGreaterThanMaxThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", 5.0);
        map.put("max", 1.0);
        assertThrows(IllegalArgumentException.class, () -> deserialize(map));
    }

    @Test
    void deserializeNaNThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put("min", Double.NaN);
        map.put("max", 5.0);
        assertThrows(IllegalArgumentException.class, () -> deserialize(map));
    }

    @Test
    void deserializeScalarDouble() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, 3.0);
        RangeD range = deserialize(map);

        assertEquals(new RangeD(3.0), range);
    }

    @Test
    void deserializeScalarInteger() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, 3);
        RangeD range = deserialize(map);

        assertEquals(new RangeD(3.0), range);
    }

    @Test
    void deserializeStringSingle() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "3.0");
        RangeD range = deserialize(map);

        assertEquals(new RangeD(3.0), range);
    }

    @Test
    void deserializeStringRange() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "3.0;5.0");
        RangeD range = deserialize(map);

        assertEquals(new RangeD(3.0, 5.0), range);
    }

    @Test
    void deserializeStringInfinity() {
        Map<String, Object> map = new HashMap<>();
        map.put(ObjectSerializer.VALUE, "-INF;INF");
        RangeD range = deserialize(map);

        assertEquals(new RangeD(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY), range);
    }

    @Test
    void roundTrip() {
        RangeD original = new RangeD(-2.5, 10.0);
        Map<String, Object> serialized = serialize(original);
        RangeD deserialized = deserialize(serialized);

        assertEquals(original, deserialized);
    }

    @Test
    void roundTripScalar() {
        RangeD original = new RangeD(3.0);
        serializationData.clear();
        serializer.serialize(original, serializationData, GenericsDeclaration.of(RangeD.class));
        Map<String, Object> serialized = serializationData.asMap();

        RangeD deserialized = deserialize(serialized);
        assertEquals(original, deserialized);
    }

    private static Map<String, Object> serialize(RangeD range) {
        serializationData.clear();
        serializer.serialize(range, serializationData, GenericsDeclaration.of(RangeD.class));
        return serializationData.asMap();
    }

    private static RangeD deserialize(Map<String, Object> map) {
        DeserializationData deserializationData = new DeserializationData(map, configurer, serdesContext);
        return serializer.deserialize(deserializationData, GenericsDeclaration.of(RangeD.class));
    }

}
