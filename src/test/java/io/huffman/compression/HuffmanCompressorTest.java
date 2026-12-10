package io.huffman.compression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HuffmanCompressorTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should create compressed file with default destination")
    void compressShouldCreateDefaultDestination() throws IOException {
        Path input = tempDir.resolve("input.bin");
        Path output = tempDir.resolve("input.bin.huff");
        byte[] bytes = {10, 20, 30, 40, 50};
        Files.write(input, bytes);

        Path result = HuffmanCompressor.compress(input, null);
        assertEquals(output, result);
        assertTrue(Files.exists(output));
        assertFalse(java.util.Arrays.equals(bytes, Files.readAllBytes(output)));
    }

    @Test
    @DisplayName("Should create compressed file in an explicit output directory")
    void compressShouldCreateExplicitDestination() throws IOException {
        Path input = tempDir.resolve("input.bin");
        Path outputDirectory = Files.createDirectory(tempDir.resolve("compressed"));
        Path output = outputDirectory.resolve("input.bin.huff");
        Files.write(input, new byte[]{10, 20, 30, 40, 50});

        Path result = HuffmanCompressor.compress(input, outputDirectory);
        assertEquals(output, result);
        assertTrue(Files.exists(output));
    }

    @Test
    @DisplayName("Should compress an empty file")
    void compressShouldCompressEmptyFile() throws IOException {
        Path input = tempDir.resolve("empty.bin");
        Path output = tempDir.resolve("empty.bin.huff");
        Files.write(input, new byte[0]);

        HuffmanCompressor.compress(input, null);
        assertTrue(Files.exists(output));
        assertTrue(Files.size(output) > 0);
    }

    @Test
    @DisplayName("Should compress a file containing a single symbol")
    void compressShouldCompressSingleSymbolFile() throws IOException {
        Path input = tempDir.resolve("single.bin");
        Path outputDirectory = Files.createDirectory(tempDir.resolve("compressed"));
        Path output = outputDirectory.resolve("single.bin.huff");
        Files.write(input, new byte[]{65, 65, 65, 65, 65, 65, 65, 65});

        HuffmanCompressor.compress(input, outputDirectory);
        assertTrue(Files.exists(output));
    }

    @Test
    @DisplayName("Should compress a file containing every possible byte value")
    void compressShouldCompressAllByteValues() throws IOException {
        Path input = tempDir.resolve("all-bytes.bin");
        Path outputDirectory = Files.createDirectory(tempDir.resolve("compressed"));
        Path output = outputDirectory.resolve("all-bytes.bin.huff");

        byte[] bytes = new byte[256];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }
        Files.write(input, bytes);

        HuffmanCompressor.compress(input, outputDirectory);
        assertTrue(Files.exists(output));
    }

    @Test
    @DisplayName("Should reject a null input path")
    void compressShouldRejectNullInput() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanCompressor.compress(null, null)
        );
        assertEquals("Input cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a nonexistent output directory")
    void compressShouldRejectNonexistentOutputDirectory() throws IOException {
        Path input = tempDir.resolve("input.bin");
        Path outputDirectory = tempDir.resolve("missing");
        Files.write(input, new byte[]{1, 2, 3});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanCompressor.compress(input, outputDirectory)
        );
        assertEquals("Output must be a directory.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an output path that is not a directory")
    void compressShouldRejectFileAsOutputDirectory() throws IOException {
        Path input = tempDir.resolve("input.bin");
        Path output = Files.createFile(tempDir.resolve("output"));
        Files.write(input, new byte[]{1, 2, 3});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanCompressor.compress(input, output)
        );
        assertEquals("Output must be a directory.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a nonexistent input file")
    void compressShouldRejectMissingInput() {
        Path input = tempDir.resolve("missing.bin");

        IOException exception = assertThrows(
                IOException.class,
                () -> HuffmanCompressor.compress(input, null)
        );
        assertEquals(input.toString(), exception.getMessage());
    }
}
