package io.huffman.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class BinaryFileReader {

    public static byte[] read(Path path) throws IOException {
        Objects.requireNonNull(path, "Path cannot be null.");
        return Files.readAllBytes(path);
    }

    private BinaryFileReader() {
    }
}
