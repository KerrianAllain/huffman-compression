package io.huffman.compression;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;

import io.huffman.algorithm.HuffmanFrequencyCounter;
import io.huffman.algorithm.HuffmanTree;
import io.huffman.codec.HuffmanDecoder;
import io.huffman.common.Checks;
import io.huffman.common.FileDestinationResolver;
import io.huffman.format.HuffmanHeaderReadResult;
import io.huffman.format.HuffmanHeaderReader;
import io.huffman.io.BinaryFileReader;
import io.huffman.io.BinaryFileWriter;
import io.huffman.model.HuffmanNode;

public final class HuffmanDecompressor {

    public static Path decompress(Path input, Path output) throws IOException {
        Path destination = FileDestinationResolver.resolveDecompressionDestination(input, output);

        byte[] bytes = BinaryFileReader.read(input);

        HuffmanHeaderReadResult result = HuffmanHeaderReader.readHeader(bytes);
        byte[] encodedBytes = Arrays.copyOfRange(bytes, result.dataOffset(), bytes.length);

        Optional<HuffmanNode> root = HuffmanTree.build(result.header().frequencies());
        byte[] decodedBytes = extractDecodedBytes(result, encodedBytes, root);

        validateDecodedFrequencies(decodedBytes, result.header().frequencies());
        BinaryFileWriter.write(destination, decodedBytes);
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
        return root.isEmpty()
                ? new byte[0]
                : HuffmanDecoder.decode(
                        encodedBytes,
                        result.header().originalSize(),
                        result.header().encodedBitSize(),
                        root.get()
                );
    }

    private HuffmanDecompressor() {
    }
}
