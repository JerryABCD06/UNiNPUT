package dev.oparlth.uninput.core;

/**
 * Immutable result of the current hex buffer. This is the single source of
 * truth consumed by the preview and by the commit path.
 */
public final class InputState {

    public final String digits;
    public final int codePoint;
    public final boolean valid;
    public final boolean invisible;

    private InputState(String digits, int codePoint, boolean valid, boolean invisible) {
        this.digits = digits;
        this.codePoint = codePoint;
        this.valid = valid;
        this.invisible = invisible;
    }

    public static InputState empty() {
        return new InputState("", -1, false, false);
    }

    public static InputState fromDigits(String value) {
        String digits = value == null ? "" : value.toUpperCase();
        if (digits.length() > Codepoint.MAX_DIGITS) {
            digits = digits.substring(0, Codepoint.MAX_DIGITS);
        }
        if (digits.isEmpty()) {
            return empty();
        }
        int parsed = Codepoint.parse(digits);
        if (parsed < 0) {
            return new InputState(digits, -1, false, false);
        }
        boolean valid = Codepoint.isScalar(parsed);
        return new InputState(digits, parsed, valid,
                valid && Codepoint.isInvisible(parsed));
    }

    public boolean isEmpty() {
        return digits.isEmpty();
    }

    public String codeText() {
        return codePoint < 0 ? "" : "U+" + Codepoint.displayCode(codePoint);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof InputState)) {
            return false;
        }
        InputState that = (InputState) other;
        return codePoint == that.codePoint
                && valid == that.valid
                && invisible == that.invisible
                && digits.equals(that.digits);
    }

    @Override
    public int hashCode() {
        int result = digits.hashCode();
        result = 31 * result + codePoint;
        result = 31 * result + (valid ? 1 : 0);
        result = 31 * result + (invisible ? 1 : 0);
        return result;
    }
}
