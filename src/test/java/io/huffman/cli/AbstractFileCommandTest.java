package io.huffman.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.huffman.benchmark.BenchmarkResult;

class AbstractFileCommandTest {

    @Test
    @DisplayName("Should throw an IllegalStateException when the operation fails")
    void runShouldThrowIllegalStateExceptionWhenOperationFails() {
        TestFileCommand command = new TestFileCommand();
        command.input = Path.of("input.bin");

        IllegalStateException exception = assertThrows(IllegalStateException.class, command::run);
        assertEquals("Test operation failed: Input could not be read.", exception.getMessage());
        assertEquals(IOException.class, exception.getCause().getClass());
        assertEquals("Input could not be read.", exception.getCause().getMessage());
    }

    private static class TestFileCommand extends AbstractFileCommand {

        @Override
        protected Path execute(Path input, Path outputDirectory) throws IOException {
            throw new IOException("Input could not be read.");
        }

        @Override
        protected Consumer<BenchmarkResult> benchmarkFormatter() {
            return result -> {
            };
        }

        @Override
        protected String successMessage() {
            return "Operation completed successfully.";
        }

        @Override
        protected String operationName() {
            return "Test operation";
        }
    }
}
