package dev.jsinco.brewery.api.recipe;

import com.google.common.base.Preconditions;
import dev.jsinco.brewery.api.util.Builder;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class QualityDataBuilder<T, B extends Builder<T>> {

    private final QualityData<B> elementBuilders;

    public QualityDataBuilder(Supplier<B> elementBuilderSupplier) {
        this.elementBuilders = QualityData.fromValueMapper(ignored -> elementBuilderSupplier.get());
    }

    public QualityDataBuilder<T, B> addString(@NonNull String value, String errorMessage, BiConsumer<B, String> action) {
        Preconditions.checkNotNull(value, errorMessage);
        addString(QualityData.readQualityFactoredString(value), action);
        return this;
    }

    public QualityDataBuilder<T, B> addString(@NonNull QualityData<String> values, BiConsumer<B, String> action) {
        elementBuilders.forEach((quality, builder) -> action.accept(builder, values.get(quality)));
        return this;
    }

    public <U> QualityDataBuilder<T, B> add(@NonNull String value, String errorMessage, Function<String, U> uMapper, BiConsumer<B, U> action) {
        Preconditions.checkNotNull(value, errorMessage);
        add(QualityData.readQualityFactoredString(value), uMapper, action);
        return this;
    }

    public <U> QualityDataBuilder<T, B> add(@NonNull QualityData<String> values, Function<String, U> uMapper, BiConsumer<B, U> action) {
        QualityData<U> uQualityData = values.map(uMapper);
        elementBuilders.forEach((quality, builder) -> action.accept(builder, uQualityData.get(quality)));
        return this;
    }

    public QualityDataBuilder<T, B> addOptionalString(@Nullable String value, BiConsumer<B, String> action) {
        if (value == null) {
            return this;
        }
        addOptionalString(QualityData.readQualityFactoredString(value), action);
        return this;
    }

    public QualityDataBuilder<T, B> addOptionalString(@Nullable QualityData<String> values, BiConsumer<B, String> action) {
        if (values == null) {
            return this;
        }
        elementBuilders.forEach((quality, builder) -> {
            String string = values.get(quality);
            if (!string.isEmpty()) {
                action.accept(builder, string);
            }
        });
        return this;
    }

    public <U> QualityDataBuilder<T, B> addOptional(@Nullable String value, Function<String, U> uMapper, BiConsumer<B, U> action) {
        if (value == null) {
            return this;
        }
        addOptional(QualityData.readQualityFactoredString(value), uMapper, action);
        return this;
    }

    public <U> QualityDataBuilder<T, B> addOptional(@Nullable QualityData<String> values, Function<String, U> uMapper, BiConsumer<B, U> action) {
        if (values == null) {
            return this;
        }
        elementBuilders.forEach((quality, builder) -> {
            String string = values.get(quality);
            if (!string.isEmpty()) {
                action.accept(builder, uMapper.apply(string));
            }
        });
        return this;
    }

    public QualityDataBuilder<T, B> addStringList(@NonNull List<String> values, String errorMessage, BiConsumer<B, List<String>> action) {
        Preconditions.checkNotNull(values, errorMessage);
        addStringList(QualityData.readQualityFactoredStringList(values), action);
        return this;
    }

    public QualityDataBuilder<T, B> addStringList(@NonNull QualityData<List<String>> values, BiConsumer<B, List<String>> action) {
        elementBuilders.forEach((quality, builder) -> action.accept(builder, values.get(quality)));
        return this;
    }

    public QualityDataBuilder<T, B> addOptionalStringList(@Nullable List<String> values, BiConsumer<B, List<String>> action) {
        if (values == null) {
            return this;
        }
        addOptionalStringList(QualityData.readQualityFactoredStringList(values), action);
        return this;
    }

    public QualityDataBuilder<T, B> addOptionalStringList(@Nullable QualityData<List<String>> values, BiConsumer<B, List<String>> action) {
        if (values == null) {
            return this;
        }
        elementBuilders.forEach((quality, builder) -> action.accept(builder, values.get(quality)));
        return this;
    }

    public <U> QualityDataBuilder<T, B> addOptionalList(@Nullable List<String> values, Function<String, U> uMapper, BiConsumer<B, List<U>> action) {
        if (values == null) {
            return this;
        }
        addOptionalList(QualityData.readQualityFactoredStringList(values), uMapper, action);
        return this;
    }

    public <U> QualityDataBuilder<T, B> addOptionalList(@Nullable QualityData<List<String>> values, Function<String, U> uMapper, BiConsumer<B, List<U>> action) {
        if (values == null) {
            return this;
        }
        elementBuilders.forEach((quality, builder) -> action.accept(builder, values.get(quality)
                .stream()
                .map(uMapper)
                .filter(Objects::nonNull)
                .toList()
        ));
        return this;
    }

    public <U> QualityDataBuilder<T, B> add(QualityData<U> qualityData, BiConsumer<B, U> action) {
        Preconditions.checkNotNull(qualityData, "Quality data can not be null!");
        elementBuilders.forEach((quality, builder) -> action.accept(builder, qualityData.get(quality)));
        return this;
    }

    public <U> QualityDataBuilder<T, B> addOptional(@Nullable QualityData<U> qualityData, BiConsumer<B, U> action) {
        if (qualityData == null) {
            return this;
        }
        elementBuilders.forEach((quality, builder) -> action.accept(builder, qualityData.get(quality)));
        return this;
    }

    public QualityData<T> build() {
        return elementBuilders.map(Builder::build);
    }
}
