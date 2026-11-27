
package dev.satya.rle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SRunTest {

    @Test
    void shouldCreateValidRun() {
        SRun run = new SRun('a', 5);

        assertEquals('a', run.codePoint());
        assertEquals(5, run.count());
    }

    @Test
    void shouldRejectNegativeCodePoint() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SRun(-1, 1)
        );
    }

    @Test
    void shouldRejectCodePointAboveUnicodeMaximum() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SRun(0x110000, 1)
        );
    }

    @Test
    void shouldRejectZeroCount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SRun('a', 0)
        );
    }

    @Test
    void shouldRejectNegativeCount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SRun('a', -1)
        );
    }

    @Test
    void shouldAcceptMaximumUnicodeCodePoint() {
        SRun run = new SRun(0x10FFFF, 1);

        assertEquals(0x10FFFF, run.codePoint());
    }

    @Test
    void shouldAcceptSurrogateCodePoint() {
        SRun run = new SRun(0xD800, 1);

        assertEquals(0xD800, run.codePoint());
    }

    @Test
    void shouldAppendRunToStringBuilder() {
        SRun run = new SRun('a', 5);

        StringBuilder target = new StringBuilder();

        run.appendTo(target);

        assertEquals("a5", target.toString());
    }

    @Test
    void shouldAppendSupplementaryCharacter() {
        int emoji = 0x1F600;

        SRun run = new SRun(emoji, 3);

        StringBuilder target = new StringBuilder();

        run.appendTo(target);

        assertEquals("😀3", target.toString());
    }

    @Test
    void shouldRejectNullStringBuilder() {
        SRun run = new SRun('a', 1);

        assertThrows(
                NullPointerException.class,
                () -> run.appendTo(null)
        );
    }

    @Test
    void shouldReturnEncodedRepresentation() {
        SRun run = new SRun('x', 10);

        assertEquals("x10", run.encoded());
    }

    @Test
    void shouldSupportRecordValueEquality() {
        SRun first = new SRun('a', 5);
        SRun second = new SRun('a', 5);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldDistinguishDifferentRuns() {
        SRun first = new SRun('a', 5);
        SRun second = new SRun('a', 6);

        assertNotEquals(first, second);
    }
}
