package io.huffman.benchmark;

import io.huffman.common.Checks;

public record BenchmarkResult(
        long inputSize,
        long outputSize,
        long elapsedTime
        ) {

    public BenchmarkResult {
        Checks.require(inputSize >= 0, "Input size cannot be negative.");
        Checks.require(outputSize >= 0, "Output size cannot be negative.");
        Checks.require(elapsedTime >= 0, "Elapsed time cannot be negative.");
    }

    public double expansionRatio() {
        return inputSize == 0 ? 0 : (double) outputSize / inputSize;
    }

    public double percentage() {
        return inputSize == 0 ? 100 : (double) outputSize / inputSize * 100;
    }

    public double sizeDifferencePercentage() {
        return inputSize == 0 ? 0 : (1 - (double) outputSize / inputSize) * 100;
    }
}
