package dev.jsinco.brewery.configuration;

import com.google.common.collect.ImmutableList;
import eu.okaeri.configs.serdes.OkaeriSerdes;
import eu.okaeri.configs.serdes.SerdesRegistry;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class OkaeriSerdesBuilder {

    ImmutableList.Builder<OkaeriSerdes> serdes = new ImmutableList.Builder<>();

    public OkaeriSerdesBuilder add(OkaeriSerdes serde) {
        serdes.add(serde);
        return this;
    }

    public OkaeriSerdes build() {
        return new OkaeriSerdesImpl(serdes.build());
    }

    private record OkaeriSerdesImpl(List<OkaeriSerdes> serializers) implements OkaeriSerdes {

        @Override
        public void register(@NonNull SerdesRegistry registry) {
            serializers.forEach(registry::register);
        }
    }
}
