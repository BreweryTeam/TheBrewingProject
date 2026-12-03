package dev.jsinco.brewery.configuration.serializers;

import eu.okaeri.configs.schema.GenericsDeclaration;
import eu.okaeri.configs.serdes.DeserializationData;
import eu.okaeri.configs.serdes.ObjectSerializer;
import eu.okaeri.configs.serdes.SerializationData;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NonNull;

public class KeySerializer implements ObjectSerializer<Key> {

    @Override
    public boolean supports(@NonNull Class<?> type) {
        return Key.class.isAssignableFrom(type);
    }

    @Override
    public void serialize(@NonNull Key object, @NonNull SerializationData data, @NonNull GenericsDeclaration generics) {
        data.setValue(object.asString());
    }

    @Override
    public Key deserialize(@NonNull DeserializationData data, @NonNull GenericsDeclaration generics) {
        String serialized = data.getValue(String.class);
        if (serialized == null) {
            return null;
        }
        return Key.key(serialized);
    }

}
