package io.huffman.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HuffmanNodeTest {

    @Test
    @DisplayName("Should reject null symbol frequency")
    void shouldRejectNullSymbolFrequency() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new HuffmanNode((SymbolFrequency) null)
        );
        assertEquals("SymbolFrequency cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should create a leaf with its symbol and frequency")
    void shouldCreateLeaf() {
        HuffmanNode node = new HuffmanNode(new SymbolFrequency(64, 5));
        assertTrue(node.isLeaf());
        assertEquals(64, node.symbol());
        assertEquals(5, node.frequency());
        assertNull(node.left());
        assertNull(node.right());
    }

    @Test
    @DisplayName("Should create an internal node with two children")
    void shouldCreateInternalNode() {
        HuffmanNode left = new HuffmanNode(new SymbolFrequency(64, 3));
        HuffmanNode right = new HuffmanNode(new SymbolFrequency(65, 5));
        HuffmanNode parent = new HuffmanNode(left, right);
        assertFalse(parent.isLeaf());
        assertSame(left, parent.left());
        assertSame(right, parent.right());
        assertEquals(8, parent.frequency());
    }

    @Test
    @DisplayName("Should reject null left child")
    void shouldRejectNullLeftChild() {
        HuffmanNode right = new HuffmanNode(new SymbolFrequency(65, 5));
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new HuffmanNode(null, right)
        );
        assertEquals("Left cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null right child")
    void shouldRejectNullRightChild() {
        HuffmanNode left = new HuffmanNode(new SymbolFrequency(64, 3));
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new HuffmanNode(left, null)
        );
        assertEquals("Right cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject symbol access on an internal node")
    void shouldRejectSymbolAccessOnInternalNode() {
        HuffmanNode left = new HuffmanNode(new SymbolFrequency(64, 3));
        HuffmanNode right = new HuffmanNode(new SymbolFrequency(65, 5));
        HuffmanNode parent = new HuffmanNode(left, right);
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                parent::symbol
        );
        assertEquals("Symbol is undefined.", exception.getMessage());
    }

    @Test
    @DisplayName("Should calculate the frequency of nested internal nodes")
    void shouldCalculateNestedFrequencies() {
        HuffmanNode first = new HuffmanNode(new SymbolFrequency(64, 2));
        HuffmanNode second = new HuffmanNode(new SymbolFrequency(65, 3));
        HuffmanNode third = new HuffmanNode(new SymbolFrequency(66, 5));
        HuffmanNode parent = new HuffmanNode(
                new HuffmanNode(first, second),
                third
        );
        assertEquals(5, parent.left().frequency());
        assertEquals(5, parent.right().frequency());
        assertEquals(10, parent.frequency());
    }

    @Test
    @DisplayName("Should throw when internal frequency overflows")
    void shouldThrowWhenFrequencyOverflows() {
        HuffmanNode left = new HuffmanNode(new SymbolFrequency(64, Long.MAX_VALUE));
        HuffmanNode right = new HuffmanNode(new SymbolFrequency(65, 1));
        assertThrows(
                ArithmeticException.class,
                () -> new HuffmanNode(left, right)
        );
    }
}
