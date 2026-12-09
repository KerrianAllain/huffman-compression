package io.huffman.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BinaryFileReaderTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should reject null path")
    void shouldRejectNullPath() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> BinaryFileReader.read(null)
        );
        assertEquals("Path cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject a nonexistent file")
    void shouldRejectNonexistentFile() {
        Path path = tempDir.resolve("missing.bin");
        IOException exception = assertThrows(
                IOException.class,
                () -> BinaryFileReader.read(path)
        );
        assertTrue(exception.getMessage().contains("missing.bin"));
    }

    @Test
    @DisplayName("Should read an empty file")
    void shouldReadEmptyFile() throws IOException {
        Path path = Files.createFile(tempDir.resolve("empty.bin"));
        assertArrayEquals(new byte[0], BinaryFileReader.read(path));
    }

    @Test
    @DisplayName("Should read binary content")
    void shouldReadBinaryContent() throws IOException {
        byte[] expected = {0, 1, 64, 127, (byte) 128, (byte) 255};
        Path path = Files.createFile(tempDir.resolve("binary.bin"));
        Files.write(path, expected);
        assertArrayEquals(expected, BinaryFileReader.read(path));
    }

    @Test
    @DisplayName("Should read all possible byte values")
    void shouldReadAllPossibleByteValues() throws IOException {
        byte[] expected = new byte[256];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = (byte) i;
        }

        Path path = Files.createFile(tempDir.resolve("all-bytes.bin"));
        Files.write(path, expected);
        assertArrayEquals(expected, BinaryFileReader.read(path));
    }
}
