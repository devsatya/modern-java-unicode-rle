
package dev.satya.rle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FindTest {

    @Test
    void shouldReturnEmptyForNullInput() {
        assertEquals("", Find.compress(null));
    }

    @Test
    void shouldReturnEmptyForEmptyInput() {
        assertEquals("", Find.compress(""));
    }

    @Test
    void shouldCompressSingleCharacter() {
        assertEquals("a1", Find.compress("a"));
    }

    @Test
    void shouldCompressRepeatedCharacters() {
        assertEquals("a3b2c1", Find.compress("aaabbc"));
    }

    @Test
    void shouldPreserveNonRepeatingCharacters() {
        assertEquals("a1b1c1d1", Find.compress("abcd"));
    }

    @Test
    void shouldHandleNumericCharacters() {
        assertEquals("13" + "22" + "31", Find.compress("111223"));
    }

    @Test
    void shouldHandleBmpUnicodeCharacters() {
        assertEquals("ä3ö2", Find.compress("äääöö"));
    }

    @Test
    void shouldHandleSupplementaryUnicodeCharacters() {
        assertEquals("😀2", Find.compress("😀😀"));
    }

    @Test
    void shouldHandleMixedBmpAndSupplementaryCharacters() {
        assertEquals("A1😀2B1", Find.compress("A😀😀B"));
    }

    @Test
    void shouldHandleMaximumUnicodeCodePoint() {
        String input = new String(Character.toChars(0x10FFFF));

        assertEquals(input + "2", Find.compress(input + input));
    }

    @Test
    void shouldPreserveIsolatedHighSurrogate() {
        String input = "\uD83D\uD83D";

        assertEquals("\uD83D2", Find.compress(input));
    }

    @Test
    void shouldPreserveIsolatedLowSurrogate() {
        String input = "\uDE00\uDE00";

        assertEquals("\uDE002", Find.compress(input));
    }

    @Test
    void shouldRecognizeValidSurrogatePairAsOneCodePoint() {
        String emoji = "\uD83D\uDE00";

        assertEquals(emoji + "2", Find.compress(emoji + emoji));
    }

    @Test
    void shouldTreatCombiningMarksAsSeparateCodePoints() {
        String input = "e\u0301e\u0301";

        assertEquals("e1\u03011e1\u03011", Find.compress(input));
    }

    @Test
    void shouldHandleAlternatingCharacters() {
        assertEquals("a1b1a1b1", Find.compress("abab"));
    }

    @Test
    void shouldHandleLongRepeatedRun() {
        String input = "a".repeat(100_000);

        assertEquals("a100000", Find.compress(input));
    }

    @Test
    void shouldHandleLargeNonRepeatingSequence() {
        String input = "ab".repeat(2_048);

        String expected = "a1b1".repeat(2_048);

        assertEquals(expected, Find.compress(input));
    }

    @Test
    void shouldHandleMultipleDifferentRuns() {
        assertEquals(
                "a5b1😀3c2",
                Find.compress("aaaaab😀😀😀cc")
        );
    }
}
