package dev.jsinco.brewery.api.math;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RangeFTest {

    @ParameterizedTest
    @MethodSource("validRanges")
    void validRangesAccepted(float min, float max) {
        assertDoesNotThrow(() -> new RangeF(min, max));
    }

    private static Stream<Arguments> validRanges() {
        return Stream.of(
                Arguments.of(1.0f, 1.0f),
                Arguments.of(1.0f, 2.0f),
                Arguments.of(-2.0f, -1.0f),
                Arguments.of(1.0f, Float.POSITIVE_INFINITY),
                Arguments.of(Float.NEGATIVE_INFINITY, 1.0f),
                Arguments.of(0.0f, Float.POSITIVE_INFINITY),
                Arguments.of(Float.NEGATIVE_INFINITY, 0.0f),
                Arguments.of(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRanges")
    void invalidRangesRejected(float min, float max) {
        assertThrows(IllegalArgumentException.class, () -> new RangeF(min, max));
    }

    private static Stream<Arguments> invalidRanges() {
        return Stream.of(
                Arguments.of(2.0f, 1.0f),
                Arguments.of(Float.NaN, 1.0f),
                Arguments.of(1.0f, Float.NaN),
                Arguments.of(Float.NaN, Float.NaN),
                Arguments.of(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY),
                Arguments.of(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY),
                Arguments.of(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        );
    }

    @Test
    void accessorsPreserveBounds() {
        RangeF bounded = new RangeF(1.5f, 2.5f);
        assertEquals(1.5f, bounded.min());
        assertEquals(2.5f, bounded.max());

        RangeF minOnly = new RangeF(1.5f, Float.POSITIVE_INFINITY);
        assertEquals(1.5f, minOnly.min());
        assertEquals(Float.POSITIVE_INFINITY, minOnly.max());

        RangeF maxOnly = new RangeF(Float.NEGATIVE_INFINITY, 2.5f);
        assertEquals(Float.NEGATIVE_INFINITY, maxOnly.min());
        assertEquals(2.5f, maxOnly.max());
    }

    @ParameterizedTest
    @MethodSource("withinCases")
    void isWithin(RangeF range, float value, boolean expected) {
        assertEquals(expected, range.isWithin(value));
    }

    @ParameterizedTest
    @MethodSource("withinCases")
    void isOutsideIsNegationOfIsWithin(RangeF range, float value, boolean expectedWithin) {
        assertEquals(!expectedWithin, range.isOutside(value));
        assertEquals(!range.isWithin(value), range.isOutside(value));
    }

    private static Stream<Arguments> withinCases() {
        RangeF bounded = new RangeF(1.0f, 3.0f);
        RangeF minOnly = new RangeF(1.0f, Float.POSITIVE_INFINITY);
        RangeF maxOnly = new RangeF(Float.NEGATIVE_INFINITY, 3.0f);
        RangeF equal = new RangeF(2.0f);
        RangeF negative = new RangeF(-5.0f, -1.0f);
        RangeF infinite = new RangeF(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY);
        return Stream.of(
                Arguments.of(bounded, 0.999f, false),
                Arguments.of(bounded, 1.0f, true),
                Arguments.of(bounded, 2.0f, true),
                Arguments.of(bounded, 3.0f, true),
                Arguments.of(bounded, 3.001f, false),
                Arguments.of(bounded, Float.NEGATIVE_INFINITY, false),
                Arguments.of(bounded, Float.POSITIVE_INFINITY, false),
                Arguments.of(bounded, Float.NaN, false),
                Arguments.of(minOnly, 0.999f, false),
                Arguments.of(minOnly, 1.0f, true),
                Arguments.of(minOnly, 1.001f, true),
                Arguments.of(minOnly, Float.MAX_VALUE, true),
                Arguments.of(minOnly, Float.POSITIVE_INFINITY, true),
                Arguments.of(minOnly, Float.NaN, false),
                Arguments.of(maxOnly, -1.001f, true),
                Arguments.of(maxOnly, 0.0f, true),
                Arguments.of(maxOnly, 2.999f, true),
                Arguments.of(maxOnly, -Float.MAX_VALUE, true),
                Arguments.of(maxOnly, Float.NEGATIVE_INFINITY, true),
                Arguments.of(maxOnly, 3.0f, true),
                Arguments.of(maxOnly, 3.001f, false),
                Arguments.of(maxOnly, Float.NaN, false),
                Arguments.of(equal, 1.999f, false),
                Arguments.of(equal, 2.0f, true),
                Arguments.of(equal, 2.001f, false),
                Arguments.of(negative, -5.001f, false),
                Arguments.of(negative, -5.0f, true),
                Arguments.of(negative, -3.0f, true),
                Arguments.of(negative, -1.0f, true),
                Arguments.of(negative, -0.999f, false),
                Arguments.of(infinite, 0.0f, true),
                Arguments.of(infinite, Float.NEGATIVE_INFINITY, true),
                Arguments.of(infinite, Float.POSITIVE_INFINITY, true),
                Arguments.of(infinite, Float.NaN, false)
        );
    }

    @ParameterizedTest
    @MethodSource("toStringCases")
    void toStringFormatsBounds(RangeF range, String expected) {
        assertEquals(expected, range.toString());
    }

    private static Stream<Arguments> toStringCases() {
        return Stream.of(
                Arguments.of(new RangeF(1.0f, 2.0f), "1.0;2.0"),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, 2.0f), "-INF;2.0"),
                Arguments.of(new RangeF(1.0f, Float.POSITIVE_INFINITY), "1.0;INF"),
                Arguments.of(new RangeF(-3.5f, 6.1f), "-3.5;6.1"),
                Arguments.of(new RangeF(0.0f), "0.0"),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, 0.0f), "-INF;0.0"),
                Arguments.of(new RangeF(0.0f, Float.POSITIVE_INFINITY), "0.0;INF"),
                Arguments.of(new RangeF(2.0f), "2.0"),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY), "-INF;INF"),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, 1.0f), "-INF;1.0")
        );
    }

    @ParameterizedTest
    @MethodSource("fromStringCases")
    void fromString(String input, RangeF expected) {
        assertEquals(expected, RangeF.fromString(input));
    }

    private static Stream<Arguments> fromStringCases() {
        return Stream.of(
                Arguments.of("1.0;2.0", new RangeF(1.0f, 2.0f)),
                Arguments.of("-3.5;6.1", new RangeF(-3.5f, 6.1f)),
                Arguments.of("-INF;2.0", new RangeF(Float.NEGATIVE_INFINITY, 2.0f)),
                Arguments.of("1.0;INF", new RangeF(1.0f, Float.POSITIVE_INFINITY)),
                Arguments.of("-inf;2.0", new RangeF(Float.NEGATIVE_INFINITY, 2.0f)),
                Arguments.of("1.0;inf", new RangeF(1.0f, Float.POSITIVE_INFINITY)),
                Arguments.of("-Inf;2.0", new RangeF(Float.NEGATIVE_INFINITY, 2.0f)),
                Arguments.of("1.0;Inf", new RangeF(1.0f, Float.POSITIVE_INFINITY)),
                Arguments.of("-iNf;2.0", new RangeF(Float.NEGATIVE_INFINITY, 2.0f)),
                Arguments.of("1.0;iNf", new RangeF(1.0f, Float.POSITIVE_INFINITY)),
                Arguments.of("-INF;INF", new RangeF(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)),
                Arguments.of("2.0;2.0", new RangeF(2.0f)),
                Arguments.of("0;0", new RangeF(0.0f)),
                Arguments.of("0.0;INF", new RangeF(0.0f, Float.POSITIVE_INFINITY)),
                Arguments.of("-INF;0.0", new RangeF(Float.NEGATIVE_INFINITY, 0.0f)),
                Arguments.of("1e3;2e3", new RangeF(1000.0f, 2000.0f)),
                Arguments.of("-Infinity;Infinity", new RangeF(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)),
                Arguments.of("-Infinity;2.0", new RangeF(Float.NEGATIVE_INFINITY, 2.0f)),
                Arguments.of("1.0;Infinity", new RangeF(1.0f, Float.POSITIVE_INFINITY)),
                Arguments.of(" 1.0;2.0 ", new RangeF(1.0f, 2.0f)),
                Arguments.of("1.0 ; 2.0", new RangeF(1.0f, 2.0f)),
                Arguments.of("1.0", new RangeF(1.0f)),
                Arguments.of("-3.5", new RangeF(-3.5f)),
                Arguments.of("0", new RangeF(0.0f)),
                Arguments.of(" 1.0 ", new RangeF(1.0f)),
                Arguments.of("1e3", new RangeF(1000.0f))
        );
    }

    @ParameterizedTest
    @MethodSource("invalidFromStringCases")
    void invalidFromString(String input) {
        assertThrows(Exception.class, () -> RangeF.fromString(input));
    }

    private static Stream<Arguments> invalidFromStringCases() {
        return Stream.of(
                "1.0;2.0;3.0",
                "1.0;;2.0",
                ";2.0;3.0",
                "5.0;1.0",
                "0.0;-1.0",
                "INF;2.0",
                "1.0;-INF",
                "NaN;2.0",
                "1.0;NaN",
                "NaN",
                "abc;2.0",
                "1.0;xyz",
                ";2.0",
                "1.0;2.0x",
                "abc",
                "",
                null
        ).map(Arguments::of);
    }

    @ParameterizedTest
    @MethodSource("roundTripRanges")
    void toStringRoundTripsThroughFromString(RangeF range) {
        assertEquals(range, RangeF.fromString(range.toString()));
    }

    private static Stream<Arguments> roundTripRanges() {
        return Stream.of(
                Arguments.of(new RangeF(1.0f, 2.0f)),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, 2.0f)),
                Arguments.of(new RangeF(1.0f, Float.POSITIVE_INFINITY)),
                Arguments.of(new RangeF(-3.5f, 6.1f)),
                Arguments.of(new RangeF(0.0f)),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, 0.0f)),
                Arguments.of(new RangeF(0.0f, Float.POSITIVE_INFINITY)),
                Arguments.of(new RangeF(2.0f)),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)),
                Arguments.of(new RangeF(Float.NEGATIVE_INFINITY, 1.0f)),
                Arguments.of(new RangeF(-0.001f, 0.001f))
        );
    }

    @ParameterizedTest
    @MethodSource("canonicalStringCases")
    void canonicalStringsRoundTripThroughToString(String input) {
        assertEquals(input, RangeF.fromString(input).toString());
    }

    private static Stream<Arguments> canonicalStringCases() {
        return Stream.of(
                "1.0;2.0",
                "-INF;2.0",
                "1.0;INF",
                "-3.5;6.1",
                "0.0",
                "-INF;0.0",
                "0.0;INF",
                "-INF;INF"
        ).map(Arguments::of);
    }

    @ParameterizedTest
    @MethodSource("atLeastCases")
    void atLeastCreatesRangeFromMin(float min) {
        RangeF range = RangeF.atLeast(min);
        assertEquals(min, range.min());
        assertEquals(Float.POSITIVE_INFINITY, range.max());
    }

    private static Stream<Arguments> atLeastCases() {
        return Stream.of(
                Arguments.of(1.5f),
                Arguments.of(0.0f),
                Arguments.of(-5.0f),
                Arguments.of(Float.NEGATIVE_INFINITY)
        );
    }

    @ParameterizedTest
    @MethodSource("atLeastWithinCases")
    void atLeastRangeIsWithin(float min, float value, boolean expectedWithin) {
        RangeF range = RangeF.atLeast(min);
        assertEquals(expectedWithin, range.isWithin(value));
    }

    private static Stream<Arguments> atLeastWithinCases() {
        return Stream.of(
                Arguments.of(1.5f, 1.5f, true),
                Arguments.of(1.5f, 1.4f, false),
                Arguments.of(1.5f, 100.0f, true),
                Arguments.of(1.5f, Float.POSITIVE_INFINITY, true),
                Arguments.of(1.5f, Float.NEGATIVE_INFINITY, false),
                Arguments.of(1.5f, Float.NaN, false),
                Arguments.of(-5.0f, -5.0f, true),
                Arguments.of(-5.0f, -5.5f, false),
                Arguments.of(-5.0f, 0.0f, true),
                Arguments.of(Float.NEGATIVE_INFINITY, 1.0f, true),
                Arguments.of(Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, true)
        );
    }

    @Test
    void atLeastRejectsNaN() {
        assertThrows(IllegalArgumentException.class, () -> RangeF.atLeast(Float.NaN));
    }

    @ParameterizedTest
    @MethodSource("atMostCases")
    void atMostCreatesRangeToMax(float max) {
        RangeF range = RangeF.atMost(max);
        assertEquals(Float.NEGATIVE_INFINITY, range.min());
        assertEquals(max, range.max());
    }

    private static Stream<Arguments> atMostCases() {
        return Stream.of(
                Arguments.of(2.5f),
                Arguments.of(0.0f),
                Arguments.of(-1.0f),
                Arguments.of(Float.POSITIVE_INFINITY)
        );
    }

    @ParameterizedTest
    @MethodSource("atMostWithinCases")
    void atMostRangeIsWithin(float max, float value, boolean expectedWithin) {
        RangeF range = RangeF.atMost(max);
        assertEquals(expectedWithin, range.isWithin(value));
    }

    private static Stream<Arguments> atMostWithinCases() {
        return Stream.of(
                Arguments.of(3.0f, 3.0f, true),
                Arguments.of(3.0f, 3.1f, false),
                Arguments.of(3.0f, 0.0f, true),
                Arguments.of(3.0f, Float.NEGATIVE_INFINITY, true),
                Arguments.of(3.0f, Float.POSITIVE_INFINITY, false),
                Arguments.of(3.0f, Float.NaN, false),
                Arguments.of(-1.0f, -1.0f, true),
                Arguments.of(-1.0f, -1.5f, true),
                Arguments.of(-1.0f, -0.5f, false),
                Arguments.of(Float.POSITIVE_INFINITY, 1000.0f, true)
        );
    }

    @Test
    void atMostRejectsNaN() {
        assertThrows(IllegalArgumentException.class, () -> RangeF.atMost(Float.NaN));
    }

}
