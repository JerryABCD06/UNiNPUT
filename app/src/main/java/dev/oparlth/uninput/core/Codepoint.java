package dev.oparlth.uninput.core;

/**
 * Pure Unicode/presentation logic of the keyboard. No Android dependencies, so
 * it is covered by a plain JVM test (tools/test.ps1).
 */
public final class Codepoint {

    public static final int MAX_DIGITS = 6;
    public static final int MAX_CODE_POINT = 0x10FFFF;

    private Codepoint() {
    }

    /** Parses 1..6 hex digits; returns -1 when the buffer is not a number. */
    public static int parse(String digits) {
        if (digits == null || digits.isEmpty() || digits.length() > MAX_DIGITS) {
            return -1;
        }
        try {
            return Integer.parseInt(digits, 16);
        } catch (NumberFormatException error) {
            return -1;
        }
    }

    /** A Unicode scalar value: in range and not a surrogate. */
    public static boolean isScalar(int codePoint) {
        return codePoint >= 0
                && codePoint <= MAX_CODE_POINT
                && !(codePoint >= 0xD800 && codePoint <= 0xDFFF);
    }

    /** True when the committed character would not be visible on its own. */
    public static boolean isInvisible(int codePoint) {
        if (codePoint == 0x20 || codePoint == 0xA0 || codePoint == 0x3000) {
            return true;
        }
        if (codePoint < 0x20 || (codePoint >= 0x7F && codePoint <= 0x9F)) {
            return true;
        }
        if (codePoint >= 0x2000 && codePoint <= 0x200F) {
            return true;
        }
        if (codePoint >= 0x2028 && codePoint <= 0x202F) {
            return true;
        }
        if (codePoint >= 0x2060 && codePoint <= 0x206F) {
            return true;
        }
        if (codePoint == 0xFEFF) {
            return true;
        }
        int type = Character.getType(codePoint);
        return type == Character.NON_SPACING_MARK
                || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    /** U+0041 style: at least four hex digits, uppercase. */
    public static String displayCode(int codePoint) {
        String body = Integer.toHexString(codePoint).toUpperCase();
        while (body.length() < 4) {
            body = "0" + body;
        }
        return body;
    }

    /** The character (one or two UTF-16 units) for a valid scalar. */
    public static String toText(int codePoint) {
        return new String(Character.toChars(codePoint));
    }

    public static String toHex(char value) {
        return String.valueOf(Character.toUpperCase(value));
    }
}
