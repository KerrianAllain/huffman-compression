package io.huffman.compression;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import io.huffman.format.HuffmanHeader;
import io.huffman.format.HuffmanHeaderWriter;

class HuffmanDecompressorTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should decompress a file with default destination")
    void decompressShouldCreateDefaultDestination() throws IOException {
        Path original = tempDir.resolve("input.bin");
        Path compressed = tempDir.resolve("input.bin.huff");
        byte[] bytes = {10, 20, 30, 40, 50, 60};

        Files.write(original, bytes);
        HuffmanCompressor.compress(original, null);
        Files.delete(original);

        HuffmanDecompressor.decompress(compressed, null);
        assertTrue(Files.exists(original));
        assertArrayEquals(bytes, Files.readAllBytes(original));
    }

    @Test
    @DisplayName("Should decompress a file with explicit destination")
    void decompressShouldCreateExplicitDestination() throws IOException {
        Path original = tempDir.resolve("input.bin");
        Path compressed = tempDir.resolve("compressed.huff");
        Path output = tempDir.resolve("restored.bin");
        byte[] bytes = {10, 20, 30, 40, 50, 60};
        Files.write(original, bytes);

        HuffmanCompressor.compress(original, compressed);
        HuffmanDecompressor.decompress(compressed, output);
        assertArrayEquals(bytes, Files.readAllBytes(output));
    }

    @Test
    @DisplayName("Should decompress an empty file")
    void decompressShouldDecompressEmptyFile() throws IOException {
        Path original = tempDir.resolve("empty.bin");
        Path compressed = tempDir.resolve("empty.bin.huff");

        Files.write(original, new byte[0]);
        HuffmanCompressor.compress(original, null);
        Files.delete(original);

        HuffmanDecompressor.decompress(compressed, null);
        assertTrue(Files.exists(original));
        assertArrayEquals(new byte[0], Files.readAllBytes(original));
    }

    @Test
    @DisplayName("Should decompress a file containing a single symbol")
    void decompressShouldDecompressSingleSymbolFile() throws IOException {
        Path original = tempDir.resolve("single.bin");
        Path compressed = tempDir.resolve("single.huff");
        Path output = tempDir.resolve("restored.bin");
        byte[] bytes = {65, 65, 65, 65, 65, 65, 65, 65};
        Files.write(original, bytes);

        HuffmanCompressor.compress(original, compressed);
        HuffmanDecompressor.decompress(compressed, output);
        assertArrayEquals(bytes, Files.readAllBytes(output));
    }

    @Test
    @DisplayName("Should preserve every possible byte value")
    void decompressShouldPreserveAllByteValues() throws IOException {
        Path original = tempDir.resolve("all-bytes.bin");
        Path compressed = tempDir.resolve("all-bytes.huff");
        Path output = tempDir.resolve("restored.bin");

        byte[] bytes = new byte[256];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }
        Files.write(original, bytes);

        HuffmanCompressor.compress(original, compressed);
        HuffmanDecompressor.decompress(compressed, output);
        assertArrayEquals(bytes, Files.readAllBytes(output));
    }

    @Test
    @DisplayName("Should reject an empty tree with non-empty encoded content")
    void decompressShouldRejectInconsistentEmptyTree() throws IOException {
        Path input = tempDir.resolve("invalid-empty.huff");
        Path output = tempDir.resolve("restored.bin");

        HuffmanHeader header = new HuffmanHeader(HuffmanHeader.CURRENT_VERSION, 0, new long[256], 1);
        byte[] headerBytes = HuffmanHeaderWriter.writeHeader(header);
        byte[] fileBytes = Arrays.copyOf(headerBytes, headerBytes.length + 1);
        Files.write(input, fileBytes);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(input, output)
        );
        assertEquals("Empty Huffman tree requires empty content.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an input file without the huff extension when using the default destination")
    void decompressShouldRejectInvalidDefaultInputExtension() throws IOException {
        Path original = tempDir.resolve("input.bin");
        Path compressed = tempDir.resolve("compressed.bin");

        Files.write(original, new byte[]{1, 2, 3});
        HuffmanCompressor.compress(original, compressed);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(compressed, null)
        );
        assertEquals("Input file must have a .huff extension.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject identical input and output paths")
    void decompressShouldRejectIdenticalPaths() throws IOException {
        Path original = tempDir.resolve("input.bin");
        Path compressed = tempDir.resolve("compressed.huff");

        Files.write(original, new byte[]{1, 2, 3});
        HuffmanCompressor.compress(original, compressed);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(compressed, compressed)
        );
        assertEquals("Input and output paths must differ.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject normalized identical input and output paths")
    void decompressShouldRejectNormalizedIdenticalPaths() throws IOException {
        Path original = tempDir.resolve("input.bin");
        Path compressed = tempDir.resolve("compressed.huff");
        Path output = tempDir.resolve("directory").resolve("..").resolve("compressed.huff");

        Files.write(original, new byte[]{1, 2, 3});
        HuffmanCompressor.compress(original, compressed);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(compressed, output)
        );
        assertEquals("Input and output paths must differ.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an invalid compressed file")
    void decompressShouldRejectInvalidCompressedFile() throws IOException {
        Path input = tempDir.resolve("invalid.huff");
        Path output = tempDir.resolve("restored.bin");
        Files.write(input, new byte[]{1, 2, 3, 4});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(input, output)
        );
        assertEquals("Magic number does not match HUFF.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw an exception when the input file does not exist")
    void decompressShouldRejectMissingInput() {
        Path input = tempDir.resolve("missing.huff");
        Path output = tempDir.resolve("restored.bin");

        IOException exception = assertThrows(
                IOException.class,
                () -> HuffmanDecompressor.decompress(input, output)
        );
        assertTrue(exception.getMessage().contains("missing.huff"));
    }

    @Test
    @DisplayName("Should reject a null input path")
    void decompressShouldRejectNullInput() {
        Path output = tempDir.resolve("restored.bin");

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecompressor.decompress(null, output)
        );
        assertEquals("Input cannot be null.", exception.getMessage());
    }
}
