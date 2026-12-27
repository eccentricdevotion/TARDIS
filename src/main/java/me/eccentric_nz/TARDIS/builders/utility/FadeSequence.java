/*
 * Copyright (C) 2026 eccentric_nz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package me.eccentric_nz.TARDIS.builders.utility;

import me.eccentric_nz.TARDIS.enumeration.SpaceTimeThrottle;

import java.util.Arrays;

/**
 * Works out which model to show on each tick-slot of a (de)materialisation.
 * <p>
 * The repeating task keeps its fixed period and loop count, so the total duration still matches
 * the landing / take-off sounds. Only the model shown in each slot changes. Which sequence is used
 * is chosen by the {@code police_box.materialisation_style} config option (see {@link Style}).
 * (G = glass, S = stained, C = closed/solid.)
 * <p>
 * ASSUMPTION: GLASS ("transparent clear") is fainter than STAINED ("transparent coloured").
 * If your models are the other way round, swap the two constants where they are used below.
 */
public final class FadeSequence {

    /**
     * @param startOnStained the block presets build their doors and sign from the first frame's column data,
     *                       which was written against the stained column, so they must start on STAINED
     */
    public static Phase[] materialise(Style style, SpaceTimeThrottle throttle, boolean startOnStained) {
        int loops = throttle.getLoops();
        return switch (style) {
            case PHASE -> pulse(loops, startOnStained ? Phase.STAINED : Phase.GLASS);
            case FADE -> startOnStained ? startingOnStained(fade(loops)) : fade(loops);
            case ANIMATED -> animated(loops, solidSlots(throttle, 1.0d));
            case ORIGINAL -> original(loops);
        };
    }

    /**
     * Take-off. Every style except ORIGINAL is the fade-in played backwards.
     */
    public static Phase[] dematerialise(Style style, SpaceTimeThrottle throttle) {
        int loops = throttle.getLoops();
        return switch (style) {
            case PHASE -> reverse(pulse(loops, Phase.GLASS));
            case FADE -> reverse(fade(loops));
            case ANIMATED -> reverse(animated(loops, solidSlots(throttle, 2.0d)));
            case ORIGINAL -> original(loops); // the old code used the same forward pattern for both
        };
    }

    /**
     * Alternating sequence: roughly the first half alternates {@code first}/other, the second half
     * alternates CLOSED/STAINED backwards from the end so it always finishes on CLOSED. The split point
     * is nudged so that two identical frames never sit side by side at the join.
     */
    public static Phase[] pulse(int loops, Phase first) {
        if (loops <= 1) {
            return new Phase[]{Phase.CLOSED};
        }
        if (loops == 2) {
            return new Phase[]{Phase.STAINED, Phase.CLOSED};
        }
        Phase other = first == Phase.GLASS ? Phase.STAINED : Phase.GLASS;
        for (int a = (loops + 1) / 2; a < loops; a++) {
            Phase[] sequence = new Phase[loops];
            for (int k = 0; k < a; k++) {
                sequence[k] = (k % 2 == 0) ? first : other;
            }
            for (int k = 0; k < loops - a; k++) {
                sequence[loops - 1 - k] = (k % 2 == 0) ? Phase.CLOSED : Phase.STAINED;
            }
            if (sequence[a - 1] != sequence[a]) {
                return sequence;
            }
        }
        throw new IllegalStateException("unreachable: a = loops - 1 always joins cleanly");
    }

    /**
     * Ghostly fade: a long faint hold with blips of STAINED that get closer together,
     * a quick run through the partial model, then solid with one or two flickers back. Always ends on CLOSED.
     */
    public static Phase[] fade(int loops) {
        if (loops <= 1) {
            return new Phase[]{Phase.CLOSED};
        }
        if (loops == 2) {
            return new Phase[]{Phase.STAINED, Phase.CLOSED};
        }
        if (loops == 3) {
            return new Phase[]{Phase.GLASS, Phase.STAINED, Phase.CLOSED};
        }
        int flickers = loops >= 16 ? 2 : (loops >= 8 ? 1 : 0);
        int tail = 1 + 2 * flickers;          // CLOSED, then (STAINED, CLOSED) per flicker
        int solidify = loops >= 6 ? 2 : 1;    // short run of STAINED before going solid
        int head = loops - tail - solidify;   // always >= 2 here
        Phase[] sequence = new Phase[loops];
        Phase[] faint = new Phase[head];
        Arrays.fill(faint, Phase.GLASS);
        int pos = head - 2; // keep the slot before the solidify run faint
        int gap = 1;
        while (pos >= 2) { // keep the first two slots a clean faint hold
            faint[pos] = Phase.STAINED;
            pos -= gap + 1;
            gap++;
        }
        int k = 0;
        for (Phase phase : faint) {
            sequence[k++] = phase;
        }
        for (int s = 0; s < solidify; s++) {
            sequence[k++] = Phase.STAINED;
        }
        sequence[k++] = Phase.CLOSED;
        for (int f = 0; f < flickers; f++) {
            sequence[k++] = Phase.STAINED; // flicker back
            sequence[k++] = Phase.CLOSED;
        }
        return sequence;
    }

    /**
     * Two states: STAINED (the phasing model) then CLOSED for the last {@code solidSlots} slots.
     */
    public static Phase[] animated(int loops, int solidSlots) {
        int length = Math.max(1, loops);
        int solid = Math.clamp(solidSlots, 1, length);
        Phase[] sequence = new Phase[length];
        for (int i = 0; i < length; i++) {
            sequence[i] = i >= length - solid ? Phase.CLOSED : Phase.STAINED;
        }
        return sequence;
    }

    /**
     * The original pattern, exactly as it was hard-coded: stained, glass, stained, closed, repeating.
     * Like the original it only ends on CLOSED when loops is a multiple of 4.
     */
    public static Phase[] original(int loops) {
        Phase[] sequence = new Phase[Math.max(1, loops)];
        for (int i = 0; i < sequence.length; i++) {
            if (i % 2 == 0) {
                sequence[i] = Phase.STAINED;
            } else if (i % 4 == 1) {
                sequence[i] = Phase.GLASS;
            } else {
                sequence[i] = Phase.CLOSED;
            }
        }
        return sequence;
    }

    public static Phase[] reverse(Phase[] sequence) {
        Phase[] reversed = new Phase[sequence.length];
        for (int i = 0; i < sequence.length; i++) {
            reversed[i] = sequence[sequence.length - 1 - i];
        }
        return reversed;
    }

    private static Phase[] startingOnStained(Phase[] sequence) {
        if (sequence.length > 1 && sequence[0] == Phase.GLASS) {
            sequence[0] = Phase.STAINED;
        }
        return sequence;
    }

    /**
     * How many slots {@code seconds} of solid takes at this throttle. The throttle's delay is the task period in
     * ticks (REBUILD's 0 and JUNK's -1 are treated as 1). Capped at half the loops so there is always some phasing.
     */
    private static int solidSlots(SpaceTimeThrottle throttle, double seconds) {
        int period = Math.max(1, throttle.getDelay());
        int slots = (int) Math.round(seconds * 20.0d / period);
        return Math.clamp(slots, 1, Math.max(1, throttle.getLoops() / 2));
    }
}
