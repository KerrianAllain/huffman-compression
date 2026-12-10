package io.huffman.compression;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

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

        Path result = HuffmanDecompressor.decompress(compressed, null);

        assertEquals(original, result);
        assertTrue(Files.exists(original));
        assertArrayEquals(bytes, Files.readAllBytes(original));
    }

    @Test
    @DisplayName("Should decompress a file in an explicit output directory")
    void decompressShouldCreateExplicitDestination() throws IOException {
        Path original = tempDir.resolve("restored.bin");
        Path archiveDirectory = Files.createDirectory(tempDir.resolve("archives"));
        Path outputDirectory = Files.createDirectory(tempDir.resolve("restored"));
        Path output = outputDirectory.resolve("restored.bin");

        byte[] bytes = {10, 20, 30, 40, 50, 60};
        Files.write(original, bytes);

        Path compressed = HuffmanCompressor.compress(original, archiveDirectory);
        Path result = HuffmanDecompressor.decompress(compressed, outputDirectory);
        assertEquals(output, result);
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
        Path archiveDirectory = Files.createDirectory(tempDir.resolve("archives"));
        Path outputDirectory = Files.createDirectory(tempDir.resolve("restored"));
        Path output = outputDirectory.resolve("single.bin");

        byte[] bytes = {65, 65, 65, 65, 65, 65, 65, 65};
        Files.write(original, bytes);

        Path compressed = HuffmanCompressor.compress(original, archiveDirectory);
        HuffmanDecompressor.decompress(compressed, outputDirectory);
        assertArrayEquals(bytes, Files.readAllBytes(output));
    }

    @Test
    @DisplayName("Should preserve every possible byte value")
    void decompressShouldPreserveAllByteValues() throws IOException {
        Path original = tempDir.resolve("all-bytes.bin");
        Path archiveDirectory = Files.createDirectory(tempDir.resolve("archives"));
        Path outputDirectory = Files.createDirectory(tempDir.resolve("restored"));
        Path output = outputDirectory.resolve("all-bytes.bin");

        byte[] bytes = new byte[256];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }
        Files.write(original, bytes);

        Path compressed = HuffmanCompressor.compress(original, archiveDirectory);
        HuffmanDecompressor.decompress(compressed, outputDirectory);
        assertArrayEquals(bytes, Files.readAllBytes(output));
    }

    @Test
    @DisplayName("Should reject an input file without the huff extension")
    void decompressShouldRejectInvalidInputExtension() throws IOException {
        Path input = tempDir.resolve("compressed.bin");
        Files.write(input, new byte[0]);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(input, null)
        );
        assertEquals("Input file must have a .huff extension.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject decoded content with frequencies that differ from the header")
    void decompressShouldRejectInconsistentDecodedFrequencies() throws IOException {
        Path input = tempDir.resolve("inconsistent.huff");

        long[] frequencies = new long[256];
        frequencies[65] = 1;
        frequencies[66] = 1;

        HuffmanHeader header = new HuffmanHeader(HuffmanHeader.CURRENT_VERSION, 2, frequencies, 2);
        byte[] headerBytes = HuffmanHeaderWriter.writeHeader(header);
        byte[] fileBytes = Arrays.copyOf(headerBytes, headerBytes.length + 1);
        fileBytes[fileBytes.length - 1] = 0;
        Files.write(input, fileBytes);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(input, null)
        );
        assertEquals("Decoded frequencies do not match header frequencies.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an invalid compressed file")
    void decompressShouldRejectInvalidCompressedFile() throws IOException {
        Path input = tempDir.resolve("invalid.huff");
        Files.write(input, new byte[]{1, 2, 3, 4});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanDecompressor.decompress(input, null)
        );
        assertEquals("Magic number does not match HUFF.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a nonexistent input file")
    void decompressShouldRejectMissingInput() {
        Path input = tempDir.resolve("missing.huff");

        IOException exception = assertThrows(
                IOException.class,
                () -> HuffmanDecompressor.decompress(input, null)
        );
        assertEquals(input.toString(), exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a null input path")
    void decompressShouldRejectNullInput() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanDecompressor.decompress(null, null)
        );
        assertEquals("Input cannot be null.", exception.getMessage());
    }
}
