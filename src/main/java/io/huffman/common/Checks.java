package io.huffman.common;

import java.util.Objects;

public final class Checks {

    public static void require(boolean condition, String description) {
        Objects.requireNonNull(description, "Description cannot be null.");
        if (!condition) {
            throw new IllegalArgumentException(description);
        }
    }

    public static void requireLengthOf(String[] array, int expectedLength, String name) {
        Objects.requireNonNull(array, formatNullArray(name));
        requireExactLength(array.length, expectedLength, name);
    }

    public static void requireLengthOf(long[] array, int expectedLength, String name) {
        Objects.requireNonNull(array, formatNullArray(name));
        requireExactLength(array.length, expectedLength, name);
    }

    public static void requireLengthOf(byte[] array, int expectedLength, String name) {
        Objects.requireNonNull(array, formatNullArray(name));
        requireExactLength(array.length, expectedLength, name);
    }

    private static String formatNullArray(String name) {
        Objects.requireNonNull(name, "Name cannot be null.");
        return name + " cannot be null.";
    }

    private static void requireExactLength(int actualLength, int expectedLength, String name) {
        Objects.requireNonNull(name, "Name cannot be null.");
        require(actualLength == expectedLength, name + " array length must be " + expectedLength + " (got " + actualLength + ").");
    }

    private Checks() {
    }
}
