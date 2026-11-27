# Modern Java Unicode Run-Length Encoding

A lightweight, Unicode code-point-aware Run-Length Encoding (RLE) implementation built with modern Java.

The project explores a clean Java implementation using immutable records, a single-pass algorithm, Unicode-aware string traversal, automated testing, and JMH benchmarking.

## Features

- **Unicode-aware processing** — traverses strings by Unicode code point rather than individual UTF-16 `char` values.
- **Single-pass algorithm** — processes the input in linear time.
- **Immutable data model** — represents encoded runs using a Java record.
- **Modern Java** — targets Java 27.
- **Automated testing** — includes JUnit 5 tests for normal input, Unicode, supplementary characters, and edge cases.
- **JMH benchmarks** — compares direct `StringBuilder`, record-based, and precompiled-regex implementations.
- **Clean separation** — production code, tests, and benchmarks have independent source directories.

## Example

### Input

```text
aaabbbbcccfffwwwwwrr
```

### Output

```text
a3b4c3f3w5r2
```

Unicode example:

```java
String input = "😀😀😀";
System.out.println(Find.compress(input));
```

Output:

```text
😀3
```

Each run consists of a Unicode code point followed by its consecutive occurrence count.

## How it works

The implementation traverses the input using:

- `String.codePointAt(index)` to read a Unicode code point.
- `Character.charCount(codePoint)` to advance correctly through UTF-16.
- `StringBuilder` to construct the encoded output.
- `SRun` to represent an immutable code-point/count pair.

The algorithm maintains the current code point and its occurrence count. When a different code point is encountered, the previous run is appended to the result.

### Complexity

Let `n` be the number of UTF-16 code units in the input.

| Property | Complexity |
|---|---|
| Time | O(n) |
| Traversal auxiliary space | O(1) |
| Output space | O(k) |

Here, `k` is the size of the encoded output.

## Project structure

```text
modern-java-unicode-rle/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── dev/satya/rle/
│   │           ├── Find.java
│   │           └── SRun.java
│   │
│   ├── test/
│   │   └── java/
│   │       └── dev/satya/rle/
│   │           ├── FindTest.java
│   │           ├── SRunTest.java
│   │           └── SmokeDemo.java
│   │
│   └── jmh/
│       └── java/
│           └── dev/satya/rle/
│               └── CompressionBenchmark.java
│
├── pom.xml
└── README.md
```

## Requirements

- JDK 27
- Apache Maven 3.9+
- Git (optional)

## Build

Clone the repository:

```bash
git clone https://github.com/devsatya/modern-java-unicode-rle.git
cd modern-java-unicode-rle
```

Build the project:

```bash
mvn clean package
```

The production JAR is generated at:

```text
target/modern-java-unicode-rle-1.0.0.jar
```

The production artifact contains only the production classes:

```text
dev/satya/rle/Find.class
dev/satya/rle/SRun.class
```

## Run tests

Execute the automated test suite:

```bash
mvn clean test
```

The current test suite contains **31 tests**:

| Test class | Tests |
|---|---:|
| FindTest | 18 |
| SRunTest | 13 |
| **Total** | **31** |

The tests cover:

- Repeated and non-repeated characters.
- Empty and null input.
- BMP Unicode characters.
- Supplementary Unicode characters, including emoji.
- Maximum Unicode code point.
- Isolated high and low surrogate values.
- Large repeated and non-repeating inputs.
- `SRun` validation and output behavior.

## Run the smoke demo

`SmokeDemo` is a small dependency-free demonstration located under the test source tree.

It is not part of the production JAR or the automated JUnit test suite.

## Benchmarking

JMH is isolated in a Maven profile so benchmark dependencies do not enter the normal production build.

Build the benchmark artifact:

```bash
mvn -Pbenchmarks clean package
```

List available benchmarks:

```bash
java -jar target/modern-java-unicode-rle-1.0.0-benchmarks.jar -l
```

Run all benchmarks:

```bash
java -jar target/modern-java-unicode-rle-1.0.0-benchmarks.jar \
  'dev.satya.rle.CompressionBenchmark.*'
```

### Implementations compared

| Benchmark | Description |
|---|---|
| `directStringBuilder` | Direct StringBuilder-based implementation |
| `recordBased` | Implementation using the immutable `SRun` record |
| `precompiledRegex` | Precompiled regular-expression approach |

The current benchmark datasets include repetitive, mixed, and unique inputs at sizes 64 and 4096.

**Benchmark interpretation:** Results depend on the JVM, hardware, input characteristics, warmup, and measurement conditions. The current results are exploratory and do not establish a universal performance advantage for any implementation. The current datasets should also be expanded with representative Unicode inputs before making Unicode-specific performance claims.

## Unicode behavior and limitations

Java strings use UTF-16 encoding. This implementation processes Unicode code points rather than individual UTF-16 code units.

A Unicode code point is not necessarily a user-perceived character (grapheme cluster). For example, a character containing a base letter and a combining mark can consist of multiple code points.

The implementation preserves isolated surrogate values encountered in Java strings.

**Important:** The output format is intended for demonstration and display. It is not a uniquely decodable serialization format for arbitrary input. For example, digits in the input can make the encoded representation ambiguous. A separate escaping or length-prefixed format would be needed for reliable round-trip decoding.

## Technology stack

- Java 27
- Maven
- JUnit Jupiter 5
- JMH 1.37
- Java Records
- Unicode code-point APIs
- StringBuilder

## License

Add your chosen open-source license here. For example, MIT License.

---

**Author:** Satya Neti  
**Project:** Modern Java Unicode Run-Length Encoding
