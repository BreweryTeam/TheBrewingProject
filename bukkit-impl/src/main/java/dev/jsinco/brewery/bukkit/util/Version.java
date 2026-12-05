package dev.jsinco.brewery.bukkit.util;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NonNull;

import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A {@code major.minor.patch} version.
 */
public record Version(int major, int minor, int patch) implements Comparable<Version> {

    public static final Version V1_21_11 = new Version(1, 21, 11);
    public static final Version V26_4 = new Version(26, 4);

    private static final Pattern VERSION_PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?");
    private static final Comparator<Version> COMPARATOR = Comparator
            .comparingInt((Version v) -> v.major)
            .thenComparingInt(v -> v.minor)
            .thenComparingInt(v -> v.patch);

    /**
     * @throws IllegalArgumentException if major or minor is negative
     */
    public Version(int major, int minor) {
        this(major, minor, 0);
    }

    /**
     * @throws IllegalArgumentException if major, minor, or patch is negative
     */
    public Version {
        Preconditions.checkArgument(major >= 0, "Major version must be >= 0 but was %d", major);
        Preconditions.checkArgument(minor >= 0, "Minor version must be >= 0 but was %d", minor);
        Preconditions.checkArgument(patch >= 0, "Patch version must be >= 0 but was %d", patch);
    }

    /**
     * Parses a {@code <major>.<minor>[.<patch>]} version from a string.
     * The version must start at the beginning of the string. Any characters after the version are ignored.
     */
    public static Optional<Version> parse(@NonNull String str) {
        Matcher matcher = VERSION_PATTERN.matcher(str);
        if (!matcher.find()) {
            return Optional.empty();
        }
        int major = Integer.parseInt(matcher.group(1));
        int minor = Integer.parseInt(matcher.group(2));
        int patch = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;
        return Optional.of(new Version(major, minor, patch));
    }

    public boolean isAtLeast(@NonNull Version version) {
        return this.compareTo(version) >= 0;
    }

    @Override
    public int compareTo(@NonNull Version other) {
        return COMPARATOR.compare(this, other);
    }

    @Override
    public @NonNull String toString() {
        return patch == 0 ?  major + "." + minor : major + "." + minor + "." + patch;
    }

}
