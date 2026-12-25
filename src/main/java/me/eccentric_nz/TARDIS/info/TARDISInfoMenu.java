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
package me.eccentric_nz.TARDIS.info;

import java.util.ArrayList;
import java.util.List;

/**
 * Articles in the TARDIS Information System were accessed by typing in an initialism for the subject. Entering IF, for
 * example, brought up the database's index file.
 *
 * @author bootthanoo, eccentric_nz
 */
public enum TARDISInfoMenu {

    TIS("TARDIS Information System", ""),

    ITEMS("TIS|Items", "TIS"),
    KEY("TIS|Items|TARDIS Key", "ITEMS"),
    KEY_INFO("TIS|Items|TARDIS Key|Info", "KEY"),
    KEY_RECIPE("TIS|Items|TARDIS Key|Recipe", "KEY"),
    SONIC_SCREWDRIVER("TIS|Items|Sonic Screwdriver", "ITEMS"),
    SONIC_SCREWDRIVER_INFO("TIS|Items|Sonic Screwdriver|Info", "SONIC_SCREWDRIVER"),
    SONIC_SCREWDRIVER_RECIPE("TIS|Items|Sonic Screwdriver|Recipe", "SONIC_SCREWDRIVER"),
    SONIC_TYPES("TIS|Items|Sonic Screwdriver|Types", "SONIC_SCREWDRIVER"),
    SONIC_STANDARD("TIS|Items|Sonic Screwdriver|Types|Standard Sonic", "SONIC_TYPES"),
    SONIC_STANDARD_INFO("TIS|Items|Sonic Screwdriver|Types|Standard Sonic|Info", "SONIC_STANDARD"),
    SONIC_BIO("TIS|Items|Sonic Screwdriver|Types|Bio-scanner Sonic", "SONIC_TYPES"),
    SONIC_BIO_INFO("TIS|Items|Sonic Screwdriver|Types|Bio-scanner Sonic|Info", "SONIC_BIO"),
    SONIC_REDSTONE("TIS|Items|Sonic Screwdriver|Types|Redstone Sonic", "SONIC_TYPES"),
    SONIC_REDSTONE_INFO("TIS|Items|Sonic Screwdriver|Types|Redstone Sonic|Info", "SONIC_REDSTONE"),
    SONIC_DIAMOND("TIS|Items|Sonic Screwdriver|Types|Diamond Sonic", "SONIC_TYPES"),
    SONIC_DIAMOND_INFO("TIS|Items|Sonic Screwdriver|Types|Diamond Sonic|Info", "SONIC_DIAMOND"),
    SONIC_EMERALD("TIS|Items|Sonic Screwdriver|Types|Emerald Sonic", "SONIC_TYPES"),
    SONIC_EMERALD_INFO("TIS|Items|Sonic Screwdriver|Types|Emerald Sonic|Info", "SONIC_EMERALD"),
    SONIC_ADMIN("TIS|Items|Sonic Screwdriver|Types|Admin Sonic", "SONIC_TYPES"),
    SONIC_ADMIN_INFO("TIS|Items|Sonic Screwdriver|Types|Admin Sonic|Info", "SONIC_ADMIN"),
    SONIC_PAINTER("TIS|Items|Sonic Screwdriver|Types|Painter Sonic", "SONIC_TYPES"),
    SONIC_PAINTER_INFO("TIS|Items|Sonic Screwdriver|Types|Painter Sonic|Info", "SONIC_PAINTER"),
    SONIC_BRUSH("TIS|Items|Sonic Screwdriver|Types|Brush Sonic", "SONIC_TYPES"),
    SONIC_BRUSH_INFO("TIS|Items|Sonic Screwdriver|Types|Brush Sonic|Info", "SONIC_BRUSH"),
    SONIC_IGNITE("TIS|Items|Sonic Screwdriver|Types|Ignite Sonic", "SONIC_TYPES"),
    SONIC_IGNITE_INFO("TIS|Items|Sonic Screwdriver|Types|Ignite Sonic|Info", "SONIC_IGNITE"),
    SONIC_KNOCKBACK("TIS|Items|Sonic Screwdriver|Types|Knockback Sonic", "SONIC_TYPES"),
    SONIC_KNOCKBACK_INFO("TIS|Items|Sonic Screwdriver|Types|Knockback Sonic|Info", "SONIC_KNOCKBACK"),
    SONIC_PICKUP_ARROWS("TIS|Items|Sonic Screwdriver|Types|Pickup Arrows Sonic", "SONIC_TYPES"),
    SONIC_PICKUP_ARROWS_INFO("TIS|Items|Sonic Screwdriver|Types|Pickup Arrows Sonic|Info", "SONIC_PICKUP_ARROWS"),
    SONIC_CONVERSION("TIS|Items|Sonic Screwdriver|Types|Conversion Sonic", "SONIC_TYPES"),
    SONIC_CONVERSION_INFO("TIS|Items|Sonic Screwdriver|Types|Conversion Sonic|Info", "SONIC_CONVERSION"),
    SONIC_CHARM("TIS|Items|Sonic Screwdriver|Types|Charm Sonic", "SONIC_TYPES"),
    SONIC_CHARM_INFO("TIS|Items|Sonic Screwdriver|Types|Charm Sonic|Info", "SONIC_CHARM"),
    LOCATOR("TIS|Items|TARDIS Locator", "ITEMS"),
    LOCATOR_INFO("TIS|Items|TARDIS Locator|Info", "LOCATOR"),
    LOCATOR_RECIPE("TIS|Items|TARDIS Locator|Recipe", "LOCATOR"),
    STATTENHEIM_REMOTE("TIS|Items|Stattenheim Remote", "ITEMS"),
    STATTENHEIM_REMOTE_INFO("TIS|Items|Stattenheim Remote|Info", "STATTENHEIM_REMOTE"),
    STATTENHEIM_REMOTE_RECIPE("TIS|Items|Stattenheim Remote|Recipe", "STATTENHEIM_REMOTE"),
    BIOME_READER("TIS|Items|TARDIS Biome Reader", "ITEMS"),
    BIOME_READER_INFO("TIS|Items|TARDIS Biome Reader|Info", "BIOME_READER"),
    BIOME_READER_RECIPE("TIS|Items|TARDIS Biome Reader|Recipe", "BIOME_READER"),
    REMOTE_KEY("TIS|Items|TARDIS Remote Key", "ITEMS"),
    REMOTE_KEY_INFO("TIS|Items|TARDIS Remote Key|Info", "REMOTE_KEY"),
    REMOTE_KEY_RECIPE("TIS|Items|TARDIS Remote Key|Recipe", "REMOTE_KEY"),
    ARTRON_CAPACITOR("TIS|Items|Artron Capacitor", "ITEMS"),
    ARTRON_CAPACITOR_INFO("TIS|Items|Artron Capacitor|Info", "ARTRON_CAPACITOR"),
    ARTRON_CAPACITOR_RECIPE("TIS|Items|Artron Capacitor|Recipe", "ARTRON_CAPACITOR"),
    ARTRON_CAPACITOR_STORAGE("TIS|Items|Artron Capacitor", "ITEMS"),
    ARTRON_CAPACITOR_STORAGE_INFO("TIS|Items|Artron Capacitor Storage|Info", "ARTRON_CAPACITOR_STORAGE"),
    ARTRON_CAPACITOR_STORAGE_RECIPE("TIS|Items|Artron Capacitor Storage|Recipe", "ARTRON_CAPACITOR_STORAGE"),
    TARDIS_TELEVISION("TIS|Items|TARDIS Television", "ITEMS"),
    TARDIS_TELEVISION_INFO("TIS|Items|TARDIS Television|Info", "TARDIS_TELEVISION"),
    TARDIS_TELEVISION_RECIPE("TIS|Items|TARDIS Television|Recipe", "TARDIS_TELEVISION"),
    ARTRON_STORAGE_CELL("TIS|Items|Artron Storage Cell", "ITEMS"),
    ARTRON_STORAGE_CELL_INFO("TIS|Items|Artron Storage Cell|Info", "ARTRON_STORAGE_CELL"),
    ARTRON_STORAGE_CELL_RECIPE("TIS|Items|Artron Storage Cell|Recipe", "ARTRON_STORAGE_CELL"),
    ARTRON_FURNACE("TIS|Items|Artron Furnace", "ITEMS"),
    ARTRON_FURNACE_INFO("TIS|Items|Artron Furnace|Info", "ARTRON_FURNACE"),
    ARTRON_FURNACE_RECIPE("TIS|Items|Artron Furnace|Recipe", "ARTRON_FURNACE"),
    PERCEPTION_FILTER("TIS|Items|Perception Filter", "ITEMS"),
    PERCEPTION_FILTER_INFO("TIS|Items|Perception Filter|Info", "PERCEPTION_FILTER"),
    PERCEPTION_FILTER_RECIPE("TIS|Items|Perception Filter|Recipe", "PERCEPTION_FILTER"),
    SONIC_GENERATOR("TIS|Items|Sonic Generator", "ITEMS"),
    SONIC_GENERATOR_INFO("TIS|Items|Sonic Generator|Info", "SONIC_GENERATOR"),
    SONIC_GENERATOR_RECIPE("TIS|Items|Sonic Generator|Recipe", "SONIC_GENERATOR"),
    HANDLES("TIS|Items|Handles", "ITEMS"),
    HANDLES_INFO("TIS|Items|Handles|Info", "HANDLES"),
    HANDLES_RECIPE("TIS|Items|Handles|Recipe", "HANDLES"),
    VORTEX_MANIPULATOR("TIS|Items|Vortex Manipulator", "ITEMS"),
    VORTEX_MANIPULATOR_INFO("TIS|Items|Vortex Manipulator|Info", "VORTEX_MANIPULATOR"),
    VORTEX_MANIPULATOR_RECIPE("TIS|Items|Vortex Manipulator|Recipe", "VORTEX_MANIPULATOR"),
    SONIC_BLASTER("TIS|Items|Sonic Blaster", "ITEMS"),
    SONIC_BLASTER_INFO("TIS|Items|Sonic Blaster|Info", "SONIC_BLASTER"),
    SONIC_BLASTER_RECIPE("TIS|Items|Sonic Blaster|Recipe", "SONIC_BLASTER"),
    BLASTER_BATTERY("TIS|Items|Blaster Battery", "ITEMS"),
    BLASTER_BATTERY_INFO("TIS|Items|Blaster Battery|Info", "BLASTER_BATTERY"),
    BLASTER_BATTERY_RECIPE("TIS|Items|Blaster Battery|Recipe", "BLASTER_BATTERY"),
    SCHEMATIC_WAND("TIS|Items|Schematic Wand", "ITEMS"),
    SCHEMATIC_WAND_INFO("TIS|Items|Schematic Wand|Info", "SCHEMATIC_WAND"),
    SCHEMATIC_WAND_RECIPE("TIS|Items|Schematic Wand|Recipe", "SCHEMATIC_WAND"),
    
