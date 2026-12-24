package io.huffman.format;

import io.huffman.common.Checks;
import io.huffman.configuration.HuffmanConfiguration;
import io.huffman.model.EncodedData;
import io.huffman.model.FrequenciesData;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

public record HuffmanContent(FrequenciesData frequenciesData, EncodedData encodedData) {

    public HuffmanContent {
        Objects.requireNonNull(frequenciesData, "FrequenciesData cannot be null.");
        Objects.requireNonNull(encodedData, "EncodedData cannot be null.");
    }

    public byte[] formatToBytes() {
        byte[] huffmanConfigurationBytes = HuffmanConfiguration.formatToBytes();
        byte[] frequenciesBytes = frequenciesData.formatToBytes();
        byte[] encodedDataBytes = encodedData.formatToBytes();

        int requiredBytes =
                huffmanConfigurationBytes.length
                        + frequenciesBytes.length
                        + encodedDataBytes.length;

        ByteBuffer buffer = ByteBuffer.allocate(requiredBytes).order(ByteOrder.BIG_ENDIAN);
        buffer.put(huffmanConfigurationBytes).put(frequenciesBytes).put(encodedDataBytes);
        return buffer.array();
    }

    public static HuffmanContent parseHeader(byte[] bytes) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        HuffmanConfiguration.ensureValidConfiguration(buffer);

        FrequenciesData frequenciesData = FrequenciesData.fromRawBytes(buffer);
        EncodedData encodedData = EncodedData.fromRawBytes(buffer);

        Checks.require(!buffer.hasRemaining(), "Trailing bytes found.");
        return new HuffmanContent(frequenciesData, encodedData);
    }
}
