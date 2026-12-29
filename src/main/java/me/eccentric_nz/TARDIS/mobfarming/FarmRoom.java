package me.eccentric_nz.TARDIS.mobfarming;

import me.eccentric_nz.TARDIS.database.data.Farm;
import me.eccentric_nz.TARDIS.database.data.FarmPrefs;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A destination room: the player preference, the room's database location and the "no room" message.
 */
public enum FarmRoom {

    ALLAY(FarmPrefs::shouldFarmAllay, Farm::allay, "FARM_ALLAY"),
    APIARY(FarmPrefs::shouldFarmBees, Farm::apiary, "FARM_APIARY"),
    BAMBOO(FarmPrefs::shouldFarmPandas, Farm::bamboo, "FARM_BAMBOO"),
    BIRDCAGE(FarmPrefs::shouldFarmParrots, Farm::birdcage, "FARM_BIRDCAGE"),
    FARM(FarmPrefs::shouldFarmLivestock, Farm::farm, "FARM"),
    GEODE(FarmPrefs::shouldFarmAxolotls, Farm::geode, "FARM_GEODE"),
    HAPPY(FarmPrefs::shouldFarmHappyGhasts, Farm::happy, "FARM_HAPPY"),
    HUTCH(FarmPrefs::shouldFarmRabbits, Farm::hutch, "FARM_HUTCH"),
    IGLOO(FarmPrefs::shouldFarmPolarBears, Farm::igloo, "FARM_IGLOO"),
    IISTUBIL(FarmPrefs::shouldFarmCamels, Farm::iistubil, "FARM_IISTUBIL"),
    LAVA(FarmPrefs::shouldFarmStriders, Farm::lava, "FARM_LAVA"),
    MANGROVE(FarmPrefs::shouldFarmFrogs, Farm::mangrove, "FARM_MANGROVE"),
    NAUTILUS(FarmPrefs::shouldFarmNautili, Farm::nautilus, "FARM_NAUTILUS"),
    PEN(FarmPrefs::shouldFarmSniffers, Farm::pen, "FARM_PEN"),
    STABLE(FarmPrefs::shouldFarmHorses, Farm::stable, "FARM_STABLE"),
    STALL(FarmPrefs::shouldFarmLlamas, Farm::stall, "FARM_STALL"),
    SULPHUR(FarmPrefs::shouldFarmSulphurCubes, Farm::sulphur, "FARM_SULPHUR"),
    VILLAGE(FarmPrefs::shouldFarmVillagers, Farm::village, "FARM_VILLAGE");

    public final Predicate<FarmPrefs> wanted;
    public final Function<Farm, String> location;
    public final String missing;

    FarmRoom(Predicate<FarmPrefs> wanted, Function<Farm, String> location, String missing) {
        this.wanted = wanted;
        this.location = location;
        this.missing = missing;
    }
}
