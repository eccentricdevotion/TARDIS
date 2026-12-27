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

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.info.InfoIcon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

class DialogInfoFactory extends AbstractInfoFactory {

    DialogInfoFactory(TARDIS plugin, Player player) {
        super(plugin, player);
    }

    @Override
    protected void send(MenuPage page) {
        List<DialogBody> body = new ArrayList<>();
        addIcon(body, page.icon());
        if (page.text() != null) {
            body.add(DialogBody.plainMessage(Component.text(page.text()), 150));
        }
        List<ActionButton> actions = page.buttons().stream()
                .map(b -> button(b.label(), b.tooltip(), b.action()))
                .toList();
        ActionButton exit = page.back() == null ? button("Done", null, null) : button("Back", null, page.back());
        open(page.title(), body, DialogType.multiAction(actions, exit, page.columns()));
    }

    @Override
    protected void send(ArticlePage page) {
        List<DialogBody> body = new ArrayList<>();
        addIcon(body, page.icon());
        body.add(DialogBody.plainMessage(Component.text(page.description()), 200));
        page.facts().forEach((label, value) -> body.add(DialogBody.plainMessage(
                Component.text(label + ": ", NamedTextColor.GOLD).append(Component.text(value, NamedTextColor.WHITE)), 200)));
        if (page.url() != null) {
            Component link = Component.text("TARDIS Wiki", NamedTextColor.AQUA, TextDecoration.UNDERLINED)
                    .clickEvent(ClickEvent.openUrl(page.url()))
                    .hoverEvent(HoverEvent.showText(Component.text("Open link in browser")));
            body.add(DialogBody.plainMessage(Component.text("View on the ").append(link), 200));
        }
        open(page.title(), body, DialogType.confirmation(button("Back", null, page.back()), button("Done", null, null)));
    }

    private void addIcon(List<DialogBody> body, InfoIcon icon) {
        if (icon == null) {
            return;
        }
        ItemStack stack = ItemStack.of(icon.item());
        stack.setData(DataComponentTypes.ITEM_MODEL, icon.model());
        stack.setData(DataComponentTypes.CUSTOM_NAME, Component.text(icon.name()));
        body.add(DialogBody.item(stack, null, false, false, 16, 16));
    }

    private ActionButton button(String label, String tooltip, Runnable onClick) {
        DialogAction action = onClick == null ? null : DialogAction.customClick(
                (response, audience) -> onClick.run(),
                ClickCallback.Options.builder().build()
        );
        return ActionButton.create(Component.text(label), tooltip == null ? null : Component.text(tooltip), 150, action);
    }

    private void open(String title, List<DialogBody> body, DialogType type) {
        DialogBase base = DialogBase.create(Component.text(title), null, true, true, DialogBase.DialogAfterAction.CLOSE, body, List.of());
        player.showDialog(Dialog.create(builder -> builder.empty().base(base).type(type)));
    }
}
