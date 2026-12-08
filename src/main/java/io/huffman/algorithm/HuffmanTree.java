package io.huffman.algorithm;

import java.util.Objects;
import java.util.Optional;

import io.huffman.common.Checks;
import io.huffman.model.HuffmanNode;
import io.huffman.model.SymbolFrequency;

public final class HuffmanTree {

    public static Optional<HuffmanNode> build(long[] counting) {
        Objects.requireNonNull(counting, "Counting cannot be null.");
        Checks.require(counting.length == 256, "Counting array must have a length of 256.");

        BinaryHeap heap = buildHeap(counting);
        return buildNode(heap);
    }

    private static BinaryHeap buildHeap(long[] counting) {
        BinaryHeap heap = new BinaryHeap();
        for (int symbol = 0; symbol < counting.length; symbol++) {
            long frequency = counting[symbol];

            Checks.require(frequency >= 0, "Frequency cannot be negative.");
            if (frequency == 0) {
                continue;
            }

            SymbolFrequency symbolFrequency = new SymbolFrequency(symbol, frequency);
            heap.push(new HuffmanNode(symbolFrequency));
        }
        return heap;
    }

    private static Optional<HuffmanNode> buildNode(BinaryHeap heap) {
        Objects.requireNonNull(heap, "Heap cannot be null.");
        while (heap.size() > 1) {
            HuffmanNode x = heap.pop().orElseThrow();
            HuffmanNode y = heap.pop().orElseThrow();
            heap.push(new HuffmanNode(x, y));
        }
        return heap.pop();
    }

    private HuffmanTree() {
    }
}
