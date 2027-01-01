package dev.jsinco.brewery.api.math;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NonNull;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @param min The minimum value of the range
 * @param max The maximum value of the range
 */
public record RangeF(float min, float max) {

    private static final String INFINITY = "INF";

    /**
     * @throws IllegalArgumentException min or max is NaN,
     *                                  {@code min <= max},
     *                                  or {@code min == max == +-INF}
     */
    public RangeF {
        Preconditions.checkArgument(!Float.isNaN(min), "Min must not be NaN");
        Preconditions.checkArgument(!Float.isNaN(max), "Max must not be NaN");
        Preconditions.checkArgument(!(min == max && Float.isInfinite(min)), "A range cannot contain only an infinite value");
        Preconditions.checkArgument(min <= max, "Expected min %s to be less than or equal to max %s", min, max);
    }

    public RangeF(float value) {
        this(value, value);
    }

    public boolean isWithin(float value) {
        return min <= value && value <= max;
    }

    public boolean isOutside(float value) {
        return !isWithin(value);
    }

    /**
     * Returns a random number between min and max
     */
    public float getRandom() {
        return getRandom(ThreadLocalRandom.current());
    }

    /**
     * Returns a random number between min and max
     */
    public float getRandom(Random random) {
        if (this.min() == this.max()) {
            return this.max();
        }
        return random.nextFloat(this.min(), this.max());
    }

    @Override
    public @NonNull String toString() {
        if (this.min() == this.max()) {
            return asString(this.min());
        }
        return asString(this.min()) + ";" + asString(this.max());
    }

    private static String asString(float value) {
        if (value == Float.NEGATIVE_INFINITY) {
            return "-" + INFINITY;
        } else if (value == Float.POSITIVE_INFINITY) {
            return INFINITY;
        } else {
            return String.valueOf(value);
        }
    }

    /**
     * <p>
     * Creates a RangeF object from a string, accepted formats are <code>&lt;min&gt;;&lt;max&gt;</code> or just <code>&lt;min_and_max&gt;</code>
     * <code>INF</code> is an alias for infinity.
     * </p>
     * <p>Examples:</p>
     * <ul>
     *     <li><code>-3.5;6.1</code> min: -3.5, max: 6.1</li>
     *     <li><code>1.0</code> min: 1.0, max: 1.0</li>
     * </ul>
     * @throws IllegalArgumentException if the string is not a valid range,
     *                                  min or max is NaN,
     *                                  {@code min <= max},
     *                                  or {@code min == max == +-INF}
     */
    public static @NonNull RangeF fromString(@NonNull String str) {
        String[] parts = str.trim().split(";");
        if (parts.length > 2) {
            throw new IllegalArgumentException("Invalid range");
        }
        return new RangeF(
                parseFloat(parts[0]),
                parts.length == 2 ? parseFloat(parts[1]) : parseFloat(parts[0])
        );
    }

    private static float parseFloat(String str) {
        if (("-" + INFINITY).equalsIgnoreCase(str)) {
            return Float.NEGATIVE_INFINITY;
        }
        if (INFINITY.equalsIgnoreCase(str)) {
            return Float.POSITIVE_INFINITY;
        }
        return Float.parseFloat(str);
    }

    /**
     * Creates a RangeF object with the given minimum and no maximum.
     */
    public static @NonNull RangeF atLeast(float min) {
        return new RangeF(min, Float.POSITIVE_INFINITY);
    }

    /**
     * Creates a RangeF object with the given maximum and no minimum.
     */
    public static @NonNull RangeF atMost(float max) {
        return new RangeF(Float.NEGATIVE_INFINITY, max);
    }

}
