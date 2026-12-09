package io.huffman.format;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HuffmanHeaderTest {

    @Test
    @DisplayName("Should reject unsupported version")
    void constructorShouldRejectUnsupportedVersion() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(0, 0, new long[256], 0)
        );
        assertEquals("Version is not supported.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative original size")
    void constructorShouldRejectNegativeOriginalSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, -1, new long[256], 0)
        );
        assertEquals("Original size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null frequencies")
    void constructorShouldRejectNullFrequencies() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new HuffmanHeader(1, 0, null, 0)
        );
        assertEquals("Frequencies cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject frequencies with an invalid length")
    void constructorShouldRejectInvalidFrequenciesLength() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, 0, new long[255], 0)
        );
        assertEquals("Frequencies array length must be 256 (got 255).", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative frequencies")
    void constructorShouldRejectNegativeFrequencies() {
        long[] frequencies = new long[256];
        frequencies[65] = -1;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, 0, frequencies, 0)
        );
        assertEquals("Frequency cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject frequencies inconsistent with original size")
    void constructorShouldRejectInconsistentFrequencies() {
        long[] frequencies = new long[256];
        frequencies[65] = 4;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, 5, frequencies, 4)
        );
        assertEquals("Frequencies sum must be the original size.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject frequencies whose sum overflows")
    void constructorShouldRejectFrequenciesSumOverflow() {
        long[] frequencies = new long[256];
        frequencies[65] = Long.MAX_VALUE;
        frequencies[66] = 1;

        ArithmeticException exception = assertThrows(
                ArithmeticException.class,
                () -> new HuffmanHeader(1, Long.MAX_VALUE, frequencies, 0)
        );
        assertEquals("long overflow", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative encoded bit size")
    void constructorShouldRejectNegativeEncodedBitSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, 0, new long[256], -1)
        );
        assertEquals("Encoded bit size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject zero encoded bit size for non-empty content")
    void constructorShouldRejectZeroEncodedBitSizeForNonEmptyContent() {
        long[] frequencies = new long[256];
        frequencies[65] = 5;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, 5, frequencies, 0)
        );
        assertEquals("Encoded bit size does not match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject encoded bit size for empty content")
    void constructorShouldRejectEncodedBitSizeForEmptyContent() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, 0, new long[256], 1)
        );
        assertEquals("Encoded bit size must be zero.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject encoded bit size inconsistent with Huffman codes")
    void constructorShouldRejectInconsistentEncodedBitSize() {
        long[] frequencies = new long[256];
        frequencies[65] = 3;
        frequencies[66] = 2;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeader(1, 5, frequencies, 4)
        );
        assertEquals("Encoded bit size does not match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should create an empty header")
    void constructorShouldCreateEmptyHeader() {
        HuffmanHeader header = new HuffmanHeader(1, 0, new long[256], 0);

        assertEquals(1, header.version());
        assertEquals(0, header.originalSize());
        assertArrayEquals(new long[256], header.frequencies());
        assertEquals(0, header.encodedBitSize());
    }

    @Test
    @DisplayName("Should create a header with one symbol")
    void constructorShouldCreateSingleSymbolHeader() {
        long[] frequencies = new long[256];
        frequencies[65] = 5;

        HuffmanHeader header = new HuffmanHeader(1, 5, frequencies, 5);

        assertEquals(5, header.originalSize());
        assertEquals(5, header.frequencies()[65]);
        assertEquals(5, header.encodedBitSize());
    }

    @Test
    @DisplayName("Should create a header with multiple symbols")
    void constructorShouldCreateMultipleSymbolsHeader() {
        long[] frequencies = new long[256];
        frequencies[65] = 3;
        frequencies[66] = 2;
        frequencies[67] = 1;

        HuffmanHeader header = new HuffmanHeader(1, 6, frequencies, 9);

        assertEquals(6, header.originalSize());
        assertArrayEquals(frequencies, header.frequencies());
        assertEquals(9, header.encodedBitSize());
    }

    @Test
    @DisplayName("Should protect frequencies from external modifications")
    void frequenciesShouldReturnDefensiveCopy() {
        long[] frequencies = new long[256];
        frequencies[65] = 5;

        HuffmanHeader header = new HuffmanHeader(1, 5, frequencies, 5);
        frequencies[65] = 10;
        assertEquals(5, header.frequencies()[65]);

        long[] returnedFrequencies = header.frequencies();
        returnedFrequencies[65] = 20;
        assertEquals(5, header.frequencies()[65]);
    }
}
