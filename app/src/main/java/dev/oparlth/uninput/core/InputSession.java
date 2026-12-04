package dev.oparlth.uninput.core;

/**
 * Mutable input buffer with a single immutable snapshot API. Keep all buffer
 * edits here so the service, preview and tests cannot drift apart.
 */
public final class InputSession {

    private final StringBuilder digits = new StringBuilder(Codepoint.MAX_DIGITS);
    private InputState state = InputState.empty();

    public InputState state() {
        return state;
    }

    public boolean isEmpty() {
        return digits.length() == 0;
    }

    /**
     * Appends one hexadecimal digit. Returns false when the buffer is full;
     * the caller is responsible for the reject/flash feedback.
     */
    public boolean append(char value) {
        if (digits.length() >= Codepoint.MAX_DIGITS) {
            return false;
        }
        digits.append(Codepoint.toHex(value));
        state = InputState.fromDigits(digits.toString());
        return true;
    }

    /** Removes one digit; returns false when the buffer was already empty. */
    public boolean backspace() {
        if (digits.length() == 0) {
            return false;
        }
        digits.deleteCharAt(digits.length() - 1);
        state = InputState.fromDigits(digits.toString());
        return true;
    }

    public void clear() {
        digits.setLength(0);
        state = InputState.empty();
    }
}
