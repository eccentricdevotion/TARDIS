package me.eccentric_nz.TARDIS.builders.utility;

import java.util.Locale;

public enum Style {
    /** Faint/partial models alternate, then solid/partial alternate, ending solid: GSGSGSGSCSCSCSC */
    PHASE,
    /** Ghostly fade: long faint hold with blips closer together, then solid with a flicker back. */
    FADE,
    /**
     * Two models only (for an animated phasing texture, see GitHub issue #894): the phasing (stained) model
     * for the whole materialisation, solid for the last ~1 second; on take-off solid for the first ~2 seconds.
     */
    ANIMATED,
    /** The original fixed pattern, repeating: SGSC SGSC ... */
    ORIGINAL;

    /** Unknown, blank or missing values fall back to PHASE. */
    public static Style fromConfig(String value) {
        if (value == null) {
            return PHASE;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return PHASE;
        }
    }
}
