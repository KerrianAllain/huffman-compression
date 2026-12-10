package io.huffman;

import io.huffman.cli.HuffmanCommand;
import picocli.CommandLine;

public class Main {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new HuffmanCommand()).execute(args);
        System.exit(exitCode);
    }
}
