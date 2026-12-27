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

import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;

import java.util.function.Predicate;

public enum TISCategory {

    CONSOLE_BLOCKS("Functional blocks found~in the TARDIS console", true, TARDISInfoMenu::isConsoleBlock),
    UPDATEABLE_BLOCKS("Updateable blocks for~room spawns", true, TARDISInfoMenu::isUpdateable),
    COMPONENTS("TARDIS circuits needed for~TARDIS features and crafting", TARDISInfoMenu::isComponent),
    ITEMS("Things you can use~with your TARDIS", TARDISInfoMenu::isItem),
    SONIC_UPGRADES("Upgrades for your~Sonic Screwdriver", TARDISInfoMenu::isSonicUpgrade),
    SONIC_COMPONENTS("Circuits to extend the~Sonic Screwdriver's functions", TARDISInfoMenu::isSonicComponent),
    DISKS("Save locations, biomes,~players and areas~for time travel", TARDISInfoMenu::isDisk),
    CONSOLES("All the TARDIS~desktop themes", true, TARDISInfoMenu::isConsole),
    ROOMS("All the TARDIS rooms", true, TARDISInfoMenu::isRoom),
    FOOD("The Doctor's~favourite foods", TARDISInfoMenu::isFood),
    ACCESSORIES("Functional and~cosmetic items", TARDISInfoMenu::isAccessory),
    TIME_TRAVEL("How to fly~the TARDIS", true, TARDISInfoMenu::isTimeTravel),
    PLANETS("Visit planets from~the Whoniverse", TARDISInfoMenu::isPlanet),
    DALEKANIUM("Dalekanium tools,~weapons and armour", TARDISInfoMenu::isDalekanium),
    REGENERATION("Time Lord~regeneration", TARDISInfoMenu::isRegeneration),
    BLOCKS("Custom~TARDIS blocks", TARDISInfoMenu::isBlock),
    TIME_ROTORS("Time Rotors", TARDISInfoMenu::isTimeRotor),
    MONSTERS("Monsters from~the Whoniverse", TARDISInfoMenu::isMonster);

    private final String name;
    private final String lore;
    private final boolean firstLevel;
    private final Predicate<TARDISInfoMenu> members;

    TISCategory(String lore, Predicate<TARDISInfoMenu> members) {
        this(lore, false, members);
    }

    TISCategory(String lore, boolean firstLevel, Predicate<TARDISInfoMenu> members) {
        this.name = TARDISStringUtils.capitalise(toString());
        this.lore = lore;
        this.firstLevel = firstLevel;
        this.members = members;
    }

    public boolean contains(TARDISInfoMenu entry) {
        return members.test(entry);
    }

    public String getName() {
        return name;
    }

    public String getLore() {
        return lore;
    }

    public boolean isFirstLevel() {
        return firstLevel;
    }
}