    COMPONENTS("TIS|Components", "TIS"),
    ARS_CIRCUIT("TIS|Components|Architectural Reconfiguration System (ARS) Circuit", "COMPONENTS"),
    ARS_CIRCUIT_INFO("TIS|Components|Architectural Reconfiguration System (ARS) Circuit|Info", "ARS_CIRCUIT"),
    ARS_CIRCUIT_RECIPE("TIS|Components|Architectural Reconfiguration System (ARS) Circuit|Recipe", "ARS_CIRCUIT"),
    CHAMELEON_CIRCUIT("TIS|Components|Chameleon Circuit", "COMPONENTS"),
    CHAMELEON_CIRCUIT_INFO("TIS|Components|Chameleon Circuit|Info", "CHAMELEON_CIRCUIT"),
    CHAMELEON_CIRCUIT_RECIPE("TIS|Components|Chameleon Circuit|Recipe", "CHAMELEON_CIRCUIT"),
    INPUT_CIRCUIT("TIS|Components|Input Circuit", "COMPONENTS"),
    INPUT_CIRCUIT_INFO("TIS|Components|Input Circuit|Info", "INPUT_CIRCUIT"),
    INPUT_CIRCUIT_RECIPE("TIS|Components|Input Circuit|Recipe", "INPUT_CIRCUIT"),
    INVISIBILITY_CIRCUIT("TIS|Components|Invisibility Circuit", "COMPONENTS"),
    INVISIBILITY_CIRCUIT_INFO("TIS|Components|Invisibility Circuit|Info", "INVISIBILITY_CIRCUIT"),
    INVISIBILITY_CIRCUIT_RECIPE("TIS|Components|Invisibility Circuit|Recipe", "INVISIBILITY_CIRCUIT"),
    LOCATOR_CIRCUIT("TIS|Components|Locator Circuit", "COMPONENTS"),
    LOCATOR_CIRCUIT_INFO("TIS|Components|Locator Circuit|Info", "LOCATOR_CIRCUIT"),
    LOCATOR_CIRCUIT_RECIPE("TIS|Components|Locator Circuit|Recipe", "LOCATOR_CIRCUIT"),
    MATERIALISATION_CIRCUIT("TIS|Components|Materialisation Circuit", "COMPONENTS"),
    MATERIALISATION_CIRCUIT_INFO("TIS|Components|Materialisation Circuit|Info", "MATERIALISATION_CIRCUIT"),
    MATERIALISATION_CIRCUIT_RECIPE("TIS|Components|Materialisation Circuit|Recipe", "MATERIALISATION_CIRCUIT"),
    MEMORY_CIRCUIT("TIS|Components|Memory Circuit", "COMPONENTS"),
    MEMORY_CIRCUIT_INFO("TIS|Components|Memory Circuit|Info", "MEMORY_CIRCUIT"),
    MEMORY_CIRCUIT_RECIPE("TIS|Components|Memory Circuit|Recipe", "MEMORY_CIRCUIT"),
    RANDOMISER_CIRCUIT("TIS|Components|Randomiser Circuit", "COMPONENTS"),
    RANDOMISER_CIRCUIT_INFO("TIS|Components|Randomiser Circuit|Info", "RANDOMISER_CIRCUIT"),
    RANDOMISER_CIRCUIT_RECIPE("TIS|Components|Randomiser Circuit|Recipe", "RANDOMISER_CIRCUIT"),
    SCANNER_CIRCUIT("TIS|Components|Scanner Circuit", "COMPONENTS"),
    SCANNER_CIRCUIT_INFO("TIS|Components|Scanner Circuit|Info", "SCANNER_CIRCUIT"),
    SCANNER_CIRCUIT_RECIPE("TIS|Components|Scanner Circuit|Recipe", "SCANNER_CIRCUIT"),
    STATTENHEIM_CIRCUIT("TIS|Components|Stattenheim Circuit", "COMPONENTS"),
    STATTENHEIM_CIRCUIT_INFO("TIS|Components|Stattenheim Circuit|Info", "STATTENHEIM_CIRCUIT"),
    STATTENHEIM_CIRCUIT_RECIPE("TIS|Components|Stattenheim Circuit|Recipe", "STATTENHEIM_CIRCUIT"),
    TELEPATHIC_CIRCUIT("TIS|Components|Telepathic Circuit", "COMPONENTS"),
    TELEPATHIC_CIRCUIT_INFO("TIS|Components|Telepathic Circuit|Info", "TELEPATHIC_CIRCUIT"),
    TELEPATHIC_CIRCUIT_RECIPE("TIS|Components|Telepathic Circuit|Recipe", "TELEPATHIC_CIRCUIT"),
    TEMPORAL_CIRCUIT("TIS|Components|Temporal Circuit", "COMPONENTS"),
    TEMPORAL_CIRCUIT_INFO("TIS|Components|Temporal Circuit|Info", "TEMPORAL_CIRCUIT"),
    TEMPORAL_CIRCUIT_RECIPE("TIS|Components|Temporal Circuit|Recipe", "TEMPORAL_CIRCUIT"),
    // Sonic components
    SONIC_COMPONENTS("TIS|Sonic Components", "TIS"),
    BIO_SCANNER_CIRCUIT("TIS|Sonic Components|Bio-scanner Circuit", "SONIC_COMPONENTS"),
    BIO_SCANNER_CIRCUIT_INFO("TIS|Sonic Components|Bio-scanner Circuit|Info", "BIO_SCANNER_CIRCUIT"),
    BIO_SCANNER_CIRCUIT_RECIPE("TIS|Sonic Components|Bio-scanner Circuit|Recipe", "BIO_SCANNER_CIRCUIT"),
    BRUSH_CIRCUIT("TIS|Sonic Components|Brush Circuit", "SONIC_COMPONENTS"),
    BRUSH_CIRCUIT_INFO("TIS|Sonic Components|Brush Circuit|Info", "BRUSH_CIRCUIT"),
    BRUSH_CIRCUIT_RECIPE("TIS|Sonic Components|Brush Circuit|Recipe", "BRUSH_CIRCUIT"),
    CHARM_CIRCUIT("TIS|Sonic Components|Charm Circuit", "SONIC_COMPONENTS"),
    CHARM_CIRCUIT_INFO("TIS|Sonic Components|Charm Circuit|Info", "CHARM_CIRCUIT"),
    CHARM_CIRCUIT_RECIPE("TIS|Sonic Components|Charm Circuit|Recipe", "CHARM_CIRCUIT"),
    CONVERSION_CIRCUIT("TIS|Sonic Components|Conversion Circuit", "SONIC_COMPONENTS"),
    CONVERSION_CIRCUIT_INFO("TIS|Sonic Components|Conversion Circuit|Info", "CONVERSION_CIRCUIT"),
    CONVERSION_CIRCUIT_RECIPE("TIS|Sonic Components|Conversion Circuit|Recipe", "CONVERSION_CIRCUIT"),
    DIAMOND_DISRUPTOR_CIRCUIT("TIS|Sonic Components|Diamond Disruptor Circuit", "SONIC_COMPONENTS"),
    DIAMOND_DISRUPTOR_CIRCUIT_INFO("TIS|Sonic Components|Diamond Disruptor Circuit|Info", "DIAMOND_DISRUPTOR_CIRCUIT"),
    DIAMOND_DISRUPTOR_CIRCUIT_RECIPE("TIS|Sonic Components|Diamond Disruptor Circuit|Recipe", "DIAMOND_DISRUPTOR_CIRCUIT"),
    EMERALD_ENVIRONMENT_CIRCUIT("TIS|Sonic Components|Emerald Environment Circuit", "SONIC_COMPONENTS"),
    EMERALD_ENVIRONMENT_CIRCUIT_INFO("TIS|Sonic Components|Emerald Environment Circuit|Info", "EMERALD_ENVIRONMENT_CIRCUIT"),
    EMERALD_ENVIRONMENT_CIRCUIT_RECIPE("TIS|Sonic Components|Emerald Environment Circuit|Recipe", "EMERALD_ENVIRONMENT_CIRCUIT"),
    IGNITE_CIRCUIT("TIS|Sonic Components|Ignite Circuit", "SONIC_COMPONENTS"),
    IGNITE_CIRCUIT_INFO("TIS|Sonic Components|Ignite Circuit|Info", "IGNITE_CIRCUIT"),
    IGNITE_CIRCUIT_RECIPE("TIS|Sonic Components|Ignite Circuit|Recipe", "IGNITE_CIRCUIT"),
    KNOCKBACK_CIRCUIT("TIS|Sonic Components|Knockback Circuit", "SONIC_COMPONENTS"),
    KNOCKBACK_CIRCUIT_INFO("TIS|Sonic Components|Knockback Circuit|Info", "KNOCKBACK_CIRCUIT"),
    KNOCKBACK_CIRCUIT_RECIPE("TIS|Sonic Components|Knockback Circuit|Recipe", "KNOCKBACK_CIRCUIT"),
    PAINTER_CIRCUIT("TIS|Sonic Components|Painter Circuit", "SONIC_COMPONENTS"),
    PAINTER_CIRCUIT_INFO("TIS|Sonic Components|Painter Circuit|Info", "PAINTER_CIRCUIT"),
    PAINTER_CIRCUIT_RECIPE("TIS|Sonic Components|Painter Circuit|Recipe", "PAINTER_CIRCUIT"),
    PERCEPTION_CIRCUIT("TIS|Components|Perception Circuit", "COMPONENTS"),
    PERCEPTION_CIRCUIT_INFO("TIS|Components|Perception Circuit|Info", "PERCEPTION_CIRCUIT"),
    PERCEPTION_CIRCUIT_RECIPE("TIS|Components|Perception Circuit|Recipe", "PERCEPTION_CIRCUIT"),
    PICKUP_ARROWS_CIRCUIT("TIS|Sonic Components|Pickup Arrows Circuit", "SONIC_COMPONENTS"),
    PICKUP_ARROWS_CIRCUIT_INFO("TIS|Sonic Components|Pickup Arrows Circuit|Info", "PICKUP_ARROWS_CIRCUIT"),
    PICKUP_ARROWS_CIRCUIT_RECIPE("TIS|Sonic Components|Pickup Arrows Circuit|Recipe", "PICKUP_ARROWS_CIRCUIT"),
    REDSTONE_ACTIVATOR_CIRCUIT("TIS|Sonic Components|Redstone Activator Circuit", "COMPONENTS"),
    REDSTONE_ACTIVATOR_CIRCUIT_INFO("TIS|Sonic Components|Redstone Activator Circuit|Info", "REDSTONE_ACTIVATOR_CIRCUIT"),
    REDSTONE_ACTIVATOR_CIRCUIT_RECIPE("TIS|Sonic Components|Redstone Activator Circuit|Recipe", "REDSTONE_ACTIVATOR_CIRCUIT"),
    SERVER_ADMIN_CIRCUIT("TIS|Sonic Components|Admin Circuit", "SONIC_COMPONENTS"),
    SERVER_ADMIN_CIRCUIT_INFO("TIS|Sonic Components|Admin Circuit|Info", "SERVER_ADMIN_CIRCUIT"),
    SERVER_ADMIN_CIRCUIT_RECIPE("TIS|Sonic Components|Admin Circuit|Recipe", "SERVER_ADMIN_CIRCUIT"),
    SONIC_OSCILLATOR("TIS|Sonic Components|Oscillator Circuit", "SONIC_COMPONENTS"),
    SONIC_OSCILLATOR_INFO("TIS|Sonic Components|Oscillator Circuit|Info", "SONIC_OSCILLATOR"),
    SONIC_OSCILLATOR_RECIPE("TIS|Sonic Components|Oscillator Circuit|Recipe", "SONIC_OSCILLATOR"),

