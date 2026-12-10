package io.huffman.common;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Function;

public final class FileDestinationResolver {

    private static final String COMPRESSED_EXTENSION = ".huff";

    public static Path resolveCompressionDestination(Path input, Path outputDirectory) {
        return resolveDestination(input, outputDirectory, inputFileName -> inputFileName + COMPRESSED_EXTENSION);
    }

    public static Path resolveDecompressionDestination(Path input, Path outputDirectory) {
        return resolveDestination(input, outputDirectory, FileDestinationResolver::resolveDecompressionFileName);
    }

    private static Path resolveDestination(Path input, Path outputDirectory, Function<Path, String> fileNameResolver) {
        String fileName = fileNameResolver.apply(resolveInputFileName(input));
        Checks.require(fileName.length() > COMPRESSED_EXTENSION.length(),
                "Input file must have a name before its extension.");
        return resolveOutput(input, outputDirectory, fileName);
    }

    private static String resolveDecompressionFileName(Path inputFileName) {
        String fileName = inputFileName.toString();
        Checks.require(fileName.endsWith(COMPRESSED_EXTENSION),
                "Input file must have a " + COMPRESSED_EXTENSION + " extension.");
        return fileName.substring(0, fileName.length() - COMPRESSED_EXTENSION.length());
    }

    private static Path resolveInputFileName(Path input) {
        Objects.requireNonNull(input, "Input cannot be null.");
        return Objects.requireNonNull(input.getFileName(), "Input must reference a file.");
    }

    private static Path resolveOutput(Path input, Path outputDirectory, String fileName) {
        Path directory = outputDirectory != null
                ? outputDirectory
                : Objects.requireNonNull(input.toAbsolutePath().getParent(),
                        "Input must have a parent directory.");
        Checks.require(Files.isDirectory(directory), "Output must be a directory.");
        return directory.resolve(fileName);
    }

    private FileDestinationResolver() {
    }
}
