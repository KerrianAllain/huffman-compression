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
    @DisplayName("Should reject null encoded content")
    void shouldRejectNullEncoded() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecoder.decode(null, createTree())
        );
        assertEquals("Encoded cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null Huffman tree")
    void shouldRejectNullRoot() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecoder.decode("", null)
        );
        assertEquals("HuffmanNode cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should decode empty content")
    void shouldDecodeEmptyContent() {
        assertArrayEquals(new byte[]{}, HuffmanDecoder.decode("", createTree()));
    }

    @Test
    @DisplayName("Should decode a single symbol")
    void shouldDecodeSingleSymbol() {
        HuffmanNode root = createLeaf(64);
        assertArrayEquals(new byte[]{64}, HuffmanDecoder.decode("0", root));
    }

    @Test
    @DisplayName("Should decode multiple symbols")
    void shouldDecodeMultipleSymbols() {
        byte[] decoded = HuffmanDecoder.decode("01011", createTree());
        assertArrayEquals(new byte[]{64, 65, 66}, decoded);
    }

    @Test
    @DisplayName("Should decode a symbol whose code ends with 1")
    void shouldDecodeSymbolWithCodeEndingInOne() {
        assertArrayEquals(
                new byte[]{66},
                HuffmanDecoder.decode("11", createTree())
        );
    }

    @Test
    @DisplayName("Should decode repeated symbols in a single-symbol tree")
    void shouldDecodeRepeatedSymbolsInSingleSymbolTree() {
        assertArrayEquals(
                new byte[]{64, 64, 64},
                HuffmanDecoder.decode("000", createLeaf(64))
        );
    }

    @Test
    @DisplayName("Should reject 1 bits in a single-symbol tree")
    void shouldRejectOneBitInSingleSymbolTree() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode("1", createLeaf(64))
        );
        assertEquals("Single Huffman tree only accepts 0 bits.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject invalid encoded characters")
    void shouldRejectInvalidEncodedCharacters() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode("2", createTree())
        );
        assertEquals("Encoded content must contain only '0' and '1'.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject incomplete encoded content")
    void shouldRejectIncompleteEncodedContent() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecoder.decode("1", createTree())
        );
        assertEquals("Invalid encoded content provided.", exception.getMessage());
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
