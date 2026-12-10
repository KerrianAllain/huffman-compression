package io.huffman.benchmark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BenchmarkFormatterTest {

    private static final String SEPARATOR = "----------------------------------------";

    @Test
    @DisplayName("Should print compression statistics")
    void printCompressionShouldDisplayStatistics() {
        BenchmarkResult result = new BenchmarkResult(2_000_000, 1_000_000, 500_000_000);
        String output = captureOutput(() -> BenchmarkFormatter.printCompression(result));

        assertEquals(
                expectedOutput(
                        line("Original size", "2.00 MB"),
                        line("Compressed size", "1.00 MB"),
                        "",
                        line("Space saved", "50.00 %"),
                        line("Compression ratio", "50.00 %"),
                        "",
                        line("Compression time", "500.00 ms"),
                        line("Compression speed", "4.00 MB/s")
                ),
                output
        );
    }

    @Test
    @DisplayName("Should print decompression statistics")
    void printDecompressionShouldDisplayStatistics() {
        BenchmarkResult result = new BenchmarkResult(1_000_000, 2_000_000, 500_000_000);
        String output = captureOutput(() -> BenchmarkFormatter.printDecompression(result));

        assertEquals(
                expectedOutput(
                        line("Compressed size", "1.00 MB"),
                        line("Decompressed size", "2.00 MB"),
                        "",
                        line("Expansion ratio", "2.00x"),
                        "",
                        line("Decompression time", "500.00 ms"),
                        line("Decompression speed", "4.00 MB/s")
                ),
                output
        );
    }

    @Test
    @DisplayName("Should format durations below one millisecond in microseconds")
    void printCompressionShouldFormatMicroseconds() {
        BenchmarkResult result = new BenchmarkResult(1_000_000, 500_000, 500_000);
        String output = captureOutput(() -> BenchmarkFormatter.printCompression(result));
        assertTrue(output.contains(line("Compression time", "500.00 µs")));
    }

    @Test
    @DisplayName("Should handle zero elapsed time")
    void printCompressionShouldHandleZeroElapsedTime() {
        BenchmarkResult result = new BenchmarkResult(1_000_000, 500_000, 0);
        String output = captureOutput(() -> BenchmarkFormatter.printCompression(result));
        assertTrue(output.contains(line("Compression time", "0.00 µs")));
        assertTrue(output.contains(line("Compression speed", "0.00 MB/s")));
    }

    @Test
    @DisplayName("Should use root locale for decimal formatting")
    void printCompressionShouldUseRootLocale() {
        Locale previousLocale = Locale.getDefault();

        try {
            Locale.setDefault(Locale.FRANCE);
            BenchmarkResult result = new BenchmarkResult(2_000_000, 1_000_000, 500_000_000);
            String output = captureOutput(() -> BenchmarkFormatter.printCompression(result));

            assertTrue(output.contains("2.00 MB"));
            assertTrue(output.contains("50.00 %"));
            assertTrue(!output.contains("2,00 MB"));
            assertTrue(!output.contains("50,00 %"));
        } finally {
            Locale.setDefault(previousLocale);
        }
    }

    private static String captureOutput(Runnable action) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream previousOut = System.out;

        try (PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(printStream);
            action.run();
        } finally {
            System.setOut(previousOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    private static String expectedOutput(String... lines) {
        List<String> expected = new ArrayList<>();

        expected.add("");
        expected.add("Benchmark");
        expected.add(SEPARATOR);
        expected.addAll(List.of(lines));
        expected.add(SEPARATOR);
        expected.add("");

        return String.join(System.lineSeparator(), expected);
    }

    private static String line(String label, String value) {
        return String.format(Locale.ROOT, "%-21s %s", label + ":", value);
    }
}
