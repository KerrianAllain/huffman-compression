package io.huffman.cli;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import io.huffman.compression.HuffmanCompressor;
import picocli.CommandLine;

class HuffmanCommandTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should return the compression operation name")
    void compressShouldReturnOperationName() {
        assertEquals("Compression", new CompressCommand().operationName());
    }

    @Test
    @DisplayName("Should return the decompression operation name")
    void decompressShouldReturnOperationName() {
        assertEquals("Decompression", new DecompressCommand().operationName());
    }

    @Test
    @DisplayName("Should compress a file without displaying benchmark statistics")
    void compressShouldRunWithoutBenchmark() throws Exception {
        Path input = tempDir.resolve("input.bin");
        Path output = tempDir.resolve("input.bin.huff");

        Files.write(input, new byte[]{10, 20, 30, 40, 50});
        String outputText = execute("compress", input.toString());

        assertTrue(Files.exists(output));
        assertEquals("File compressed successfully." + System.lineSeparator(), outputText);
        assertFalse(outputText.contains("Benchmark"));
    }

    @Test
    @DisplayName("Should compress a file and display benchmark statistics")
    void compressShouldRunWithBenchmark() throws Exception {
        Path input = tempDir.resolve("input.bin");
        Path outputDirectory = Files.createDirectory(tempDir.resolve("archives"));
        Path output = outputDirectory.resolve("input.bin.huff");

        Files.write(input, new byte[]{10, 20, 30, 40, 50});
        String outputText = execute("compress", input.toString(), "--output", outputDirectory.toString(), "--benchmark");

        assertTrue(Files.exists(output));
        assertTrue(outputText.contains("File compressed successfully."));
        assertTrue(outputText.contains("Benchmark"));
        assertTrue(outputText.contains("Original size:"));
        assertTrue(outputText.contains("Compressed size:"));
        assertTrue(outputText.contains("Space saved:"));
        assertTrue(outputText.contains("Compression ratio:"));
        assertTrue(outputText.contains("Compression time:"));
        assertTrue(outputText.contains("Compression speed:"));
    }

    @Test
    @DisplayName("Should decompress a file and display benchmark statistics")
    void decompressShouldRunWithBenchmark() throws Exception {
        Path original = tempDir.resolve("restored.bin");
        Path archiveDirectory = Files.createDirectory(tempDir.resolve("archives"));
        Path outputDirectory = Files.createDirectory(tempDir.resolve("restored"));
        Path output = outputDirectory.resolve("restored.bin");

        byte[] bytes = {10, 20, 30, 40, 50, 60};
        Files.write(original, bytes);

        Path compressed = HuffmanCompressor.compress(original, archiveDirectory);
        String outputText = execute("decompress", compressed.toString(), "-o", outputDirectory.toString(), "-b");

        assertTrue(Files.exists(output));
        assertArrayEquals(bytes, Files.readAllBytes(output));
        assertTrue(outputText.contains("File decompressed successfully."));
        assertTrue(outputText.contains("Benchmark"));
        assertTrue(outputText.contains("Compressed size:"));
        assertTrue(outputText.contains("Decompressed size:"));
        assertTrue(outputText.contains("Expansion ratio:"));
        assertTrue(outputText.contains("Decompression time:"));
        assertTrue(outputText.contains("Decompression speed:"));
    }

    private String execute(String... arguments) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream previousOut = System.out;
        int exitCode;

        try (PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(printStream);
            exitCode = new CommandLine(new HuffmanCommand()).execute(arguments);
        } finally {
            System.setOut(previousOut);
        }

        assertEquals(0, exitCode);
        return output.toString(StandardCharsets.UTF_8);
    }
}
