package io.huffman.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Checks")
class ChecksTest {

    @Test
    @DisplayName("Should accept a valid condition")
    void requireShouldAcceptValidCondition() {
        assertDoesNotThrow(() -> Checks.require(true, "Invalid condition."));
    }

    @Test
    @DisplayName("Should reject an invalid condition")
    void requireShouldRejectInvalidCondition() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.require(false, "Invalid condition.")
        );
        assertEquals("Invalid condition.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null string arrays")
    void requireLengthOfShouldRejectNullStringArray() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Checks.requireLengthOf((String[]) null, 256, "Codes")
        );
        assertEquals("Codes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject string arrays with an invalid length")
    void requireLengthOfShouldRejectInvalidStringArrayLength() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireLengthOf(new String[255], 256, "Codes")
        );
        assertEquals("Codes array length must be 256 (got 255).", exception.getMessage());
    }

    @Test
    @DisplayName("Should accept string arrays with the expected length")
    void requireLengthOfShouldAcceptValidStringArrayLength() {
        assertDoesNotThrow(() -> Checks.requireLengthOf(new String[256], 256, "Codes"));
    }

    @Test
    @DisplayName("Should reject null long arrays")
    void requireLengthOfShouldRejectNullLongArray() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Checks.requireLengthOf((long[]) null, 256, "Frequencies")
        );
        assertEquals("Frequencies cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject long arrays with an invalid length")
    void requireLengthOfShouldRejectInvalidLongArrayLength() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireLengthOf(new long[255], 256, "Frequencies")
        );
        assertEquals("Frequencies array length must be 256 (got 255).", exception.getMessage());
    }

    @Test
    @DisplayName("Should accept long arrays with the expected length")
    void requireLengthOfShouldAcceptValidLongArrayLength() {
        assertDoesNotThrow(() -> Checks.requireLengthOf(new long[256], 256, "Frequencies"));
    }

    @Test
    @DisplayName("Should reject null byte arrays")
    void requireLengthOfShouldRejectNullByteArray() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Checks.requireLengthOf((byte[]) null, 256, "Bytes")
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject byte arrays with an invalid length")
    void requireLengthOfShouldRejectInvalidByteArrayLength() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.requireLengthOf(new byte[255], 256, "Bytes")
        );
        assertEquals("Bytes array length must be 256 (got 255).", exception.getMessage());
    }

    @Test
    @DisplayName("Should accept byte arrays with the expected length")
    void requireLengthOfShouldAcceptValidByteArrayLength() {
        assertDoesNotThrow(() -> Checks.requireLengthOf(new byte[256], 256, "Bytes"));
    }
}
