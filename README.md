# Modern Java Unicode Run-Length Encoding

[![Java](https://img.shields.io/badge/Java-27-orange?logo=openjdk)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-Build-blue?logo=apachemaven)](https://maven.apache.org/)
[![JUnit](https://img.shields.io/badge/Tests-JUnit%205-green?logo=junit5)](https://junit.org/junit5/)
[![JMH](https://img.shields.io/badge/Benchmarks-JMH-purple)](https://github.com/openjdk/jmh)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A modern Java implementation of **Unicode-aware Run-Length Encoding (RLE)** using a single-pass algorithm, immutable records, and Java's Unicode code-point APIs.

This project explores how modern Java language features and standard library capabilities can be used to build a compact, readable, and testable algorithm.

It also includes automated testing and a separate JMH benchmarking profile for comparing alternative implementations.

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [How Run-Length Encoding Works](#how-run-length-encoding-works)
- [Examples](#examples)
- [Architecture](#architecture)
- [Implementation Details](#implementation-details)
- [Unicode Handling](#unicode-handling)
- [Complexity Analysis](#complexity-analysis)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
- [Build and Test](#build-and-test)
- [Smoke Demo](#smoke-demo)
- [JMH Benchmarking](#jmh-benchmarking)
- [Benchmark Interpretation](#benchmark-interpretation)
- [Limitations](#limitations)
- [Future Improvements](#future-improvements)
- [Technology Stack](#technology-stack)
- [License](#license)

---

## Overview

Run-Length Encoding is a simple compression technique that represents consecutive repetitions of the same value as a single value followed by its occurrence count.

For example:

**Input**

```text
aaabbbbcccfffwwwwwrr
```

**Output**

```text
a3b4c3f3w5r2
```

This implementation processes Java strings using Unicode code points instead of treating every UTF-16 code unit as an independent character.

The core implementation consists of:

- `Find` — performs the single-pass compression.
- `SRun` — represents an immutable encoded run using a Java record.

The project deliberately keeps the production implementation small while maintaining separate test and benchmark source sets.

## Features

- **Unicode-aware processing:** Uses Unicode code-point traversal rather than ordinary UTF-16 character iteration.
- **Single-pass algorithm:** Processes the input in linear time.
- **Immutable data model:** Uses Java records to represent encoded runs.
- **Modern Java APIs:** Uses `String.codePointAt`, `Character.charCount`, and `StringBuilder.appendCodePoint`.
- **Input edge-case handling:** Covers null, empty, supplementary characters, and isolated surrogate values.
- **Automated testing:** Uses JUnit 5.
- **Performance experimentation:** Includes JMH benchmarks.
- **Clean Maven architecture:** Separates production code, tests, and benchmarks.
- **No runtime dependencies:** The production implementation uses only the Java standard library.

## How Run-Length Encoding Works

The algorithm maintains two pieces of state:

1. The previously encountered Unicode code point.
2. The number of consecutive occurrences of that code point.

When the next code point matches the previous one, the count increases.

When a different code point is encountered, the previous run is appended to the output and a new run begins.

After processing the input, the final run is appended.

### Example

```text
Input:  aaabbbbccc

Runs:
       a → 3
       b → 4
       c → 3

Output: a3b4c3
```

## Examples

### 1. Repeated ASCII characters

```java
String input = "aaabbbbcccfffwwwwwrr";

String result = Find.compress(input);

System.out.println(result);
```

Output:

```text
a3b4c3f3w5r2
```

### 2. Supplementary Unicode characters

```java
String input = "😀😀😀";

String result = Find.compress(input);

System.out.println(result);
```

Output:

```text
😀3
```

### 3. Mixed Unicode input

```java
String input = "AAA😀😀BBBB";

System.out.println(Find.compress(input));
```

Output:

```text
A3😀2B4
```

### 4. Non-repeating characters

```java
String input = "abcdef";

System.out.println(Find.compress(input));
```

Output:

```text
a1b1c1d1e1f1
```

### 5. Empty and null input

```java
System.out.println(Find.compress(""));
System.out.println(Find.compress(null));
```

Both return an empty string.

## Architecture

The project has three independent source areas:

```text
modern-java-unicode-rle/
│
├── src/
│   │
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
├── .gitignore
├── LICENSE
├── pom.xml
└── README.md
```

### Production components

| Component | Responsibility |
|---|---|
| `Find` | Performs Unicode-aware RLE compression |
| `SRun` | Represents an immutable code-point/count pair |

### Test components

| Component | Responsibility |
|---|---|
| `FindTest` | Tests compression behavior and Unicode edge cases |
| `SRunTest` | Tests record validation and output behavior |
| `SmokeDemo` | Provides a simple executable demonstration |

### Benchmark component

`CompressionBenchmark` contains the JMH benchmark methods and their input datasets.

Benchmark dependencies are isolated in a dedicated Maven profile.

## Implementation Details

### Find.java

The `Find` class implements the compression algorithm.

Its traversal uses:

```java
int codePoint = input.codePointAt(index);
index += Character.charCount(codePoint);
```

This ensures that supplementary Unicode code points are processed correctly even though they occupy two UTF-16 code units.

The algorithm appends completed runs using the `SRun` abstraction.

### SRun.java

`SRun` is an immutable Java record:

```java
public record SRun(int codePoint, int count) {
    // Validation and output operations
}
```

It encapsulates:

- Unicode code-point validation.
- Positive occurrence-count validation.
- Appending a run to a `StringBuilder`.
- Producing the encoded representation of a run.

The record provides a compact data model without introducing a separate mutable class hierarchy.

## Unicode Handling

Java `String` uses UTF-16 internally.

A supplementary Unicode character is represented using a surrogate pair. Iterating with `charAt()` alone would process the two UTF-16 code units separately.

This implementation instead uses:

| API | Purpose |
|---|---|
| `String.codePointAt()` | Reads a Unicode code point |
| `Character.charCount()` | Determines the number of UTF-16 code units to advance |
| `StringBuilder.appendCodePoint()` | Appends a complete code point |

### Important distinction

Unicode code points are not the same as grapheme clusters.

For example, a visually combined character containing a base letter and a combining mark may consist of multiple code points.

This implementation operates at the code-point level, not the grapheme-cluster level.

It also preserves isolated surrogate values encountered in Java strings.

## Complexity Analysis

Let:

- `n` represent the input length in UTF-16 code units.
- `k` represent the resulting encoded output length.

| Property | Complexity |
|---|---|
| Time complexity | O(n) |
| Traversal auxiliary space | O(1) |
| Output space | O(k) |

Each code point is visited once, and each completed run is appended once.

The output buffer requires additional space proportional to the encoded result.

## Requirements

| Requirement | Version |
|---|---|
| Java Development Kit | 27 |
| Apache Maven | 3.9+ |
| JUnit Jupiter | 5.11.4 |
| JMH | 1.37 |

The project uses Java 27 as its compiler release target.

## Getting Started

Clone the repository:

```bash
git clone https://github.com/devsatya/modern-java-unicode-rle.git
```

Navigate into the project:

```bash
cd modern-java-unicode-rle
```

Check Java:

```bash
java -version
```

Check Maven:

```bash
mvn -version
```

## Build and Test

### Build the production artifact

```bash
mvn clean package
```

The resulting production JAR is:

```text
target/modern-java-unicode-rle-1.0.0.jar
```

The normal production build does not include JMH dependencies.

### Run automated tests

```bash
mvn clean test
```

### Current test coverage

The current test suite contains 31 automated tests.

| Test class | Test count |
|---|---:|
| `FindTest` | 18 |
| `SRunTest` | 13 |
| **Total** | **31** |

Test scenarios include:

- Repeated characters.
- Non-repeating characters.
- Empty input.
- Null input.
- BMP Unicode characters.
- Supplementary Unicode characters.
- Maximum Unicode code point.
- Isolated high surrogate.
- Isolated low surrogate.
- Surrogate-pair handling.
- Large repeated input.
- Large non-repeating input.
- Record validation.
- Run encoding and append behavior.

**Verified build result:** 31 tests passed, with zero failures, errors, or skipped tests.

## Smoke Demo

The `SmokeDemo` class provides a small executable example.

It is located under the test source tree and is not part of the production artifact.

You can execute its `main` method directly from your IDE.

## JMH Benchmarking

The project includes a separate JMH benchmarking profile.

This keeps benchmark dependencies out of the normal production build.

### Build the benchmark artifact

```bash
mvn -Pbenchmarks clean package
```

The benchmark JAR is generated at:

```text
target/modern-java-unicode-rle-1.0.0-benchmarks.jar
```

### List available benchmarks

```bash
java -jar target/modern-java-unicode-rle-1.0.0-benchmarks.jar -l
```

### Run all benchmarks

```bash
java -jar target/modern-java-unicode-rle-1.0.0-benchmarks.jar \
  'dev.satya.rle.CompressionBenchmark.*'
```

### Benchmark implementations

| Benchmark | Description |
|---|---|
| `directStringBuilder` | Direct StringBuilder-based implementation |
| `recordBased` | Implementation using the immutable `SRun` record |
| `precompiledRegex` | Precompiled regular-expression approach |

### Benchmark datasets

The current benchmark uses three input categories:

| Dataset | Description |
|---|---|
| `REPETITIVE` | Inputs containing long consecutive runs |
| `MIXED` | Inputs containing a mixture of repeated values |
| `UNIQUE` | Inputs containing non-repeating values |

The current input sizes are:

- 64
- 4096

## Benchmark Interpretation

The benchmark is intended to explore implementation differences rather than establish a universal performance ranking.

The initial benchmark was executed with:

- JDK 27.0.1.1
- JMH 1.37
- 3 warmup iterations
- 5 measurement iterations
- 2 forks
- 1 benchmark thread

The measurements show that throughput varies significantly with input characteristics and implementation strategy.

The record-based implementation and direct StringBuilder implementation produced broadly comparable results in several tested scenarios.

The regex implementation showed different throughput characteristics, particularly for larger inputs.

### Important benchmarking considerations

- Benchmark results are hardware- and JVM-dependent.
- Throughput alone does not describe allocation behavior.
- JVM warmup and compilation influence results.
- Confidence intervals should be considered when comparing implementations.
- The current benchmark datasets are not sufficient to establish Unicode-specific performance characteristics.
- The record-based implementation should not be assumed to be faster simply because it uses records.

Further benchmarking should include representative Unicode datasets, allocation profiling, and additional measurement runs.

## Limitations

This project implements a compact, display-oriented RLE representation.

It is not a general-purpose lossless serialization format.

For example, input containing digits can make the encoded output ambiguous because the representation does not escape values or delimit counts.

A reliable decoder would require a defined encoding format, such as an escaping scheme or a length-prefixed representation.

Other limitations:

- Processing is based on Unicode code points, not grapheme clusters.
- The current benchmark datasets are not comprehensive Unicode benchmarks.
- The implementation does not perform Unicode normalization.
- The project does not claim a universal compression ratio or performance advantage.

## Future Improvements

Potential extensions include:

- A reversible encoding format with escaping or length prefixes.
- A matching Unicode-aware decoder.
- Grapheme-cluster-aware processing.
- Expanded Unicode benchmark datasets.
- Allocation profiling and memory analysis.
- Additional JDK-version comparisons.
- Continuous integration using GitHub Actions.
- Property-based and randomized testing.

These are possible future directions, not features currently implemented.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 27 | Core implementation |
| Java Records | Immutable run representation |
| Java Unicode APIs | Code-point-aware traversal |
| StringBuilder | Output construction |
| Apache Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| JMH | Performance benchmarking |
| Git and GitHub | Version control and project hosting |

## License

This project is licensed under the **MIT License**.

See the [LICENSE](LICENSE) file for details.

---

## Author

**Satya Neti**

GitHub: [@devsatya](https://github.com/devsatya)

Repository: [modern-java-unicode-rle](https://github.com/devsatya/modern-java-unicode-rle)

---

*Built to explore modern Java, Unicode correctness, clean implementation design, and JVM performance experimentation.*
    