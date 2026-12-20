package com.tp.sonar;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculatriceTest {

    private final Calculatrice calc = new Calculatrice();

    @Test
    void testAdditionner() {
        assertEquals(15, calc.additionner(10, 5));
    }

    @Test
    void testMultiplier() {
        assertEquals(50, calc.multiplier(10, 5));
    }

    @Test
    void testDiviser() {
        assertEquals(2.0, calc.diviser(10, 5));
    }

    @Test
    void testDivisionParZero() {
        assertThrows(ArithmeticException.class, () -> calc.diviser(10, 0));
    }
}
