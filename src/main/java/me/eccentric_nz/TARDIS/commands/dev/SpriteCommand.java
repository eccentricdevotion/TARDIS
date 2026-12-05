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
package me.eccentric_nz.TARDIS.commands.dev;

import me.eccentric_nz.TARDIS.TARDIS;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.SpriteObjectContents;
import org.bukkit.entity.Player;

public class SpriteCommand {

    public void send(Player player, boolean b) {
        // create the sprite
        SpriteObjectContents contents;
        if (b) {
            contents = ObjectContents.sprite(
                    Key.key("minecraft:items"),
                    Key.key("minecraft:item/lapis_lazuli")
            );
        } else {
            contents = ObjectContents.sprite(
                    Key.key("tardis:tardis"),
                    Key.key("tardis:gui/icons/tardis")
            );
        }
        // use the component
        Component star = Component.object(contents).append(Component.text(" TARDIS", NamedTextColor.BLUE));
        player.sendMessage(star);
        String atlasKey = contents.atlas().asString();
        String spriteKey = contents.sprite().asString();
        TARDIS.plugin.getMessenger().message(player, atlasKey);
        TARDIS.plugin.getMessenger().message(player, spriteKey);
    }
}
