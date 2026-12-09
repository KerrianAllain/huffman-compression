package io.huffman.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class BinaryFileWriter {
    
    public static void write(Path path, byte[] bytes) throws IOException {
        Objects.requireNonNull(path, "Path cannot be null.");
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        Files.write(path, bytes);
    }

    private BinaryFileWriter() {
    }
}