    DISKS("TIS|TARDIS Disks", "TIS"),
    AREA_DISK("TIS|TARDIS Disks|Area Storage Disk", "DISKS"),
    BLANK_STORAGE_DISK("TIS|TARDIS Disks|Blank Storage Disk", "DISKS"),
    BLANK_STORAGE_DISK_INFO("TIS|TARDIS Disks|Blank Storage Disk|Info", "BLANK_STORAGE_DISK"),
    BLANK_STORAGE_DISK_RECIPE("TIS|TARDIS Disks|Blank Storage Disk|Recipe", "BLANK_STORAGE_DISK"),
    BIOME_STORAGE_DISK("TIS|TARDIS Disks|Biome Storage Disk", "DISKS"),
    BIOME_STORAGE_DISK_INFO("TIS|TARDIS Disks|Biome Storage Disk|Info", "BIOME_STORAGE_DISK"),
    BIOME_STORAGE_DISK_RECIPE("TIS|TARDIS Disks|Biome Storage Disk|Recipe", "BIOME_STORAGE_DISK"),
    AUTHORISED_CONTROL_DISK("TIS|TARDIS Disks|Authorised Control Disk", "DISKS"),
    AUTHORISED_CONTROL_DISK_INFO("TIS|TARDIS Disks|Authorised Control Disk|Info", "AUTHORISED_CONTROL_DISK"),
    AUTHORISED_CONTROL_DISK_RECIPE("TIS|TARDIS Disks|Authorised Control Disk|Recipe", "AUTHORISED_CONTROL_DISK"),
    PLAYER_STORAGE_DISK("TIS|TARDIS Disks|Player Storage Disk", "DISKS"),
    PLAYER_STORAGE_DISK_INFO("TIS|TARDIS Disks|Player Storage Disk|Info", "PLAYER_STORAGE_DISK"),
    PLAYER_STORAGE_DISK_RECIPE("TIS|TARDIS Disks|Player Storage Disk|Recipe", "PLAYER_STORAGE_DISK"),
    PRESET_STORAGE_DISK("TIS|TARDIS Disks|Preset Storage Disk", "DISKS"),
    PRESET_STORAGE_DISK_INFO("TIS|TARDIS Disks|Preset Storage Disk|Info", "PRESET_STORAGE_DISK"),
    PRESET_STORAGE_DISK_RECIPE("TIS|TARDIS Disks|Preset Storage Disk|Recipe", "PRESET_STORAGE_DISK"),
    SAVE_STORAGE_DISK("TIS|TARDIS Disks|Save Storage Disk", "DISKS"),
    SAVE_STORAGE_DISK_INFO("TIS|TARDIS Disks|Save Storage Disk|Info", "SAVE_STORAGE_DISK"),
    SAVE_STORAGE_DISK_RECIPE("TIS|TARDIS Disks|Save Storage Disk|Recipe", "SAVE_STORAGE_DISK"),

    FLYING("TIS|Manual|Time Travel|Flying", "TIME_TRAVEL"),
    CAMERA("TIS|Manual|Time Travel|Camera", "TIME_TRAVEL"),
    ALT_CONTROLS("TIS|Manual|Time Travel|Alternative Controls", "TIME_TRAVEL"),
    MALFUNCTIONS("TIS|Manual|Time Travel|Malfunctions", "TIME_TRAVEL"),
    // consoles
    TYPES("TIS|TARDIS Types", "TIS"),
    ARS("TIS|TARDIS Types|ARS", "TYPES"),
    BIGGER("TIS|TARDIS Types|Bigger", "TYPES"),
    BONE("TIS|TARDIS Types|Bone!", "TYPES"),
    BUDGET("TIS|TARDIS Types|Budget", "TYPES"),
    CAVE("TIS|TARDIS Types|Cave", "TYPES"),
    COPPER_11TH("TIS|TARDIS Types|Copper 11th", "TYPES"),
    CORAL("TIS|TARDIS Types|Coral", "TYPES"),
    CURSED("TIS|TARDIS Types|Cursed-", "TYPES"),
    DELTA("TIS|TARDIS Types|Delta=", "TYPES"),
    DELUXE("TIS|TARDIS Types|Deluxe", "TYPES"),
    DINER("TIS|TARDIS Types|Clara's Diner", "TYPES"),
    DIVISION("TIS|TARDIS Types|Division", "TYPES"),
    EIGHTH("TIS|TARDIS Types|Eighth", "TYPES"),
    ELEVENTH("TIS|TARDIS Types|Eleventh", "TYPES"),
    ENDER("TIS|TARDIS Types|Ender", "TYPES"),
    FACTORY("TIS|TARDIS Types|Factory", "TYPES"),
    FADE("TIS|TARDIS Types|Fade Variant", "TYPES"),
    FIFTEENTH("TIS|TARDIS Types|Fifteenth", "TYPES"),
    FUGITIVE("TIS|TARDIS Types|Fugitive", "TYPES"),
    HELL_BENT("TIS|TARDIS Types|Hell Bent", "TYPES"),
    HOSPITAL("TIS|TARDIS Types|Hospital", "TYPES"),
    MASTER("TIS|TARDIS Types|Master", "TYPES"),
    MECHANICAL("TIS|TARDIS Types|Mechanical", "TYPES"),
    PLANK("TIS|TARDIS Types|Plank", "TYPES"),
    PYRAMID("TIS|TARDIS Types|Pyramid", "TYPES"),
    REDSTONE("TIS|TARDIS Types|Redstone", "TYPES"),
    ROTOR("TIS|TARDIS Types|Rotor", "TYPES"),
    RUSTIC("TIS|TARDIS Types|Rustic", "TYPES"),
    SIDRAT("TIS|TARDIS Types|SIDRAT", "TYPES"),
    STEAMPUNK("TIS|TARDIS Types|Steampunk", "TYPES"),
    THIRTEENTH("TIS|TARDIS Types|Thirteenth", "TYPES"),
    TOM("TIS|TARDIS Types|Tom", "TYPES"),
    TWELFTH("TIS|TARDIS Types|Twelfth", "TYPES"),
    WAR("TIS|TARDIS Types|War", "TYPES"),
    WEATHERED("TIS|TARDIS Types|Weathered", "TYPES"),
    ORIGINAL("TIS|TARDIS Types|Original", "TYPES"),
    ANCIENT("TIS|TARDIS Types|Ancient", "TYPES"),
    CUSTOM("TIS|TARDIS Types|Custom", "TYPES"),
    // rooms
    ROOMS("TIS|Rooms", "TIS"),
    ALLAY("TIS|Rooms|Allay", "ROOMS"),
    ANTIGRAVITY("TIS|Rooms|Anti-gravity", "ROOMS"),
    APIARY("TIS|Rooms|Apiary", "ROOMS"),
    AQUARIUM("TIS|Rooms|Aquarium", "ROOMS"),
    ARBORETUM("TIS|Rooms|Arboretum", "ROOMS"),
    ARCHITECTURAL("TIS|Rooms|Architectural", "ROOMS"),
    BAKER("TIS|Rooms|Baker", "ROOMS"),
    BAMBOO("TIS|Rooms|Bamboo", "ROOMS"),
    BEDROOM("TIS|Rooms|Bedroom", "ROOMS"),
    BIRDCAGE("TIS|Rooms|Bird Cage", "ROOMS"),
    CHEMISTRY("TIS|Rooms|Chemistry", "ROOMS"),
    CLOISTER("TIS|Rooms|Cloister", "ROOMS"),
    EMPTY("TIS|Rooms|Empty", "ROOMS"),
    EYE("TIS|Rooms|Eye", "ROOMS"),
    FARM("TIS|Rooms|Farm", "ROOMS"),
    GALLERY("TIS|Rooms|Gallery", "ROOMS"),
    GAMES("TIS|Rooms|Games", "ROOMS"),
    GARDEN("TIS|Rooms|Garden", "ROOMS"),
    GEODE("TIS|Rooms|Geode", "ROOMS"),
    GOLEM("TIS|Rooms|(Copper) Golem", "ROOMS"),
    GRAVITY("TIS|Rooms|Gravity", "ROOMS"),
    GREENHOUSE("TIS|Rooms|Greenhouse", "ROOMS"),
    HAPPY("TIS|Rooms|Happy", "ROOMS"),
    HARMONY("TIS|Rooms|Harmony", "ROOMS"),
    HUTCH("TIS|Rooms|Hutch", "ROOMS"),
    IGLOO("TIS|Rooms|Igloo", "ROOMS"),
    IISTUBIL("TIS|Rooms|Iistabul", "ROOMS"),
    KITCHEN("TIS|Rooms|Kitchen", "ROOMS"),
    LAUNDRY("TIS|Rooms|Laundry", "ROOMS"),
    LAVA("TIS|Rooms|Lava", "ROOMS"),
    LAZARUS("TIS|Rooms|Lazarus", "ROOMS"),
    LIBRARY("TIS|Rooms|Library", "ROOMS"),
    MANGROVE("TIS|Rooms|Mangrove", "ROOMS"),
    MAZE("TIS|Rooms|Maze", "ROOMS"),
    MUSHROOM("TIS|Rooms|Mushroom", "ROOMS"),
    NAUTILUS("TIS|Rooms|Nautilus", "ROOMS"),
    NETHER("TIS|Rooms|Nether", "ROOMS"),
    OBSERVATORY("TIS|Rooms|Observatory", "ROOMS"),
    PASSAGE("TIS|Rooms|Passage", "ROOMS"),
    PEN("TIS|Rooms|Pen", "ROOMS"),
    POOL("TIS|Rooms|Pool", "ROOMS"),
    RAIL("TIS|Rooms|Rail", "ROOMS"),
    RENDERER("TIS|Rooms|External Renderer", "ROOMS"),
    SHELL("TIS|Rooms|Shell", "ROOMS"),
    SMELTER("TIS|Rooms|Smelter", "ROOMS"),
    STABLE("TIS|Rooms|Stable", "ROOMS"),
    STAIRCASE("TIS|Rooms|Staircase", "ROOMS"),
    STALL("TIS|Rooms|Llama Stall", "ROOMS"),
    SULPHUR("TIS|Rooms|Sulphur", "ROOMS"),
    SURGERY("TIS|Rooms|Surgery", "ROOMS"),
    TRENZALORE("TIS|Rooms|Trenzalore", "ROOMS"),
    VAULT("TIS|Rooms|Vault", "ROOMS"),
    VILLAGE("TIS|Rooms|Village", "ROOMS"),
    WARDROBE("TIS|Rooms|Wardrobe", "ROOMS"),
    WOOD("TIS|Rooms|Wood", "ROOMS"),
    WORKSHOP("TIS|Rooms|Workshop", "ROOMS"),
    ZERO("TIS|Rooms|Zero", "ROOMS"),
    MANUAL("TIS|Manual", "TIS"),
    
