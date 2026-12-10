package io.huffman.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileDestinationResolverTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should resolve compression destination using the input directory")
    void resolveCompressionDestinationShouldUseInputDirectory() {
        Path input = tempDir.resolve("document.txt");
        Path expected = tempDir.resolve("document.txt.huff");
        assertEquals(expected, FileDestinationResolver.resolveCompressionDestination(input, null));
    }

    @Test
    @DisplayName("Should resolve compression destination using an explicit directory")
    void resolveCompressionDestinationShouldUseExplicitDirectory() throws IOException {
        Path input = tempDir.resolve("document.txt");
        Path outputDirectory = Files.createDirectory(tempDir.resolve("archives"));
        Path expected = outputDirectory.resolve("document.txt.huff");
        assertEquals(expected, FileDestinationResolver.resolveCompressionDestination(input, outputDirectory));
    }

    @Test
    @DisplayName("Should reject a null input path")
    void resolveCompressionDestinationShouldRejectNullInput() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> FileDestinationResolver.resolveCompressionDestination(null, null)
        );
        assertEquals("Input cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an input path that does not reference a file")
    void resolveCompressionDestinationShouldRejectRootInput() {
        Path input = tempDir.getRoot();

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> FileDestinationResolver.resolveCompressionDestination(input, null)
        );
        assertEquals("Input must reference a file.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a nonexistent output directory")
    void resolveCompressionDestinationShouldRejectNonexistentOutputDirectory() {
        Path input = tempDir.resolve("document.txt");
        Path outputDirectory = tempDir.resolve("missing");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileDestinationResolver.resolveCompressionDestination(input, outputDirectory)
        );
        assertEquals("Output must be a directory.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject an output path that is not a directory")
    void resolveCompressionDestinationShouldRejectFileAsOutputDirectory() throws IOException {
        Path input = tempDir.resolve("document.txt");
        Path outputDirectory = Files.createFile(tempDir.resolve("output"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileDestinationResolver.resolveCompressionDestination(input, outputDirectory)
        );
        assertEquals("Output must be a directory.", exception.getMessage());
    }

    @Test
    @DisplayName("Should resolve decompression destination using the input directory")
    void resolveDecompressionDestinationShouldUseInputDirectory() {
        Path input = tempDir.resolve("document.txt.huff");
        Path expected = tempDir.resolve("document.txt");
        assertEquals(expected, FileDestinationResolver.resolveDecompressionDestination(input, null));
    }

    @Test
    @DisplayName("Should resolve decompression destination using an explicit directory")
    void resolveDecompressionDestinationShouldUseExplicitDirectory() throws IOException {
        Path input = tempDir.resolve("document.txt.huff");
        Path outputDirectory = Files.createDirectory(tempDir.resolve("restored"));
        Path expected = outputDirectory.resolve("document.txt");
        assertEquals(expected, FileDestinationResolver.resolveDecompressionDestination(input, outputDirectory));
    }

    @Test
    @DisplayName("Should reject a decompression input without the huff extension")
    void resolveDecompressionDestinationShouldRejectInvalidExtension() {
        Path input = tempDir.resolve("document.txt");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileDestinationResolver.resolveDecompressionDestination(input, null)
        );
        assertEquals("Input file must have a .huff extension.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a decompression input without a name before its extension")
    void resolveDecompressionDestinationShouldRejectEmptyFileName() {
        Path input = tempDir.resolve(".huff");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> FileDestinationResolver.resolveDecompressionDestination(input, null)
        );
        assertEquals("Input file must have a name before its extension.", exception.getMessage());
    }
}
