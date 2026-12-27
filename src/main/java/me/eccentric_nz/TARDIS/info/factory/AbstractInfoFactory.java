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
import me.eccentric_nz.TARDIS.custommodels.keys.ChameleonVariant;
import me.eccentric_nz.TARDIS.info.*;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

/**
 * Decides what goes on each page. Subclasses only decide how a page looks.
 */
abstract class AbstractInfoFactory implements InfoFactory {

    private static final String WIKI = "https://tardis.pages.dev/";
    // these end in _RECIPE, but show an article rather than a workbench recipe
    private static final Set<TARDISInfoMenu> RECIPE_ARTICLES = EnumSet.of(
            TARDISInfoMenu.SIEGE_CUBE_RECIPE,
            TARDISInfoMenu.RUST_BUCKET_RECIPE,
            TARDISInfoMenu.ACID_BUCKET_RECIPE
    );

    protected final TARDIS plugin;
    protected final Player player;

    AbstractInfoFactory(TARDIS plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    private static List<TARDISInfoMenu> childrenOf(TARDISInfoMenu parent) {
        return Arrays.stream(TARDISInfoMenu.values()).filter(e -> e != parent && e.getParent().equals(parent.name())).toList();
    }

    protected abstract void send(MenuPage page);

    protected abstract void send(ArticlePage page);

    @Override
    public void showCategories() {
        List<MenuPage.Button> buttons = new ArrayList<>();
        for (TISCategory category : TISCategory.values()) {
            buttons.add(new MenuPage.Button(category.getName(), category.getLore().replace("~", "\n"), () -> showSection(category)));
        }
        InfoIcon icon = new InfoIcon(Material.BLUE_DYE, "TARDIS", ChameleonVariant.BLUE_CLOSED.getKey());
        send(new MenuPage("TARDIS Information System", "Choose a category below:", icon, buttons, 2, null));
    }

    @Override
    public void showSection(TISCategory category) {
        List<TARDISInfoMenu> entries = Arrays.stream(TARDISInfoMenu.values()).filter(category::contains).toList();
        send(new MenuPage(category.getName(), category.getLore().replace("~", "\n"), null, buttons(entries), 2, this::showCategories));
    }

    @Override
    public void show(TARDISInfoMenu entry) {
        List<TARDISInfoMenu> children = childrenOf(entry);
        if (!children.isEmpty()) {
            send(new MenuPage(entry.getCrumbs(), null, null, buttons(children), 1, back(entry)));
        } else if (entry.name().endsWith("_RECIPE") && !RECIPE_ARTICLES.contains(entry)) {
            new TISRecipe(plugin).show(player, entry);
        } else {
            showArticle(entry);
        }
    }

    private void showArticle(TARDISInfoMenu entry) {
        String text = "There is no information for this entry yet.";
        String url = null;
        try {
            TARDISDescription description = TARDISDescription.valueOf(entry.name());
            text = description.getDesc();
            url = WIKI + description.getUrl();
        } catch (IllegalArgumentException e) {
            plugin.debug("No TARDISDescription for " + entry);
        }
        Map<String, String> facts = new LinkedHashMap<>();
        if (entry.isRoom()) {
            String path = "rooms." + entry.name() + ".";
            facts.put("Seed Block", plugin.getRoomsConfig().getString(path + "seed", "Unknown"));
            facts.put("Offset", plugin.getRoomsConfig().getString(path + "offset", "Unknown"));
            facts.put("Cost", plugin.getRoomsConfig().getString(path + "cost", "Unknown"));
            facts.put("Enabled", plugin.getRoomsConfig().getString(path + "enabled", "Unknown"));
        }
        String title = TARDISStringUtils.capitalise(entry.name().replace("_INFO", ""));
        send(new ArticlePage(title, ItemLookup.ITEMS.get(entry), text, facts, url, back(entry)));
    }

    private List<MenuPage.Button> buttons(List<TARDISInfoMenu> entries) {
        return entries.stream().map(e -> new MenuPage.Button(TARDISStringUtils.capitalise(e.name()), null, () -> show(e))).toList();
    }

    /**
     * One level up: to the category list if the entry is listed there, otherwise to the parent entry.
     */
    private Runnable back(TARDISInfoMenu entry) {
        for (TISCategory category : TISCategory.values()) {
            if (category.contains(entry)) {
                return () -> showSection(category);
            }
        }
        if (entry.getParent().isEmpty() || entry.getParent().equals(entry.name())) {
            return this::showCategories;
        }
        return () -> show(TARDISInfoMenu.valueOf(entry.getParent()));
    }
}
