package me.eccentric_nz.tardischunkgenerator.worldgen.whoniverse;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.tardischunkgenerator.worldgen.*;

import java.util.ArrayList;
import java.util.List;

public class CompositeGrid {

    /**
     * | Region   | Grid Pos | Chunk X Range | Chunk Z Range | Block Center (X, Z) |
     * | -------- | -------- | ------------- | ------------- | ------------------- |
     * | Region 0 | (0, 0)   | 0 to 127      | 0 to 127      | (1024, 1024)        |
     * | Region 1 | (1, 0)   | 160 to 287    | 0 to 127      | (3584, 1024)        |
     * | Region 2 | (2, 0)   | 320 to 447    | 0 to 127      | (6144, 1024)        |
     * | Region 3 | (0, 1)   | 0 to 127      | 160 to 287    | (1024, 3584)        |
     * | Region 4 | (1, 1)   | 160 to 287    | 160 to 287    | (3584, 3584)        |
     * | Region 5 | (2, 1)   | 320 to 447    | 160 to 287    | (6144, 3584)        |
     */
    public static final List<RegionBounds> REGIONS = makeRegions();

    private static List<RegionBounds> makeRegions() {
        List<RegionBounds> regions = new ArrayList<>();
        regions.add(new RegionBounds(0, 127, 0, 127, new CaveGenerator()));
        regions.add(new RegionBounds(160, 287, 0, 127, new KarnGenerator(TARDIS.plugin)));
        regions.add(new RegionBounds(320, 447, 0, 127, new SiluriaGenerator(TARDIS.plugin)));
        regions.add(new RegionBounds(0, 127, 160, 287, new SkaroGenerator(TARDIS.plugin)));
        regions.add(new RegionBounds(160, 287, 160, 287, new TelosGenerator(TARDIS.plugin)));
        regions.add(new RegionBounds(320, 447, 160, 287, new GallifreyGenerator(TARDIS.plugin)));
        return regions;
    }

    public static List<PlayableRegion> PLAYABLE = makePlayable();

    private static List<PlayableRegion> makePlayable() {
        List<PlayableRegion> playable = new ArrayList<>();
        playable.add(new PlayableRegion("Caves", 0, 127, 0, 127));
        playable.add(new PlayableRegion("Karn", 160, 287, 0, 127));
        playable.add(new PlayableRegion("Siluria", 320, 447, 0, 127));
        playable.add(new PlayableRegion("Skaro", 0, 127, 160, 287));
        playable.add(new PlayableRegion("Telos", 160, 287, 160, 287));
        playable.add(new PlayableRegion("Gallifrey", 320, 447, 160, 287));
        return playable;
    }
}
