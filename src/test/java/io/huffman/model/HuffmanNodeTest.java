package io.huffman.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HuffmanNodeTest {

    @ParameterizedTest
    @ValueSource(ints = {-1, 256})
    @DisplayName("Should reject symbols outside 0..255 range")
    void shouldRejectSymbolOutOfRange(int invalidSymbol) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanNode(invalidSymbol, 1)
        );
        assertEquals("Symbol must be within 0..255.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    @DisplayName("Should reject non-positive frequencies")
    void shouldRejectNonPositiveFrequency(long invalidFrequency) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new HuffmanNode(65, invalidFrequency)
        );
        assertEquals("Frequency must be positive.", exception.getMessage());
    }

    @Test
    @DisplayName("Should create a leaf with valid symbol and frequency")
    void shouldCreateLeaf() {
        HuffmanNode node = new HuffmanNode(65, 5);

        assertTrue(node.isLeaf());
        assertEquals(65, node.symbol());
        assertEquals(5, node.frequency());
        assertEquals(65, node.minimumSymbol());
        assertNull(node.left());
        assertNull(node.right());
    }

    @Test
    @DisplayName("Should accept boundary symbol values")
    void shouldAcceptBoundarySymbols() {
        HuffmanNode minimum = new HuffmanNode(0, 1);
        HuffmanNode maximum = new HuffmanNode(255, 1);
        assertEquals(0, minimum.symbol());
        assertEquals(255, maximum.symbol());
    }

    @Test
    @DisplayName("Should reject null left child")
    void shouldRejectNullLeftChild() {
        HuffmanNode right = new HuffmanNode(65, 5);
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new HuffmanNode(null, right)
        );
        assertEquals("Left cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null right child")
    void shouldRejectNullRightChild() {
        HuffmanNode left = new HuffmanNode(65, 5);
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new HuffmanNode(left, null)
        );
        assertEquals("Right cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should create an internal node with two children")
    void shouldCreateInternalNode() {
        HuffmanNode left = new HuffmanNode(65, 3);
        HuffmanNode right = new HuffmanNode(66, 5);
        HuffmanNode node = new HuffmanNode(left, right);

        assertFalse(node.isLeaf());
        assertEquals(8, node.frequency());
        assertEquals(65, node.minimumSymbol());
        assertEquals(left, node.left());
        assertEquals(right, node.right());
    }

    @Test
    @DisplayName("Should calculate minimum symbol from both children")
    void shouldCalculateMinimumSymbol() {
        HuffmanNode left = new HuffmanNode(80, 3);
        HuffmanNode right = new HuffmanNode(20, 5);
        HuffmanNode node = new HuffmanNode(left, right);
        assertEquals(20, node.minimumSymbol());
    }

    @Test
    @DisplayName("Should reject symbol access on an internal node")
    void shouldRejectSymbolAccessOnInternalNode() {
        HuffmanNode node = new HuffmanNode(
                new HuffmanNode(65, 3),
                new HuffmanNode(66, 5)
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                node::symbol
        );
        assertEquals("Symbol is undefined.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw when the combined frequency overflows")
    void shouldThrowWhenFrequencyOverflows() {
        HuffmanNode left = new HuffmanNode(65, Long.MAX_VALUE);
        HuffmanNode right = new HuffmanNode(66, 1);

        ArithmeticException exception = assertThrows(
                ArithmeticException.class,
                () -> new HuffmanNode(left, right)
        );
        assertEquals("long overflow", exception.getMessage());
    }
}
