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
package me.eccentric_nz.TARDIS.info.factory;

import me.eccentric_nz.TARDIS.TARDIS;
import org.bukkit.entity.Player;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.ArrayList;
import java.util.List;

class FormInfoFactory extends AbstractInfoFactory {

    FormInfoFactory(TARDIS plugin, Player player) {
        super(plugin, player);
    }

    @Override
    protected void send(MenuPage page) {
        List<MenuPage.Button> buttons = new ArrayList<>(page.buttons());
        if (page.back() != null) {
            buttons.add(new MenuPage.Button("Back", null, page.back()));
        }
        open(page.title(), page.text() == null ? "" : page.text(), buttons);
    }

    @Override
    protected void send(ArticlePage page) {
        StringBuilder content = new StringBuilder(page.description());
        page.facts().forEach((label, value) -> content.append("\n§6").append(label).append(": §r").append(value));
        // forms can't open links, so show the address
        if (page.url() != null) {
            content.append("\n\nVisit: ").append(page.url());
        }
        open(page.title(), content.toString(), List.of(new MenuPage.Button("Back", null, page.back())));
    }

    private void open(String title, String content, List<MenuPage.Button> buttons) {
        SimpleForm.Builder form = SimpleForm.builder().title(title).content(content);
        buttons.forEach(b -> form.button(b.label()));
        // the response arrives off the main thread
        form.validResultHandler(response -> plugin.getServer().getScheduler()
                .runTask(plugin, buttons.get(response.clickedButtonId()).action()));
        FloodgateApi.getInstance().sendForm(player.getUniqueId(), form.build());
    }
}
