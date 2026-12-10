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

class BinaryFileWriterTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should reject null path")
    void shouldRejectNullPath() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> BinaryFileWriter.write(null, new byte[0])
        );
        assertEquals("Path cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null bytes")
    void shouldRejectNullBytes() {
        Path path = tempDir.resolve("test.bin");

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> BinaryFileWriter.write(path, null)
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should create a new file")
    void shouldCreateNewFile() throws IOException {
        Path path = tempDir.resolve("new.bin");
        byte[] expected = {1, 2, 3};

        BinaryFileWriter.write(path, expected);
        assertArrayEquals(expected, Files.readAllBytes(path));
    }

    @Test
    @DisplayName("Should create missing parent directories")
    void shouldCreateMissingParentDirectories() throws IOException {
        Path path = tempDir.resolve("first").resolve("second").resolve("nested.bin");
        byte[] expected = {1, 2, 3};

        BinaryFileWriter.write(path, expected);
        assertTrue(Files.isDirectory(path.getParent()));
        assertArrayEquals(expected, Files.readAllBytes(path));
    }

    @Test
    @DisplayName("Should overwrite existing file content")
    void shouldOverwriteExistingFileContent() throws IOException {
        Path path = Files.createFile(tempDir.resolve("existing.bin"));
        Files.write(path, new byte[]{10, 20, 30, 40});
        byte[] expected = {1, 2};

        BinaryFileWriter.write(path, expected);
        assertArrayEquals(expected, Files.readAllBytes(path));
    }

    @Test
    @DisplayName("Should write empty content")
    void shouldWriteEmptyContent() throws IOException {
        Path path = tempDir.resolve("empty.bin");

        BinaryFileWriter.write(path, new byte[0]);
        assertArrayEquals(new byte[0], Files.readAllBytes(path));
    }

    @Test
    @DisplayName("Should write all possible byte values")
    void shouldWriteAllPossibleByteValues() throws IOException {
        byte[] expected = new byte[256];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = (byte) i;
        }

        Path path = tempDir.resolve("all-bytes.bin");
        BinaryFileWriter.write(path, expected);
        assertArrayEquals(expected, Files.readAllBytes(path));
    }
}
