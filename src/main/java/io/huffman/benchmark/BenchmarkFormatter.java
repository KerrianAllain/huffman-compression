package io.huffman.benchmark;

import java.util.List;
import java.util.Locale;

public final class BenchmarkFormatter {

    private static final double BYTES_PER_MEGABYTE = 1_000_000.0;

    public static void printCompression(BenchmarkResult result) {
        printBenchmark(List.of(
                formatLine("Original size", formatSize(result.inputSize())),
                formatLine("Compressed size", formatSize(result.outputSize())), "",
                formatLine("Space saved", formatPercentage(result.sizeDifferencePercentage())),
                formatLine("Compression ratio", formatPercentage(result.percentage())), "",
                formatLine("Compression time", formatTime(result.elapsedTime())),
                formatLine("Compression speed", formatSpeed(result.inputSize(), result.elapsedTime()))
        ));
    }

    public static void printDecompression(BenchmarkResult result) {
        printBenchmark(List.of(
                formatLine("Compressed size", formatSize(result.inputSize())),
                formatLine("Decompressed size", formatSize(result.outputSize())), "",
                formatLine("Expansion ratio", formatRatio(result.expansionRatio())), "",
                formatLine("Decompression time", formatTime(result.elapsedTime())),
                formatLine("Decompression speed", formatSpeed(result.outputSize(), result.elapsedTime()))
        ));
    }

    private static void printBenchmark(List<String> lines) {
        System.out.println();
        System.out.println("Benchmark");
        System.out.println("----------------------------------------");
        lines.forEach(System.out::println);
        System.out.println("----------------------------------------");
    }

    private static String formatLine(String label, String value) {
        return String.format(Locale.ROOT, "%-21s %s", label + ":", value);
    }

    private static String formatSize(long bytes) {
        return String.format(Locale.ROOT, "%.2f MB", bytes / BYTES_PER_MEGABYTE);
    }

    private static String formatPercentage(double percentage) {
        return String.format(Locale.ROOT, "%.2f %%", percentage);
    }

    private static String formatRatio(double ratio) {
        return String.format(Locale.ROOT, "%.2fx", ratio);
    }

    private static String formatTime(long nanoseconds) {
        return (nanoseconds < 1_000_000)
                ? String.format(Locale.ROOT, "%.2f µs", nanoseconds / 1_000.0)
                : String.format(Locale.ROOT, "%.2f ms", nanoseconds / 1_000_000.0);
    }

    private static String formatSpeed(long bytes, long nanoseconds) {
        double throughput = (nanoseconds == 0) ? 0 : bytes / (nanoseconds / 1_000_000_000.0) / BYTES_PER_MEGABYTE;
        return String.format(Locale.ROOT, "%.2f MB/s", throughput);
    }

    private BenchmarkFormatter() {
    }
}
