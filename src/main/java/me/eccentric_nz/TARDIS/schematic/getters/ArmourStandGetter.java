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
package me.eccentric_nz.TARDIS.schematic.getters;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.papermc.paper.datacomponent.DataComponentTypes;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.CompletableFuture;

public class ArmourStandGetter {

    public static JsonObject getJson(ArmorStand stand, int minx, int miny, int minz) {
        Location location = stand.getLocation();
        JsonObject object = new JsonObject();
        JsonObject loc = new JsonObject();
        loc.addProperty("x", location.getX() - minx);
        loc.addProperty("y", location.getY() - miny);
        loc.addProperty("z", location.getZ() - minz);
        object.add("rel_location", loc);
        object.addProperty("facing", stand.getFacing().toString());
        object.addProperty("invisible", stand.isVisible());
        object.addProperty("gravity", stand.hasGravity());
        object.addProperty("body_yaw", stand.getBodyYaw());
        object.addProperty("yaw", stand.getYaw());
        // add rotations - x,y,z degrees Rotations.ofDegrees(x,y,z)
        JsonArray rotations = new JsonArray();
        JsonArray headRotations = new JsonArray();
        headRotations.add(stand.getHeadRotations().x());
        headRotations.add(stand.getHeadRotations().y());
        headRotations.add(stand.getHeadRotations().z());
        rotations.add(headRotations);
        JsonArray bodyRotations = new JsonArray();
        bodyRotations.add(stand.getBodyRotations().x());
        bodyRotations.add(stand.getBodyRotations().y());
        bodyRotations.add(stand.getBodyRotations().z());
        rotations.add(bodyRotations);
        JsonArray leftArmRotations = new JsonArray();
        leftArmRotations.add(stand.getLeftArmRotations().x());
        leftArmRotations.add(stand.getLeftArmRotations().y());
        leftArmRotations.add(stand.getLeftArmRotations().z());
        rotations.add(leftArmRotations);
        JsonArray rightArmRotations = new JsonArray();
        rightArmRotations.add(stand.getRightArmRotations().x());
        rightArmRotations.add(stand.getRightArmRotations().y());
        rightArmRotations.add(stand.getRightArmRotations().z());
        rotations.add(rightArmRotations);
        JsonArray leftLegRotations = new JsonArray();
        leftLegRotations.add(stand.getLeftLegRotations().x());
        leftLegRotations.add(stand.getLeftLegRotations().y());
        leftLegRotations.add(stand.getLeftLegRotations().z());
        rotations.add(leftLegRotations);
        JsonArray rightLegRotations = new JsonArray();
        rightLegRotations.add(stand.getRightLegRotations().x());
        rightLegRotations.add(stand.getRightLegRotations().y());
        rightLegRotations.add(stand.getRightLegRotations().z());
        rotations.add(rightLegRotations);
        object.add("rotations", rotations);
        // get helmet
        EntityEquipment equipment = stand.getEquipment();
        ItemStack helmet = equipment.getHelmet();
        if (!helmet.isEmpty()) {
            JsonObject head = new JsonObject();
            if (ComponentUtils.isModelled(helmet)) {
                head.addProperty("model", helmet.getData(DataComponentTypes.ITEM_MODEL).asString());
            }
            if (helmet.hasData(DataComponentTypes.PROFILE)) {
                CompletableFuture<PlayerProfile> future = helmet.getData(DataComponentTypes.PROFILE).resolve();
                future.thenAccept(playerProfile -> {
                    playerProfile.getProperties().stream().findFirst().ifPresent(property -> head.addProperty("skull", property.getValue()));
                });
            }
            head.addProperty("material", helmet.getType().toString());
            object.add("head", head);
        }
        // get chestplate
        ItemStack chestplate = equipment.getChestplate();
        if (!chestplate.isEmpty()) {
            object.add("chest", ItemStackGetter.getJson(chestplate));
        }
        // get leggings
        ItemStack leggings = equipment.getLeggings();
        if (leggings != null) {
            object.add("leggings", ItemStackGetter.getJson(leggings));
        }
        // get boots
        ItemStack boots = equipment.getBoots();
        if (boots != null) {
            object.add("boots", ItemStackGetter.getJson(boots));
        }
        // get main hand
        ItemStack mainhand = equipment.getItemInMainHand();
        object.add("mainhand", ItemStackGetter.getJson(mainhand));
        // get off hand
        ItemStack offhand = equipment.getItemInOffHand();
        object.add("offhand", ItemStackGetter.getJson(offhand));
        return object;
    }
}
