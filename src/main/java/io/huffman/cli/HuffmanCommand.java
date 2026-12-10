package io.huffman.cli;

import picocli.CommandLine.Command;

@Command(
        name = "huffman",
        version = "1.0.0",
        mixinStandardHelpOptions = true,
        description = "Huffman file compression utility.",
        subcommands = {CompressCommand.class, DecompressCommand.class}
)
public class HuffmanCommand {
}
