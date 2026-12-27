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

/**
 * The Master had modified the Doctor's TARDIS using Block Transfer Computation as part of his plan to ensnare the
 * Doctor in Castrovalva. At least some of the TIS's contents, such as the entry on Castrovalva, would not otherwise
 * have existed.
 *
 * @author bootthanoo, eccentric_nz
 */
public enum TARDISDescription {

    KEY_INFO("The TARDIS key allows you to enter and exit the TARDIS.", "recipes/items/tardis-key"),
    SONIC_SCREWDRIVER_INFO("The Sonic Screwdriver comes with 12 different upgrades, and each has its own special uses. Check out the Sonic Screwdriver upgrades for further information.", "sonic-screwdriver"),
    SONIC_STANDARD("The Standard Sonic Screwdriver is the base model, and has no specific functions. It will open doors at a distance,  press buttons & levers at a distance and open the Player Preferences GUI.", "sonic-screwdriver#the-standard-sonic"),
    SONIC_BIO("The Bio-scanner Sonic Screwdriver Upgrade is useful for scanning the health/hunger of players, and freezing players in place for a second or two.", "sonic-screwdriver#bio-scanner"),
    SONIC_REDSTONE("The Redstone Sonic Screwdriver Upgrade is useful for building redstone contraptions. It will power on redstone by right-clicking, power pistons, lamps, and redstone tracks.", "sonic-screwdriver#redstone-activator"),
    SONIC_DIAMOND("The Diamond Sonic Screwdriver Upgrade can be used for immediately breaking iron fences, glass, ice & packed ice, and cutting spider web.", "sonic-screwdriver#diamond-disruptor"),
    SONIC_EMERALD("When you right-click the ground with the Emerald Sonic Screwdriver Upgrade, it tells you the same information as the TARDIS Scanner, but relative to you.", "sonic-screwdriver#emerald-environment"),
    SONIC_ADMIN("The Admin Sonic Screwdriver Upgrade allows you to open the TARDIS Admin GUI, scan a player's inventory, or when right-clicking a TARDIS door, see who is inside a TARDIS.", "sonic-screwdriver#server-admin"),
    SONIC_PAINTER("The Painter Sonic Screwdriver Upgrade can be used re-colour coloured blocks such as wool, stained glass and terracotta.", "sonic-screwdriver#painter"),
    SONIC_BRUSH("The Brush Sonic Screwdriver Upgrade can be used instead of an archaeology brush to remove items from suspicious blocks.", "sonic-screwdriver#brush"),
    SONIC_IGNITE("The Ignite Sonic Screwdriver Upgrade can be used for lighting blocks on fire.", "sonic-screwdriver#ignite"),
    SONIC_KNOCKBACK("The Knockback Sonic Screwdriver Upgrade can be used to knockback hostile mobs.", "sonic-screwdriver#knockback"),
    SONIC_PICKUP_ARROWS("The Pickup Arrows Sonic Screwdriver Upgrade can be used change the status of fired arrows so that the player can pick them up.", "sonic-screwdriver#pickup-arrows"),
    SONIC_CONVERSION("The Conversion Sonic Screwdriver Upgrade can be used to sonically transform blocks from one state to another - you can turn concrete powder into concrete, dirt into mud, and mud into clay.", "sonic-screwdriver#conversion"),
    SONIC_CHARM("The Charm Sonic Screwdriver Upgrade can be used to tempt mobs towards you. The item in your off hand sets the frequency, and so which mobs are attracted.", "sonic-screwdriver#charm"),
    LOCATOR_INFO("The TARDIS Locator is a craftable compass that will point the way towards a Time Lord's TARDIS.", "recipes/items/tardis-locator"),
    STATTENHEIM_REMOTE_INFO("The Stattenheim Remote is a craftable item used to summon a Time Lord's TARDIS.", "recipes/items/stattenheim-remote"),
    BIOME_READER_INFO("The TARDIS Biome Reader is a craftable item used to quickly create Biome Storage Disks. It is only available in Medium and Easy difficulty modes.", "recipes/items/tardis-biome-reader"),
    REMOTE_KEY_INFO("The TARDIS Remote Key is a craftable item used to deadlock and unlock the Police Box door (LEFT-click air), and also show and hide the TARDIS (RIGHT-click air).", "remote-key"),
    LOCATOR_CIRCUIT_INFO("The Locator Circuit is used in crafting the TARDIS Locator.", "recipes/item-circuits/tardis-locator-circuit"),
    MATERIALISATION_CIRCUIT_INFO("The Materialisation Circuit enables a TARDIS to dematerialize. It is used in crafting a Stattenheim Circuit, and is a component of the TARDIS Advanced Console.", "recipes/console-circuits/tardis-materialisation-circuit"),
    STATTENHEIM_CIRCUIT_INFO("The Stattenheim Circuit is used in the crafting of a Stattenheim Remote. This circuit combines the Materialization Circuit and the Locator Circuit to allow the two to fit in the remote's casing.", "recipes/item-circuits/tardis-stattenheim-circuit"),
    SONIC_OSCILLATOR_INFO("The Oscillator Circuit is used in crafting the Sonic Screwdriver.", "recipes/item-circuits/sonic-oscillator"),
    BIO_SCANNER_CIRCUIT_INFO("The Bio-scanner Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/bio-scanner-circuit"),
    BRUSH_CIRCUIT_INFO("The Brush Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/brush-circuit"),
    CONVERSION_CIRCUIT_INFO("The Conversion Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/conversion-circuit"),
    CHARM_CIRCUIT_INFO("The Charm Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/charm-circuit"),
    REDSTONE_ACTIVATOR_CIRCUIT_INFO("The Redstone Activator Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/redstone-activator-circuit"),
    RANDOMISER_CIRCUIT_INFO("The Randomiser Circuit is used to generate random Time Travel destinations when placed in the Advanced Console.", "recipes/console-circuits/tardis-randomiser-circuit"),
    RIFT_CIRCUIT_INFO("The Rift Circuit is an ingredient in crafting a Rift Manipulator.", "recipes/planets/rift-circuit"),
    RIFT_MANIPULATOR_INFO("The Rift Manipulator allows players to set up their own personal TARDIS rechargers.", "rift-manipulator"),
    ACID_BUCKET_INFO("Acid Buckets are an ingredient in crafting an Acid Battery. Acid Buckets can only be gained on the Skaro planet.", "planets#planet-skaro"),
    ACID_BUCKET_RECIPE("Fill an empty bucket with Acid water from the Skaro planet.", "planets#planet-skaro"),
    ACID_BATTERY_INFO("Acid Batteries are an ingredient in crafting the Rift Manipulator.", "recipes/planets/acid-battery"),
    RUST_BUCKET_INFO("Rust Buckets are an ingredient in crafting the Rust Plague Sword. Rust Buckets can only be gained on the Skaro planet.", "planets#planet-skaro"),
    RUST_BUCKET_RECIPE("Fill an empty bucket with Rusty lava from the Skaro planet.", "planets#planet-skaro"),
    RUST_PLAGUE_SWORD_INFO("The Rust Plague Sword deals more damage to Daleks.", "planets#planet-skaro"),
    KARN_INFO("The planet Karn is a barren wasteland with terracotta ridges. Crashed Dalek spaceships (shot down by The Sisterhood of Karn) can be found and looted. The Sisterhood of Karn can be found in mazes near the surface.", "planets#planet-karn"),
    KARN_ITEMS("On planet Karn you can obtain Dalekanium from crashed Dalek spaceships, and the Elixir of Life from the Sisterhood of Karn.", "planets#planet-karn"),
    KARN_MONSTERS("The native inhabitants of planet Karn are Clawrantular.", "planets#planet-karn"),
    WHONIVERSE_INFO("The Whoniverse is a dimension that contains six separate regions, one for each of: Caves, Gallifrey, Karn, Siluria, Skaro and Telos. This allows server to enable one single world rather than six separate ones.", "planets#the-whoniverse"),
    WHONIVERSE_MONSTERS("The inhabitants of the Whoniverse include Clawrantular, the Sisterhood of Karn, Silurians, Daleks and Cybermen.", "planets#the-whoniverse"),
    REGENERATION_INFO("Regeneration is the process of 'molecular readjustment' by which Time Lords renew themselves. Players can regenerate when they die.", "modules/regeneration"),
    ELIXIR_OF_LIFE_INFO("The Elixir of Life can be used to trigger a regeneration at any time.", "modules/regeneration#elixir-of-life"),
    UNTEMPERED_SCHISM_INFO("Walking into the Untempered Schism triggers your proto-Time Lord DNA to reset and allow another series of regenerations.", "modules/regeneration"),
    TELOS_INFO("The planet Telos is an icy, cold place due to its distance from the sun, and remains in perpetual twilight. Underground Cyber structures spawn and are lootable, but beware of the Cybermen inside! Mining the vastial deposits (white concrete powder) in Telos gives a chance of dropping gun powder.", "planets#planet-telos"),
    TELOS_MONSTERS("The native inhabitants of planet Telos are Cybermen.", "planets#planet-telos"),
    SKARO_INFO("The planet Skaro is a dry, barren place where the lava is rusty and the water acidic. Structures are plentiful and lootable, but beware of the natives!", "planets#planet-skaro"),
    SKARO_ITEMS("On planet Skaro you can obtain Acid Buckets and Rust Buckets by using an empty bucket on water and lava. Acid Buckets can be used to make Acid Batteries, which in turn can be used to make Rift Manipulators. Rust Buckets are used in the crafting recipe for the Rust Plague Sword - this deals more damage to Daleks.", "planets#planet-skaro"),
    SKARO_MONSTERS("The native inhabitants of planet Skaro are Daleks.", "planets#planet-skaro"),
    SILURIA_INFO("Siluria is a lush, jungle planet where bamboo is plentiful. Structures can be found in and around water and are lootable, but beware of the natives!", "planets#planet-siluria"),
    SILURIA_MONSTERS("The native inhabitants of Siluria are the lizard-like Silurians.", "planets#planet-siluria"),
    GALLIFREY_INFO("Gallifrey is a barren rust-coloured landscape, with brown lakes and grey clouds. Structures are plentiful and lootable, and look out for a good trade!", "planets#planet-gallifrey"),
    GALLIFREY_ITEMS("On planet Gallifrey you can obtain Dark Star Alloy by brushing suspicious sand. Dark Star Alloy is capable of slicing through Dalekanium armour.", "planets#planet-gallifrey"),
    GALLIFREY_MONSTERS("The native inhabitants of Gallifrey are Time Lords (who like to trade).", "planets#planet-gallifrey"),
    DARK_STAR_ALLOY("Dark Star Alloy allows players to deal damage to other players by bypassing the protection offered by Dalekanium armour.", "dark-star-alloy"),
    SONIC_GENERATOR_INFO("The Sonic Generator allows players to configure and produce a new screwdriver from the console.", "sonic-generator"),
    SONIC_DOCK_INFO("The Sonic Dock allows players to charge their Sonic Screwdriver and load the last scanned location or player as the TARDIS's next travel destination.", "sonic-dock"),
    DIAMOND_DISRUPTOR_CIRCUIT_INFO("The Diamond Disruptor Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/diamond-disruptor-circuit"),
    EMERALD_ENVIRONMENT_CIRCUIT_INFO("The Emerald Environment Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/emerald-environment-circuit"),
    SERVER_ADMIN_CIRCUIT_INFO("The Server Admin Circuit is used to upgrade the Sonic Screwdriver.", "recipes/sonic-circuits/server-admin-circuit"),
    CHAMELEON_CIRCUIT_INFO("The Chameleon Circuit is used in crafting the Preset Storage Disks and is a component of the TARDIS Advanced Console.", "recipes/console-circuits/tardis-chameleon-circuit"),
    INPUT_CIRCUIT_INFO("The Input Circuit is a component of the TARDIS Advanced Console and is required to use the Destination Terminal and the TARDIS Keyboard.", "recipes/console-circuits/tardis-input-circuit"),
    IGNITE_CIRCUIT_INFO("The Ignite Circuit upgrades the Sonic Screwdriver so that you can ignite flammable blocks.", "recipes/sonic-circuits/ignite-circuit"),
    KNOCKBACK_CIRCUIT_INFO("The Knockback Circuit upgrades the Sonic Screwdriver so that you can repel monsters.", "recipes/sonic-circuits/knockback-circuit"),
    PICKUP_ARROWS_CIRCUIT_INFO("The Pickup Arrows Circuit upgrades the Sonic Screwdriver so that you can pickup any arrow.", "recipes/sonic-circuits/pickup-arrows-circuit"),
    INVISIBILITY_CIRCUIT_INFO("The Invisibility Circuit is a component of the TARDIS Advanced Console and is required to make the TARDIS invisible.", "recipes/console-circuits/tardis-invisibility-circuit"),
    MEMORY_CIRCUIT_INFO("The Memory Circuit is a component of the TARDIS Advanced Console and is required to use the Save Sign.", "recipes/console-circuits/tardis-memory-circuit"),
    TEMPORAL_CIRCUIT_INFO("The Temporal Circuit is a component of the TARDIS Advanced Console and is required to use the Temporal Locator.", "recipes/console-circuits/tardis-temporal-circuit"),
    ARS_CIRCUIT_INFO("The ARS Circuit is a component of the TARDIS Advanced Console and is required to use the Architectural Reconfiguration System.", "recipes/console-circuits/tardis-ars-circuit"),
    SCANNER_CIRCUIT_INFO("The Scanner Circuit is a component of the TARDIS Advanced Console and is required to use the TARDIS Scanner and Exterior Rendering room.", "recipes/console-circuits/tardis-scanner-circuit"),
    PERCEPTION_CIRCUIT_INFO("The Perception Circuit is used in crafting the Perception Filter.", "recipes/item-circuits/perception-circuit"),
    PAINTER_CIRCUIT_INFO("The Painter Circuit upgrades the Sonic Screwdriver so that you can change the colour of blocks.", "recipes/sonic-circuits/painter-circuit"),
    PERCEPTION_FILTER_INFO("The Perception Filter is used to make yourself less noticeable.", "perception-filter"),
    AREA_DISK("An Area Storage Disk lets you travel to a TARDIS Area. These disks are not craftable, but are stored automatically in the Disk Storage Container for the areas you have permission to travel to.", "advanced-console#area-storage-disks"),
    BLANK_STORAGE_DISK_INFO("A Blank Storage Disk is a craftable disk that is the base disk for crafting into another sort of TARDIS disk.", "advanced-console#crafting-storage-disks"),
    BIOME_STORAGE_DISK_INFO("A Biome Storage Disk is a craftable disk that lets you travel to specific biomes.", "advanced-console#storage-disks"),
    AUTHORISED_CONTROL_DISK_INFO("An Authorised Control Disk is a craftable disk that lets companions travel to the Time Lord of the TARDIS it belongs to.", "tardis-items#control-disk"),
    PLAYER_STORAGE_DISK_INFO("A Player Storage Disk is a craftable disk that lets you travel to players.", "advanced-console#storage-disks"),
    PRESET_STORAGE_DISK_INFO("A Preset Storage Disk is a craftable disk that lets you set the TARDIS exterior preset.", "advanced-console#storage-disks"),
    SAVE_STORAGE_DISK_INFO("A Save Storage Disk is a craftable disk that lets you travel to a saved location.", "advanced-console#storage-disks"),
    BLUEPRINT_DISK_INFO("A Blueprint Disk grants plugin permissions. It is given by server admins or bought from the TARDIS Shop.", "modules/blueprints"),
    HANDLES_DISK_INFO("A Handles Program Disk is generated from the Handles Program GUI.", "handles#programming-handles"),
    ARTRON_CAPACITOR_INFO("An Artron Capacitor lets you overcharge your TARDIS with Artron Energy.", "recipes/items/artron-capacitor"),
    ARTRON_CAPACITOR_STORAGE_INFO("An Artron Capacitor Storage block lets you charge an Artron Furnace using TARDIS energy. It is also found in the Eye of Harmony room, where you can store Artron Capacitors.", "artron-capacitor-storage"),
    ARTRON_STORAGE_CELL_INFO("An Artron Storage Cell lets you store and transfer Artron Energy.", "artron-cells"),
    ARTRON_FURNACE_INFO("An Artron Furnace is a special furnace that can use Artron Storage Cells for fuel. The Artron Furnace cooks quickly but doesn't burn as long as a regular furnace.", "artron-furnace"),
    BOW_TIE_INFO("Bow ties are cool.", "recipes/accessories/bow-tie"),
    SPACE_HELMET_INFO("A TARDIS Space Helmet - wear it to prevent player damage when inside the Eye of Harmony room.", "rooms/eye"),
    CUSTARD_INFO("Part of the Eleventh Doctor's regeneration food, good for dipping fish fingers in.", "recipes/food/bowl-of-custard"),
    CUSTARD_CREAM_INFO("The thirteenth Doctor thought that Custard Creams were 'the best' type of biscuit.", "food#custard-creams"),
    FISH_FINGER_INFO("One half of the Eleventh Doctor's regeneration food. Best eaten with custard.", "food"),
    THREE_D_GLASSES_INFO("The Tenth Doctor used a pair of 3-D glasses when observing the effects the Void had on people and objects. You can do the same! 3-D glasses give you night vision when worn.", "accessories#3-d-glasses"),
    JAMMY_DODGER_INFO("The eleventh Doctor fooled the Daleks into thinking a Jammy Dodger was a self-destruct button for the TARDIS.", "food"),
    JELLY_BABY_INFO("The fourth Doctor's favourite. Offer them to strangers in order to defuse tense situations.", "food"),
    FOB_WATCH_INFO("The Tenth Doctor used a Chameleon Arch to change himself into the human John Smith to elude the Family of Blood. You can craft a fob watch to change your self from a Time Lord in a regular player (a Steve - albeit with a random name).", "chameleon-arch"),
    COMMUNICATOR_INFO("You can craft a communicator to talk to Handles when he is inside the TARDIS.", "handles#communicator"),
    EXTERIOR_LAMP_LEVEL_SWITCH_INFO("Allows you to set the light level for the TARDIS's exterior lamp. Levels are 2, 4, 6, and 8. The Chameleon Preset must be using an armour stand model e.g. a coloured Police Box.", "recipes/misc/exterior-lamp-level-switch"),
    INTERIOR_LIGHT_LEVEL_SWITCH_INFO("Allows you to set the light level of the custom lights inside the TARDIS.", "recipes/misc/interior-light-level-switch"),
    TARDIS_TELEVISION_INFO("Allows you to change your player skin to a character for the Doctor Who universe.", "recipes/items/tardis-television"),
    CHARGING_SENSOR("""
            INFO: The Charging Sensor changes to a Redstone block when the TARDIS is charging.
            USAGE: Automatic.
            UPDATING: /tardis update charging-sensor
            BLOCK: REDSTONE_BLOCK""", "sensors"),
    FLIGHT_SENSOR("""
            INFO: The Flight Sensor changes to a Redstone block when the TARDIS is in flight.
            USAGE: Automatic.
            UPDATING: /tardis update flight-sensor
            BLOCK: REDSTONE_BLOCK""", "sensors"),
    HANDBRAKE_SENSOR("""
            INFO: The Handbrake Sensor changes to a Redstone block when the TARDIS handbrake is released.
            USAGE: Automatic.
            UPDATING: /tardis update handbrake-sensor
            BLOCK: REDSTONE_BLOCK""", "sensors"),
    MALFUNCTION_SENSOR("""
            INFO: The Malfunction Sensor changes to a Redstone block when the TARDIS malfunctions.
            USAGE: Automatic.
            UPDATING: /tardis update malfunction-sensor
            BLOCK: REDSTONE_BLOCK""", "sensors"),
    POWER_SENSOR("""
            INFO: The Power Sensor changes to a Redstone block when the TARDIS is powered on.
            USAGE: Automatic.
            UPDATING: /tardis update power-sensor
            BLOCK: REDSTONE_BLOCK""", "sensors"),
    TARDIS_MONITOR_INFO("""
            INFO: The TARDIS Monitor allows you to view the exterior of the TARDIS.
            USAGE: Right-click the levers on the Monitor Frame to update the exterior view.
            UPDATING: Place a monitor in an item frame and use /tardis update monitor
            BLOCK: ITEM_FRAME with placed TARDIS Monitor item""", "monitor"),
    MONITOR_FRAME_INFO("""
            INFO: The Monitor Frame is part of the TARDIS Monitor setup and contains the control levers.
            USAGE: Right-click the levers to update the exterior view.
            UPDATING: Place a monitor frame in an item frame and use /tardis update monitor
            BLOCK: ITEM_FRAME with placed monitor frame item""", "monitor"),
    RELATIVITY_DIFFERENTIATOR("""
            INFO: The Relativity Differentiator is a comparator that controls whether the TARDIS automatically enters exterior flight mode when the handbrake is released.
            USAGE: Set the comparator to "subtraction" mode to engage exterior flying mode.
            UPDATING: /tardis update relativity-differentiator
            BLOCK: COMPARATOR""", "flight-modes"),
    HANDLES_INFO("You can craft and place Handles - a Cyberman head from the Maldovarium Market - so that he can interact with you and the TARDIS.", "handles"),
    VORTEX_MANIPULATOR_INFO("Travel like Jack Harkness or River Song from Doctor Who! Have the Vortex Manipulator in your hand, put in your desired location, and GO!", "modules/vortex-manipulator"),
    SONIC_BLASTER_INFO("A sonic blaster, or squareness gun, is a type of weapon available in the 51st century.", "modules/sonic-blaster"),
    BUDGET("Small, but cosy - good if you don't like walking too far to the console :)", "interiors#budget"),
    BIGGER("Big enough to swing a cat - console design by killeratnight & L0rd Rahl.", "interiors#bigger"),
    DELUXE("Luxury in a box - console design by killeratnight & L0rd Rahl.", "interiors#deluxe"),
    EIGHTH("The 8th Doctor's TARDIS - based on design by DT10.", "interiors#eighth"),
    ELEVENTH("It's smaller on the outside... - console design by killeratnight & L0rd Rahl.", "interiors#eleventh"),
    FADE("A procedurally generated gradient block interior with 12 variants.", "interiors#fade"),
    TWELFTH("The 12th Doctor's TARDIS - console design by killeratnight.", "interiors#twelfth"),
    THIRTEENTH("The 13th Doctor's TARDIS - console design by Razihel.", "interiors#thirteenth"),
    FIFTEENTH("The 14/15th Doctor's TARDIS - console design by airomis", "interiors#fifteenth"),
    FACTORY("The 1st Doctor's TARDIS; straight from the factory! - console design by Razihel.", "interiors#factory"),
    FUGITIVE("The Fugitive Doctor's TARDIS; don't get captured by the Judoon! - based on design by DT10.", "interiors#fugitive"),
    HELL_BENT("Clara's TARDIS; from the TV episode 'Hell Bent'.", "interiors#hell-bent"),
    HOSPITAL("St John's Hospital TARDIS; for when you just need some rest.", "interiors#hospital"),
    REDSTONE("This one has some redstone in it - console design by killeratnight & L0rd Rahl.", "interiors#redstone"),
    STEAMPUNK("Small, but steamy.", "interiors#steampunk"),
    SIDRAT("Space and Inter-time Dimensional Robot All-purpose Transporter.", "interiors#sidrat"),
    PLANK("A wood based interior.", "interiors#plank"),
    TOM("The 4th Doctor's TARDIS.", "interiors#tom"),
    ARS("The Architectural Reconfiguration System TARDIS - console design by killeratnight & L0rd Rahl.", "interiors#ars"),
    WAR("The War Doctor's TARDIS.", "interiors#war"),
    PYRAMID("A sandstone pyramid TARDIS - console design by airomis.", "interiors#pyramid"),
    MASTER("The Master's TARDIS - console design by ShadowAssociate.", "interiors#master"),
    MECHANICAL("Mechanical TARDIS - adapted from design by Plastic Straw.", "interiors#mechanical"),
    ENDER("An End Stone and Purpur TARDIS - console design by ToppanaFIN.", "interiors#ender"),
    COPPER_11TH("The 11th Doctor's Copper TARDIS - console design by vistaero.", "interiors#copper"),
    CORAL("The 10th Doctor's TARDIS - console design by vistaero.", "interiors#coral"),
    CURSED("A dark, cursed TARDIS - console design by airomis", "interiors#cursed"),
    DELTA("A Nether Delta TARDIS.", "interiors#delta"),
    DINER("Clara's Diner.", "interiors#diner"),
    DIVISION("The Division Interuniverse Spaceship.", "interiors#division"),
    CAVE("A dripstone cave TARDIS.", "interiors#cave"),
    WEATHERED("A weathered copper TARDIS.", "interiors#weathered"),
    ROTOR("A simple time rotor TARDIS.", "interiors#rotor"),
    RUSTIC("A rustic TARDIS.", "interiors#rustic"),
    ORIGINAL("The original v1.0 TARDIS.", "interiors#original"),
    ANCIENT("An ancient deep dark TARDIS.", "interiors#ancient"),
    BONE("An early era styled TARDIS.", "interiors#bone"),
    CUSTOM("A custom designed server TARDIS", "custom-consoles"),
    ALLAY("An allay house, bring your friends.", "rooms/gallery#allay"),
    ANTIGRAVITY("Going up...", "rooms/gallery#anti-gravity-well"),
    APIARY("Bees, make some honey.", "rooms/gallery#apiary"),
    AQUARIUM("Tanks for your fish.", "rooms/gallery#aquarium"),
    ARBORETUM("A room full of plants.", "rooms/gallery#arboretum"),
    ARCHITECTURAL("Architectural Reconfiguration System room with a unique fractally generated tree.", "rooms/architectural"),
    BAKER("A secondary console room based on the 4th Doctor's TARDIS.", "rooms/gallery#secondary-console-baker"),
    BAMBOO("A place for pandas.", "rooms/gallery#bamboo"),
    BEDROOM("A king sized bed for two.", "rooms/gallery#bedroom"),
    BIRDCAGE("A room for birds. Polly wants a cracker!", "rooms/gallery#bird-cage"),
    CHEMISTRY("A scientific place of learning and making.", "rooms/gallery#chemistry-lab"),
    CLOISTER("An ancient variant on a typical TARDIS room, with benches on the sides of the room and plants growing on the crumbling pillars.", "rooms/gallery#cloister"),
    EMPTY("Not much in here.", "rooms/gallery#empty"),
    EYE("The Eye of Harmony from the 11th Doctor's TARDIS.", "rooms/eye"),
    FARM("You need this room to bring farm animals into the TARDIS.", "rooms/gallery#farm"),
    GALLERY("An art gallery featuring 'Gallifrey Falls No More', 'Exploding TARDIS', and the Venus de Milo.", "rooms/gallery#gallery"),
    GAMES("A games room with air hockey, darts and a gaming PC.", "rooms/games"),
    GARDEN("Flowers, flowers, everywhere.", "rooms/gallery#garden"),
    GEODE("Grow some amethyst, catch an axolotl.", "rooms"),
    GOLEM("A copper golem recharging station.", "rooms/golem"),
    GRAVITY("Going down...", "rooms/gallery#gravity-well"),
    GREENHOUSE("Food grows here.", "rooms/gallery#greenhouse"),
    HAPPY("A dock to bring your Happy Ghasts into the TARDIS.", "rooms/happy"),
    HARMONY("The Eye of Harmony from the 8th Doctor's TARDIS.", "rooms/eye"),
    HUTCH("Bunnies!", "rooms/gallery#rabbit-hutch"),
    IGLOO("Cold storage for polar bears.", "rooms/gallery#igloo"),
    IISTUBIL("Bring your camels.", "rooms/gallery#iistubil"),
    KITCHEN("Take a seat, relax, and have some chow.", "rooms/kitchen"),
    LAUNDRY("Welcome to the TARDIS's laundrodemat!", "rooms/laundry"),
    LAVA("Stride though the lava pools", "rooms/gallery#lava"),
    LAZARUS("Modify your genetic makeup.", "lazarus"),
    LIBRARY("Plenty to read and shelve in here.", "rooms/library"),
    MANGROVE("Mud, roots and frogs.", "rooms/gallery#mangrove"),
    NAUTILUS("A water tank for nautili.", "rooms/gallery#nautilus"),
    MAZE("Can you find your way through the maze?", "rooms"),
    MUSHROOM("A small Mycellarium.", "rooms/gallery#mushroom"),
    NETHER("Your own personal hell.", "rooms"),
    OBSERVATORY("An astronomical and scientific study room.", "rooms/gallery#observatory"),
    PASSAGE("To get from here to there.", "rooms/gallery#passage"),
    PEN("A cosy room for sniffers.", "rooms/gallery#pen"),
    POOL("Grab your togs!", "rooms/gallery#pool"),
    RAIL("You need this room to transport items into the TARDIS with a storage minecart.", "rooms/rail"),
    RENDERER("This room shows you the environment outside the TARDIS's current location.", "rooms/gallery#exterior-rendering-room"),
    SHELL("The room in the TARDIS where the plasmic shells are created.", "rooms/shell"),
    SMELTER("Efficiently smelt your items.", "rooms/smelter"),
    STABLE("Giddy-up, here come the horses...", "rooms/gallery#horse-stable"),
    STAIRCASE("Up or down, these stairs are endless.", "rooms/gallery#staircase"),
    STALL("Llamas, watch for spit!", "rooms/gallery#llama-stall"),
    SULPHUR("I sulphur when you argon!", "rooms/gallery#sulphur"),
    SURGERY("In need of medical attention?", "rooms/surgery"),
    TRENZALORE("The final resting place of the Doctor.", "rooms/gallery#trenzalore"),
    VAULT("Some extra storage space.", "rooms/vault"),
    VILLAGE("A home for the weary trader.", "rooms/gallery#village"),
    WARDROBE("A wardrobe room for storing all your clothes and armour.", "rooms/gallery#wardrobe"),
    WOOD("A secondary console room made of wood.", "rooms/gallery#secondary-console-wood"),
    WORKSHOP("Craft, smelt, brew, enchant and repair.", "rooms/gallery#workshop"),
    ZERO("Recover your health in tranquility.", "rooms/zero"),
    FLYING("You can fly the TARDIS exterior if it is set to an armour stand Chameleon preset. Use the relativity differentiator to make the TARDIS enter flying mode when the handbrake is released. Once flying use the WASD keys to navigate, and press the dismount key (default: shift) to land.", "flying"),
    CAMERA("You can view the TARDIS exterior from an armour stand Chameleon preset by sneaking and clicking the TARDIS Monitor. Press the dismount key (default: shift) to return to the TARDIS interior.", "flying"),
    ALT_CONTROLS("Please refer to the Advanced Console, the Save Sign, the Keyboard, the Destination Terminal and the travel commands.", "time-travel"),
    MALFUNCTIONS("When the TARDIS travels, there is a chance of a malfunction happening that deposits the TARDIS in an unexpected location.", "malfunction"),
    CONSOLE_ARS("""
            INFO: The Architectural Reconfiguration System allows the player to add and remove rooms in the TARDIS
            USAGE: Right-click.
            UPDATING: /tardis update ARS
            BLOCK: SIGN""", "ars"),
    ADVANCED("""
            The TARDIS Advanced Console is the TARDISes control centre, it enables TARDIS Circuits and processes location Storage Disks.
            USAGE: Right-click.
            UPDATING: /tardis update advanced
            BLOCK: JUKEBOX""", "advanced-console"),
    ARTRON("""
            INFO: When pressed, it performs various Artron Energy functions.
            USAGE: Right-click with the TARDIS key to initialise the Artron Energy Capacitor.
            USAGE: Right-click while sneaking to transfer Time Lord energy.
            USAGE: Right-click with the full charge item (default: NETHER_STAR) to boost the Artron Energy Capacitor to 100%.
            USAGE: Right-click with any item other than the TARDIS key to view the reserve percentage.
            USAGE: Left-click while sneaking with the TARDIS key to respawn the charged Creeper.
            UPDATING: /tardis update artron
            BLOCK: LEVER, STONE_BUTTON or WOOD_BUTTON""", "artron-energy"),
    BACKDOOR("""
            INFO: The backdoor allows an extra point of entry/exit in the TARDIS
            USAGE: Place an IRON_DOOR inside the TARDIS and another IRON_DOOR outside the TARDIS. Right-click to enter/exit.
            UPDATING: /tardis update backdoor (on both IRON_DOORs)
            BLOCK: IRON_DOOR""", "enter-and-exit"),
    BUTTON("""
            INFO: The button calculates a random destination to travel to based on the coordinate repeaters.
            USAGE: Right-click.
            UPDATING: /tardis update button
            BLOCK: LEVER, STONE_BUTTON or WOODEN_BUTTON""", "time-travel"),
    CHAMELEON("""
            INFO: The Chameleon sign allows the Chameleon Circuit to be turned on or off, and for presets to be selected. The Chameleon Circuit makes the TARDIS exterior become the block it lands on.
            USAGE: Right-click the sign.
            UPDATING: /tardis update chameleon
            BLOCK: SIGN""", "chameleon-circuit"),
    CONDENSER("""
            INFO: The condenser chest condenses materials into Artron Energy.
            USAGE: Right-click to open the chest. Place items in the chest.
            UPDATING: /tardis update condenser
            BLOCK: CHEST""", "condenser"),
    CREEPER("""
            INFO: Updates the position where the charged Creeper spawns.
            UPDATING: /tardis update creeper
            BLOCK: any""", "update-blocks"),
    DOOR("""
            INFO: This is the door used to enter and exit the TARDIS.
            USAGE: Right-click with the TARDIS key.
            UPDATING: /tardis update door
            BLOCK: IRON_DOOR""", "enter-and-exit"),
    EPS("""
            INFO: Updates the block that the Emergency Programme One appears on when enacted.
            USAGE: Right-click the block to update
            UPDATING: /tardis update EPS
            BLOCK: any""", "emergency-program-one"),
    UPDATEABLE_FARM("""
            INFO: Updates the block that animals spawn relative to when entering the TARDIS.
            USAGE: Right-click the block to update.
            UPDATING: /tardis update farm
            BLOCK: any""", "farming"),
    HANDBRAKE("""
            INFO: The Handbrake is used to start the dematerialization and rematerialization of the TARDIS.
            USAGE: Right-click to disengage, left-click do engage.
            UPDATING: /tardis update handbrake
            BLOCK: LEVER""", "console#panel-1"),
    INFO("""
            INFO: The TARDIS Information System is the TARDIS's computer and information database. It contains information and documentation about the plugin.
            USAGE: Right-click. Type the white letter into chat to select the menu item.
            UPDATING: /tardis update info
            BLOCK: SIGN""", "tis"),
    KEYBOARD("""
            INFO: The Keyboard allows the player to type in specific coordinate, the 'home' location, a saved location, a player, a TARDIS area or a biome to materialize to.
            USAGE: Right-click with a sign in hand.
            USAGE: Line 1: home, save name, player name, area name or biome type.
            or
            USAGE: Line 1: World.
            USAGE: Line 2: x coordinate.
            USAGE: Line 3: y coordinate
            USAGE: Line 4: z coordinate.
            UPDATING:
            BLOCK: SIGN""", "keyboard"),
    LIGHT("""
            INFO: When pressed, the lamps in the TARDIS control room are toggled on/off.
            USAGE: Right-click.
            UPDATING: /tardis update light
            BLOCK: LEVER, STONE_BUTTON or WOOD_BUTTON""", "console#panel-3"),
    TOGGLE("""
            INFO: When pressed, the black wool blocks behind the TARDIS interior door are toggled AIR/WOOL to provide access to the Vortex.
            USAGE: Right-click.
            UPDATING: /tardis update toggle_wool
            BLOCK: LEVER, STONE_BUTTON or WOOD_BUTTON""", "console#panel-3"),
    UPDATEABLE_RAIL("""
            INFO: Updates the block that storage minecarts spawn on when entering the TARDIS.
            USAGE: Attach a rail track to the front of the TARDIS and have a Minecart with Chest run into the TARDIS door.
            UPDATING: /tardis update rail
            BLOCK: FENCE""", "rooms/rail"),
    SAVE_SIGN("""
            INFO: The save sign can be used to quickly set the TARDIS destination. When Right-clicked, it opens up a GUI that allows the player to select a saved location to travel to.
            USAGE: Right-click.
            UPDATING: /tardis update save-sign
            BLOCK: SIGN""", "time-travel"),
    SCANNER("""
            INFO: The scanner will show information for the current location of the TARDIS Police Box, or, if a destination has been set, the next travel location.
            USAGE: Right-click.
            UPDATING: /tardis update scanner
            BLOCK: LEVER, STONE_BUTTON or WOOD_BUTTON""", "scanner"),
    UPDATEABLE_STABLE("""
            INFO: Updates the block that horses spawn on when entering the TARDIS.
            USAGE: Right-click the block that horses are to spawn on.
            UPDATING: /tardis update stable
            BLOCK: any""", "farming"),
    UPDATEABLE_STALL("""
            INFO: Updates the block that llamas spawn on when entering the TARDIS.
            USAGE: Right-click the block that llamas are to spawn on.
            UPDATING: /tardis update stall
            BLOCK: any""", "farming"),
    UPDATEABLE_ALLAY("""
            INFO: Updates the block that allays spawn on when entering the TARDIS.
            USAGE: Right-click the block that allays are to spawn on.
            UPDATING: /tardis update allay
            BLOCK: any""", "farming"),
    UPDATEABLE_BAMBOO("""
            INFO: Updates the block that pandas spawn on when entering the TARDIS.
            USAGE: Right-click the block that pandas are to spawn on.
            UPDATING: /tardis update bamboo
            BLOCK: any""", "farming"),
    UPDATEABLE_BIRDCAGE("""
            INFO: Updates the block that parrots spawn on when entering the TARDIS.
            USAGE: Right-click the block that parrots are to spawn on.
            UPDATING: /tardis update birdcage
            BLOCK: any""", "farming"),
    UPDATEABLE_FUEL("""
            INFO: Updates the chest that fuel items are dropped into in the Smelter room.
            USAGE: Right-click the chest that fuel items go in.
            UPDATING: /tardis update fuel
            BLOCK: any""", "rooms/smelter"),
    UPDATEABLE_HUTCH("""
            INFO: Updates the block that rabbits spawn on when entering the TARDIS.
            USAGE: Right-click the block that rabbits are to spawn on.
            UPDATING: /tardis update hutch
            BLOCK: any""", "farming"),
    UPDATEABLE_IGLOO("""
            INFO: Updates the block that polar bears spawn on when entering the TARDIS.
            USAGE: Right-click the block that polar bears are to spawn on.
            UPDATING: /tardis update igloo
            BLOCK: any""", "farming"),
    UPDATEABLE_IISTUBIL("""
            INFO: Updates the block that camels spawn on when entering the TARDIS.
            USAGE: Right-click the block that camels are to spawn on.
            UPDATING: /tardis update iistabul
            BLOCK: any""", "farming"),
    UPDATEABLE_LAVA("""
            INFO: Updates the block that striders spawn on when entering the TARDIS.
            USAGE: Right-click the block that striders are to spawn on.
            UPDATING: /tardis update lava
            BLOCK: any""", "farming"),
    UPDATEABLE_PEN("""
            INFO: Updates the block that sniffers spawn on when entering the TARDIS.
            USAGE: Right-click the block that sniffers are to spawn on.
            UPDATING: /tardis update pen
            BLOCK: any""", "farming"),
    UPDATEABLE_SMELT("""
            INFO: Updates the chest that smeltable items are dropped into in the Smelter room.
            USAGE: Right-click the chest that smeltable items go in.
            UPDATING: /tardis update smelt
            BLOCK: CHEST""", "rooms/smelter"),
    UPDATEABLE_VAULT("""
            INFO: Updates the drop chest that distributes items into the Vault room.
            USAGE: Right-click the chest to act as the drop chest.
            UPDATING: /tardis update vault
            BLOCK: CHEST, TRAPPED_CHEST""", "rooms/vault"),
    UPDATEABLE_VILLAGE("""
            INFO: Updates the block that villagers spawn on when entering the TARDIS.
            USAGE: Right-click the block that villagers are to spawn on.
            UPDATING: /tardis update village
            BLOCK: any""", "farming"),
    STORAGE("""
            The Disk Storage Container lets you store Storage Disks and Circuits.
            USAGE: Right-click.
            UPDATING: /tardis update storage
            BLOCK: NOTEBLOCK""", "advanced-console#storage-disks"),
    TERMINAL("""
            INFO: The Terminal is the GUI alternative to setting TARDIS coordinates.
            USAGE: Right-click.
            UPDATING: /tardis update terminal
            BLOCK: SIGN""", "destination-terminal"),
    TEMPORAL("""
            INFO: The Temporal Locator sets the time the Time Lord will be in when exiting the TARDIS.
            USAGE: Right-click. Select the time of day you want to be in.
            UPDATING: /tardis update temporal
            BLOCK: SIGN""", "time-travel"),
    WORLD_REPEATER("""
            INFO: The World Repater controls the environment type of the world you will travel to.
            USAGE: 1-tick: Select a location within the current world.
            USAGE: 2-tick: Select a location from a random (Normal) Overworld.
            USAGE: 3-tick: Select a location from The Nether worlds.
            USAGE: 4-tick: Select a location from The End worlds.
            UPDATING: /tardis update world-repeater
            BLOCK: REPEATER""", "time-travel"),
    X_REPEATER("""
            INFO: The X Repeater controls the X coordinate. The more ticks, the greater distance travelled on the X axis.
            USAGE: Right-click the repeater to set the ticks.
            UPDATING: /tardis update x-repeater
            BLOCK: REPEATER""", "time-travel"),
    Y_REPEATER("""
             INFO: The Y Repeater is a multiplier for distance traveled. The more ticks, the greater distance travelled.
            USAGE: Right-click the repeater to set the ticks.
            UPDATING: /tardis update y-repeater
            BLOCK: REPEATER""", "time-travel"),
    Z_REPEATER("""
            INFO: The Z Repeater controls the Z coordinate. The more ticks, the greater distance travelled on the Z axis.
            USAGE: Right-click the repeater to set the ticks.
            UPDATING: /tardis update z-repeater
            BLOCK: REPEATER""", "time-travel"),
    // Dalekanium
    DALEKANIUM_INFO("Dalekanium can be found on planet Karn in crashed Dalek spaceships. Items crafted of Dalekanium fall between Diamond and Netherite tier equivalents.", "dalekanium"),
    DALEKANIUM_AXE_INFO("An axe made of Dalekanium - used to quickly break wood and plant blocks, and use as a melee weapon.", "dalekanium"),
    DALEKANIUM_PICKAXE_INFO("A pickaxe made of Dalekanium - used to mine most types of stone, ores, and blocks crafted from stone.", "dalekanium"),
    DALEKANIUM_HOE_INFO("A hoe made of Dalekanium - used to till dirt-related blocks into farmland, and to break leaves and other blocks faster.", "dalekanium"),
    DALEKANIUM_SHOVEL_INFO("A shovel made of Dalekanium - used to quickly break sand, gravel, and dirt-related blocks, as well as make dirt paths.", "dalekanium"),
    DALEKANIUM_SWORD_INFO("A sword made of Dalekanium - used to deal damage and can break blocks such as cobwebs, leaves, and bamboo more quickly.", "dalekanium"),
    DALEKANIUM_SPEAR_INFO("A spear made of Dalekanium - a melee weapon with a longer attack range than other weapons.", "dalekanium"),
    DALEKANIUM_HELMET_INFO("A helmet made of Dalekanium - a piece of armor worn on the head of the player.", "dalekanium"),
    DALEKANIUM_CHESTPLATE_INFO("A chestplate made of Dalekanium - a piece of armor worn on the torso of the player.", "dalekanium"),
    DALEKANIUM_LEGGINGS_INFO("Leggings made of Dalekanium - a piece of armor worn on the legs of the player.", "dalekanium"),
    DALEKANIUM_BOOTS_INFO("Boots made of Dalekanium - a piece of armor worn on the feet of the player.", "dalekanium"),
    HAZANDRA_INFO("Hazandra is an 'intuitive' gemstone that can draw energy from the nearest star to fulfil the desires of its owner. It is used in the crafting of a Transmat Circuit.", "recipes/misc/hazandra"),
    TRANSMAT_CIRCUIT_INFO("The Transmat Ciruit is used to activate the Emergency Transmat Portal.", "recipes/item-circuits/transmat-circuit"),
    EMERGENCY_TRANSMAT_PORTAL("The Emergency Transmat Portal, when activated by a Transmat Circuit, allows a time lord to enter the TARDIS in an emergency (such as it being hidden and powered down).", "recipes/item-circuits/transmat-circuit"),
    ANGEL_OF_LIBERTY("A giant Weeping Angel. She's big, and she's dangerous!", "modules/weeping-angels#angel-of-liberty"),
    CLAWRANTULAR("Clawrantular are an arachnid-like species which were enslaved at some point by the Daleks. They are found on planet Karn.", "modules/weeping-angels#clawrantular"),
    CLOCKWORK_DROID("Clockwork Droids are ticking automatons. Tick tock.", "modules/weeping-angels#clockwork-droids"),
    CYBERMAN("Cybermen will upgrade villagers and players when they have killed them (a new Cyberman) spawns in their place.", "modules/weeping-angels#cybermen"),
    CYBERSHADE("Cybershades are a beast-like variant of Cybermen.", "modules/weeping-angels#cybershade"),
    DALEK("Daleks come in different colours, but mostly spawn in their typical bronze colour. Exterminate!", "modules/weeping-angels#daleks"),
    DALEK_SEC("Dalek Sec just looks fabulous! He's passive unless you annoy him.", "modules/weeping-angels#dalek-sec"),
    DAVROS("Davros doesn't do much yet, but probably best not to get in his way.", "modules/weeping-angels#davros"),
    EMPTY_CHILD("If you are killed by an Empty Child you get a gas mask applied to your head when you respawn that you can't remove for 30 seconds.", "modules/weeping-angels#empty-children"),
    HATH("Hath don't do much yet, but they look pretty cool.", "modules/weeping-angels#hath"),
    HEADLESS_MONK("Headless Monks fire energy blasts from their hands as well as channelling that energy into their swords.", "modules/weeping-angels#headless-monk"),
    HEAVENLY_HOST("Heavenly Hosts are service robots with murder on their minds.", "modules/weeping-angels#heavenly-hosts"),
    ICE_WARRIOR("Ice Warriors are really angry.", "modules/weeping-angels#ice-warriors"),
    JUDOON("Judoon are the police force of the Whoniverse. Left-click a Judoon to claim it as your own.", "modules/weeping-angels#judoon"),
    K9_INFO("You can either craft a K-9 or tame a wolf to get a K-9! Clicking a K-9 will toggle whether he will follow you or stay put.", "modules/weeping-angels#k-9"),
    MIRE("The Mire will distill you down to your essential nectar.", "modules/weeping-angels#mire"),
    NIMON("The Nimon are a parasitic species.", "modules/weeping-angels#nimon"),
    OMEGA("Omega, the first of the Time Lords, was lost to the anti-matter universe.", "modules/weeping-angels#omega"),
    OOD("Ood spawn randomly around villagers. Left-click an Ood to claim it as your own.", "modules/weeping-angels#ood"),
    OSSIFIED_TIME_ZOMBIE("Ossified Time Zombies appear if you die in the Eye of Harmony room.", "modules/weeping-angels#ossified-time-zombies"),
    RACNOSS("Racnoss spawn randomly in the Nether.", "modules/weeping-angels#racnoss"),
    SATURNYNIAN("Saturnynians are the true form of the Vampires of Venice, and sometimes spawn in their place.", "modules/weeping-angels#saturnynians"),
    SCARECROW("Scarecrows are the animated henchmen of the Family of Blood.", "modules/weeping-angels#scarecrows"),
    SEA_DEVIL("Found in the sea and on land, best if they don't find you!", "modules/weeping-angels#sea-devils"),
    SILENT("Silent spawn anywhere. Beware their deadly energy discharges!", "modules/weeping-angels#silent"),
    SILURIAN("Only spawn underground in caves. Watch out for their Silurian guns!", "modules/weeping-angels#silurians"),
    SLITHEEN("A nasty flatulent surprise, best avoided if you want to survive.", "modules/weeping-angels#slitheen"),
    SMILER("Keep Smilers smiling - you don't want to see their angry face!", "modules/weeping-angels#smilers"),
    SONTARAN("Sontarans will try to kill you (as any good Sontaran should). If you manage to right-click a Sontaran with a Weakness Potion before he kills you, he will transform into Strax.", "modules/weeping-angels#sontarans"),
    STRAX("If you right-click Strax he'll talk to you, and if you right-click him with an empty bucket, you'll be able to milk him.", "modules/weeping-angels#strax"),
    SUTEKH("Sutekh brings the certainty of death.", "modules/weeping-angels#sutekh"),
    SYCORAX("Sycorax are snarling space gangsters who smell like herrings.", "modules/weeping-angels#sycorax"),
    THE_BEAST("The Beast is a horned terror.", "modules/weeping-angels#the-beast"),
    TOCLAFANE("Toclafane fly around passively until you hit them, then watch out as they get angry with you.", "modules/weeping-angels#toclafane"),
    VAMPIRE_OF_VENICE("Vampires of Venice are Saturnynians who fled from a crack in time.", "modules/weeping-angels#vampires-of-venice"),
    VASHTA_NERADA("Vashta Nerada have a random chance of spawning when a bookshelf is broken.", "modules/weeping-angels#vashta-nerada"),
    WEEPING_ANGEL("Weeping Angels can only be killed with the configured weapon - by default a DIAMOND_PICKAXE. You can freeze them in place by looking at them and quickly pressing the sneak key.", "modules/weeping-angels#weeping-angels-1"),
    ZYGON("Zygons don't do much yet (except try to kill you), but they look pretty cool.", "modules/weeping-angels#zygons"),
    // additional entries
    TELEPATHIC_CIRCUIT_INFO("The Telepathic Circuit lets you travel to caves, structures and biomes using the TARDIS Telepathic GUI.", "recipes/console-circuits/tardis-telepathic-circuit"),
    UPDATEABLE_HAPPY("""
            INFO: Updates the block that Happy Ghasts spawn on when entering the TARDIS.
            USAGE: Right-click the block that Happy Ghasts are to spawn on.
            UPDATING: /tardis update happy
            BLOCK: any""", "farming"),
    UPDATEABLE_SULPHUR("""
            INFO: Updates the block that sulphur cubes spawn on when entering the TARDIS.
            USAGE: Right-click the block that sulphur cubes are to spawn on.
            UPDATING: /tardis update sulphur
            BLOCK: any""", "farming"),
    UPDATEABLE_NAUTILUS("""
            INFO: Updates the location that nautilus spawn on when entering the TARDIS.
            USAGE: Right-click the button.
            UPDATING: /tardis update nautilus
            BLOCK: POLISHED_BLACKSTONE_BUTTON""", "rooms/gallery#nautilus"),
    THROTTLE("""
            INFO: The Space Time Throttle controls how fast the TARDIS materialises.
            USAGE: Right-click to change the speed.
            UPDATING: /tardis update throttle
            BLOCK: REPEATER""", "throttle"),
    TELEPATHIC("""
            INFO: The Telepathic Circuit control opens a GUI to find a cave, structure or biome to travel to.
            USAGE: Right-click.
            UPDATING: /tardis update telepathic
            BLOCK: DAYLIGHT_DETECTOR""", "console#panel-6"),
    BACK("""
            INFO: Sets the destination to the last place you travelled to.
            USAGE: Right-click.
            UPDATING: /tardis update back
            BLOCK: LEVER, BUTTON, PRESSURE_PLATE, WALL_SIGN or COMPARATOR""", "console#panel-6"),
    BELL("""
            INFO: Rings the Cloister Bell.
            USAGE: Right-click.
            UPDATING: /tardis update bell
            BLOCK: LEVER, BUTTON, PRESSURE_PLATE, WALL_SIGN or COMPARATOR""", "update-blocks"),
    FLIGHT("""
            INFO: Selects the TARDIS flight mode.
            USAGE: Right-click.
            UPDATING: /tardis update flight
            BLOCK: LEVER, BUTTON, PRESSURE_PLATE, WALL_SIGN or COMPARATOR""", "flight-modes"),
    FORCEFIELD("""
            INFO: Toggles the TARDIS force field.
            USAGE: Right-click.
            UPDATING: /tardis update forcefield
            BLOCK: LEVER, BUTTON, PRESSURE_PLATE, WALL_SIGN or COMPARATOR""", "update-blocks"),
    SIEGE("""
            INFO: Toggles Siege Mode.
            USAGE: Right-click.
            UPDATING: /tardis update siege
            BLOCK: LEVER, BUTTON, PRESSURE_PLATE, WALL_SIGN or COMPARATOR""", "siege-mode"),
    WEATHER("""
            INFO: Opens a GUI to give controls for the weather.
            USAGE: Right-click.
            UPDATING: /tardis update weather
            BLOCK: LEVER, BUTTON, PRESSURE_PLATE, WALL_SIGN or COMPARATOR""", "update-blocks"),
    UPDATEABLE_ZERO("""
            INFO: Transmats you to the Zero Room.
            USAGE: Right-click.
            UPDATING: /tardis update zero
            BLOCK: LEVER, BUTTON, PRESSURE_PLATE, WALL_SIGN or COMPARATOR""", "rooms/zero"),
    BEACON("""
            INFO: Updates the position of the TARDIS beacon.
            UPDATING: /tardis update beacon
            BLOCK: any""", "update-blocks"),
    DISPENSER("""
            INFO: Updates the Custard Cream Dispenser.
            USAGE: Right-click to get a Custard Cream.
            UPDATING: /tardis update dispenser
            BLOCK: DISPENSER""", "food#custard-creams"),
    GENERATOR("""
            INFO: The Sonic Generator configures and produces new Sonic Screwdrivers.
            USAGE: Right-click.
            UPDATING: /tardis update generator
            BLOCK: FLOWER_POT""", "sonic-generator"),
    DIRECTION("""
            INFO: Changes the direction the TARDIS exterior faces.
            USAGE: Right-click the item frame.
            UPDATING: /tardis update direction
            BLOCK: ITEM_FRAME""", "console#panel-4"),
    FRAME("""
            INFO: Updates the Chameleon item frame.
            USAGE: Right-click.
            UPDATING: /tardis update frame
            BLOCK: ITEM_FRAME""", "update-blocks"),
    MAP("""
            INFO: Displays a map of the TARDIS's exterior location in an item frame.
            USAGE: Right-click.
            UPDATING: /tardis update map
            BLOCK: ITEM_FRAME""", "update-blocks"),
    TIME_ROTOR("""
            INFO: Updates the item frame that holds the Time Rotor.
            UPDATING: /tardis update rotor
            BLOCK: ITEM_FRAME""", "time-rotor"),
    WASHING_MACHINE("""
            INFO: Updates the washing machine in the Laundry room.
            USAGE: Right-click.
            UPDATING: /tardis update washing-machine
            BLOCK: QUARTZ_BLOCK""", "rooms/laundry"),
    UNSORTED("""
            INFO: Updates the chest for unsorted items in the Vault room.
            USAGE: Right-click.
            UPDATING: /tardis update unsorted
            BLOCK: any COPPER_CHEST""", "update-blocks"),

