package io.huffman.common;

import java.util.Objects;

public final class Checks {

    public static void require(boolean condition, String description) {
        Objects.requireNonNull(description, "Description cannot be null.");
        if (!condition) {
            throw new IllegalArgumentException(description);
        }
    }

    public static long requireValidFrequency(long frequency) {
        require(frequency >= 0, "Frequency cannot be negative.");
        return frequency;
    }

    public static void requireValidFrequenciesArray(long[] frequencies) {
        require(frequencies.length == 256, "Frequencies array length must be 256.");
    }

    public static int requireValidSymbol(int symbol) {
        require(0 <= symbol && symbol <= 255, "Symbol must be within 0..255.");
        return symbol;
    }

    private Checks() {}
}
