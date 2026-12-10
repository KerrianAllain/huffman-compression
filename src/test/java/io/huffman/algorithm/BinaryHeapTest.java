package io.huffman.algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.huffman.model.HuffmanNode;

class BinaryHeapTest {

    private HuffmanNode node(int symbol, long frequency) {
        return new HuffmanNode(symbol, frequency);
    }

    @Test
    @DisplayName("Should create an empty heap")
    void shouldCreateEmptyHeap() {
        BinaryHeap heap = new BinaryHeap();
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
    }

    @Test
    @DisplayName("Should insert a single node")
    void shouldInsertSingleNode() {
        BinaryHeap heap = new BinaryHeap();
        HuffmanNode node = node(64, 5);
        heap.push(node);

        assertFalse(heap.isEmpty());
        assertEquals(1, heap.size());
        assertSame(node, heap.pop().orElseThrow());
    }

    @Test
    @DisplayName("Should reject null nodes without modifying the heap")
    void shouldRejectNullNode() {
        BinaryHeap heap = new BinaryHeap();
        heap.push(node(64, 5));

        NullPointerException exception = assertThrows(NullPointerException.class, () -> heap.push(null));
        assertEquals("Node cannot be null.", exception.getMessage());

        assertEquals(1, heap.size());
        assertFalse(heap.isEmpty());
    }

    @Test
    @DisplayName("Should return the node with the minimum frequency")
    void shouldReturnNodeWithMinimumFrequency() {
        BinaryHeap heap = new BinaryHeap();
        HuffmanNode first = node(64, 8);
        HuffmanNode minimum = node(65, 2);
        HuffmanNode last = node(66, 5);

        heap.push(first);
        heap.push(minimum);
        heap.push(last);

        assertSame(minimum, heap.pop().orElseThrow());
    }