    COMMANDS("TIS|Commands", "TIS"),
    TARDIS("TIS|Commands|TARDIS Commands", "COMMANDS"),
    TARDIS_ABORT("TIS|Commands|TARDIS Commands|abort", "TARDIS"),
    TARDIS_ADD("TIS|Commands|TARDIS Commands|add", "TARDIS"),
    TARDIS_CHAMELEON("TIS|Commands|TARDIS Commands|chameleon", "TARDIS"),
    TARDIS_COMEHERE("TIS|Commands|TARDIS Commands|come_here", "TARDIS"),
    TARDIS_DIRECTION("TIS|Commands|TARDIS Commands|direction", "TARDIS"),
    TARDIS_EXTERMINATE("TIS|Commands|TARDIS Commands|exterminate", "TARDIS"),
    TARDIS_FIND("TIS|Commands|TARDIS Commands|find", "TARDIS"),
    TARDIS_HIDE("TIS|Commands|TARDIS Commands|hide", "TARDIS"),
    TARDIS_HOME("TIS|Commands|TARDIS Commands|home", "TARDIS"),
    TARDIS_INSIDE("TIS|Commands|TARDIS Commands|inside", "TARDIS"),
    TARDIS_JETTISON("TIS|Commands|TARDIS Commands|jettison", "TARDIS"),
    TARDIS_LAMPS("TIS|Commands|TARDIS Commands|lamps", "TARDIS"),
    TARDIS_LIST("TIS|Commands|TARDIS Commands|list", "TARDIS"),
    TARDIS_NAMEKEY("TIS|Commands|TARDIS Commands|name_key", "TARDIS"),
    TARDIS_OCCUPY("TIS|Commands|TARDIS Commands|occupy", "TARDIS"),
    TARDIS_REBUILD("TIS|Commands|TARDIS Commands|rebuild", "TARDIS"),
    TARDIS_REMOVE("TIS|Commands|TARDIS Commands|remove", "TARDIS"),
    TARDIS_REMOVESAVE("TIS|Commands|TARDIS Commands|remove_save", "TARDIS"),
    TARDIS_RESCUE("TIS|Commands|TARDIS Commands|rescue", "TARDIS"),
    TARDIS_ROOM("TIS|Commands|TARDIS Commands|room", "TARDIS"),
    TARDIS_SAVE("TIS|Commands|TARDIS Commands|save", "TARDIS"),
    TARDIS_SECONDARY("TIS|Commands|TARDIS Commands|secondary", "TARDIS"),
    TARDIS_SETDEST("TIS|Commands|TARDIS Commands|set_destination", "TARDIS"),
    TARDIS_UPDATE("TIS|Commands|TARDIS Commands|update", "TARDIS"),
    TARDIS_VERSION("TIS|Commands|TARDIS Commands|version", "TARDIS"),
    
    TARDISADMIN("TIS|Commands|Admin Commands", "COMMANDS"),
    
    TARDISAREA("TIS|Commands|Area Commands", "COMMANDS"),
    TARDISAREA_START("TIS|Commands|Area Commands|start", "TARDISAREA"),
    TARDISAREA_END("TIS|Commands|Area Commands|end", "TARDISAREA"),
    TARDISAREA_SHOW("TIS|Commands|Area Commands|show", "TARDISAREA"),
    TARDISAREA_REMOVE("TIS|Commands|Area Commands|remove", "TARDISAREA"),
    
    TARDISBIND("TIS|Commands|Bind Commands", "COMMANDS"),
    TARDISBIND_SAVE("TIS|Commands|Bind Commands|save", "TARDISBIND"),
    TARDISBIND_CMD("TIS|Commands|Bind Commands|cmd", "TARDISBIND"),
    TARDISBIND_PLAYER("TIS|Commands|Bind Commands|player", "TARDISBIND"),
    TARDISBIND_COORDS("TIS|Commands|Bind Commands|coordinates", "TARDISBIND"),
    TARDISBIND_AREA("TIS|Commands|Bind Commands|area", "TARDISBIND"),
    TARDISBIND_BIOME("TIS|Commands|Bind Commands|biome", "TARDISBIND"),
    TARDISBIND_REMOVE("TIS|Commands|Bind Commands|remove", "TARDISBIND"),
    
    TARDISBOOK("TIS|Commands|Book Commands", "COMMANDS"),
    
    TARDISGRAVITY("TIS|Commands|Gravity Commands", "COMMANDS"),
    
    TARDISPREFS("TIS|Commands|Player Preference Commands", "COMMANDS"),
    TARDISPREFS_AUTO("TIS|Commands|Player Preference Commands|auto", "TARDISPREFS"),
    TARDISPREFS_EPS("TIS|Commands|Player Preference Commands|eps", "TARDISPREFS"),
    TARDISPREFS_FLOOR("TIS|Commands|Player Preference Commands|floor", "TARDISPREFS"),
    TARDISPREFS_HADS("TIS|Commands|Player Preference Commands|hads", "TARDISPREFS"),
    TARDISPREFS_ISOMORPHIC("TIS|Commands|Player Preference Commands|isomorphic", "TARDISPREFS"),
    TARDISPREFS_KEY("TIS|Commands|Player Preference Commands|key", "TARDISPREFS"),
    TARDISPREFS_MESSAGE("TIS|Commands|Player Preference Commands|eps_message", "TARDISPREFS"),
    TARDISPREFS_QUOTES("TIS|Commands|Player Preference Commands|quotes", "TARDISPREFS"),
    TARDISPREFS_SFX("TIS|Commands|Player Preference Commands|sfx", "TARDISPREFS"),
    TARDISPREFS_SUBMARINE("TIS|Commands|Player Preference Commands|submarine", "TARDISPREFS"),
    TARDISPREFS_WALL("TIS|Commands|Player Preference Commands|wall", "TARDISPREFS"),
    
    TARDISRECIPE("TIS|Commands|Recipe Commands", "COMMANDS"),
    
    TARDISROOM("TIS|Commands|Room Commands", "COMMANDS"),
    TARDISROOM_ADD("TIS|Commands|Room Commands|add", "TARDISROOM"),
    TARDISROOM_SEED("TIS|Commands|Room Commands|seed", "TARDISROOM"),
    TARDISROOM_COST("TIS|Commands|Room Commands|cost", "TARDISROOM"),
    TARDISROOM_OFFSET("TIS|Commands|Room Commands|offset", "TARDISROOM"),
    TARDISROOM_ENABLED("TIS|Commands|Room Commands|enabled", "TARDISROOM"),
    
    TARDISTRAVEL("TIS|Commands|Travel Commands", "COMMANDS"),
    TARDISTRAVEL_HOME("TIS|Commands|Travel Commands|home", "TARDISTRAVEL"),
    TARDISTRAVEL_PLAYER("TIS|Commands|Travel Commands|player", "TARDISTRAVEL"),
    TARDISTRAVEL_COORDS("TIS|Commands|Travel Commands|coordinates", "TARDISTRAVEL"),
    TARDISTRAVEL_DEST("TIS|Commands|Travel Commands|dest", "TARDISTRAVEL"),
    TARDISTRAVEL_AREA("TIS|Commands|Travel Commands|area", "TARDISTRAVEL"),
    TARDISTRAVEL_BIOME("TIS|Commands|Travel Commands|biome", "TARDISTRAVEL"),
    
    TIME_TRAVEL("TIS|Manual|Time Travel", "MANUAL"),
    
    CONSOLE_BLOCKS("TIS|Manual|Console Blocks", "MANUAL"),
    CONSOLE_ARS("TIS|Manual|Console Blocks|ARS", "CONSOLE_BLOCKS"),
    ADVANCED("TIS|Manual|Console Blocks|Advanced Console", "CONSOLE_BLOCKS"),
    STORAGE("TIS|Manual|Console Blocks|Disk Storage", "CONSOLE_BLOCKS"),
    ARTRON("TIS|Manual|Console Blocks|Artron Energy Capacitor", "CONSOLE_BLOCKS"),
    BACKDOOR("TIS|Manual|Console Blocks|Backdoor", "CONSOLE_BLOCKS"),
    BUTTON("TIS|Manual|Console Blocks|Button", "CONSOLE_BLOCKS"),
    CHAMELEON("TIS|Manual|Console Blocks|Chameleon", "CONSOLE_BLOCKS"),
    CONDENSER("TIS|Manual|Console Blocks|Condenser", "CONSOLE_BLOCKS"),
    CUSTARD_CREAM_DISPENSER("TIS|Manual|Console Blocks|Custard Cream Dispenser", "CONSOLE_BLOCKS"),
    DOOR("TIS|Manual|Console Blocks|Door", "CONSOLE_BLOCKS"),
    HANDBRAKE("TIS|Manual|Console Blocks|Handbrake", "CONSOLE_BLOCKS"),
    INFO("TIS|Manual|Console Blocks|Information System", "CONSOLE_BLOCKS"),
    KEYBOARD("TIS|Manual|Console Blocks|Keyboard", "CONSOLE_BLOCKS"),
    TOGGLE("TIS|Manual|Console Blocks|Wool toggle", "CONSOLE_BLOCKS"),
    LIGHT("TIS|Manual|Console Blocks|Light", "CONSOLE_BLOCKS"),
    SAVE_SIGN("TIS|Manual|Console Blocks|Save Sign", "CONSOLE_BLOCKS"),
    SCANNER("TIS|Manual|Console Blocks|Scanner", "CONSOLE_BLOCKS"),
    TERMINAL("TIS|Manual|Console Blocks|Terminal", "CONSOLE_BLOCKS"),
    TEMPORAL("TIS|Manual|Console Blocks|Temporal Locator", "CONSOLE_BLOCKS"),
    WORLD_REPEATER("TIS|Manual|Console Blocks|World Repeater", "CONSOLE_BLOCKS"),
    X_REPEATER("TIS|Manual|Console Blocks|X Repeater", "CONSOLE_BLOCKS"),
    Y_REPEATER("TIS|Manual|Console Blocks|Y Repeater", "CONSOLE_BLOCKS"),
    Z_REPEATER("TIS|Manual|Console Blocks|Z Repeater", "CONSOLE_BLOCKS"),
    EXTERIOR_LAMP_LEVEL_SWITCH("TIS|Manual|Console Blocks|Exterior Lamp Level Switch", "CONSOLE_BLOCKS"),
    EXTERIOR_LAMP_LEVEL_SWITCH_INFO("TIS|Manual|Console Blocks|Exterior Lamp Level Switch|Info", "EXTERIOR_LAMP_LEVEL_SWITCH"),
    EXTERIOR_LAMP_LEVEL_SWITCH_RECIPE("TIS|Manual|Console Blocks|Exterior Lamp Level Switch|Recipe", "EXTERIOR_LAMP_LEVEL_SWITCH"),
    INTERIOR_LIGHT_LEVEL_SWITCH("TIS|Manual|Console Blocks|Interior Light Level Switch", "CONSOLE_BLOCKS"),
    INTERIOR_LIGHT_LEVEL_SWITCH_INFO("TIS|Manual|Console Blocks|Interior Light Level Switch|Info", "INTERIOR_LIGHT_LEVEL_SWITCH"),
    INTERIOR_LIGHT_LEVEL_SWITCH_RECIPE("TIS|Manual|Console Blocks|Interior Light Level Switch|Recipe", "INTERIOR_LIGHT_LEVEL_SWITCH"),
    CHARGING_SENSOR("TIS|Manual|Console Blocks|Charging Sensor", "CONSOLE_BLOCKS"),
    FLIGHT_SENSOR("TIS|Manual|Console Blocks|Flight Sensor", "CONSOLE_BLOCKS"),
    HANDBRAKE_SENSOR("TIS|Manual|Console Blocks|Handbrake Sensor", "CONSOLE_BLOCKS"),
    MALFUNCTION_SENSOR("TIS|Manual|Console Blocks|Malfunction Sensor", "CONSOLE_BLOCKS"),
    POWER_SENSOR("TIS|Manual|Console Blocks|Power Sensor", "CONSOLE_BLOCKS"),
    TARDIS_MONITOR("TIS|Manual|Console Blocks|Monitor", "CONSOLE_BLOCKS"),
    TARDIS_MONITOR_INFO("TIS|Manual|Console Blocks|Monitor|Info", "TARDIS_MONITOR"),
    TARDIS_MONITOR_RECIPE("TIS|Manual|Console Blocks|Monitor|Recipe", "TARDIS_MONITOR"),
    MONITOR_FRAME("TIS|Manual|Console Blocks|Monitor Frame", "CONSOLE_BLOCKS"),
    MONITOR_FRAME_INFO("TIS|Manual|Console Blocks|Monitor Frame|Info", "MONITOR_FRAME"),
    MONITOR_FRAME_RECIPE("TIS|Manual|Console Blocks|Monitor Frame|Recipe", "MONITOR_FRAME"),
    RELATIVITY_DIFFERENTIATOR("TIS|Manual|Console Blocks|Relativity Differentiator", "CONSOLE_BLOCKS"),

