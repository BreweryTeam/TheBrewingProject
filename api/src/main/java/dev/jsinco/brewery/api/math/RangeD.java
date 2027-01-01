package dev.jsinco.brewery.api.math;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NonNull;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public record RangeD(double min, double max) {

    private static final String INFINITY = "INF";

    /**
     * @throws IllegalArgumentException min or max is NaN,
     *                                  {@code min <= max},
     *                                  or {@code min == max == +-INF}
     */
    public RangeD {
        Preconditions.checkArgument(!Double.isNaN(min), "Min must not be NaN");
        Preconditions.checkArgument(!Double.isNaN(max), "Max must not be NaN");
        Preconditions.checkArgument(!(min == max && Double.isInfinite(min)), "A range cannot contain only an infinite value");
        Preconditions.checkArgument(min <= max, "Expected min %s to be less than or equal to max %s", min, max);
    }

    public RangeD(double value) {
        this(value, value);
    }

    public boolean isWithin(double value) {
        return min <= value && value <= max;
    }

    public boolean isOutside(double value) {
        return !isWithin(value);
    }

    /**
     * Returns a random number between min and max
     */
    public double getRandom() {
        return getRandom(ThreadLocalRandom.current());
    }

    /**
     * Returns a random number between min and max
     */
    public double getRandom(Random random) {
        if (this.min() == this.max()) {
            return this.max();
        }
        return random.nextDouble(this.min(), this.max());
    }

    @Override
    public @NonNull String toString() {
        if (this.min() == this.max()) {
            return asString(this.min());
        }
        return asString(this.min()) + ";" + asString(this.max());
    }

    private static String asString(double value) {
        if (value == Double.NEGATIVE_INFINITY) {
            return "-" + INFINITY;
        } else if (value == Double.POSITIVE_INFINITY) {
            return INFINITY;
        } else {
            return String.valueOf(value);
        }
    }

    /**
     * <p>
     * Creates a RangeD object from a string, accepted formats are <code>&lt;min&gt;;&lt;max&gt;</code> or just <code>&lt;min_and_max&gt;</code>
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
    public static @NonNull RangeD fromString(@NonNull String str) {
        String[] parts = str.trim().split(";");
        if (parts.length > 2) {
            throw new IllegalArgumentException("Invalid range: too many separators (;)");
        }
        return new RangeD(
                parseDouble(parts[0]),
                parts.length == 2 ? parseDouble(parts[1]) : parseDouble(parts[0])
        );
    }

    private static double parseDouble(String str) {
        if (("-" + INFINITY).equalsIgnoreCase(str)) {
            return Double.NEGATIVE_INFINITY;
        }
        if (INFINITY.equalsIgnoreCase(str)) {
            return Double.POSITIVE_INFINITY;
        }
        return Double.parseDouble(str);
    }

    /**
     * Creates a RangeD object with the given minimum and no maximum.
     */
    public static @NonNull RangeD atLeast(double min) {
        return new RangeD(min, Double.POSITIVE_INFINITY);
    }

    /**
     * Creates a RangeD object with the given maximum and no minimum.
     */
    public static @NonNull RangeD atMost(double max) {
        return new RangeD(Double.NEGATIVE_INFINITY, max);
    }

}
