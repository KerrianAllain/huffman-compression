package io.huffman.algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.huffman.model.HuffmanNode;

class HuffmanTreeTest {

    @Test
    @DisplayName("Should reject null frequency array")
    void shouldRejectNullFrequencies() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanTree.build(null)
        );
        assertEquals("Frequencies cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject frequency arrays with an invalid length")
    void shouldRejectInvalidFrequenciesLength() {
        IllegalArgumentException exception1 = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanTree.build(new long[255])
        );
        assertEquals("Frequencies array length must be 256 (got 255).", exception1.getMessage());

        IllegalArgumentException exception2 = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanTree.build(new long[257])
        );
        assertEquals("Frequencies array length must be 256 (got 257).", exception2.getMessage());
    }

    @Test
    @DisplayName("Should return empty when all frequencies are zero")
    void shouldReturnEmptyWhenAllFrequenciesAreZero() {
        Optional<HuffmanNode> result = HuffmanTree.build(new long[256]);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should reject negative frequencies")
    void shouldRejectNegativeFrequencies() {
        long[] frequencies = new long[256];
        frequencies[128] = -1;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanTree.build(frequencies)
        );
        assertEquals("Frequency cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should ignore zero frequencies between positive frequencies")
    void shouldIgnoreZeroFrequencies() {
        long[] frequencies = new long[256];
        frequencies[10] = 3;
        frequencies[11] = 0;
        frequencies[12] = 5;

        HuffmanNode root = HuffmanTree.build(frequencies).orElseThrow();
        assertEquals(8, root.frequency());
        assertEquals(List.of(10, 12), collectSymbols(root));
    }

    @Test
    @DisplayName("Should create a leaf when only one symbol is present")
    void shouldCreateSingleLeaf() {
        long[] frequencies = new long[256];
        frequencies[65] = 7;

        HuffmanNode root = HuffmanTree.build(frequencies).orElseThrow();
        assertTrue(root.isLeaf());
        assertEquals(65, root.symbol());
        assertEquals(7, root.frequency());
        assertNull(root.left());
        assertNull(root.right());
    }

    @Test
    @DisplayName("Should create an internal root when two symbols are present")
    void shouldCreateRootWithTwoSymbols() {
        long[] frequencies = new long[256];
        frequencies[65] = 5;
        frequencies[66] = 2;

        HuffmanNode root = HuffmanTree.build(frequencies).orElseThrow();
        assertFalse(root.isLeaf());
        assertEquals(7, root.frequency());
        assertEquals(2, root.left().frequency());
        assertEquals(5, root.right().frequency());
        assertEquals(List.of(66, 65), collectSymbols(root));
    }

    @Test
    @DisplayName("Should merge the two smallest frequencies first")
    void shouldMergeTwoSmallestFrequenciesFirst() {
        long[] frequencies = new long[256];
        frequencies[65] = 5;
        frequencies[66] = 2;
        frequencies[67] = 1;

        HuffmanNode root = HuffmanTree.build(frequencies).orElseThrow();
        assertEquals(8, root.frequency());
        assertEquals(3, root.left().frequency());
        assertEquals(5, root.right().frequency());
        assertEquals(67, root.left().left().symbol());
        assertEquals(66, root.left().right().symbol());
        assertEquals(65, root.right().symbol());
    }

    @Test
    @DisplayName("Should preserve the sum of all frequencies")
    void shouldPreserveTotalFrequency() {
        long[] frequencies = new long[256];
        frequencies[10] = 12;
        frequencies[20] = 8;
        frequencies[30] = 15;
        frequencies[40] = 3;

        HuffmanNode root = HuffmanTree.build(frequencies).orElseThrow();
        assertEquals(38, root.frequency());
        assertEquals(4, collectSymbols(root).size());
    }

    @Test
    @DisplayName("Should create a tree containing all 256 symbols")
    void shouldCreateTreeWithAllSymbols() {
        long[] frequencies = new long[256];
        for (int symbol = 0; symbol < frequencies.length; symbol++) {
            frequencies[symbol] = 1;
        }

        HuffmanNode root = HuffmanTree.build(frequencies).orElseThrow();
        assertEquals(256, collectSymbols(root).size());
        assertEquals(256, root.frequency());
    }

    @Test
    @DisplayName("Should throw when total frequency overflows")
    void shouldThrowWhenTotalFrequencyOverflows() {
        long[] frequencies = new long[256];
        frequencies[65] = Long.MAX_VALUE;
        frequencies[66] = 1;

        ArithmeticException exception = assertThrows(
                ArithmeticException.class,
                () -> HuffmanTree.build(frequencies)
        );
        assertEquals("long overflow", exception.getMessage());
    }

    @Test
    @DisplayName("Should prioritize the minimum symbol when merging nodes with identical frequencies")
    void shouldPrioritizeMinimumSymbolWhenMerging() {
        long[] frequencies = new long[256];
        frequencies[10] = 1;
        frequencies[20] = 1;
        frequencies[30] = 2;

        HuffmanNode root = HuffmanTree.build(frequencies).orElseThrow();

        assertEquals(2, root.left().frequency());
        assertFalse(root.left().isLeaf());
        assertEquals(10, root.left().left().symbol());
        assertEquals(20, root.left().right().symbol());

        assertEquals(30, root.right().symbol());
    }

    private List<Integer> collectSymbols(HuffmanNode node) {
        List<Integer> symbols = new ArrayList<>();
        collectSymbols(node, symbols);
        return symbols;
    }

    private void collectSymbols(HuffmanNode node, List<Integer> symbols) {
        if (node.isLeaf()) {
            symbols.add(node.symbol());
            return;
        }

        collectSymbols(node.left(), symbols);
        collectSymbols(node.right(), symbols);
    }
}
