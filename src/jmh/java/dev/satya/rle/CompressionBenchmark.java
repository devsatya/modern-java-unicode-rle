package dev.satya.rle;

import org.openjdk.jmh.annotations.*;

import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Compares three run-length encoding implementations:
 * 1. Production record-based implementation.
 * 2. Direct StringBuilder implementation.
 * 3. Precompiled regular-expression implementation.
 *
 * ASCII datasets ensure equivalent character-unit processing.
 */
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
@State(Scope.Thread)
public class CompressionBenchmark {

    private static final Pattern RUN_PATTERN =
            Pattern.compile("(?s)(.)\\1*");

    @Param({"REPETITIVE", "MIXED", "UNIQUE"})
    public String dataset;

    @Param({"64", "4096"})
    public int size;

    private String input;

    @Setup(Level.Trial)
    public void setup() {
        input = switch (dataset) {
            case "REPETITIVE" -> "a".repeat(size);
            case "MIXED" -> mixedInput(size);
            case "UNIQUE" -> uniqueAsciiInput(size);
            default -> throw new IllegalArgumentException(
                    "Unknown dataset: " + dataset);
        };
    }

    @Benchmark
    public String recordBased() {
        return Find.compress(input);
    }

    @Benchmark
    public String directStringBuilder() {
        return compressDirect(input);
    }

    @Benchmark
    public String precompiledRegex() {
        Matcher matcher = RUN_PATTERN.matcher(input);
        StringBuilder result = new StringBuilder(input.length());

        while (matcher.find()) {
            String run = matcher.group();
            result.append(run.charAt(0)).append(run.length());
        }

        return result.toString();
    }

    private static String compressDirect(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder(text.length());

        int previousCodePoint = text.codePointAt(0);
        int count = 1;
        int index = Character.charCount(previousCodePoint);

        while (index < text.length()) {
            int currentCodePoint = text.codePointAt(index);
            index += Character.charCount(currentCodePoint);

            if (currentCodePoint == previousCodePoint) {
                count++;
            } else {
                result.appendCodePoint(previousCodePoint).append(count);
                previousCodePoint = currentCodePoint;
                count = 1;
            }
        }

        result.appendCodePoint(previousCodePoint).append(count);
        return result.toString();
    }

    private static String mixedInput(int size) {
        StringBuilder builder = new StringBuilder(size);
        String alphabet = "aaabbbccddeeffgghhiijj";

        while (builder.length() < size) {
            builder.append(alphabet);
        }

        return builder.substring(0, size);
    }

    private static String uniqueAsciiInput(int size) {
        StringBuilder builder = new StringBuilder(size);

        for (int i = 0; i < size; i++) {
            builder.append((char) (33 + (i % 90)));
        }

        return builder.toString();
    }
}
