package io.huffman.cli;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

import io.huffman.benchmark.BenchmarkFormatter;
import io.huffman.benchmark.BenchmarkResult;
import io.huffman.compression.HuffmanCompressor;
import picocli.CommandLine.Command;

@Command(
        name = "compress",
        description = "Compress a file using Huffman coding."
)
public class CompressCommand extends AbstractFileCommand {

    @Override
    protected Path execute(Path input, Path outputDirectory) throws IOException {
        return HuffmanCompressor.compress(input, outputDirectory);
    }

    @Override
    protected Consumer<BenchmarkResult> benchmarkFormatter() {
        return BenchmarkFormatter::printCompression;
    }

    @Override
    protected String successMessage() {
        return "File compressed successfully.";
    }

    @Override
    protected String operationName() {
        return "Compression";
    }
}