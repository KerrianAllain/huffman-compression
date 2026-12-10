# Huffman Coding Project

A Java implementation of the Huffman coding algorithm for lossless data compression.

Learn more about [Huffman coding](https://en.wikipedia.org/wiki/Huffman_coding).

**Author:** Kerrian ALLAIN

## Technologies

- **Java:** 25
- **Build tool:** Apache Maven
- **Testing:** JUnit 5

# Prerequisites

Before running the project, make sure you have installed:

- Java Development Kit (JDK) 25 or later.
- Apache Maven 3.9 or later.
- Git.

You can verify your installations with:

```sh
java --version
mvn --version
git --version
```

## Installation

Clone the repository :

```sh
git clone https://github.com/KerrianAllain/huffman-compression.git
```

Navigate to the project directory :

```sh
cd huffman-compression
```

## Build

Compile and package the project using Maven:

```sh
mvn clean package
```

## Usage

Usage instructions and examples will be added once the command-line interface is implemented.

The intended interface will provide commands to compress and decompress files.

## Tests

Run the test suite with:

```sh
mvn test
```

## Performance Evaluation

The project will include experiments to evaluate the effectiveness of Huffman coding on different types of files.

The evaluation will consider:

- Original and compressed file sizes.
- Compression ratio.
- Compression execution time.
- Decompression execution time.
- Data integrity after compression.

Results and comparisons with other compression methods will be documented here.

## Roadmap

- [X] Implement Huffman tree construction.
- [X] Implement binary code generation.
- [X] Implement the encoder and decoder.
- [X] Implement binary file handling.
- [X] Design the compressed file format.
- [X] Add file compression and decompression.
- [X] Add performance benchmarks.
- [] Compare results with standard compression tools.