    SCHEMATIC_WAND_INFO("The Schematic Wand is used to select the corners of TARDIS schematic areas.", "schematics"),
    PAPER_BAG_INFO("A Paper Bag is used to store your Jelly Babies.", "food#paper-bag"),
    BLASTER_BATTERY_INFO("The Blaster Battery powers the Sonic Blaster.", "recipes/misc/blaster-battery"),
    CUSTARD_CREAM_DISPENSER("The Custard Cream Dispenser makes it easier to get your custard cream fix from the TARDIS console.", "food#custard-creams"),
    TARDIS_CONSOLE_INFO("The TARDIS Console is an all-in-one modelled console with the TARDIS controls built in.", "console"),

    TIME_ROTOR_EARLY_INFO("An Old Who style time rotor.", "time-rotor"),
    TIME_ROTOR_TENTH_INFO("The Ninth and Tenth Doctors' time rotor.", "time-rotor"),
    TIME_ROTOR_ELEVENTH_INFO("The Eleventh Doctor's time rotor.", "time-rotor"),
    TIME_ROTOR_TWELFTH_INFO("The Twelfth Doctor's time rotor.", "time-rotor"),
    TIME_ROTOR_DELTA_INFO("The Nether Delta console time rotor.", "time-rotor"),
    TIME_ROTOR_ENGINE_INFO("The Mechanical console time rotor.", "time-rotor"),
    TIME_ROTOR_HOSPITAL_INFO("The St John's Hospital console time rotor.", "time-rotor"),
    TIME_ENGINE_INFO("The Mechanical console time engine.", "time-rotor"),

