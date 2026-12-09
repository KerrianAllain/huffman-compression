package io.huffman.common;

import java.util.Objects;

public final class Checks {

    private static final int EXTENDED_ASCII_SIZE = 256;

    public static void require(boolean condition, String description) {
        Objects.requireNonNull(description, "Description cannot be null.");
        if (!condition) {
            throw new IllegalArgumentException(description);
        }
    }

    public static void requireLength256(String[] array, String name) {
        Objects.requireNonNull(array, formatNullArray(name));
        requireExactLength(array.length, EXTENDED_ASCII_SIZE, name);
    }

    public static void requireLength256(long[] array, String name) {
        Objects.requireNonNull(array, formatNullArray(name));
        requireExactLength(array.length, EXTENDED_ASCII_SIZE, name);
    }

    public static void requireLength256(byte[] array, String name) {
        Objects.requireNonNull(array, formatNullArray(name));
        requireExactLength(array.length, EXTENDED_ASCII_SIZE, name);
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
