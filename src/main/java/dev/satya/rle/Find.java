package dev.satya.rle;

/**
 * Run-Length Encoding over consecutive Unicode code points.
 *
 * Null and empty inputs are represented by the empty string.
 * The output format is intended for display/encoding, not guaranteed
 * to be uniquely decodable for arbitrary input (for example, digits).
 */
public final class Find {

    private Find() {
        throw new AssertionError("Utility class");
    }

    /**
     * Compresses consecutive identical Unicode code points.
     *
     * Iterates directly over the input String without creating an
     * intermediate int[] code-point array.
     *
     * Isolated UTF-16 surrogates are preserved as individual values.
     *
     * @param input input text, possibly null
     * @return run-length encoded text, or "" for null/empty input
     */
    public static String compress(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        // A conservative initial capacity. StringBuilder grows as needed.
        StringBuilder result = new StringBuilder(input.length());

        int previousCodePoint = input.codePointAt(0);
        int count = 1;
        int index = Character.charCount(previousCodePoint);

        while (index < input.length()) {
            int currentCodePoint = input.codePointAt(index);
            index += Character.charCount(currentCodePoint);

            if (currentCodePoint == previousCodePoint) {
                count++;
            } else {
                appendRun(result, previousCodePoint, count);
                previousCodePoint = currentCodePoint;
                count = 1;
            }
        }

        appendRun(result, previousCodePoint, count);
        return result.toString();
    }

    private static void appendRun(
            StringBuilder result, int codePoint, int count) {
        new SRun(codePoint, count).appendTo(result);
    }
}