    SIEGE_CUBE_INFO("The Siege Cube is a small cube with Gallifreyan symbols on its sides - the TARDIS exterior turns into a Siege Cube when Siege Mode is engaged.", "siege-mode"),
    SIEGE_CUBE_RECIPE("The Siege Cube cannot be crafted, turn on Siege Mode to turn the TARDIS exterior into a cube that can be broken and carried in your inventory.", "siege-mode"),
    THE_MOMENT_INFO("The Moment is the most powerful and dangerous weapon in all of creation.", "tardis-items#custom-blocks"),
    GROW_INFO("The Grow block is the animated processor for TARDIS seed blocks.", "item_displays"),
    HEXAGON_INFO("A hexagonal interior block from the Ninth and Tenth Doctors' TARDIS.", "item_displays"),
    ROUNDEL_INFO("A roundel block from the War Doctor's TARDIS.", "item_displays"),
    ROUNDEL_OFFSET_INFO("An offset roundel block from the War Doctor's TARDIS.", "item_displays"),
    COG_INFO("An interior block from the Thirteenth Doctor's TARDIS.", "item_displays"),
    BLUE_BOX_INFO("A blue police box block.", "item_displays"),
    LIGHT_CLASSIC_INFO("A classic roundel light.", "item_displays#lights"),
    LIGHT_CLASSIC_OFFSET_INFO("A classic offset roundel light.", "item_displays#lights"),
    LIGHT_TENTH_INFO("A hexagonal TARDIS light.", "item_displays#lights"),
    LIGHT_ELEVENTH_INFO("The Eleventh Doctor's TARDIS light.", "item_displays#lights"),
    LIGHT_TWELFTH_INFO("The Twelfth Doctor's TARDIS light.", "item_displays#lights"),
    LIGHT_THIRTEENTH_INFO("The Thirteenth Doctor's TARDIS light.", "item_displays#lights");

    private final String desc;
    private final String url;

    TARDISDescription(String desc, String url) {
        this.desc = desc;
        this.url = url;
    }

    /**
     * Gets the text of this TARDISDescription
     *
     * @return name of this TARDISDescription
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Gets the documentation web page for this TARDISDescription
     *
     * @return the URL of the matching page on tardis.pages.dev
     */
    public String getUrl() {
        return url;
    }
}
