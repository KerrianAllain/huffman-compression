package io.huffman.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HuffmanHeaderReadResultTest {

    @Test
    @DisplayName("Should reject null header")
    void constructorShouldRejectNullHeader() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new HuffmanHeaderReadResult(null, 0)
        );
        assertEquals("HuffmanHeader cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative data offset")
    void constructorShouldRejectNegativeDataOffset() {
        HuffmanHeader header = new HuffmanHeader(1, 0, new long[256], 0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanHeaderReadResult(header, -1)
        );
        assertEquals("Data offset cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should create a read result")
    void constructorShouldCreateReadResult() {
        HuffmanHeader header = new HuffmanHeader(1, 0, new long[256], 0);
        HuffmanHeaderReadResult result = new HuffmanHeaderReadResult(header, 23);
        assertEquals(header, result.header());
        assertEquals(23, result.dataOffset());
    }

    @Test
    @DisplayName("Should accept a zero data offset")
    void constructorShouldAcceptZeroDataOffset() {
        HuffmanHeader header = new HuffmanHeader(1, 0, new long[256], 0);
        HuffmanHeaderReadResult result = new HuffmanHeaderReadResult(header, 0);
        assertEquals(header, result.header());
        assertEquals(0, result.dataOffset());
    }
}
