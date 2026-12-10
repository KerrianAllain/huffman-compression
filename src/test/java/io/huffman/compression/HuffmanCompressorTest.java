package io.huffman.compression;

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

        HuffmanCompressor.compress(input, null);

        assertTrue(Files.exists(output));
        assertFalse(java.util.Arrays.equals(bytes, Files.readAllBytes(output)));
    }

    @Test
    @DisplayName("Should create compressed file with explicit destination")
    void compressShouldCreateExplicitDestination() throws IOException {
        Path input = tempDir.resolve("input.bin");
        Path output = tempDir.resolve("compressed.huff");
        byte[] bytes = {10, 20, 30, 40, 50};

        Files.write(input, bytes);

        HuffmanCompressor.compress(input, output);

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
        Path output = tempDir.resolve("single.huff");
        byte[] bytes = {65, 65, 65, 65, 65, 65, 65, 65};

        Files.write(input, bytes);

        HuffmanCompressor.compress(input, output);

        assertTrue(Files.exists(output));
    }

    @Test
    @DisplayName("Should compress a file containing every possible byte value")
    void compressShouldCompressAllByteValues() throws IOException {
        Path input = tempDir.resolve("all-bytes.bin");
        Path output = tempDir.resolve("all-bytes.huff");
        byte[] bytes = new byte[256];

        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }

        Files.write(input, bytes);

        HuffmanCompressor.compress(input, output);

        assertTrue(Files.exists(output));
    }

    @Test
    @DisplayName("Should reject identical input and output paths")
    void compressShouldRejectIdenticalPaths() throws IOException {
        Path input = tempDir.resolve("input.bin");
        Files.write(input, new byte[]{1, 2, 3});

        assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanCompressor.compress(input, input)
        );
    }

    @Test
    @DisplayName("Should reject normalized identical input and output paths")
    void compressShouldRejectNormalizedIdenticalPaths() throws IOException {
        Path input = tempDir.resolve("input.bin");
        Path output = tempDir.resolve("directory").resolve("..").resolve("input.bin");
        Files.write(input, new byte[]{1, 2, 3});

        assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanCompressor.compress(input, output)
        );
    }

    @Test
    @DisplayName("Should throw an exception when the input file does not exist")
    void compressShouldRejectMissingInput() {
        Path input = tempDir.resolve("missing.bin");
        Path output = tempDir.resolve("compressed.huff");

        assertThrows(
                IOException.class,
                () -> HuffmanCompressor.compress(input, output)
        );
    }
}
