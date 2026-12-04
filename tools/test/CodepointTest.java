import dev.oparlth.uninput.core.Codepoint;
import dev.oparlth.uninput.core.InputSession;
import dev.oparlth.uninput.core.InputState;

/**
 * Plain JVM checks for the Unicode/presentation rules of the keyboard.
 * No Android SDK needed -- run with tools/test.ps1.
 */
public final class CodepointTest {

    private static int failures = 0;
    private static int checks = 0;

    public static void main(String[] args) {
        parse();
        scalars();
        invisibility();
        display();
        hexDigits();
        inputState();
        inputSession();

        System.out.println();
        if (failures == 0) {
            System.out.println("PASS  " + checks + " checks");
        } else {
            System.out.println("FAIL  " + failures + " of " + checks + " checks");
            System.exit(1);
        }
    }

    private static void parse() {
        expect("parse 4F60", Codepoint.parse("4F60"), 0x4F60);
        expect("parse 1F600", Codepoint.parse("1F600"), 0x1F600);
        expect("parse 0", Codepoint.parse("0"), 0);
        expect("parse empty", Codepoint.parse(""), -1);
        expect("parse null", Codepoint.parse(null), -1);
        expect("parse non-hex", Codepoint.parse("GG"), -1);
        expect("parse 7 digits", Codepoint.parse("1234567"), -1);
        expect("parse lowercase", Codepoint.parse("ab"), 0xAB);
    }

    private static void scalars() {
        check("U+0000 is scalar", Codepoint.isScalar(0));
        check("U+D7FF is scalar", Codepoint.isScalar(0xD7FF));
        check("U+D800 rejected", !Codepoint.isScalar(0xD800));
        check("U+DFFF rejected", !Codepoint.isScalar(0xDFFF));
        check("U+E000 is scalar", Codepoint.isScalar(0xE000));
        check("U+10FFFF is scalar", Codepoint.isScalar(0x10FFFF));
        check("U+110000 rejected", !Codepoint.isScalar(0x110000));
        check("negative rejected", !Codepoint.isScalar(-1));
    }

    private static void invisibility() {
        check("space invisible", Codepoint.isInvisible(0x20));
        check("NBSP invisible", Codepoint.isInvisible(0xA0));
        check("ideographic space invisible", Codepoint.isInvisible(0x3000));
        check("newline invisible", Codepoint.isInvisible(0x0A));
        check("C1 control invisible", Codepoint.isInvisible(0x85));
        check("zero width space invisible", Codepoint.isInvisible(0x200B));
        check("combining acute invisible", Codepoint.isInvisible(0x0301));
        check("BOM invisible", Codepoint.isInvisible(0xFEFF));
        check("Han visible", !Codepoint.isInvisible(0x4E00));
        check("emoji visible", !Codepoint.isInvisible(0x1F600));
        check("letter A visible", !Codepoint.isInvisible(0x41));
    }

    private static void display() {
        expect("pad U+0041", Codepoint.displayCode(0x41), "0041");
        expect("U+4E00", Codepoint.displayCode(0x4E00), "4E00");
        expect("U+1F600", Codepoint.displayCode(0x1F600), "1F600");
        expect("U+0", Codepoint.displayCode(0), "0000");
        expect("glyph length BMP", Codepoint.toText(0x4E00).length(), 1);
        expect("glyph length astral", Codepoint.toText(0x1F600).length(), 2);
    }

    private static void hexDigits() {
        expect("lowercase hex key", Codepoint.toHex('a'), "A");
        expect("digit hex key", Codepoint.toHex('7'), "7");
    }

    private static void inputState() {
        InputState empty = InputState.empty();
        check("empty state", empty.isEmpty() && empty.codePoint == -1 && !empty.valid);

        InputState a = InputState.fromDigits("41");
        check("A valid", a.valid && a.codePoint == 0x41 && !a.invisible);
        check("A code text", a.codeText().equals("U+0041"));

        InputState surrogate = InputState.fromDigits("D800");
        check("surrogate invalid", !surrogate.valid && surrogate.codePoint == 0xD800);

        InputState space = InputState.fromDigits("20");
        check("space invisible", space.valid && space.invisible);

        InputState tooLong = InputState.fromDigits("1234567");
        check("state truncates to six", tooLong.digits.length() == 6
                && tooLong.codePoint == 0x123456);
    }

    private static void inputSession() {
        InputSession session = new InputSession();
        check("session starts empty", session.isEmpty());

        for (int i = 0; i < 6; i++) {
            check("append " + i, session.append('A'));
        }
        check("six digits", session.state().digits.equals("AAAAAA"));
        check("seventh rejected", !session.append('B'));

        check("backspace", session.backspace());
        expect("five digits", session.state().digits.length(), 5);
        while (session.backspace()) {
            // drain
        }
        check("drained", session.isEmpty() && session.state().codePoint == -1);
        check("backspace empty false", !session.backspace());

        session.append('4');
        session.append('F');
        session.append('6');
        session.append('0');
        check("4F60", session.state().codePoint == 0x4F60);
        session.clear();
        check("clear", session.isEmpty());
    }

    private static void expect(String label, int actual, int expected) {
        checks++;
        if (actual != expected) {
            failures++;
            System.out.println("FAIL  " + label + ": expected " + expected + ", got " + actual);
        } else {
            System.out.println("ok    " + label);
        }
    }

    private static void expect(String label, String actual, String expected) {
        checks++;
        if (!expected.equals(actual)) {
            failures++;
            System.out.println("FAIL  " + label + ": expected \"" + expected + "\", got \"" + actual + "\"");
        } else {
            System.out.println("ok    " + label);
        }
    }

    private static void check(String label, boolean condition) {
        checks++;
        if (!condition) {
            failures++;
            System.out.println("FAIL  " + label);
        } else {
            System.out.println("ok    " + label);
        }
    }
}
