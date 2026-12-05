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
package me.eccentric_nz.TARDIS.planets.dalekanium;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Base64;

/**
 * Dark star alloy is a material that goes "through armour plating like a knife through people."
 * On Gallifrey, the Doctor gave the Master a brooch made out of dark star alloy. Missy used the brooch to pierce
 * a Dalek's casing, allowing the Daleks left on Skaro to rot and liquefy, to pass through the armour and kill the
 * creature within.
 *
 * @author eccentric_nz
 */
public class DarkStarAlloy {

    private static final String SERIALIZED = "H4sIAAAAAAAA/22PO04DQRBEazGGZQksfhGJA07hDOQDICE5HTUzjbe180EzPXxOw1WZJQHJdNBJVb2uHoAFzrektONcJEXg6qvHkThcB4lsM73ohu2YTBkpuwWWNtWoALoBg03hNUWOWjrc/fFHO1LU0ASz99J2euOcxXEL3fz6bC2agokUuMOJKHmx6HGs/KFYbSlP6yelvL73Pn3282mfMpbvoyhjwO0BKSTH3rj2zhlOi2aJ+9LPXQ9o+K/IHBxw+VifW5GHOk2iO/KVG+OiJZ2UjSPPE0WpASvXkKY0wdAPss03SpqcZVABAAA=";
    public static ItemStack DARK_STAR_ALLOY = ItemStack.deserializeBytes(Base64.getDecoder().decode(SERIALIZED));

    public ItemStack getDarkStarAlloy() {
        ItemStack DARK_STAR_ALLOY = ItemStack.of(Material.ECHO_SHARD);
        DARK_STAR_ALLOY.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dark Star Alloy"));
        DARK_STAR_ALLOY.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dark Star Alloy")
                .build());
        DARK_STAR_ALLOY.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        DARK_STAR_ALLOY.editPersistentDataContainer(pdc ->
                pdc.set(TARDIS.plugin.getDalekaniumKey(), PersistentDataType.STRING, "dark_star_alloy")
        );
        return DARK_STAR_ALLOY;
    }

    public String serialise(ItemStack is) {
        return Base64.getEncoder().encodeToString(is.serializeAsBytes());
    }
}
