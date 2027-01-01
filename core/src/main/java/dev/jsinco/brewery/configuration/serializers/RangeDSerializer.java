package dev.jsinco.brewery.configuration.serializers;

import dev.jsinco.brewery.api.math.RangeD;
import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import org.jspecify.annotations.NonNull;

public class RangeDSerializer implements ObjectSerializer<RangeD> {
    @Override
    public boolean supports(@NonNull Class<?> type) {
        return type == RangeD.class;
    }

    @Override
    public void serialize(@NonNull RangeD object, @NonNull SerializationData data, @NonNull GenericsDeclaration generics) {
        data.setValue(object.toString());
    }

    @Override
    public RangeD deserialize(@NonNull DeserializationData data, @NonNull GenericsDeclaration generics) {
        if (data.isValue()) {
            Object value = data.getValueRaw();
            if (value instanceof Number n) {
                return new RangeD(n.doubleValue());
            } else if (value instanceof String str) {
                return RangeD.fromString(str);
            } else {
                throw new IllegalArgumentException("Invalid range: " + value);
            }
        }
        Double min = data.get("min", Double.class);
        Double max = data.get("max", Double.class);
        if (min == null && max == null) {
            throw new IllegalArgumentException("Range must define one of max or min");
        }
        return new RangeD(
                min != null ? min : Double.NEGATIVE_INFINITY,
                max != null ? max : Double.POSITIVE_INFINITY
        );
    }
}
