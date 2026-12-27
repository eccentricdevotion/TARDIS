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
package me.eccentric_nz.TARDIS.builders.interior;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Blocks that need support from other blocks, so are placed after everything else.
 *
 * @author eccentric_nz
 */
class DeferredBlocks {

    /**
     * Declaration order is placement order.
     */
    private enum PostPhase {
        BED, DOOR, REDSTONE_TORCH, TORCH, LANTERN, REPEATER, STICKY_PISTON, PISTON, PISTON_HEAD, LEVER, DRIPSTONE,
        LICHEN, SCULK_VEIN
    }

    private final Map<PostPhase, Map<Block, BlockData>> blocks = new EnumMap<>(PostPhase.class);

    private static PostPhase phaseOf(Material type) {
        if (Tag.BEDS.isTagged(type)) {
            return PostPhase.BED;
        }
        return switch (type) {
            case IRON_DOOR -> PostPhase.DOOR;
            case REDSTONE_TORCH, REDSTONE_WALL_TORCH -> PostPhase.REDSTONE_TORCH;
            case TORCH, WALL_TORCH, SOUL_TORCH, SOUL_WALL_TORCH -> PostPhase.TORCH;
            case LANTERN, SOUL_LANTERN -> PostPhase.LANTERN;
            case REPEATER -> PostPhase.REPEATER;
            case STICKY_PISTON -> PostPhase.STICKY_PISTON;
            case PISTON -> PostPhase.PISTON;
            case PISTON_HEAD -> PostPhase.PISTON_HEAD;
            case LEVER -> PostPhase.LEVER;
            case POINTED_DRIPSTONE -> PostPhase.DRIPSTONE;
            case GLOW_LICHEN -> PostPhase.LICHEN;
            case SCULK_VEIN -> PostPhase.SCULK_VEIN;
            default -> null;
        };
    }

    /**
     * @return true if the block was held back, false if the caller should place it now
     */
    boolean defer(Material type, Block block, BlockData data) {
        PostPhase postPhase = phaseOf(type);
        if (postPhase == null) {
            return false;
        }
        add(postPhase, block, data);
        return true;
    }

    void repeater(Block block, BlockData data) {
        add(PostPhase.REPEATER, block, data);
    }

    private void add(PostPhase postPhase, Block block, BlockData data) {
        blocks.computeIfAbsent(postPhase, (p) -> new LinkedHashMap<>()).put(block, data);
    }

    void place() {
        blocks.values().forEach((map) -> map.forEach(Block::setBlockData));
    }
}
