package io.huffman.algorithm;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HuffmanFrequencyCounterTest {

    @Test
    @DisplayName("Should reject null bytes")
    void countShouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanFrequencyCounter.count(null)
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should count an empty byte array")
    void countShouldCountEmptyBytes() {
        assertArrayEquals(new long[256], HuffmanFrequencyCounter.count(new byte[0]));
    }

    @Test
    @DisplayName("Should count byte frequencies")
    void countShouldCountFrequencies() {
        byte[] bytes = {0, 1, 1, 127, (byte) 128, (byte) 255, (byte) 255};

        long[] expected = new long[256];
        expected[0] = 1;
        expected[1] = 2;
        expected[127] = 1;
        expected[128] = 1;
        expected[255] = 2;

        assertArrayEquals(expected, HuffmanFrequencyCounter.count(bytes));
    }

    @Test
    @DisplayName("Should count every possible byte value")
    void countShouldCountAllByteValues() {
        byte[] bytes = new byte[256];
        long[] expected = new long[256];

        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
            expected[i] = 1;
        }
        assertArrayEquals(expected, HuffmanFrequencyCounter.count(bytes));
    }
}
