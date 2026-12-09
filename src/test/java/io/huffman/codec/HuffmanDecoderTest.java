package io.huffman.codec;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.huffman.model.HuffmanNode;
import io.huffman.model.SymbolFrequency;

class HuffmanDecoderTest {

    @Test
    @DisplayName("Should reject null encoded bytes")
    void shouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecoder.decode(null, 0, createTree())
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative original size")
    void shouldRejectNegativeOriginalSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{}, -1, createTree())
        );
        assertEquals("Original size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null Huffman tree")
    void shouldRejectNullRoot() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecoder.decode(new byte[]{}, 0, null)
        );
        assertEquals("HuffmanNode cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should decode empty content")
    void shouldDecodeEmptyContent() {
        assertArrayEquals(
                new byte[]{},
                HuffmanDecoder.decode(new byte[]{}, 0, createTree())
        );
    }

    @Test
    @DisplayName("Should decode empty content with a single-symbol tree")
    void shouldDecodeEmptyContentWithSingleSymbolTree() {
        assertArrayEquals(
                new byte[]{},
                HuffmanDecoder.decode(new byte[]{}, 0, createLeaf(64))
        );
    }

    @Test
    @DisplayName("Should decode a single symbol")
    void shouldDecodeSingleSymbol() {
        assertArrayEquals(
                new byte[]{64},
                HuffmanDecoder.decode(new byte[]{0x00}, 1, createLeaf(64))
        );
    }

    @Test
    @DisplayName("Should decode repeated symbols in a single-symbol tree")
    void shouldDecodeRepeatedSymbolsInSingleSymbolTree() {
        assertArrayEquals(
                new byte[]{64, 64, 64},
                HuffmanDecoder.decode(new byte[]{0x00}, 3, createLeaf(64))
        );
    }

    @Test
    @DisplayName("Should ignore padding bits in a single-symbol tree")
    void shouldIgnorePaddingBitsInSingleSymbolTree() {
        assertArrayEquals(
                new byte[]{64, 64, 64},
                HuffmanDecoder.decode(new byte[]{0x1F}, 3, createLeaf(64))
        );
    }

    @Test
    @DisplayName("Should reject non-zero bits in a single-symbol tree")
    void shouldRejectNonZeroBitsInSingleSymbolTree() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{(byte) 0x80}, 1, createLeaf(64))
        );
        assertEquals("Single Huffman tree only accepts O bits.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject encoded content that is too short for a single-symbol tree")
    void shouldRejectShortSingleSymbolContent() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{}, 1, createLeaf(64))
        );
        assertEquals("Encoded content is too short.", exception.getMessage());
    }

    @Test
    @DisplayName("Should decode multiple symbols")
    void shouldDecodeMultipleSymbols() {
        assertArrayEquals(
                new byte[]{64, 65, 66},
                HuffmanDecoder.decode(new byte[]{0x58}, 3, createTree())
        );
    }

    @Test
    @DisplayName("Should decode a symbol whose code ends with 1")
    void shouldDecodeSymbolWithCodeEndingInOne() {
        assertArrayEquals(
                new byte[]{66},
                HuffmanDecoder.decode(new byte[]{(byte) 0xC0}, 1, createTree())
        );
    }

    @Test
    @DisplayName("Should ignore padding bits in multi-symbol trees")
    void shouldIgnorePaddingBitsInMultiSymbolTree() {
        assertArrayEquals(
                new byte[]{64, 65, 66},
                HuffmanDecoder.decode(new byte[]{0x5F}, 3, createTree())
        );
    }

    @Test
    @DisplayName("Should decode symbols with unsigned byte values")
    void shouldDecodeUnsignedSymbols() {
        HuffmanNode root = new HuffmanNode(
                createLeaf(128),
                new HuffmanNode(createLeaf(254), createLeaf(255))
        );

        assertArrayEquals(
                new byte[]{(byte) 128, (byte) 254, (byte) 255},
                HuffmanDecoder.decode(new byte[]{0x58}, 3, root)
        );
    }

    private static HuffmanNode createTree() {
        HuffmanNode left = createLeaf(64);
        HuffmanNode right = new HuffmanNode(
                createLeaf(65),
                createLeaf(66)
        );
        return new HuffmanNode(left, right);
    }

    private static HuffmanNode createLeaf(int symbol) {
        return new HuffmanNode(new SymbolFrequency(symbol, 1));
    }
}
