package io.huffman.cli;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

import io.huffman.benchmark.BenchmarkFormatter;
import io.huffman.benchmark.BenchmarkResult;
import io.huffman.compression.HuffmanDecompressor;
import picocli.CommandLine.Command;

@Command(
        name = "decompress",
        description = "Decompress a Huffman-compressed file."
)
public class DecompressCommand extends AbstractFileCommand {

    @Override
    protected Path execute(Path input, Path outputDirectory) throws IOException {
        return HuffmanDecompressor.decompress(input, outputDirectory);
    }

    @Override
    protected Consumer<BenchmarkResult> benchmarkFormatter() {
        return BenchmarkFormatter::printDecompression;
    }

    @Override
    protected String successMessage() {
        return "File decompressed successfully.";
    }

    @Override
    protected String operationName() {
        return "Decompression";
    }
}