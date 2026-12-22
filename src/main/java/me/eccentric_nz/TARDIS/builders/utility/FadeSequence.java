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

/**
 * Works out which model to show on each tick-slot of a (de)materialisation.
 * <p>
 * The repeating task keeps its fixed period and loop count, so the total duration still matches
 * the landing / take-off sounds. Only the model shown in each slot changes. The default is an
 * alternating "phasing" pulse, e.g. for 15 loops: {@code GSGSGSGSCSCSCSC}
 * (G = glass, S = stained, C = closed/solid). Dematerialising is the same sequence played backwards.
 * <p>
 * ASSUMPTION: GLASS ("transparent clear") is fainter than STAINED ("transparent coloured").
 * If your models are the other way round, swap the two constants where they are used below.
 */
public final class FadeSequence {

    /**
     * Phasing pulse: the faint and partial models alternate, then the solid and partial models
     * alternate, ending on solid, e.g. {@code GSGSGSGSCSCSCSC}. Always ends on CLOSED.
     */
    public static Phase[] materialise(int loops) {
        return pulse(loops, Phase.GLASS);
    }

    /**
     * As {@link #materialise(int)}, but the first frame is {@code first} (GLASS or STAINED).
     * The block presets build their doors and sign from the first frame's column, so they start on STAINED.
     */
    public static Phase[] materialise(int loops, Phase first) {
        return pulse(loops, first);
    }

    /**
     * Alternating sequence: roughly the first half alternates {@code first}/other, the second half
     * alternates CLOSED/STAINED backwards from the end so it always finishes on CLOSED. The split point
     * is nudged so that two identical frames never sit side by side at the join.
     */
    private static Phase[] pulse(int loops, Phase first) {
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
     * The earlier "ghostly fade" style: a long faint hold with blips that get closer together,
     * a quick run through the partial model, then solid with one or two flickers back.
     * Kept in case you want it as a config option.
     */
    public static Phase[] fade(int loops) {
        if (loops <= 1) {
            return new Phase[]{Phase.CLOSED};
        }
        if (loops == 2) {
            return new Phase[]{Phase.STAINED, Phase.CLOSED};
        }
        if (loops == 3) { // e.g. warp throttle
            return new Phase[]{Phase.GLASS, Phase.STAINED, Phase.CLOSED};
        }
        int flickers = loops >= 16 ? 2 : (loops >= 8 ? 1 : 0);
        int tail = 1 + 2 * flickers;          // CLOSED, then (STAINED, CLOSED) per flicker
        int solidify = loops >= 6 ? 2 : 1;    // short run of STAINED before going solid
        int head = loops - tail - solidify;   // always >= 2 here

        Phase[] sequence = new Phase[loops];
        // head: long faint hold, with blips of STAINED that get closer together towards the end
        Phase[] faint = new Phase[head];
        java.util.Arrays.fill(faint, Phase.GLASS);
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
     * Fade out: the fade-in played backwards (starts on CLOSED).
     */
    public static Phase[] dematerialise(int loops) {
        return reverse(materialise(loops));
    }

    /**
     * Two-state alternative (see GitHub issue #894): hold one "phasing" model, using the same animated
     * texture for both transparent models, then switch to solid for the last {@code solidSlots} slots.
     */
    public static Phase[] animated(int loops, int solidSlots) {
        int solid = Math.clamp(solidSlots, 1, Math.max(1, loops));
        Phase[] sequence = new Phase[Math.max(1, loops)];
        for (int i = 0; i < sequence.length; i++) {
            sequence[i] = i >= sequence.length - solid ? Phase.CLOSED : Phase.STAINED;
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
}
