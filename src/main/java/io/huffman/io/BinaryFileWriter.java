package io.huffman.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class BinaryFileWriter {
    
    public static void write(Path path, byte[] bytes) throws IOException {
        Objects.requireNonNull(path, "Path cannot be null.");
        Objects.requireNonNull(bytes, "Bytes cannot be null.");

        createParentDirectory(path);
        Files.write(path, bytes);
    }

    private static void createParentDirectory(Path path) throws IOException {
        Path absolutePath = path.toAbsolutePath();
        Path parent = absolutePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private BinaryFileWriter() {
    }
}
