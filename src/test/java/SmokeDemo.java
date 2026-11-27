import dev.satya.rle.Find;

/**
 * Small dependency-free smoke-test runner.
 *
 * The comprehensive automated test suite lives under src/test.
 */
public final class SmokeDemo {

    private SmokeDemo() {
    }

    public static void main(String[] args) {
        String input = "aaabbbbcccfffwwwwwrr";
        System.out.println(Find.compress(input)); // a3b4c3f3w5r2
        System.out.println(Find.compress("😀😀😀")); // 😀3
    }
}
