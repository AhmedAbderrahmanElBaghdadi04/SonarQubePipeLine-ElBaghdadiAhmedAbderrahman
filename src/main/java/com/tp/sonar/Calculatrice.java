package com.tp.sonar;

/**
 * Partie saine du projet, couverte par les tests unitaires.
 */
public class Calculatrice {

    public int additionner(int a, int b) {
        return a + b;
    }

    public int multiplier(int a, int b) {
        return a * b;
    }

    public double diviser(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Division par zéro impossible");
        }
        return (double) a / b;
    }
}
