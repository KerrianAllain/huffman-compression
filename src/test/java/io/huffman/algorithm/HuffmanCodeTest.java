package io.huffman.algorithm;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.huffman.model.HuffmanNode;
import io.huffman.model.SymbolFrequency;

class HuffmanCodeTest {

    @Test
    @DisplayName("Should reject null HuffmanNode")
    void shouldRejectNullHuffmanNode() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanCode.generateCodes(null)
        );
        assertEquals("HuffmanNode cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return zero for single node")
    void shouldReturnZeroForSingleNode() {
        HuffmanNode node = new HuffmanNode(new SymbolFrequency(64, 3));
        String[] codes = HuffmanCode.generateCodes(node);
        assertEquals("0", codes[64]);
    }

    @Test
    @DisplayName("Should generate valid Huffman codes")
    void shouldGenerateValidCodes() {
        long[] counting = new long[256];
        for (int i = 64; i < 69; i++) {
            counting[i] = i % 10;
        }

        HuffmanNode node = HuffmanTree.build(counting).orElseThrow();
        String[] codes = HuffmanCode.generateCodes(node);

        String[] expected = new String[256];
        expected[64] = "110";
        expected[65] = "111";
        expected[66] = "00";
        expected[67] = "01";
        expected[68] = "10";

        assertArrayEquals(expected, codes);
    }
}
