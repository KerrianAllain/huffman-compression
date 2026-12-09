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
    void shouldRejectNullCounting() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanTree.build(null)
        );
        assertEquals("Counting cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject frequency arrays with an invalid length")
    void shouldRejectInvalidCountingLength() {
        IllegalArgumentException exception1 = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanTree.build(new long[255])
        );
        assertEquals("Counting array length must be 256 (got 255).", exception1.getMessage());

        IllegalArgumentException exception2 = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanTree.build(new long[257])
        );
        assertEquals("Counting array length must be 256 (got 257).", exception2.getMessage());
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
        long[] counting = new long[256];
        counting[128] = -1;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanTree.build(counting)
        );
        assertEquals("Frequency cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should ignore zero frequencies between positive frequencies")
    void shouldIgnoreZeroFrequencies() {
        long[] counting = new long[256];
        counting[10] = 3;
        counting[11] = 0;
        counting[12] = 5;

        HuffmanNode root = HuffmanTree.build(counting).orElseThrow();
        assertEquals(8, root.frequency());
        assertEquals(List.of(10, 12), collectSymbols(root));
    }

    @Test
    @DisplayName("Should create a leaf when only one symbol is present")
    void shouldCreateSingleLeaf() {
        long[] counting = new long[256];
        counting[65] = 7;

        HuffmanNode root = HuffmanTree.build(counting).orElseThrow();
        assertTrue(root.isLeaf());
        assertEquals(65, root.symbol());
        assertEquals(7, root.frequency());
        assertNull(root.left());
        assertNull(root.right());
    }

    @Test
    @DisplayName("Should create an internal root when two symbols are present")
    void shouldCreateRootWithTwoSymbols() {
        long[] counting = new long[256];
        counting[65] = 5;
        counting[66] = 2;

        HuffmanNode root = HuffmanTree.build(counting).orElseThrow();
        assertFalse(root.isLeaf());
        assertEquals(7, root.frequency());
        assertEquals(2, root.left().frequency());
        assertEquals(5, root.right().frequency());
        assertEquals(List.of(66, 65), collectSymbols(root));
    }

    @Test
    @DisplayName("Should merge the two smallest frequencies first")
    void shouldMergeTwoSmallestFrequenciesFirst() {
        long[] counting = new long[256];
        counting[65] = 5;
        counting[66] = 2;
        counting[67] = 1;

        HuffmanNode root = HuffmanTree.build(counting).orElseThrow();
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
        long[] counting = new long[256];
        counting[10] = 12;
        counting[20] = 8;
        counting[30] = 15;
        counting[40] = 3;

        HuffmanNode root = HuffmanTree.build(counting).orElseThrow();
        assertEquals(38, root.frequency());
        assertEquals(4, collectSymbols(root).size());
    }

    @Test
    @DisplayName("Should create a tree containing all 256 symbols")
    void shouldCreateTreeWithAllSymbols() {
        long[] counting = new long[256];
        for (int symbol = 0; symbol < counting.length; symbol++) {
            counting[symbol] = 1;
        }

        HuffmanNode root = HuffmanTree.build(counting).orElseThrow();
        assertEquals(256, collectSymbols(root).size());
        assertEquals(256, root.frequency());
    }

    @Test
    @DisplayName("Should throw when total frequency overflows")
    void shouldThrowWhenTotalFrequencyOverflows() {
        long[] counting = new long[256];
        counting[65] = Long.MAX_VALUE;
        counting[66] = 1;

        ArithmeticException exception = assertThrows(
                ArithmeticException.class,
                () -> HuffmanTree.build(counting)
        );
        assertEquals("long overflow", exception.getMessage());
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
