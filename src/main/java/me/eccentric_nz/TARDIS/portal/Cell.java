package me.eccentric_nz.TARDIS.portal;

import io.papermc.paper.math.BlockPosition;
import org.bukkit.block.data.BlockData;

public record Cell(int r, int h, int d, BlockPosition pos, BlockData data) {
}