package dev.jsinco.brewery.api.math;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RangeITest {

    @ParameterizedTest
    @MethodSource("validRanges")
    void validRangesAccepted(int min, int max) {
        assertDoesNotThrow(() -> new RangeI(min, max));
    }

    private static Stream<Arguments> validRanges() {
        return Stream.of(
                Arguments.of(1, 1),
                Arguments.of(1, 2),
                Arguments.of(-2, -1),
                Arguments.of(0, 0)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRanges")
    void invalidRangesRejected(int min, int max) {
        assertThrows(IllegalArgumentException.class, () -> new RangeI(min, max));
    }

    private static Stream<Arguments> invalidRanges() {
        return Stream.of(
                Arguments.of(2, 1)
        );
    }

    @Test
    void isWithinChecksBounds() {
        RangeI range = new RangeI(1, 5);
        assertTrue(range.isWithin(1));
        assertTrue(range.isWithin(3));
        assertTrue(range.isWithin(5));
        assertFalse(range.isWithin(0));
        assertFalse(range.isWithin(6));
        assertFalse(range.isWithin(-1));
    }

    @Test
    void isOutsideIsNegationOfIsWithin() {
        RangeI range = new RangeI(1, 5);
        assertEquals(!range.isWithin(3), range.isOutside(3));
    }

    @Test
    void getRandomScalarAlwaysReturnsMinAndMax() {
        assertEquals(3, new RangeI(3).getRandom());
    }

    @Test
    void getRandomBoundedReturnsValuesWithinRange() {
        RangeI range = new RangeI(1, 5);
        for (int i = 0; i < 100; i++) {
            int value = range.getRandom();
            assertTrue(range.isWithin(value));
        }
    }

    @Test
    void toStringFormatsBounds() {
        assertEquals("1;5", new RangeI(1, 5).toString());
        assertEquals("3", new RangeI(3).toString());
    }

    @Test
    void fromStringParsesRange() {
        assertEquals(new RangeI(1, 5), RangeI.fromString("1;5"));
        assertEquals(new RangeI(3), RangeI.fromString("3"));
    }

    @Test
    void fromStringInvalidThrows() {
        assertThrows(Exception.class, () -> RangeI.fromString("a;b"));
        assertThrows(Exception.class, () -> RangeI.fromString("5;1"));
    }
}
