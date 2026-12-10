package me.eccentric_nz.TARDIS.builders.interior;

import me.eccentric_nz.TARDIS.TARDIS;

public class FadeStartLocation {

    public static int[] get(TARDIS plugin, int slot, int id) {
        int[] xz = new int[2];
        if (slot > -1000001) {
            // default world - use TIPS
            TARDISInteriorPositioning tintpos = new TARDISInteriorPositioning(plugin);
            TIPSData pos = tintpos.getTIPSData(slot);
            xz[0] = pos.getCentreX();
            xz[1] = pos.getCentreZ();
        } else {
            int[] gsl = plugin.getLocationUtils().getStartLocation(id);
            xz[0] = gsl[0];
            xz[1] = gsl[2];
        }
        return xz;
    }
}
