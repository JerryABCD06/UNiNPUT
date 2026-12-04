package dev.oparlth.uninput.ui;

import java.util.HashMap;
import java.util.Map;

/**
 * Short, readable names for the invisible characters the preview can explain.
 * Deliberately curated instead of Character.getName(): the official names are
 * often long, can depend on the platform, and the narrow glyph block needs
 * predictable abbreviations. Unlisted characters keep the dot-pattern swatch.
 */
public final class InvisibleNames {

    private static final Map<Integer, String> NAMES = new HashMap<>();

    static {
        // C0 controls that are actually encountered while typing hex codes.
        NAMES.put(0x0000, "NUL");
        NAMES.put(0x0007, "BEL");
        NAMES.put(0x0008, "BS");
        NAMES.put(0x0009, "TAB");
        NAMES.put(0x000A, "LF");
        NAMES.put(0x000B, "VT");
        NAMES.put(0x000C, "FF");
        NAMES.put(0x000D, "CR");
        NAMES.put(0x001B, "ESC");
        NAMES.put(0x007F, "DEL");

        // Spaces / separators.
        NAMES.put(0x0020, "SPACE");
        NAMES.put(0x0085, "NEL");
        NAMES.put(0x00A0, "NBSP");
        NAMES.put(0x00AD, "SHY");
        NAMES.put(0x061C, "ALM");
        NAMES.put(0x180E, "MVS");
        NAMES.put(0x2000, "EN QUAD");
        NAMES.put(0x2001, "EM QUAD");
        NAMES.put(0x2002, "EN SP");
        NAMES.put(0x2003, "EM SP");
        NAMES.put(0x2004, "3-EM SP");
        NAMES.put(0x2005, "4-EM SP");
        NAMES.put(0x2006, "6-EM SP");
        NAMES.put(0x2007, "FIGURE SP");
        NAMES.put(0x2008, "PUNCT SP");
        NAMES.put(0x2009, "THIN SP");
        NAMES.put(0x200A, "HAIR SP");
        NAMES.put(0x2028, "LS");
        NAMES.put(0x2029, "PS");
        NAMES.put(0x202F, "NNBSP");
        NAMES.put(0x205F, "MMSP");
        NAMES.put(0x3000, "IDEO SP");

        // Zero-width / formatting characters.
        NAMES.put(0x034F, "CGJ");
        NAMES.put(0x200B, "ZWSP");
        NAMES.put(0x200C, "ZWNJ");
        NAMES.put(0x200D, "ZWJ");
        NAMES.put(0x200E, "LRM");
        NAMES.put(0x200F, "RLM");
        NAMES.put(0x202A, "LRE");
        NAMES.put(0x202B, "RLE");
        NAMES.put(0x202C, "PDF");
        NAMES.put(0x202D, "LRO");
        NAMES.put(0x202E, "RLO");
        NAMES.put(0x2060, "WJ");
        NAMES.put(0x2066, "LRI");
        NAMES.put(0x2067, "RLI");
        NAMES.put(0x2068, "FSI");
        NAMES.put(0x2069, "PDI");
        NAMES.put(0xFEFF, "BOM");
    }

    private InvisibleNames() {
    }

    public static String of(int codePoint) {
        return NAMES.get(codePoint);
    }
}
