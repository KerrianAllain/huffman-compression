package io.huffman.benchmark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BenchmarkResultTest {

    @Test
    @DisplayName("Should reject a negative input size")
    void constructorShouldRejectNegativeInputSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BenchmarkResult(-1, 0, 0)
        );
        assertEquals("Input size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a negative output size")
    void constructorShouldRejectNegativeOutputSize() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BenchmarkResult(0, -1, 0)
        );
        assertEquals("Output size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a negative elapsed time")
    void constructorShouldRejectNegativeElapsedTime() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BenchmarkResult(0, 0, -1)
        );
        assertEquals("Elapsed time cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should calculate the output percentage")
    void percentageShouldCalculateOutputPercentage() {
        BenchmarkResult result = new BenchmarkResult(2_000_000, 1_000_000, 500_000_000);
        assertEquals(50.0, result.percentage(), 0.0001);
    }

    @Test
    @DisplayName("Should calculate the saved size percentage")
    void sizeDifferencePercentageShouldCalculateSavedPercentage() {
        BenchmarkResult result = new BenchmarkResult(2_000_000, 1_000_000, 500_000_000);
        assertEquals(50.0, result.sizeDifferencePercentage(), 0.0001);
    }

    @Test
    @DisplayName("Should calculate the expansion ratio")
    void expansionRatioShouldCalculateOutputToInputRatio() {
        BenchmarkResult result = new BenchmarkResult(1_000_000, 2_000_000, 500_000_000);
        assertEquals(2.0, result.expansionRatio(), 0.0001);
    }

    @Test
    @DisplayName("Should handle zero input size")
    void shouldHandleZeroInputSize() {
        BenchmarkResult result = new BenchmarkResult(0, 0, 0);
        assertEquals(100.0, result.percentage(), 0.0001);
        assertEquals(0.0, result.sizeDifferencePercentage(), 0.0001);
        assertEquals(0.0, result.expansionRatio(), 0.0001);
    }
}