    UPDATEABLE_BLOCKS("TIS|Manual|Updateable Blocks", "MANUAL"),
    EPS("TIS|Manual|Updateable Blocks|EPS", "UPDATEABLE_BLOCKS"),
    CREEPER("TIS|Manual|Updateable Blocks|Creeper", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_FARM("TIS|Manual|Updateable Blocks|Farm", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_RAIL("TIS|Manual|Updateable Blocks|Rails", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_STABLE("TIS|Manual|Updateable Blocks|Stable", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_STALL("TIS|Manual|Updateable Blocks|Stall", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_ALLAY("TIS|Manual|Updateable Blocks|Ally", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_BAMBOO("TIS|Manual|Updateable Blocks|Bamboo", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_BIRDCAGE("TIS|Manual|Updateable Blocks|Birdcage", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_FUEL("TIS|Manual|Updateable Blocks|Fuel", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_HUTCH("TIS|Manual|Updateable Blocks|Hutch", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_IGLOO("TIS|Manual|Updateable Blocks|Igloo", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_IISTUBIL("TIS|Manual|Updateable Blocks|Iistabul", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_LAVA("TIS|Manual|Updateable Blocks|Lava", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_PEN("TIS|Manual|Updateable Blocks|Pen", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_SMELT("TIS|Manual|Updateable Blocks|Smelt", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_VAULT("TIS|Manual|Updateable Blocks|Vault", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_VILLAGE("TIS|Manual|Updateable Blocks|Village", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_HAPPY("TIS|Manual|Updateable Blocks|Happy", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_SULPHUR("TIS|Manual|Updateable Blocks|Sulphur", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_NAUTILUS("TIS|Manual|Updateable Blocks|Nautilus", "UPDATEABLE_BLOCKS"),
    THROTTLE("TIS|Manual|Updateable Blocks|Throttle", "UPDATEABLE_BLOCKS"),
    TELEPATHIC("TIS|Manual|Updateable Blocks|Telepathic", "UPDATEABLE_BLOCKS"),
    BACK("TIS|Manual|Updateable Blocks|Back Button", "UPDATEABLE_BLOCKS"),
    BELL("TIS|Manual|Updateable Blocks|Cloister Bell", "UPDATEABLE_BLOCKS"),
    FLIGHT("TIS|Manual|Updateable Blocks|Flight Mode", "UPDATEABLE_BLOCKS"),
    FORCEFIELD("TIS|Manual|Updateable Blocks|Forcefield", "UPDATEABLE_BLOCKS"),
    SIEGE("TIS|Manual|Updateable Blocks|Siege Mode", "UPDATEABLE_BLOCKS"),
    WEATHER("TIS|Manual|Updateable Blocks|Weather GUI", "UPDATEABLE_BLOCKS"),
    UPDATEABLE_ZERO("TIS|Manual|Updateable Blocks|Zero Transmat", "UPDATEABLE_BLOCKS"),
    BEACON("TIS|Manual|Updateable Blocks|Beacon", "UPDATEABLE_BLOCKS"),
    DISPENSER("TIS|Manual|Updateable Blocks|Custard Dispenser", "UPDATEABLE_BLOCKS"),
    GENERATOR("TIS|Manual|Updateable Blocks|Sonic Generator", "UPDATEABLE_BLOCKS"),
    DIRECTION("TIS|Manual|Updateable Blocks|Direction item frame", "UPDATEABLE_BLOCKS"),
    FRAME("TIS|Manual|Updateable Blocks|Chameleon item frame", "UPDATEABLE_BLOCKS"),
    MAP("TIS|Manual|Updateable Blocks|TARDIS Map item frame", "UPDATEABLE_BLOCKS"),
    TIME_ROTOR("TIS|Manual|Updateable Blocks|Time Rotor item frame", "UPDATEABLE_BLOCKS"),
    WASHING_MACHINE("TIS|Manual|Updateable Blocks|Washing Machine", "UPDATEABLE_BLOCKS"),
    UNSORTED("TIS|Manual|Updateable Blocks|Unsorted Chest", "UPDATEABLE_BLOCKS"),
    
    TARDIS_CONTROLS("TIS|Manual|TARDIS Controls", "MANUAL"),
    
    FOOD_ACCESSORIES("TIS|Food & Accessories", "TIS"),
    CUSTARD("TIS|Food & Accessories|Custard", "FOOD_ACCESSORIES"),
    CUSTARD_INFO("TIS|Food & Accessories|Custard|Info", "CUSTARD"),
    CUSTARD_RECIPE("TIS|Food & Accessories|Custard|Recipe", "CUSTARD"),
    CUSTARD_CREAM("TIS|Food & Accessories|Custard Cream", "FOOD_ACCESSORIES"),
    CUSTARD_CREAM_INFO("TIS|Food & Accessories|Custard Cream|Info", "CUSTARD_CREAM"),
    CUSTARD_CREAM_RECIPE("TIS|Food & Accessories|Custard Cream|Recipe", "CUSTARD_CREAM"),
    FISH_FINGER("TIS|Food & Accessories|Fish Finger", "FOOD_ACCESSORIES"),
    FISH_FINGER_INFO("TIS|Food & Accessories|Fish Finger|Info", "FISH_FINGER"),
    FISH_FINGER_RECIPE("TIS|Food & Accessories|Fish Finger|Recipe", "FISH_FINGER"),
    JAMMY_DODGER("TIS|Food & Accessories|Jammy Dodger", "FOOD_ACCESSORIES"),
    JAMMY_DODGER_INFO("TIS|Food & Accessories|Jammy Dodger|Info", "JAMMY_DODGER"),
    JAMMY_DODGER_RECIPE("TIS|Food & Accessories|Jammy Dodger|Recipe", "JAMMY_DODGER"),
    JELLY_BABY("TIS|Food & Accessories|Jelly Baby", "FOOD_ACCESSORIES"),
    JELLY_BABY_INFO("TIS|Food & Accessories|Jelly Baby|Info", "JELLY_BABY"),
    JELLY_BABY_RECIPE("TIS|Food & Accessories|Jelly Baby|Recipe", "JELLY_BABY"),
    BOW_TIE("TIS|Food & Accessories|Bow Tie", "FOOD_ACCESSORIES"),
    BOW_TIE_INFO("TIS|Food & Accessories|Bow Tie|Info", "BOW_TIE"),
    BOW_TIE_RECIPE("TIS|Food & Accessories|Bow Tie|Recipe", "BOW_TIE"),
    THREE_D_GLASSES("TIS|Food & Accessories|3-D Glasses", "FOOD_ACCESSORIES"),
    THREE_D_GLASSES_INFO("TIS|Food & Accessories|3-D Glasses|Info", "THREE_D_GLASSES"),
    THREE_D_GLASSES_RECIPE("TIS|Food & Accessories|3-D Glasses|Recipe", "THREE_D_GLASSES"),
    FOB_WATCH("TIS|Food & Accessories|Chameleon Arch Fob Watch", "FOOD_ACCESSORIES"),
    FOB_WATCH_INFO("TIS|Food & Accessories|Chameleon Arch Fob Watch|Info", "FOB_WATCH"),
    FOB_WATCH_RECIPE("TIS|Food & Accessories|Chameleon Arch Fob Watch|Recipe", "FOB_WATCH"),
    PAPER_BAG("TIS|Food & Accessories|Paper Bag", "FOOD_ACCESSORIES"),
    PAPER_BAG_INFO("TIS|Food & Accessories|Paper Bag|Info", "PAPER_BAG"),
    PAPER_BAG_RECIPE("TIS|Food & Accessories|Paper Bag|Recipe", "PAPER_BAG"),
    
    DARK_STAR_ALLOY("TIS|Planets|Gallifrey|Gallifrey Items|Dark Star Alloy", "GALLIFREY_ITEMS"),

    DALEKANIUM("TIS|Dalekanium", ""),
    DALEKANIUM_INFO("TIS|Dalekanium|Dalekanium Info", "DALEKANIUM"),
    DALEKANIUM_AXE("TIS|Dalekanium|Dalekanium Axe", "DALEKANIUM"),
    DALEKANIUM_AXE_INFO("TIS|Dalekanium|Dalekanium Axe|Info", "DALEKANIUM_AXE"),
    DALEKANIUM_AXE_RECIPE("TIS|Dalekanium|Dalekanium Axe|Recipe", "DALEKANIUM_AXE"),
    DALEKANIUM_PICKAXE("TIS|Dalekanium|Dalekanium Pickaxe", "DALEKANIUM"),
    DALEKANIUM_PICKAXE_INFO("TIS|Dalekanium|Dalekanium Pickaxe|Info", "DALEKANIUM_PICKAXE"),
    DALEKANIUM_PICKAXE_RECIPE("TIS|Dalekanium|Dalekanium Pickaxe|Recipe", "DALEKANIUM_PICKAXE"),
    DALEKANIUM_HOE("TIS|Dalekanium|Dalekanium Hoe", "DALEKANIUM"),
    DALEKANIUM_HOE_INFO("TIS|Dalekanium|Dalekanium Hoe|Info", "DALEKANIUM_HOE"),
    DALEKANIUM_HOE_RECIPE("TIS|Dalekanium|Dalekanium Hoe|Recipe", "DALEKANIUM_HOE"),
    DALEKANIUM_SHOVEL("TIS|Dalekanium|Dalekanium Shovel", "DALEKANIUM"),
    DALEKANIUM_SHOVEL_INFO("TIS|Dalekanium|Dalekanium Shovel|Info", "DALEKANIUM_SHOVEL"),
    DALEKANIUM_SHOVEL_RECIPE("TIS|Dalekanium|Dalekanium Shovel|Recipe", "DALEKANIUM_SHOVEL"),
    DALEKANIUM_SWORD("TIS|Dalekanium|Dalekanium Sword", "DALEKANIUM"),
    DALEKANIUM_SWORD_INFO("TIS|Dalekanium|Dalekanium Sword|Info", "DALEKANIUM_SWORD"),
    DALEKANIUM_SWORD_RECIPE("TIS|Dalekanium|Dalekanium Sword|Recipe", "DALEKANIUM_SWORD"),
    DALEKANIUM_SPEAR("TIS|Dalekanium|Dalekanium Spear", "DALEKANIUM"),
    DALEKANIUM_SPEAR_INFO("TIS|Dalekanium|Dalekanium Spear|Info", "DALEKANIUM_SPEAR"),
    DALEKANIUM_SPEAR_RECIPE("TIS|Dalekanium|Dalekanium Spear|Recipe", "DALEKANIUM_SPEAR"),
    DALEKANIUM_HELMET("TIS|Dalekanium|Dalekanium Helmet", "DALEKANIUM"),
    DALEKANIUM_HELMET_INFO("TIS|Dalekanium|Dalekanium Helmet|Info", "DALEKANIUM_HELMET"),
    DALEKANIUM_HELMET_RECIPE("TIS|Dalekanium|Dalekanium Helmet|Recipe", "DALEKANIUM_HELMET"),
    DALEKANIUM_CHESTPLATE("TIS|Dalekanium|Dalekanium Chestplate", "DALEKANIUM"),
    DALEKANIUM_CHESTPLATE_INFO("TIS|Dalekanium|Dalekanium Chestplate|Info", "DALEKANIUM_CHESTPLATE"),
    DALEKANIUM_CHESTPLATE_RECIPE("TIS|Dalekanium|Dalekanium Chestplate|Recipe", "DALEKANIUM_CHESTPLATE"),
    DALEKANIUM_LEGGINGS("TIS|Dalekanium|Dalekanium Leggings", "DALEKANIUM"),
    DALEKANIUM_LEGGINGS_INFO("TIS|Dalekanium|Dalekanium Leggings|Info", "DALEKANIUM_LEGGINGS"),
    DALEKANIUM_LEGGINGS_RECIPE("TIS|Dalekanium|Dalekanium Leggings|Recipe", "DALEKANIUM_LEGGINGS"),
    DALEKANIUM_BOOTS("TIS|Dalekanium|Dalekanium Boots", "DALEKANIUM"),
    DALEKANIUM_BOOTS_INFO("TIS|Dalekanium|Dalekanium Boots|Info", "DALEKANIUM_BOOTS"),
    DALEKANIUM_BOOTS_RECIPE("TIS|Dalekanium|Dalekanium Boots|Recipe", "DALEKANIUM_BOOTS"),

    HAZANDRA("TIS|Items|Hazandra", "ITEMS"),
    HAZANDRA_INFO("TIS|Items|Hazandra|Info", "HAZANDRA"),
    HAZANDRA_RECIPE("TIS|Items|Hazandra|Recipe", "HAZANDRA"),
    TRANSMAT_CIRCUIT("TIS|Components|Transmat Circuit", "COMPONENTS"),
    TRANSMAT_CIRCUIT_INFO("TIS|Components|Transmat Circuit|Info", "TRANSMAT_CIRCUIT"),
    TRANSMAT_CIRCUIT_RECIPE("TIS|Components|Transmat Circuit|Recipe", "TRANSMAT_CIRCUIT"),
    EMERGENCY_TRANSMAT_PORTAL("TIS|Food & Accessories|Emergency Transmat Portal", "FOOD_ACCESSORIES"),

    REGENERATION("TIS|Regeneration", ""),
    REGENERATION_INFO("TIS|Regeneration|Info", "REGENERATION"),
    ELIXIR_OF_LIFE("TIS|Regeneration|Elixir of Life", "REGENERATION"),
    ELIXIR_OF_LIFE_INFO("TIS|Regeneration|Elixir of Life|Info", "ELIXIR_OF_LIFE"),
    ELIXIR_OF_LIFE_RECIPE("TIS|Regeneration|Elixir of Life|Recipe", "ELIXIR_OF_LIFE"),
    UNTEMPERED_SCHISM("TIS|Regeneration|Untempered Schism", "REGENERATION"),
    UNTEMPERED_SCHISM_INFO("TIS|Regeneration|Untempered Schism|Info", "UNTEMPERED_SCHISM"),
    UNTEMPERED_SCHISM_RECIPE("TIS|Regeneration|Untempered Schism|Recipe", "UNTEMPERED_SCHISM"),

    COMMUNICATOR("TIS|Food & Accessories|TARDIS Communicator", "FOOD_ACCESSORIES"),
    COMMUNICATOR_INFO("TIS|Food & Accessories|TARDIS Communicator|Info", "COMMUNICATOR"),
    COMMUNICATOR_RECIPE("TIS|Food & Accessories|TARDIS Communicator|Recipe", "COMMUNICATOR"),
    SPACE_HELMET("TIS|Food & Accessories|TARDIS Space Helmet", "FOOD_ACCESSORIES"),
    SPACE_HELMET_INFO("TIS|Food & Accessories|TARDIS Space Helmet|Info", "SPACE_HELMET"),
    SPACE_HELMET_RECIPE("TIS|Food & Accessories|TARDIS Space Helmet|Recipe", "SPACE_HELMET"),
    PLANETS("TIS|Planets", "TIS"),
    KARN("TIS|Planets|Karn", "PLANETS"),
    KARN_INFO("TIS|Planets|Karn|Info", "KARN"),
    KARN_MONSTERS("TIS|Planets|Karn|Monsters", "KARN"),
    WHONIVERSE("TIS|Planets|Whoniverse", "PLANETS"),
    WHONIVERSE_INFO("TIS|Planets|Whoniverse|Info", "WHONIVERSE"),
    WHONIVERSE_MONSTERS("TIS|Planets|Whoniverse|Monsters", "WHONIVERSE"),
    KARN_ITEMS("TIS|Planets|Karn|Items", "KARN"),
    TELOS("TIS|Planets|Telos", "PLANETS"),
    TELOS_INFO("TIS|Planets|Telos|Info", "TELOS"),
    TELOS_MONSTERS("TIS|Planets|Telos|Monsters", "TELOS"),
    SKARO("TIS|Planets|Skaro", "PLANETS"),
    SKARO_INFO("TIS|Planets|Skaro|Info", "SKARO"),
    SKARO_MONSTERS("TIS|Planets|Skaro|Monsters", "SKARO"),
    SKARO_ITEMS("TIS|Planets|Skaro|Items", "SKARO"),
    SILURIA("TIS|Planets|Siluria", "PLANETS"),
    SILURIA_INFO("TIS|Planets|Siluria|Info", "SILURIA"),
    SILURIA_MONSTERS("TIS|Planets|Siluria|Monsters", "SILURIA"),
    GALLIFREY("TIS|Planets|Gallifrey", "PLANETS"),
    GALLIFREY_INFO("TIS|Planets|Gallifrey|Info", "GALLIFREY"),
    GALLIFREY_ITEMS("TIS|Planets|Gallifrey|Items", "GALLIFREY"),
    GALLIFREY_MONSTERS("TIS|Planets|Gallifrey|Monsters", "GALLIFREY"),
    RIFT_CIRCUIT("TIS|Planets|Skaro|Items|Rift Circuit", "SKARO_ITEMS"),
    RIFT_CIRCUIT_INFO("TIS|Planets|Skaro|Items|Rift Circuit|Info", "RIFT_CIRCUIT"),
    RIFT_CIRCUIT_RECIPE("TIS|Planets|Skaro|Items|Rift Circuit|Recipe", "RIFT_CIRCUIT"),
    RIFT_MANIPULATOR("TIS|Planets|Skaro|Items|Rift Manipulator", "SKARO_ITEMS"),
    RIFT_MANIPULATOR_INFO("TIS|Planets|Skaro|Items|Rift Manipulator|Info", "RIFT_MANIPULATOR"),
    RIFT_MANIPULATOR_RECIPE("TIS|Planets|Skaro|Items|Rift Manipulator|Recipe", "RIFT_MANIPULATOR"),
    RUST_BUCKET("TIS|Planets|Skaro|Items|Rust Bucket", "SKARO_ITEMS"),
    RUST_BUCKET_INFO("TIS|Planets|Skaro|Items|Rust Bucket|Info", "RUST_BUCKET"),
    RUST_BUCKET_RECIPE("TIS|Planets|Skaro|Items|Rust Bucket|Recipe", "RUST_BUCKET"),
    RUST_PLAGUE_SWORD("TIS|Planets|Skaro|Items|Rust Plague Sword", "SKARO_ITEMS"),
    RUST_PLAGUE_SWORD_INFO("TIS|Planets|Skaro|Items|Rust Plague Sword|Info", "RUST_PLAGUE_SWORD"),
    RUST_PLAGUE_SWORD_RECIPE("TIS|Planets|Skaro|Items|Rust Plague Sword|Recipe", "RUST_PLAGUE_SWORD"),
    ACID_BUCKET("TIS|Planets|Skaro|Items|Acid Bucket", "SKARO_ITEMS"),
    ACID_BUCKET_INFO("TIS|Planets|Skaro|Items|Acid Bucket|Info", "ACID_BUCKET"),
    ACID_BUCKET_RECIPE("TIS|Planets|Skaro|Items|Acid Bucket|Recipe", "ACID_BUCKET"),
    ACID_BATTERY("TIS|Planets|Skaro|Items|Acid Battery", "SKARO_ITEMS"),
    ACID_BATTERY_INFO("TIS|Planets|Skaro|Items|Acid Battery|Info", "ACID_BATTERY"),
    ACID_BATTERY_RECIPE("TIS|Planets|Skaro|Items|Acid Battery|Recipe", "ACID_BATTERY"),

    TIME_ROTORS("TIS|Time Rotors", ""),
    TIME_ENGINE("TIS|Time Rotors|Time Engine", "TIME_ROTORS"),
    TIME_ENGINE_INFO("TIS|Time Rotors|Time Engine|Info", "TIME_ENGINE"),
    TIME_ENGINE_RECIPE("TIS|Time Rotors|Time Engine|Recipe", "TIME_ENGINE"),
    TIME_ROTOR_DELTA("TIS|Time Rotors|Delta", "TIME_ROTORS"),
    TIME_ROTOR_DELTA_INFO("TIS|Time Rotors|Delta|Info", "TIME_ROTOR_DELTA"),
    TIME_ROTOR_DELTA_RECIPE("TIS|Time Rotors|Delta|Recipe", "TIME_ROTOR_DELTA"),
    TIME_ROTOR_EARLY("TIS|Time Rotors|Early", "TIME_ROTORS"),
    TIME_ROTOR_EARLY_INFO("TIS|Time Rotors|Early|Info", "TIME_ROTOR_EARLY"),
    TIME_ROTOR_EARLY_RECIPE("TIS|Time Rotors|Early|Recipe", "TIME_ROTOR_EARLY"),
    TIME_ROTOR_ELEVENTH("TIS|Time Rotors|Eleventh", "TIME_ROTORS"),
    TIME_ROTOR_ELEVENTH_INFO("TIS|Time Rotors|Eleventh|Info", "TIME_ROTOR_ELEVENTH"),
    TIME_ROTOR_ELEVENTH_RECIPE("TIS|Time Rotors|Eleventh|Recipe", "TIME_ROTOR_ELEVENTH"),
    TIME_ROTOR_ENGINE("TIS|Time Rotors|Engine", "TIME_ROTORS"),
    TIME_ROTOR_ENGINE_INFO("TIS|Time Rotors|Engine|Info", "TIME_ROTOR_ENGINE"),
    TIME_ROTOR_ENGINE_RECIPE("TIS|Time Rotors|Engine|Recipe", "TIME_ROTOR_ENGINE"),
    TIME_ROTOR_HOSPITAL("TIS|Time Rotors|Hospital", "TIME_ROTORS"),
    TIME_ROTOR_HOSPITAL_INFO("TIS|Time Rotors|Hospital|Info", "TIME_ROTOR_HOSPITAL"),
    TIME_ROTOR_HOSPITAL_RECIPE("TIS|Time Rotors|Hospital|Recipe", "TIME_ROTOR_HOSPITAL"),
    TIME_ROTOR_TENTH("TIS|Time Rotors|Tenth", "TIME_ROTORS"),
    TIME_ROTOR_TENTH_INFO("TIS|Time Rotors|Tenth|Info", "TIME_ROTOR_TENTH"),
    TIME_ROTOR_TENTH_RECIPE("TIS|Time Rotors|Tenth|Recipe", "TIME_ROTOR_TENTH"),
    TIME_ROTOR_TWELFTH("TIS|Time Rotors|Twelfth", "TIME_ROTORS"),
    TIME_ROTOR_TWELFTH_INFO("TIS|Time Rotors|Twelfth|Info", "TIME_ROTOR_TWELFTH"),
    TIME_ROTOR_TWELFTH_RECIPE("TIS|Time Rotors|Twelfth|Recipe", "TIME_ROTOR_TWELFTH"),

    BLOCKS("TIS|Blocks", ""),
    BLUE_BOX("TIS|Blocks|Blue Box", "BLOCKS"),
    BLUE_BOX_INFO("TIS|Blocks|Blue Box|Info", "BLUE_BOX"),
    BLUE_BOX_RECIPE("TIS|Blocks|Blue Box|Recipe", "BLUE_BOX"),
    COG("TIS|Blocks|Cog", "BLOCKS"),
    COG_INFO("TIS|Blocks|Cog|Info", "COG"),
    COG_RECIPE("TIS|Blocks|Cog|Recipe", "COG"),
    GROW("TIS|Blocks|Grow", "BLOCKS"),
    GROW_INFO("TIS|Blocks|Grow|Info", "GROW"),
    GROW_RECIPE("TIS|Blocks|Grow|Recipe", "GROW"),
    HEXAGON("TIS|Blocks|Hexagon", "BLOCKS"),
    HEXAGON_INFO("TIS|Blocks|Hexagon|Info", "HEXAGON"),
    HEXAGON_RECIPE("TIS|Blocks|Hexagon|Recipe", "HEXAGON"),
    ROUNDEL("TIS|Blocks|Roundel", "BLOCKS"),
    ROUNDEL_INFO("TIS|Blocks|Roundel|Info", "ROUNDEL"),
    ROUNDEL_RECIPE("TIS|Blocks|Roundel|Recipe", "ROUNDEL"),
    ROUNDEL_OFFSET("TIS|Blocks|Offset Roundel", "BLOCKS"),
    ROUNDEL_OFFSET_INFO("TIS|Blocks|Offset Roundel|Info", "ROUNDEL_OFFSET"),
    ROUNDEL_OFFSET_RECIPE("TIS|Blocks|Offset Roundel|Recipe", "ROUNDEL_OFFSET"),
    SIEGE_CUBE("TIS|Blocks|Siege Cube", "BLOCKS"),
    SIEGE_CUBE_INFO("TIS|Blocks|Siege Cube|Info", "SIEGE_CUBE"),
    SIEGE_CUBE_RECIPE("TIS|Blocks|Siege Cube|Recipe", "SIEGE_CUBE"),
    THE_MOMENT("TIS|Blocks|The Moment", "BLOCKS"),
    THE_MOMENT_INFO("TIS|Blocks|The Moment|Info", "THE_MOMENT"),
    THE_MOMENT_RECIPE("TIS|Blocks|The Moment|Recipe", "THE_MOMENT"),
    TARDIS_CONSOLE("TIS|Blocks|TARDIS Console", "BLOCKS"),
    TARDIS_CONSOLE_INFO("TIS|Blocks|TARDIS Console|Info", "TARDIS_CONSOLE"),
    TARDIS_CONSOLE_RECIPE("TIS|Blocks|TARDIS Console|Recipe", "TARDIS_CONSOLE"),
    LIGHT_CLASSIC("TIS|Blocks|Classic Light", "BLOCKS"),
    LIGHT_CLASSIC_INFO("TIS|Blocks|Classic Light|Info", "LIGHT_CLASSIC"),
    LIGHT_CLASSIC_OFFSET("TIS|Blocks|Offest Classic Light", "BLOCKS"),
    LIGHT_CLASSIC_OFFSET_INFO("TIS|Blocks|Offest Classic Light|Info", "LIGHT_CLASSIC_OFFSET"),
    LIGHT_CLASSIC_OFFSET_RECIPE("TIS|Blocks|Offest Classic Light|Recipe", "LIGHT_CLASSIC_OFFSET"),
    LIGHT_CLASSIC_RECIPE("TIS|Blocks|Classic Light|Recipe", "LIGHT_CLASSIC"),
    LIGHT_ELEVENTH("TIS|Blocks|Eleventh Light", "BLOCKS"),
    LIGHT_ELEVENTH_INFO("TIS|Blocks|Eleventh Light|Info", "LIGHT_ELEVENTH"),
    LIGHT_ELEVENTH_RECIPE("TIS|Blocks|Eleventh Light|Recipe", "LIGHT_ELEVENTH"),
    LIGHT_TENTH("TIS|Blocks|Tenth Light", "BLOCKS"),
    LIGHT_TENTH_INFO("TIS|Blocks|Tenth Light|Info", "LIGHT_TENTH"),
    LIGHT_TENTH_RECIPE("TIS|Blocks|Tenth Light|Recipe", "LIGHT_TENTH"),
    LIGHT_THIRTEENTH("TIS|Blocks|Thirteenth Light", "BLOCKS"),
    LIGHT_THIRTEENTH_INFO("TIS|Blocks|Thirteenth Light|Info", "LIGHT_THIRTEENTH"),
    LIGHT_THIRTEENTH_RECIPE("TIS|Blocks|Thirteenth Light|Recipe", "LIGHT_THIRTEENTH"),
    LIGHT_TWELFTH("TIS|Blocks|Twelfth Light", "BLOCKS"),
    LIGHT_TWELFTH_INFO("TIS|Blocks|Twelfth Light|Info", "LIGHT_TWELFTH"),
    LIGHT_TWELFTH_RECIPE("TIS|Blocks|Twelfth Light|Recipe", "LIGHT_TWELFTH"),

    MONSTERS("TIS|Monsters", "MONSTERS"),
    ANGEL_OF_LIBERTY("TIS|Monsters|Angel of Liberty", "MONSTERS"),
    CLAWRANTULAR("TIS|Monsters|Clawrantular", "MONSTERS"),
    CLOCKWORK_DROID("TIS|Monsters|Clockwork Droid", "MONSTERS"),
    CYBERMAN("TIS|Monsters|Cyberman", "MONSTERS"),
    CYBERSHADE("TIS|Monsters|Cybershade", "MONSTERS"),
    DALEK("TIS|Monsters|Dalek", "MONSTERS"),
    DALEK_SEC("TIS|Monsters|Dalek Sec", "MONSTERS"),
    DAVROS("TIS|Monsters|Davros", "MONSTERS"),
    EMPTY_CHILD("TIS|Monsters|Empty Child", "MONSTERS"),
    HATH("TIS|Monsters|Hath", "MONSTERS"),
    HEADLESS_MONK("TIS|Monsters|Headless Monk", "MONSTERS"),
    HEAVENLY_HOST("TIS|Monsters|Heavenly Host", "MONSTERS"),
    ICE_WARRIOR("TIS|Monsters|Ice Warrior", "MONSTERS"),
    JUDOON("TIS|Monsters|Judoon", "MONSTERS"),
    K9("TIS|Monsters|K9", "MONSTERS"),
    K9_INFO("TIS|Monsters|K9|Info", "K9"),
    K9_RECIPE("TIS|Monsters|K9|Recipe", "K9"),
    MIRE("TIS|Monsters|Mire", "MONSTERS"),
    NIMON("TIS|Monsters|Nimon", "MONSTERS"),
    OMEGA("TIS|Monsters|Omega", "MONSTERS"),
    OOD("TIS|Monsters|Ood", "MONSTERS"),
    OSSIFIED("TIS|Monsters|Ossified", "MONSTERS"),
    RACNOSS("TIS|Monsters|Racnoss", "MONSTERS"),
    SATURNYNIAN("TIS|Monsters|Saturnynian", "MONSTERS"),
    SCARECROW("TIS|Monsters|Scarecrow", "MONSTERS"),
    SEA_DEVIL("TIS|Monsters|Sea Devil", "MONSTERS"),
    SILENT("TIS|Monsters|Silent", "MONSTERS"),
    SILURIAN("TIS|Monsters|Silurian", "MONSTERS"),
    SLITHEEN("TIS|Monsters|Slitheen", "MONSTERS"),
    SMILER("TIS|Monsters|Smiler", "MONSTERS"),
    SONTARAN("TIS|Monsters|Sontaran", "MONSTERS"),
    STRAX("TIS|Monsters|Strax", "MONSTERS"),
    SUTEKH("TIS|Monsters|Sutekh", "MONSTERS"),
    SYCORAX("TIS|Monsters|Sycorax", "MONSTERS"),
    THE_BEAST("TIS|Monsters|The Beast", "MONSTERS"),
    TOCLAFANE("TIS|Monsters|Toclafane", "MONSTERS"),
    VAMPIRE_OF_VENICE("TIS|Monsters|Vampire of Venice", "MONSTERS"),
    VASHTA_NERADA("TIS|Monsters|Vashta Nerada", "MONSTERS"),
    WEEPING_ANGEL("TIS|Monsters|Weeping Angel", "MONSTERS"),
    ZYGON("TIS|Monsters|Zygon", "MONSTERS");

    private final String crumbs;
    private final String parent;

    TARDISInfoMenu(String crumbs, String parent) {
        this.crumbs = crumbs;
        this.parent = parent;
    }

    /**
     * Attempts to get the children of the parent menu.
     *
     * @param parent the parent menu TARDISInfoMenu.toString();
     * @return a HashMap&lt;String, String&gt; of child menu items, and their (ALT)key
     */
    public static List<String> getChildren(String parent) {
        List<String> children = new ArrayList<>();
        for (TARDISInfoMenu tim : values()) {
            if (tim.getParent().equals(parent)) {
                String[] crumbs = tim.getCrumbs().split("[|]");
                children.add(crumbs[crumbs.length - 1]);
            }
        }
        return children;
    }

    /**
     * Gets the menu name of this TARDISInfoMenu
     *
     * @return name of this TARDISInfoMenu
     */
    public String getCrumbs() {
        return crumbs;
    }

    /**
     * Gets the parent menu of this TARDISInfoMenu
     *
     * @return parent of this TARDISInfoMenu
     */
    public String getParent() {
        return parent;
    }

    public boolean isConsoleBlock() {
        switch (this) {
            case ARS, CONSOLE_ARS, ADVANCED, STORAGE, ARTRON, BACKDOOR, BUTTON, CHAMELEON, CONDENSER,
                 DOOR, HANDBRAKE, INFO, KEYBOARD, TOGGLE, LIGHT, SAVE_SIGN, SCANNER, TERMINAL, CUSTARD_CREAM_DISPENSER,
                 TEMPORAL, WORLD_REPEATER, X_REPEATER, Y_REPEATER, Z_REPEATER, EXTERIOR_LAMP_LEVEL_SWITCH,
                 INTERIOR_LIGHT_LEVEL_SWITCH, CHARGING_SENSOR, FLIGHT_SENSOR, HANDBRAKE_SENSOR,
                 MALFUNCTION_SENSOR, POWER_SENSOR, TARDIS_MONITOR, MONITOR_FRAME, RELATIVITY_DIFFERENTIATOR -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isUpdateable() {
        switch (this) {
            case CREEPER, EPS, UPDATEABLE_FARM, UPDATEABLE_RAIL, UPDATEABLE_STABLE, UPDATEABLE_STALL, UPDATEABLE_ALLAY,
                 UPDATEABLE_BAMBOO, UPDATEABLE_BIRDCAGE, UPDATEABLE_FUEL, UPDATEABLE_HUTCH, UPDATEABLE_IGLOO,
                 UPDATEABLE_IISTUBIL, UPDATEABLE_LAVA, UPDATEABLE_PEN, UPDATEABLE_SMELT, UPDATEABLE_VAULT,
                 UPDATEABLE_VILLAGE, UPDATEABLE_HAPPY, UPDATEABLE_SULPHUR, UPDATEABLE_NAUTILUS, THROTTLE, TELEPATHIC,
                 BACK, BELL, FLIGHT, FORCEFIELD, SIEGE, WEATHER, UPDATEABLE_ZERO, BEACON, DISPENSER, GENERATOR,
                 DIRECTION, FRAME, MAP, TIME_ROTOR, WASHING_MACHINE, UNSORTED -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isItem() {
        switch (this) {
            case KEY, SONIC_SCREWDRIVER, LOCATOR, STATTENHEIM_REMOTE, BIOME_READER, REMOTE_KEY, ARTRON_CAPACITOR,
                 ARTRON_STORAGE_CELL, HAZANDRA, ARTRON_FURNACE, PERCEPTION_FILTER, SONIC_GENERATOR, SONIC_BLASTER,
                 VORTEX_MANIPULATOR, HANDLES, SCHEMATIC_WAND, BLASTER_BATTERY -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isSonicUpgrade() {
        switch (this) {
            case SONIC_STANDARD, SONIC_BIO, SONIC_REDSTONE, SONIC_DIAMOND, SONIC_EMERALD, SONIC_ADMIN, SONIC_PAINTER,
                 SONIC_BRUSH, SONIC_IGNITE, SONIC_KNOCKBACK, SONIC_PICKUP_ARROWS, SONIC_CONVERSION, SONIC_CHARM -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isSonicComponent() {
        switch (this) {
            case BIO_SCANNER_CIRCUIT, BRUSH_CIRCUIT, CONVERSION_CIRCUIT, CHARM_CIRCUIT, DIAMOND_DISRUPTOR_CIRCUIT,
                 EMERALD_ENVIRONMENT_CIRCUIT, IGNITE_CIRCUIT, KNOCKBACK_CIRCUIT, PAINTER_CIRCUIT, PERCEPTION_CIRCUIT,
                 PICKUP_ARROWS_CIRCUIT, REDSTONE_ACTIVATOR_CIRCUIT, SERVER_ADMIN_CIRCUIT, SONIC_OSCILLATOR -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isComponent() {
        switch (this) {
            case ARS_CIRCUIT, CHAMELEON_CIRCUIT, INPUT_CIRCUIT, INVISIBILITY_CIRCUIT, LOCATOR_CIRCUIT,
                 MATERIALISATION_CIRCUIT, MEMORY_CIRCUIT, RANDOMISER_CIRCUIT, SCANNER_CIRCUIT, STATTENHEIM_CIRCUIT,
                 TELEPATHIC_CIRCUIT, TEMPORAL_CIRCUIT, TRANSMAT_CIRCUIT -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isDisk() {
        switch (this) {
            case AREA_DISK, AUTHORISED_CONTROL_DISK, BLANK_STORAGE_DISK, BIOME_STORAGE_DISK,
                 PLAYER_STORAGE_DISK, PRESET_STORAGE_DISK, SAVE_STORAGE_DISK -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isConsole() {
        switch (this) {
            case ARS, BIGGER, BONE, BUDGET, CAVE, COPPER_11TH, CORAL, CURSED, DELTA, DELUXE, DINER, DIVISION, EIGHTH,
                 ELEVENTH, ENDER, FACTORY, FADE, FIFTEENTH, FUGITIVE, HOSPITAL, MASTER, MECHANICAL, PLANK, PYRAMID,
                 REDSTONE, ROTOR, RUSTIC, STEAMPUNK, SIDRAT, THIRTEENTH, TOM, TWELFTH, WAR, WEATHERED, ORIGINAL,
                 ANCIENT, CUSTOM -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isRoom() {
        switch (this) {
            case ALLAY, ANTIGRAVITY, APIARY, AQUARIUM, ARBORETUM, ARCHITECTURAL, BAKER, BAMBOO, BEDROOM, BIRDCAGE,
                 CHEMISTRY, EMPTY, EYE, FARM, GALLERY, GARDEN, GEODE, GRAVITY, GREENHOUSE, HAPPY, HARMONY, HUTCH, IGLOO,
                 IISTUBIL, KITCHEN, LAUNDRY, LAZARUS, LAVA, LIBRARY, MANGROVE, MAZE, MUSHROOM, NAUTILUS, NETHER,
                 OBSERVATORY, PASSAGE, PEN, POOL, RAIL, RENDERER, SHELL, SMELTER, STABLE, STAIRCASE, STALL, SULPHUR,
                 SURGERY, TRENZALORE, VAULT, VILLAGE, WOOD, WORKSHOP, ZERO -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isAccessory() {
        switch (this) {
            case BOW_TIE, THREE_D_GLASSES, FOB_WATCH, COMMUNICATOR, EMERGENCY_TRANSMAT_PORTAL -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isFood() {
        switch (this) {
            case CUSTARD, FISH_FINGER, JAMMY_DODGER, JELLY_BABY, CUSTARD_CREAM, PAPER_BAG -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isPlanet() {
        switch (this) {
            case KARN, TELOS, SKARO, SILURIA, GALLIFREY -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isTimeTravel() {
        switch (this) {
            case MALFUNCTIONS, ALT_CONTROLS, CAMERA, FLYING -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isMonster() {
        switch (this) {
            case ANGEL_OF_LIBERTY, CLAWRANTULAR, CLOCKWORK_DROID, CYBERMAN, CYBERSHADE, DALEK_SEC, DALEK, DAVROS,
                 EMPTY_CHILD, HATH, HEADLESS_MONK, HEAVENLY_HOST, ICE_WARRIOR, JUDOON, K9, MIRE, NIMON, OMEGA, OOD,
                 OSSIFIED, RACNOSS, SATURNYNIAN, SCARECROW, SEA_DEVIL, SILENT, SILURIAN, SLITHEEN, SMILER, SONTARAN,
                 STRAX, SUTEKH, SYCORAX, THE_BEAST, TOCLAFANE, VAMPIRE_OF_VENICE, VASHTA_NERADA, WEEPING_ANGEL,
                 ZYGON -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isDalekanium() {
        switch (this) {
            case DALEKANIUM_INFO, DALEKANIUM_AXE, DALEKANIUM_PICKAXE, DALEKANIUM_HOE, DALEKANIUM_SHOVEL,
                 DALEKANIUM_SWORD, DALEKANIUM_SPEAR, DALEKANIUM_HELMET, DALEKANIUM_CHESTPLATE, DALEKANIUM_LEGGINGS,
                 DALEKANIUM_BOOTS -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isRegeneration() {
        switch (this) {
            case REGENERATION_INFO, ELIXIR_OF_LIFE, UNTEMPERED_SCHISM -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isBlock() {
        switch (this) {
            case THE_MOMENT, TARDIS_CONSOLE, BLUE_BOX, COG, GROW, HEXAGON, ROUNDEL,
                 ROUNDEL_OFFSET, LIGHT_CLASSIC, LIGHT_CLASSIC_OFFSET, LIGHT_ELEVENTH, LIGHT_TENTH,
                 LIGHT_THIRTEENTH, LIGHT_TWELFTH, SIEGE_CUBE -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isTimeRotor() {
        switch (this) {
            case TIME_ROTOR_EARLY, TIME_ENGINE, TIME_ROTOR_DELTA, TIME_ROTOR_ELEVENTH, TIME_ROTOR_ENGINE, 
                 TIME_ROTOR_HOSPITAL, TIME_ROTOR_TENTH, TIME_ROTOR_TWELFTH -> {
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean isInfoDirect() {
        switch (this) {
            case REGENERATION_INFO, DALEKANIUM_INFO, EMERGENCY_TRANSMAT_PORTAL, KARN_ITEMS, CUSTARD_CREAM_DISPENSER -> {
                return true;
            }
            default -> {
                return this.isConsole() || this.isConsoleBlock() || this.isTimeTravel() || this.isUpdateable()
                        || (this.isMonster() && this != TARDISInfoMenu.K9);
            }
        }
    }
}
