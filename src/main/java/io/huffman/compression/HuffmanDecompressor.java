package io.huffman.compression;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

import io.huffman.algorithm.HuffmanFrequencyCounter;
import io.huffman.algorithm.HuffmanTree;
import io.huffman.codec.HuffmanDecoder;
import io.huffman.common.Checks;
import io.huffman.format.HuffmanHeaderReadResult;
import io.huffman.format.HuffmanHeaderReader;
import io.huffman.io.BinaryFileReader;
import io.huffman.io.BinaryFileWriter;
import io.huffman.model.HuffmanNode;

public final class HuffmanDecompressor {

    public static void decompress(Path input, Path output) throws IOException {
        Path destination = resolveDestination(input, output);

        byte[] bytes = BinaryFileReader.read(input);

        HuffmanHeaderReadResult result = HuffmanHeaderReader.readHeader(bytes);
        byte[] encodedBytes = Arrays.copyOfRange(bytes, result.dataOffset(), bytes.length);

        Optional<HuffmanNode> root = HuffmanTree.build(result.header().frequencies());
        byte[] decodedBytes = extractDecodedBytes(result, encodedBytes, root);

        validateDecodedFrequencies(decodedBytes, result.header().frequencies());
        BinaryFileWriter.write(destination, decodedBytes);
    }

    private static Path resolveDestination(Path input, Path output) {
        Objects.requireNonNull(input, "Input cannot be null.");
        Path inputFileName = input.getFileName();
        Objects.requireNonNull(inputFileName, "Input must reference a file.");

        Path destination = output;
        if (destination == null) {
            String fileName = inputFileName.toString();
            Checks.require(fileName.endsWith(".huff"), "Input file must have a .huff extension.");
            String originalFileName = fileName.substring(0, fileName.length() - ".huff".length());
            destination = input.resolveSibling(originalFileName);
        }

        Checks.require(
                !input.toAbsolutePath().normalize().equals(destination.toAbsolutePath().normalize()),
                "Input and output paths must differ."
        );
        return destination;
    }

    private static void validateDecodedFrequencies(byte[] decodedBytes, long[] expectedFrequencies) {
        long[] actualFrequencies = HuffmanFrequencyCounter.count(decodedBytes);
        Checks.require(
                Arrays.equals(actualFrequencies, expectedFrequencies),
                "Decoded frequencies do not match header frequencies."
        );
    }

    private static byte[] extractDecodedBytes(HuffmanHeaderReadResult result, byte[] encodedBytes, Optional<HuffmanNode> root) {
        if (root.isEmpty()) {
            Checks.require(
                    result.header().originalSize() == 0 && result.header().encodedBitSize() == 0,
                    "Empty Huffman tree requires empty content."
            );
            return new byte[0];
        }

        return HuffmanDecoder.decode(
                encodedBytes,
                result.header().originalSize(),
                result.header().encodedBitSize(),
                root.get()
        );
    }

    private HuffmanDecompressor() {
    }
}
