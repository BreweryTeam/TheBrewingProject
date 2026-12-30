package dev.jsinco.brewery.api.effect.attribute;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AttributeEffectInstanceTest {

    @Test
    void getters() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 2);
        assertEquals(1.0, effect.amount());
        assertEquals(2, effect.duration());
        assertNull(effect.hidden());
    }

    @Test
    void tick() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 2);
        AttributeEffectInstance expected = new AttributeEffectInstance(1.0, 1);
        assertEquals(expected, effect.tick());
    }

    @Test
    void tick_expire() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 1);
        assertNull(effect.tick());
    }

    @Test
    void tick_hidden() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 5,
                new AttributeEffectInstance(1.0, 10));
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 4,
                new AttributeEffectInstance(1.0, 9));
        assertEquals(expected, effect.tick());
    }

    @Test
    void tick_hiddenRecursive() {
        AttributeEffectInstance effect = new AttributeEffectInstance(3.0, 5,
                new AttributeEffectInstance(2.0, 10,
                        new AttributeEffectInstance(1.0, 15)));
        AttributeEffectInstance expected = new AttributeEffectInstance(3.0, 4,
                new AttributeEffectInstance(2.0, 9,
                        new AttributeEffectInstance(1.0, 14)));
        assertEquals(expected, effect.tick());
    }

    @Test
    void tick_hiddenExpire() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 1,
                new AttributeEffectInstance(1.0, 10));
        AttributeEffectInstance expected = new AttributeEffectInstance(1.0, 9);
        assertEquals(expected, effect.tick());
    }

    @Test
    void tick_hiddenExpireMultiple() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 1,
                new AttributeEffectInstance(1.0, 1));
        assertNull(effect.tick());
    }

    @Test
    void tick_hiddenExpireRecursive() {
        AttributeEffectInstance effect = new AttributeEffectInstance(3.0, 1,
                new AttributeEffectInstance(2.0, 10,
                        new AttributeEffectInstance(1.0, 15)));
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 9,
                new AttributeEffectInstance(1.0, 14));
        assertEquals(expected, effect.tick());
    }

    @Test
    void combine_higherAmount_higherDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 1);
        AttributeEffectInstance combined = effect.combine(2.0, 2);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 2);
        assertEquals(expected, combined);
    }

    @Test
    void combine_higherAmount_sameDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 1);
        AttributeEffectInstance combined = effect.combine(2.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 1);
        assertEquals(expected, combined);
    }

    @Test
    void combine_higherAmount_lowerDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 2);
        AttributeEffectInstance combined = effect.combine(2.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 1,
                new AttributeEffectInstance(1.0, 2));
        assertEquals(expected, combined);
    }

    @Test
    void combine_sameAmount_higherDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 1);
        AttributeEffectInstance combined = effect.combine(1.0, 2);
        AttributeEffectInstance expected = new AttributeEffectInstance(1.0, 2);
        assertEquals(expected, combined);
    }

    @Test
    void combine_sameAmount_sameDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 1);
        AttributeEffectInstance combined = effect.combine(1.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(1.0, 1);
        assertEquals(expected, combined);
    }

    @Test
    void combine_sameAmount_lowerDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(1.0, 2);
        AttributeEffectInstance combined = effect.combine(1.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(1.0, 2);
        assertEquals(expected, combined);
    }

    @Test
    void combine_lowerAmount_higherDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 1);
        AttributeEffectInstance combined = effect.combine(1.0, 2);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 1,
                new AttributeEffectInstance(1.0, 2));
        assertEquals(expected, combined);
    }

    @Test
    void combine_lowerAmount_sameDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 1);
        AttributeEffectInstance combined = effect.combine(1.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 1);
        assertEquals(expected, combined);
    }

    @Test
    void combine_lowerAmount_lowerDuration() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 2);
        AttributeEffectInstance combined = effect.combine(1.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 2);
        assertEquals(expected, combined);
    }

    @Test
    void combine_usesAbsoluteValue() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 1);
        AttributeEffectInstance combined = effect.combine(-3.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(-3.0, 1);
        assertEquals(expected, combined);
    }

    @Test
    void combine_usesAbsoluteValue_2() {
        AttributeEffectInstance effect = new AttributeEffectInstance(-3.0, 1);
        AttributeEffectInstance combined = effect.combine(2.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(-3.0, 1);
        assertEquals(expected, combined);
    }

    @Test
    void combine_prefersPositive() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 1);
        AttributeEffectInstance combined = effect.combine(-2.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 1);
        assertEquals(expected, combined);
    }

    @Test
    void combine_prefersPositive_2() {
        AttributeEffectInstance effect = new AttributeEffectInstance(-2.0, 1);
        AttributeEffectInstance combined = effect.combine(2.0, 1);
        AttributeEffectInstance expected = new AttributeEffectInstance(2.0, 1);
        assertEquals(expected, combined);
    }

    @Test
    void combine_recursiveEnd() {
        AttributeEffectInstance effect = new AttributeEffectInstance(3.0, 5,
                new AttributeEffectInstance(2.0, 10));
        AttributeEffectInstance combined = effect.combine(1.0, 15);
        AttributeEffectInstance expected = new AttributeEffectInstance(3.0, 5,
                new AttributeEffectInstance(2.0, 10,
                        new AttributeEffectInstance(1.0, 15)));
        assertEquals(expected, combined);
    }

    @Test
    void combine_recursiveMiddle() {
        AttributeEffectInstance effect = new AttributeEffectInstance(3.0, 5,
                new AttributeEffectInstance(1.0, 15));
        AttributeEffectInstance combined = effect.combine(2.0, 10);
        AttributeEffectInstance expected = new AttributeEffectInstance(3.0, 5,
                new AttributeEffectInstance(2.0, 10,
                        new AttributeEffectInstance(1.0, 15)));
        assertEquals(expected, combined);
    }

    @Test
    void combine_recursiveStart() {
        AttributeEffectInstance effect = new AttributeEffectInstance(2.0, 10,
                new AttributeEffectInstance(1.0, 15));
        AttributeEffectInstance combined = effect.combine(3.0, 5);
        AttributeEffectInstance expected = new AttributeEffectInstance(3.0, 5,
                new AttributeEffectInstance(2.0, 10,
                        new AttributeEffectInstance(1.0, 15)));
        assertEquals(expected, combined);
    }

}
