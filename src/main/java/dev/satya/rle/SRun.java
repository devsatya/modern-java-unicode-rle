package dev.satya.rle;

import java.util.Objects;

/**
 * Represents a consecutive run of identical Unicode code points.
 *
 * This type accepts every value recognized by Character.isValidCodePoint,
 * including surrogate code-point values. That permits the encoder to
 * preserve isolated UTF-16 surrogate code units found in Java Strings.
 *
 * @param codePoint Unicode code point represented by this run
 * @param count number of consecutive occurrences
 */
public record SRun(int codePoint, int count) {

    public SRun {
        if (!Character.isValidCodePoint(codePoint)) {
            throw new IllegalArgumentException(
                    "Invalid Unicode code point: " + codePoint);
        }

        if (count <= 0) {
            throw new IllegalArgumentException(
                    "Count must be positive: " + count);
        }
    }

    /**
     * Appends this run to the supplied builder.
     *
     * @param target destination builder; must not be null
     */
    public void appendTo(StringBuilder target) {
        Objects.requireNonNull(target, "target");

        target.appendCodePoint(codePoint).append(count);
    }

    /**
     * Returns this run's encoded representation.
     */
    public String encoded() {
        StringBuilder result = new StringBuilder();
        appendTo(result);
        return result.toString();
    }
}
