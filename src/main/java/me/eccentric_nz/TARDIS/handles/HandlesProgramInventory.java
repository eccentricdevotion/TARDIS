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
package me.eccentric_nz.TARDIS.handles;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.database.resultset.ResultSetProgram;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * @author eccentric_nz
 */
public class HandlesProgramInventory implements InventoryHolder {

    static final int PALETTE_START = 45;
    static final int PALETTE_SIZE = 7;
    /**
     * Unsaved work, kept while a player looks at their saved programs
     */
    private static final Map<UUID, Draft> drafts = new HashMap<>();
    private final TARDIS plugin;
    private final Inventory inventory;
    private final int program_id;
    private List<HandlesBlock> palette = HandlesBlock.getControls();
    private int offset = 0;

    public HandlesProgramInventory(TARDIS plugin, int program_id) {
        this(plugin, program_id, true);
    }

    static void keepDraft(UUID uuid, HandlesProgramInventory editor) {
        ItemStack[] blocks = Arrays.copyOf(editor.inventory.getContents(), HandlesItems.PROGRAM_SIZE);
        drafts.put(uuid, new Draft(editor.program_id, blocks));
    }

    static void discardDraft(UUID uuid) {
        drafts.remove(uuid);
    }

    static HandlesProgramInventory fromDraft(TARDIS plugin, UUID uuid) {
        Draft draft = drafts.remove(uuid);
        if (draft == null) {
            return new HandlesProgramInventory(plugin, 0);
        }
        HandlesProgramInventory editor = new HandlesProgramInventory(plugin, draft.program_id(), false);
        for (int i = 0; i < draft.blocks().length; i++) {
            editor.inventory.setItem(i, draft.blocks()[i]);
        }
        return editor;
    }

    private HandlesProgramInventory(TARDIS plugin, int program_id, boolean load) {
        this.plugin = plugin;
        this.program_id = program_id;
        this.inventory = plugin.getServer().createInventory(this, 54, Component.text("Handles Program", NamedTextColor.DARK_RED));
        this.inventory.setContents(load ? getItemStack() : getButtons(new ItemStack[54]));
        showPalette(palette, 0);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    int getProgramId() {
        return program_id;
    }

    void showPalette(List<HandlesBlock> blocks, int start) {
        palette = blocks;
        offset = Math.max(0, Math.min(start, blocks.size() - PALETTE_SIZE));
        for (int i = 0; i < PALETTE_SIZE; i++) {
            int index = offset + i;
            inventory.setItem(PALETTE_START + i, index < blocks.size() ? HandlesItems.create(blocks.get(index)) : null);
        }
    }

    void scroll(int by) {
        showPalette(palette, offset + by);
    }

    /**
     * Constructs an inventory for the Handles Programming GUI.
     *
     * @return an Array of itemStacks (an inventory)
     */
    private ItemStack[] getItemStack() {
        ItemStack[] stack = new ItemStack[54];
        if (program_id != 0) {
            // retrieve the program from the database
            ResultSetProgram rsp = new ResultSetProgram(plugin, program_id);
            if (rsp.resultSet()) {
                ItemStack[] saved = rsp.getProgram().getInventory();
                System.arraycopy(saved, 0, stack, 0, Math.min(saved.length, HandlesItems.PROGRAM_SIZE));
            }
        }
        return getButtons(stack);
    }

    private ItemStack[] getButtons(ItemStack[] stack) {
        int i = 36;
        for (HandlesBlock b : HandlesBlock.getButtons()) {
            stack[i] = HandlesItems.create(b);
            i++;
            if (i == 45) {
                i = 52;
            }
        }
        return stack;
    }

    private record Draft(int program_id, ItemStack[] blocks) {
    }
}
