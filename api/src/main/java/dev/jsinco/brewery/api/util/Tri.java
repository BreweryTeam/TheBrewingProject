package dev.jsinco.brewery.api.util;

/**
 * An interface that can be in one of three states:
 * <ul>
 *     <li>{@link Value}: A value</li>
 *     <li>{@link Empty}: The empty/null value</li>
 *     <li>{@link Unset}: The unset/undefined value</li>
 * </ul>
 * @param <T> value type
 */
public sealed interface Tri<T> {

    Tri<Void> EMPTY = new Empty<>();
    Tri<Void> UNSET = new Unset<>();

    static <T> Tri<T> value(T value) {
        return new Value<>(value);
    }

    @SuppressWarnings("unchecked")
    static <T> Tri<T> empty() {
        return (Tri<T>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    static <T> Tri<T> unset() {
        return (Tri<T>) UNSET;
    }

    record Value<T>(T value) implements Tri<T> {}

    record Empty<T>() implements Tri<T> {}

    record Unset<T>() implements Tri<T> {}

}
