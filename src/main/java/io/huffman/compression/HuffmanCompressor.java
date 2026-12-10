package io.huffman.compression;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;

import io.huffman.algorithm.HuffmanCode;
import io.huffman.algorithm.HuffmanFrequencyCounter;
import io.huffman.algorithm.HuffmanTree;
import io.huffman.codec.HuffmanEncoder;
import io.huffman.common.FileDestinationResolver;
import io.huffman.format.HuffmanHeader;
import io.huffman.format.HuffmanHeaderWriter;
import io.huffman.io.BinaryFileReader;
import io.huffman.io.BinaryFileWriter;

public final class HuffmanCompressor {

    public static Path compress(Path input, Path output) throws IOException {
        Path destination = FileDestinationResolver.resolveCompressionDestination(input, output);

        byte[] bytes = BinaryFileReader.read(input);
        long[] frequencies = HuffmanFrequencyCounter.count(bytes);

        String[] codes = generateCodes(frequencies);
        byte[] encodedBytes = HuffmanEncoder.encode(bytes, codes);
        byte[] headerBytes = createHeaderBytes(bytes.length, frequencies, codes);
        byte[] compressedBytes = merge(headerBytes, encodedBytes);

        BinaryFileWriter.write(destination, compressedBytes);
        return destination;
    }

    private static String[] generateCodes(long[] frequencies) {
        return HuffmanTree.build(frequencies)
                .map(HuffmanCode::generateCodes)
                .orElseGet(() -> new String[256]);
    }

    private static long calculateEncodedBitSize(long[] frequencies, String[] codes) {
        long encodedBitSize = 0;
        for (int symbol = 0; symbol < frequencies.length; symbol++) {
            if (frequencies[symbol] == 0) {
                continue;
            }

            long frequency = frequencies[symbol];
            long codeLength = codes[symbol].length();
            encodedBitSize = Math.addExact(encodedBitSize, Math.multiplyExact(frequency, codeLength));
        }
        return encodedBitSize;
    }

    private static byte[] createHeaderBytes(int bytesLength, long[] frequencies, String[] codes) {
        return HuffmanHeaderWriter.writeHeader(new HuffmanHeader(
                HuffmanHeader.CURRENT_VERSION,
                bytesLength,
                frequencies,
                calculateEncodedBitSize(frequencies, codes)
        ));
    }

    private static byte[] merge(byte[] headerBytes, byte[] encodedBytes) {
        int compressedSize = Math.addExact(headerBytes.length, encodedBytes.length);
        byte[] compressedBytes = Arrays.copyOf(headerBytes, compressedSize);
        System.arraycopy(encodedBytes, 0, compressedBytes, headerBytes.length, encodedBytes.length);
        return compressedBytes;
    }

    private HuffmanCompressor() {
    }
}
