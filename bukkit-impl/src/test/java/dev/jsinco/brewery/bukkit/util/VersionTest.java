package dev.jsinco.brewery.bukkit.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionTest {

    @ParameterizedTest
    @MethodSource("validVersionArguments")
    void parse_valid(String input, Version expected) {
        Optional<Version> version = Version.parse(input);
        assertTrue(version.isPresent(), "Expected '" + input + "' to parse successfully");
        assertEquals(expected, version.get());
    }

    private static Stream<Arguments> validVersionArguments() {
        return Stream.of(
                Arguments.of("1.21.8-R0.1-SNAPSHOT", new Version(1, 21, 8)),
                Arguments.of("1.21.11-R0.1-SNAPSHOT", new Version(1, 21, 11)),
                Arguments.of("26.1.2.build.23-alpha", new Version(26, 1, 2)),
                Arguments.of("26.1.build.17-beta", new Version(26, 1, 0)),
                Arguments.of("1.21", new Version(1, 21, 0)),
                Arguments.of("0.0.0", new Version(0, 0, 0)),
                Arguments.of("99.99.99", new Version(99, 99, 99))
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abc", "", "1.", ".21.8", "-1.21.8", "v1.21.8", "SNAPSHOT"
    })
    void parse_invalid(String input) {
        Optional<Version> version = Version.parse(input);
        assertTrue(version.isEmpty(), () -> "Expected '" + input + "' to fail parsing, but parsed to '" + version.get() + "'");
    }

    @ParameterizedTest
    @MethodSource("versionComparisonArguments")
    void compare(Version a, Version b, int expected) {
        assertEquals(expected, a.compareTo(b));
    }

    private static Stream<Arguments> versionComparisonArguments() {
        return Stream.of(
                Arguments.of(new Version(0, 0, 0), new Version(0, 0, 0), 0),
                Arguments.of(new Version(0, 0, 1), new Version(0, 0, 0), 1),
                Arguments.of(new Version(0, 0, 0), new Version(0, 0, 1), -1),
                Arguments.of(new Version(0, 1, 0), new Version(0, 0, 0), 1),
                Arguments.of(new Version(0, 0, 0), new Version(0, 1, 0), -1),
                Arguments.of(new Version(1, 0, 0), new Version(0, 0, 0), 1),
                Arguments.of(new Version(0, 0, 0), new Version(1, 0, 0), -1),
                Arguments.of(new Version(1, 2, 3), new Version(1, 2, 3), 0),
                Arguments.of(new Version(1, 2, 3), new Version(1, 2, 4), -1),
                Arguments.of(new Version(1, 2, 4), new Version(1, 2, 3), 1),
                Arguments.of(new Version(1, 3, 0), new Version(1, 2, 0), 1),
                Arguments.of(new Version(1, 2, 0), new Version(1, 3, 0), -1),
                Arguments.of(new Version(2, 0, 0), new Version(1, 99, 99), 1),
                Arguments.of(new Version(1, 99, 99), new Version(2, 0, 0), -1)
        );
    }

    @Test
    void string() {
        assertEquals("1.2", new Version(1, 2, 0).toString());
        assertEquals("1.2.1", new Version(1, 2, 1).toString());
    }

}
