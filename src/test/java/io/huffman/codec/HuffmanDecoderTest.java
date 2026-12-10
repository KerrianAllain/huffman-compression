package io.huffman.codec;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.huffman.model.HuffmanNode;

class HuffmanDecoderTest {

    @Test
    @DisplayName("Should reject null encoded bytes")
    void shouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecoder.decode(null, 0, 0, createTree())
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null Huffman tree")
    void shouldRejectNullRoot() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecoder.decode(new byte[0], 0, 0, null)
        );
        assertEquals("HuffmanNode cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative original size")
    void shouldRejectNegativeOriginalSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[0], -1, 0, createTree())
        );
        assertEquals("Original size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative encoded bit size")
    void shouldRejectNegativeEncodedBitSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[0], 0, -1, createTree())
        );
        assertEquals("Encoded bit size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject original sizes exceeding the maximum array size")
    void shouldRejectOriginalSizeExceedingMaximumArraySize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[0], (long) Integer.MAX_VALUE + 1, 0, createTree())
        );
        assertEquals("Original size exceeds the maximum array size.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject encoded content with an incorrect byte size")
    void shouldRejectIncorrectEncodedByteSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[0], 1, 1, createTree())
        );
        assertEquals("Encoded content size does not match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject encoded content containing additional bytes")
    void shouldRejectAdditionalEncodedBytes() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{0x00, 0x00}, 1, 1, createTree())
        );
        assertEquals("Encoded content size does not match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should decode empty content")
    void shouldDecodeEmptyContent() {
        assertArrayEquals(new byte[0], HuffmanDecoder.decode(new byte[0], 0, 0, createTree()));
    }

    @Test
    @DisplayName("Should decode empty content with a single-symbol tree")
    void shouldDecodeEmptyContentWithSingleSymbolTree() {
        assertArrayEquals(new byte[0], HuffmanDecoder.decode(new byte[0], 0, 0, createLeaf(64)));
    }

    @Test
    @DisplayName("Should decode a single symbol")
    void shouldDecodeSingleSymbol() {
        assertArrayEquals(new byte[]{64}, HuffmanDecoder.decode(new byte[]{0x00}, 1, 1, createLeaf(64)));
    }

    @Test
    @DisplayName("Should decode repeated symbols in a single-symbol tree")
    void shouldDecodeRepeatedSymbolsInSingleSymbolTree() {
        assertArrayEquals(new byte[]{64, 64, 64}, HuffmanDecoder.decode(new byte[]{0x1F}, 3, 3, createLeaf(64)));
    }

    @Test
    @DisplayName("Should reject non-zero bits in a single-symbol tree")
    void shouldRejectNonZeroBitsInSingleSymbolTree() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{(byte) 0x80}, 1, 1, createLeaf(64))
        );
        assertEquals("Single-symbol tree only accepts zero bits.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an encoded bit size inconsistent with a single-symbol tree")
    void shouldRejectInconsistentSingleSymbolBitSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{0x00}, 1, 2, createLeaf(64))
        );
        assertEquals("Single-symbol encoded bit size does not match original size.", exception.getMessage());
    }

    @Test
    @DisplayName("Should decode multiple symbols")
    void shouldDecodeMultipleSymbols() {
        assertArrayEquals(new byte[]{64, 65, 66}, HuffmanDecoder.decode(new byte[]{0x58}, 3, 5, createTree()));
    }

    @Test
    @DisplayName("Should decode a symbol whose code ends with one")
    void shouldDecodeSymbolWithCodeEndingInOne() {
        assertArrayEquals(new byte[]{66}, HuffmanDecoder.decode(new byte[]{(byte) 0xC0}, 1, 2, createTree()));
    }

    @Test
    @DisplayName("Should decode symbols with unsigned byte values")
    void shouldDecodeUnsignedSymbols() {
        HuffmanNode root = new HuffmanNode(createLeaf(128), new HuffmanNode(createLeaf(254), createLeaf(255)));
        assertArrayEquals(new byte[]{(byte) 128, (byte) 254, (byte) 255}, HuffmanDecoder.decode(new byte[]{0x58}, 3, 5, root));
    }

    @Test
    @DisplayName("Should reject content producing more symbols than expected")
    void shouldRejectExcessiveDecodedSymbols() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{0x58}, 2, 5, createTree())
        );
        assertEquals("Decoded content exceeds original size.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject content producing fewer symbols than expected")
    void shouldRejectInsufficientDecodedSymbols() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{0x00}, 2, 1, createTree())
        );
        assertEquals("Decoded size does not match original size.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject content ending inside a Huffman code")
    void shouldRejectIncompleteHuffmanCode() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode(new byte[]{0x40}, 1, 2, createTree())
        );
        assertEquals("Encoded content ends inside a Huffman code.", exception.getMessage());
    }

    private static HuffmanNode createTree() {
        HuffmanNode left = createLeaf(64);
        HuffmanNode right = new HuffmanNode(createLeaf(65), createLeaf(66));
        return new HuffmanNode(left, right);
    }

    private static HuffmanNode createLeaf(int symbol) {
        return new HuffmanNode(symbol, 1);
    }
}