    @Test
    @DisplayName("Should maintain ascending order after ascending insertions")
    void shouldMaintainOrderAfterAscendingInsertions() {
        BinaryHeap heap = new BinaryHeap();

        heap.push(node(64, 1));
        heap.push(node(65, 2));
        heap.push(node(66, 3));
        heap.push(node(67, 4));
        heap.push(node(68, 5));

        assertEquals(1, heap.pop().orElseThrow().frequency());
        assertEquals(2, heap.pop().orElseThrow().frequency());
        assertEquals(3, heap.pop().orElseThrow().frequency());
        assertEquals(4, heap.pop().orElseThrow().frequency());
        assertEquals(5, heap.pop().orElseThrow().frequency());
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Should maintain ascending order after descending insertions")
    void shouldMaintainOrderAfterDescendingInsertions() {
        BinaryHeap heap = new BinaryHeap();

        heap.push(node(64, 5));
        heap.push(node(65, 4));
        heap.push(node(66, 3));
        heap.push(node(67, 2));
        heap.push(node(68, 1));

        for (long expected = 1; expected <= 5; expected++) {
            assertEquals(expected, heap.pop().orElseThrow().frequency());
        }
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Should handle nodes with identical frequencies")
    void shouldHandleIdenticalFrequencies() {
        BinaryHeap heap = new BinaryHeap();
        List<HuffmanNode> nodes = List.of(
                node(64, 3),
                node(65, 3),
                node(66, 3),
                node(67, 3)
        );

        nodes.forEach(heap::push);
        List<HuffmanNode> extracted = new ArrayList<>();
        while (!heap.isEmpty()) {
            extracted.add(heap.pop().orElseThrow());
        }
        assertEquals(List.of(64, 65, 66, 67), extracted.stream().map(HuffmanNode::symbol).toList());
    }

    @Test
    @DisplayName("Should return empty when popping an empty heap")
    void shouldReturnEmptyWhenPoppingEmptyHeap() {
        BinaryHeap heap = new BinaryHeap();
        assertEquals(Optional.empty(), heap.pop());
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
    }

    @Test
    @DisplayName("Should remove the only node and empty the heap")
    void shouldRemoveOnlyNode() {
        BinaryHeap heap = new BinaryHeap();
        HuffmanNode node = node(64, 5);
        heap.push(node);

        assertSame(node, heap.pop().orElseThrow());
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
    }

    @Test
    @DisplayName("Should maintain heap order when containing two nodes")
    void shouldMaintainOrderWithTwoNodes() {
        BinaryHeap heap = new BinaryHeap();
        HuffmanNode first = node(64, 8);
        HuffmanNode second = node(65, 3);

        heap.push(first);
        heap.push(second);

        assertSame(second, heap.pop().orElseThrow());
        assertSame(first, heap.pop().orElseThrow());
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Should maintain heap order when containing three nodes")
    void shouldMaintainOrderWithThreeNodes() {
        BinaryHeap heap = new BinaryHeap();

        heap.push(node(64, 5));
        heap.push(node(65, 2));
        heap.push(node(66, 8));

        assertEquals(2, heap.pop().orElseThrow().frequency());
        assertEquals(5, heap.pop().orElseThrow().frequency());
        assertEquals(8, heap.pop().orElseThrow().frequency());
    }

    @Test
    @DisplayName("Should sift down correctly when only the left child exists")
    void shouldSiftDownWithOnlyLeftChild() {
        BinaryHeap heap = new BinaryHeap();

        heap.push(node(64, 1));
        heap.push(node(65, 2));
        heap.push(node(66, 3));

        assertEquals(1, heap.pop().orElseThrow().frequency());
        assertEquals(2, heap.pop().orElseThrow().frequency());
        assertEquals(3, heap.pop().orElseThrow().frequency());
    }

    @Test
    @DisplayName("Should update size after each insertion and removal")
    void shouldUpdateSizeAfterOperations() {
        BinaryHeap heap = new BinaryHeap();

        heap.push(node(64, 4));
        assertEquals(1, heap.size());

        heap.push(node(65, 2));
        assertEquals(2, heap.size());

        heap.push(node(66, 6));
        assertEquals(3, heap.size());

        heap.pop();
        assertEquals(2, heap.size());

        heap.pop();
        assertEquals(1, heap.size());

        heap.pop();
        assertEquals(0, heap.size());
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Should preserve all nodes through multiple insertions and removals")
    void shouldPreserveAllNodes() {
        BinaryHeap heap = new BinaryHeap();
        List<HuffmanNode> nodes = List.of(
                node(64, 9),
                node(65, 1),
                node(66, 7),
                node(67, 3),
                node(68, 5),
                node(69, 2)
        );

        nodes.forEach(heap::push);
        List<HuffmanNode> extracted = new ArrayList<>();
        while (!heap.isEmpty()) {
            extracted.add(heap.pop().orElseThrow());
        }

        assertEquals(nodes.size(), extracted.size());
        nodes.forEach(node -> assertTrue(extracted.contains(node)));
    }

    @Test
    @DisplayName("Should maintain ascending order with a large number of nodes")
    void shouldHandleLargeNumberOfNodes() {
        BinaryHeap heap = new BinaryHeap();

        int nodeCount = 1000;
        for (int i = nodeCount; i >= 1; i--) {
            heap.push(node((19 + i) % 256, i));
        }
        assertEquals(nodeCount, heap.size());

        for (long expected = 1; expected <= nodeCount; expected++) {
            assertEquals(expected, heap.pop().orElseThrow().frequency());
        }
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
    }

    @Test
    @DisplayName("Should maintain heap order during interleaved operations")
    void shouldHandleInterleavedOperations() {
        BinaryHeap heap = new BinaryHeap();

        heap.push(node(64, 8));
        heap.push(node(65, 3));
        assertEquals(3, heap.pop().orElseThrow().frequency());

        heap.push(node(66, 1));
        heap.push(node(67, 6));
        assertEquals(1, heap.pop().orElseThrow().frequency());

        heap.push(node(68, 2));
        assertEquals(2, heap.pop().orElseThrow().frequency());
        assertEquals(6, heap.pop().orElseThrow().frequency());
        assertEquals(8, heap.pop().orElseThrow().frequency());

        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Should prioritize the minimum symbol when frequencies are identical")
    void shouldPrioritizeMinimumSymbol() {
        BinaryHeap heap = new BinaryHeap();

        HuffmanNode internal = new HuffmanNode(node(20, 1), node(30, 1));
        HuffmanNode leaf = node(10, 2);

        heap.push(internal);
        heap.push(leaf);

        assertSame(leaf, heap.pop().orElseThrow());
        assertSame(internal, heap.pop().orElseThrow());
    }

    @Test
    @DisplayName("Should identify leaf and internal nodes")
    void isLeafShouldIdentifyNodeType() {
        HuffmanNode leaf = new HuffmanNode(65, 5);
        HuffmanNode internal = new HuffmanNode(
                new HuffmanNode(65, 2),
                new HuffmanNode(66, 3)
        );

        assertTrue(leaf.isLeaf());
        assertFalse(internal.isLeaf());
    }
}
