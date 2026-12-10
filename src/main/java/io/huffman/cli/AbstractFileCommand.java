package io.huffman.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

import io.huffman.benchmark.BenchmarkResult;
import io.huffman.benchmark.BenchmarkTimer;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

public abstract class AbstractFileCommand implements Runnable {

    @Parameters(index = "0", description = "Input file.")
    protected Path input;

    @Option(names = {"-o", "--output"}, description = "Output directory.")
    protected Path outputDirectory;

    @Option(names = {"-b", "--benchmark"}, description = "Display operation statistics.")
    protected boolean benchmark;

    @Override
    public void run() {
        try {
            long inputSize = benchmark ? Files.size(input) : 0;

            BenchmarkTimer timer = benchmark ? new BenchmarkTimer() : null;
            if (timer != null) {
                timer.start();
            }

            Path output = execute(input, outputDirectory);
            long elapsedTime = timer != null ? timer.stop() : 0;

            System.out.println(successMessage());

            if (benchmark) {
                long outputSize = Files.size(output);
                BenchmarkResult result = new BenchmarkResult(inputSize, outputSize, elapsedTime);
                benchmarkFormatter().accept(result);
            }

        } catch (IOException exception) {
            throw new IllegalStateException(operationName() + " failed: " + exception.getMessage(), exception);
        }
    }

    protected abstract Path execute(Path input, Path outputDirectory) throws IOException;

    protected abstract Consumer<BenchmarkResult> benchmarkFormatter();

    protected abstract String successMessage();

    protected abstract String operationName();
}
