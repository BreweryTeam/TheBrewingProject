package dev.jsinco.brewery.api.math;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RangeDTest {

    @ParameterizedTest
    @MethodSource("validRanges")
    void validRangesAccepted(double min, double max) {
        assertDoesNotThrow(() -> new RangeD(min, max));
    }

    private static Stream<Arguments> validRanges() {
        return Stream.of(
                Arguments.of(1.0, 1.0),
                Arguments.of(1.0, 2.0),
                Arguments.of(-2.0, -1.0),
                Arguments.of(1.0, Double.POSITIVE_INFINITY),
                Arguments.of(Double.NEGATIVE_INFINITY, 1.0),
                Arguments.of(0.0, Double.POSITIVE_INFINITY),
                Arguments.of(Double.NEGATIVE_INFINITY, 0.0),
                Arguments.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRanges")
    void invalidRangesRejected(double min, double max) {
        assertThrows(IllegalArgumentException.class, () -> new RangeD(min, max));
    }

    private static Stream<Arguments> invalidRanges() {
        return Stream.of(
                Arguments.of(2.0, 1.0),
                Arguments.of(Double.NaN, 1.0),
                Arguments.of(1.0, Double.NaN),
                Arguments.of(Double.NaN, Double.NaN),
                Arguments.of(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY),
                Arguments.of(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY),
                Arguments.of(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY)
        );
    }

    @Test
    void accessorsPreserveBounds() {
        RangeD bounded = new RangeD(1.5, 2.5);
        assertEquals(1.5, bounded.min());
        assertEquals(2.5, bounded.max());

        RangeD minOnly = new RangeD(1.5, Double.POSITIVE_INFINITY);
        assertEquals(1.5, minOnly.min());
        assertEquals(Double.POSITIVE_INFINITY, minOnly.max());

        RangeD maxOnly = new RangeD(Double.NEGATIVE_INFINITY, 2.5);
        assertEquals(Double.NEGATIVE_INFINITY, maxOnly.min());
        assertEquals(2.5, maxOnly.max());
    }

    @ParameterizedTest
    @MethodSource("withinCases")
    void isWithin(RangeD range, double value, boolean expected) {
        assertEquals(expected, range.isWithin(value));
    }

    @ParameterizedTest
    @MethodSource("withinCases")
    void isOutsideIsNegationOfIsWithin(RangeD range, double value, boolean expectedWithin) {
        assertEquals(!expectedWithin, range.isOutside(value));
        assertEquals(!range.isWithin(value), range.isOutside(value));
    }

    private static Stream<Arguments> withinCases() {
        RangeD bounded = new RangeD(1.0, 3.0);
        RangeD minOnly = new RangeD(1.0, Double.POSITIVE_INFINITY);
        RangeD maxOnly = new RangeD(Double.NEGATIVE_INFINITY, 3.0);
        RangeD equal = new RangeD(2.0);
        RangeD negative = new RangeD(-5.0, -1.0);
        RangeD infinite = new RangeD(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        return Stream.of(
                Arguments.of(bounded, 0.999, false),
                Arguments.of(bounded, 1.0, true),
                Arguments.of(bounded, 2.0, true),
                Arguments.of(bounded, 3.0, true),
                Arguments.of(bounded, 3.001, false),
                Arguments.of(bounded, Double.NEGATIVE_INFINITY, false),
                Arguments.of(bounded, Double.POSITIVE_INFINITY, false),
                Arguments.of(bounded, Double.NaN, false),
                Arguments.of(minOnly, 0.999, false),
                Arguments.of(minOnly, 1.0, true),
                Arguments.of(minOnly, 1.001, true),
                Arguments.of(minOnly, Double.MAX_VALUE, true),
                Arguments.of(minOnly, Double.POSITIVE_INFINITY, true),
                Arguments.of(minOnly, Double.NaN, false),
                Arguments.of(maxOnly, -1.001, true),
                Arguments.of(maxOnly, 0.0, true),
                Arguments.of(maxOnly, 2.999, true),
                Arguments.of(maxOnly, -Double.MAX_VALUE, true),
                Arguments.of(maxOnly, Double.NEGATIVE_INFINITY, true),
                Arguments.of(maxOnly, 3.0, true),
                Arguments.of(maxOnly, 3.001, false),
                Arguments.of(maxOnly, Double.NaN, false),
                Arguments.of(equal, 1.999, false),
                Arguments.of(equal, 2.0, true),
                Arguments.of(equal, 2.001, false),
                Arguments.of(negative, -5.001, false),
                Arguments.of(negative, -5.0, true),
                Arguments.of(negative, -3.0, true),
                Arguments.of(negative, -1.0, true),
                Arguments.of(negative, -0.999, false),
                Arguments.of(infinite, 0.0, true),
                Arguments.of(infinite, Double.NEGATIVE_INFINITY, true),
                Arguments.of(infinite, Double.POSITIVE_INFINITY, true),
                Arguments.of(infinite, Double.NaN, false)
        );
    }

    @ParameterizedTest
    @MethodSource("toStringCases")
    void toStringFormatsBounds(RangeD range, String expected) {
        assertEquals(expected, range.toString());
    }

    private static Stream<Arguments> toStringCases() {
        return Stream.of(
                Arguments.of(new RangeD(1.0, 2.0), "1.0;2.0"),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, 2.0), "-INF;2.0"),
                Arguments.of(new RangeD(1.0, Double.POSITIVE_INFINITY), "1.0;INF"),
                Arguments.of(new RangeD(-3.5, 6.1), "-3.5;6.1"),
                Arguments.of(new RangeD(0.0), "0.0"),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, 0.0), "-INF;0.0"),
                Arguments.of(new RangeD(0.0, Double.POSITIVE_INFINITY), "0.0;INF"),
                Arguments.of(new RangeD(2.0), "2.0"),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY), "-INF;INF"),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, 1.0), "-INF;1.0")
        );
    }

    @ParameterizedTest
    @MethodSource("fromStringCases")
    void fromString(String input, RangeD expected) {
        assertEquals(expected, RangeD.fromString(input));
    }

    private static Stream<Arguments> fromStringCases() {
        return Stream.of(
                Arguments.of("1.0;2.0", new RangeD(1.0, 2.0)),
                Arguments.of("-3.5;6.1", new RangeD(-3.5, 6.1)),
                Arguments.of("-INF;2.0", new RangeD(Double.NEGATIVE_INFINITY, 2.0)),
                Arguments.of("1.0;INF", new RangeD(1.0, Double.POSITIVE_INFINITY)),
                Arguments.of("-inf;2.0", new RangeD(Double.NEGATIVE_INFINITY, 2.0)),
                Arguments.of("1.0;inf", new RangeD(1.0, Double.POSITIVE_INFINITY)),
                Arguments.of("-Inf;2.0", new RangeD(Double.NEGATIVE_INFINITY, 2.0)),
                Arguments.of("1.0;Inf", new RangeD(1.0, Double.POSITIVE_INFINITY)),
                Arguments.of("-iNf;2.0", new RangeD(Double.NEGATIVE_INFINITY, 2.0)),
                Arguments.of("1.0;iNf", new RangeD(1.0, Double.POSITIVE_INFINITY)),
                Arguments.of("-INF;INF", new RangeD(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)),
                Arguments.of("2.0;2.0", new RangeD(2.0)),
                Arguments.of("0;0", new RangeD(0.0)),
                Arguments.of("0.0;INF", new RangeD(0.0, Double.POSITIVE_INFINITY)),
                Arguments.of("-INF;0.0", new RangeD(Double.NEGATIVE_INFINITY, 0.0)),
                Arguments.of("1e3;2e3", new RangeD(1000.0, 2000.0)),
                Arguments.of("-Infinity;Infinity", new RangeD(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)),
                Arguments.of("-Infinity;2.0", new RangeD(Double.NEGATIVE_INFINITY, 2.0)),
                Arguments.of("1.0;Infinity", new RangeD(1.0, Double.POSITIVE_INFINITY)),
                Arguments.of(" 1.0;2.0 ", new RangeD(1.0, 2.0)),
                Arguments.of("1.0 ; 2.0", new RangeD(1.0, 2.0)),
                Arguments.of("1.0", new RangeD(1.0)),
                Arguments.of("-3.5", new RangeD(-3.5)),
                Arguments.of("0", new RangeD(0.0)),
                Arguments.of(" 1.0 ", new RangeD(1.0)),
                Arguments.of("1e3", new RangeD(1000.0))
        );
    }

    @ParameterizedTest
    @MethodSource("invalidFromStringCases")
    void invalidFromString(String input) {
        assertThrows(Exception.class, () -> RangeD.fromString(input));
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
    void toStringRoundTripsThroughFromString(RangeD range) {
        assertEquals(range, RangeD.fromString(range.toString()));
    }

    private static Stream<Arguments> roundTripRanges() {
        return Stream.of(
                Arguments.of(new RangeD(1.0, 2.0)),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, 2.0)),
                Arguments.of(new RangeD(1.0, Double.POSITIVE_INFINITY)),
                Arguments.of(new RangeD(-3.5, 6.1)),
                Arguments.of(new RangeD(0.0)),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, 0.0)),
                Arguments.of(new RangeD(0.0, Double.POSITIVE_INFINITY)),
                Arguments.of(new RangeD(2.0)),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)),
                Arguments.of(new RangeD(Double.NEGATIVE_INFINITY, 1.0)),
                Arguments.of(new RangeD(-0.001, 0.001))
        );
    }

    @ParameterizedTest
    @MethodSource("canonicalStringCases")
    void canonicalStringsRoundTripThroughToString(String input) {
        assertEquals(input, RangeD.fromString(input).toString());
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
    void atLeastCreatesRangeFromMin(double min) {
        RangeD range = RangeD.atLeast(min);
        assertEquals(min, range.min());
        assertEquals(Double.POSITIVE_INFINITY, range.max());
    }

    private static Stream<Arguments> atLeastCases() {
        return Stream.of(
                Arguments.of(1.5),
                Arguments.of(0.0),
                Arguments.of(-5.0),
                Arguments.of(Double.NEGATIVE_INFINITY)
        );
    }

    @ParameterizedTest
    @MethodSource("atLeastWithinCases")
    void atLeastRangeIsWithin(double min, double value, boolean expectedWithin) {
        RangeD range = RangeD.atLeast(min);
        assertEquals(expectedWithin, range.isWithin(value));
    }

    private static Stream<Arguments> atLeastWithinCases() {
        return Stream.of(
                Arguments.of(1.5, 1.5, true),
                Arguments.of(1.5, 1.4, false),
                Arguments.of(1.5, 100.0, true),
                Arguments.of(1.5, Double.POSITIVE_INFINITY, true),
                Arguments.of(1.5, Double.NEGATIVE_INFINITY, false),
                Arguments.of(1.5, Double.NaN, false),
                Arguments.of(-5.0, -5.0, true),
                Arguments.of(-5.0, -5.5, false),
                Arguments.of(-5.0, 0.0, true),
                Arguments.of(Double.NEGATIVE_INFINITY, 1.0, true),
                Arguments.of(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, true)
        );
    }

    @Test
    void atLeastRejectsNaN() {
        assertThrows(IllegalArgumentException.class, () -> RangeD.atLeast(Double.NaN));
    }

    @ParameterizedTest
    @MethodSource("atMostCases")
    void atMostCreatesRangeToMax(double max) {
        RangeD range = RangeD.atMost(max);
        assertEquals(Double.NEGATIVE_INFINITY, range.min());
        assertEquals(max, range.max());
    }

    private static Stream<Arguments> atMostCases() {
        return Stream.of(
                Arguments.of(2.5),
                Arguments.of(0.0),
                Arguments.of(-1.0),
                Arguments.of(Double.POSITIVE_INFINITY)
        );
    }

    @ParameterizedTest
    @MethodSource("atMostWithinCases")
    void atMostRangeIsWithin(double max, double value, boolean expectedWithin) {
        RangeD range = RangeD.atMost(max);
        assertEquals(expectedWithin, range.isWithin(value));
    }

    private static Stream<Arguments> atMostWithinCases() {
        return Stream.of(
                Arguments.of(3.0, 3.0, true),
                Arguments.of(3.0, 3.1, false),
                Arguments.of(3.0, 0.0, true),
                Arguments.of(3.0, Double.NEGATIVE_INFINITY, true),
                Arguments.of(3.0, Double.POSITIVE_INFINITY, false),
                Arguments.of(3.0, Double.NaN, false),
                Arguments.of(-1.0, -1.0, true),
                Arguments.of(-1.0, -1.5, true),
                Arguments.of(-1.0, -0.5, false),
                Arguments.of(Double.POSITIVE_INFINITY, 1000.0, true)
        );
    }

    @Test
    void atMostRejectsNaN() {
        assertThrows(IllegalArgumentException.class, () -> RangeD.atMost(Double.NaN));
    }

}
