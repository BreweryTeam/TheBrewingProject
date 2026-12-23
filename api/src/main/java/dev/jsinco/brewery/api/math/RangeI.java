package dev.jsinco.brewery.api.math;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NonNull;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public record RangeI(int min, int max) {

    /**
     * @throws IllegalArgumentException if min > max
     */
    public RangeI {
        Preconditions.checkArgument(min <= max, "Expected min %s to be less than or equal to max %s", min, max);
    }

    public RangeI(int value) {
        this(value, value);
    }

    public boolean isWithin(int value) {
        return min <= value && value <= max;
    }

    public boolean isOutside(int value) {
        return !isWithin(value);
    }

    /**
     * Generates a random number between min and max (inclusive)
     */
    public int getRandom() {
        return getRandom(ThreadLocalRandom.current());
    }

    /**
     * Generates a random number between min and max (inclusive)
     */
    public int getRandom(Random random) {
        if (this.min() == this.max()) {
            return this.max();
        }
        // use longs to avoid overflow
        return (int) random.nextLong(this.min(), this.max() + 1L);
    }

    @Override
    public @NonNull String toString() {
        if (this.min() == this.max()) {
            return String.valueOf(this.min());
        }
        return this.min() + ";" + this.max();
    }

    /**
     * Creates a RangeI object from a string, accepted formats are <code>&lt;min&gt;;&lt;max&gt;</code> or just <code>&lt;min_and_max&gt;</code>
     * @throws IllegalArgumentException if the string is not a valid range
     */
    public static @NonNull RangeI fromString(@NonNull String str) {
        String[] parts = str.trim().split(";");
        if (parts.length > 2) {
            throw new IllegalArgumentException("Invalid range: too many separators (;)");
        }
        return new RangeI(
                Integer.parseInt(parts[0]),
                parts.length == 2 ? Integer.parseInt(parts[1]) : Integer.parseInt(parts[0])
        );
    }

    /**
     * Creates a RangeI object with the given minimum and no maximum (maximum is {@link Integer#MAX_VALUE})
     */
    public static @NonNull RangeI atLeast(int min) {
        return new RangeI(min, Integer.MAX_VALUE);
    }

    /**
     * Creates a RangeI object with the given maximum and no minimum (maximum is {@link Integer#MIN_VALUE})
     */
    public static @NonNull RangeI atMost(int max) {
        return new RangeI(Integer.MIN_VALUE, max);
    }

}
