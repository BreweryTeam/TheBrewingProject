package dev.jsinco.brewery.configuration.serializers;

import dev.jsinco.brewery.api.math.RangeF;
import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import org.jspecify.annotations.NonNull;

public class RangeFSerializer implements ObjectSerializer<RangeF> {
    @Override
    public boolean supports(@NonNull Class<?> type) {
        return type == RangeF.class;
    }

    @Override
    public void serialize(@NonNull RangeF object, @NonNull SerializationData data, @NonNull GenericsDeclaration generics) {
        data.setValue(object.toString());
    }

    @Override
    public RangeF deserialize(@NonNull DeserializationData data, @NonNull GenericsDeclaration generics) {
        if (data.isValue()) {
            Object value = data.getValueRaw();
            if (value instanceof Number n) {
                return new RangeF(n.floatValue());
            } else if (value instanceof String str) {
                return RangeF.fromString(str);
            } else {
                throw new IllegalArgumentException("Invalid range: " + value);
            }
        }
        Float min = data.get("min", Float.class);
        Float max = data.get("max", Float.class);
        return new RangeF(min, max);
    }
}
