package io.huffman.common;

import java.util.Objects;

public final class Checks {

    public static void require(boolean condition, String description) {
        Objects.requireNonNull(description, "Description cannot be null.");
        if (!condition) {
            throw new IllegalArgumentException(description);
        }
    }

    public static void requireEnoughBytesRemaining(
            int remaining, int required, String description) {
        require(remaining - required >= 0, "Not enough bytes to read " + description + " from.");
    }

    public static void requireNodeOffered(boolean offered) {
        require(offered, "Queue could not be offered a node.");
    }

    public static void requireValidArraySize(int size, String description) {
        require(size == 256, description + " array length must be 256.");
    }

    public static long requireValidFrequency(long frequency) {
        require(frequency >= 0, "Frequency cannot be negative.");
        return frequency;
    }

    public static int requireValidSymbol(int symbol) {
        require(0 <= symbol && symbol <= 255, "Symbol must be within 0..255.");
        return symbol;
    }

    private Checks() {}
}
