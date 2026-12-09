package io.huffman.algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import io.huffman.model.HuffmanNode;

public final class BinaryHeap {

    private final List<HuffmanNode> heap;

    public BinaryHeap() {
        this.heap = new ArrayList<>(256);
    }

    public void push(HuffmanNode node) {
        Objects.requireNonNull(node, "Node cannot be null.");

        heap.add(node);
        siftUp(size() - 1);
    }

    public Optional<HuffmanNode> pop() {
        if (isEmpty()) {
            return Optional.empty();
        }

        HuffmanNode node = heap.getFirst();
        HuffmanNode last = heap.removeLast();

        if (!isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return Optional.of(node);
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    private void siftUp(int k) {
        while (k > 0) {
            int parentIndex = parent(k);
            HuffmanNode kth = heap.get(k);
            HuffmanNode parent = heap.get(parentIndex);

            if (!hasPriority(kth, parent)) {
                break;
            }

            heap.set(parentIndex, kth);
            heap.set(k, parent);
            k = parentIndex;
        }
    }

    private void siftDown(int k) {
        while (!isLeaf(k)) {
            int childIndex = highestPriorityChild(k);
            HuffmanNode kth = heap.get(k);
            HuffmanNode child = heap.get(childIndex);

            if (!hasPriority(child, kth)) {
                break;
            }

            heap.set(k, child);
            heap.set(childIndex, kth);
            k = childIndex;
        }
    }

    private int highestPriorityChild(int k) {
        int leftChild = leftChild(k);
        int rightChild = rightChild(k);
        if (rightChild >= size()) {
            return leftChild;
        }

        HuffmanNode left = heap.get(leftChild);
        HuffmanNode right = heap.get(rightChild);
        return hasPriority(left, right) ? leftChild : rightChild;
    }

    private boolean hasPriority(HuffmanNode left, HuffmanNode right) {
        if (left.frequency() != right.frequency()) {
            return left.frequency() < right.frequency();
        }
        return left.minimumSymbol() < right.minimumSymbol();
    }

    private int parent(int k) {
        return (k - 1) / 2;
    }

    private int leftChild(int k) {
        return (2 * k) + 1;
    }

    private int rightChild(int k) {
        return (2 * k) + 2;
    }

    private boolean isLeaf(int k) {
        return leftChild(k) >= size();
    }
}
