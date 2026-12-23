package dev.jsinco.brewery.configuration.serializers;

import dev.jsinco.brewery.api.math.RangeI;
import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import org.jspecify.annotations.NonNull;

public class RangeISerializer implements ObjectSerializer<RangeI> {
    @Override
    public boolean supports(@NonNull Class<?> type) {
        return type == RangeI.class;
    }

    @Override
    public void serialize(@NonNull RangeI object, @NonNull SerializationData data, @NonNull GenericsDeclaration generics) {
        data.setValue(object.toString());
    }

    @Override
    public RangeI deserialize(@NonNull DeserializationData data, @NonNull GenericsDeclaration generics) {
        if (data.isValue()) {
            Object value = data.getValueRaw();
            if (value instanceof Number n) {
                return new RangeI(n.intValue());
            } else if (value instanceof String str) {
                return RangeI.fromString(str);
            } else {
                throw new IllegalArgumentException("Invalid range: " + value);
            }
        }
        Integer min = data.get("min", Integer.class);
        Integer max = data.get("max", Integer.class);
        return new RangeI(min, max);
    }
}
