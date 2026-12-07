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
package me.eccentric_nz.TARDIS.schematic.setters;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.skins.MannequinSkins;
import me.eccentric_nz.TARDIS.skins.Skin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mannequin;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

public class MannequinSetter {

    public static void setMannequins(JsonArray mannequins, World world, int x, int y, int z) {
        for (int i = 0; i < mannequins.size(); i++) {
            JsonObject mannequin = mannequins.get(i).getAsJsonObject();
            JsonObject rel = mannequin.get("rel_location").getAsJsonObject();
            int mx = rel.get("x").getAsInt();
            int my = rel.get("y").getAsInt();
            int mz = rel.get("z").getAsInt();
            Location ml = new Location(world, x + mx + 0.5d, y + my, z + mz + 0.5d);
            Mannequin m = (Mannequin) world.spawnEntity(ml, EntityType.MANNEQUIN);
            m.setRotation(mannequin.get("rotation").getAsFloat(), 0);
            m.setBodyYaw(mannequin.get("yaw").getAsFloat());
            String which = mannequin.get("type").getAsString();
            m.getPersistentDataContainer().set(TARDIS.plugin.getHeadBlockKey(), PersistentDataType.STRING, which);
            Skin skin = MannequinSkins.getByName.getOrDefault(which, MannequinSkins.ROMAN);
            m.setProfile(ResolvableProfile.resolvableProfile().name("").uuid(UUID.randomUUID()).addProperty(new ProfileProperty("textures", skin.value(), skin.signature())).build());
            m.setSilent(true);
            m.setAI(false);
            m.setImmovable(true);
            m.setPersistent(true);
            if (mannequin.has("hand")) {
                m.setMainHand(mannequin.get("hand").getAsString().equals("left") ? MainHand.LEFT : MainHand.RIGHT);
                m.getEquipment().setItemInMainHand(ItemStack.of(mannequin.get("item").getAsString().equals("IRON_SWORD") ? Material.IRON_SWORD : Material.IRON_SPEAR));
            }
        }
    }
}
