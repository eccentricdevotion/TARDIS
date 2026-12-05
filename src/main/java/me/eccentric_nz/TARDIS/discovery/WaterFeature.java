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
package me.eccentric_nz.TARDIS.discovery;

import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.utility.WeightedChoice;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;

public class WaterFeature {

    public static WeightedChoice<Material> getFadeFloor(Material one, Material two, Material three) {
        return new WeightedChoice<Material>()
                .add(60, Material.CLAY)
                .add(10, Material.PODZOL)
                .add(10, one)
                .add(10, two)
                .add(10, three);
    }

    public static final WeightedChoice<Material> tuffFloor = new WeightedChoice<Material>()
            .add(60, Material.CLAY)
            .add(10, Material.MOSSY_COBBLESTONE)
            .add(10, Material.PODZOL)
            .add(10, Material.MOSS_BLOCK)
            .add(10, Material.TUFF);
    public static final WeightedChoice<Material> cobbleFloor = new WeightedChoice<Material>()
            .add(60, Material.CLAY)
            .add(10, Material.MUD)
            .add(10, Material.SCULK)
            .add(10, Material.BLACKSTONE)
            .add(10, Material.COBBLESTONE);
    public static final WeightedChoice<Material> netherFloor = new WeightedChoice<Material>()
            .add(60, Material.SOUL_SOIL)
            .add(10, Material.SOUL_SAND)
            .add(10, Material.NETHERRACK);
    public static final WeightedChoice<Material> endFloor = new WeightedChoice<Material>()
            .add(60, Material.CLAY)
            .add(10, Material.BROWN_MUSHROOM_BLOCK)
            .add(10, Material.POTENT_SULFUR)
            .add(10, Material.PURPUR_BLOCK)
            .add(10, Material.END_STONE);
    public static final WeightedChoice<BlockData[]> tuffColumn = new WeightedChoice<BlockData[]>()
            .add(76, new BlockData[]{TARDISConstants.WATER, TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.TALL_GRASS.createBlockData("[half=lower]"), Material.TALL_GRASS.createBlockData("[half=upper]")})
            .add(3, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.SHORT_GRASS.createBlockData()})
            .add(3, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.AZALEA.createBlockData()})
            .add(3, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.FLOWERING_AZALEA.createBlockData()})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=1]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=2]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=3]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=4]"), TARDISConstants.WATER});
    public static final WeightedChoice<BlockData[]> cobbleColumn = new WeightedChoice<BlockData[]>()
            .add(76, new BlockData[]{TARDISConstants.WATER, TARDISConstants.WATER})
            .add(6, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.TALL_GRASS.createBlockData("[half=lower]"), Material.TALL_GRASS.createBlockData("[half=upper]")})
            .add(2, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.SCULK_SENSOR.createBlockData()})
            .add(3, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.SCULK_SHRIEKER.createBlockData()})
            .add(3, new BlockData[]{Material.DIRT.createBlockData(), Material.PODZOL.createBlockData(), Material.POINTED_DRIPSTONE.createBlockData()})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=1]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=2]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=3]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=4]"), TARDISConstants.WATER});
    public static final WeightedChoice<BlockData[]> netherColumn = new WeightedChoice<BlockData[]>()
            .add(64, new BlockData[]{TARDISConstants.LAVA, TARDISConstants.LAVA})
            .add(6, new BlockData[]{Material.NETHERRACK.createBlockData(), Material.WARPED_NYLIUM.createBlockData(), Material.WARPED_ROOTS.createBlockData()})
            .add(6, new BlockData[]{Material.NETHERRACK.createBlockData(), Material.CRIMSON_NYLIUM.createBlockData(), Material.CRIMSON_ROOTS.createBlockData()})
            .add(6, new BlockData[]{Material.NETHERRACK.createBlockData(), Material.WARPED_NYLIUM.createBlockData(), Material.WARPED_FUNGUS.createBlockData()})
            .add(6, new BlockData[]{Material.NETHERRACK.createBlockData(), Material.CRIMSON_NYLIUM.createBlockData(), Material.CRIMSON_FUNGUS.createBlockData()})
            .add(3, new BlockData[]{Material.SOUL_SOIL.createBlockData(), Material.SOUL_SOIL.createBlockData(), Material.SOUL_FIRE.createBlockData()});
    public static final WeightedChoice<BlockData[]> endColumn = new WeightedChoice<BlockData[]>()
            .add(76, new BlockData[]{TARDISConstants.WATER, TARDISConstants.WATER})
            .add(5, new BlockData[]{Material.END_STONE.createBlockData(), Material.END_STONE.createBlockData(), Material.CHORUS_PLANT.createBlockData("[down=true]"), Material.CHORUS_FLOWER.createBlockData()})
            .add(1, new BlockData[]{Material.END_STONE.createBlockData(), Material.END_STONE.createBlockData(), Material.SHULKER_BOX.createBlockData()})
            .add(1, new BlockData[]{Material.END_STONE.createBlockData(), Material.END_STONE.createBlockData(), Material.ENDER_CHEST.createBlockData()})
            .add(3, new BlockData[]{Material.END_STONE.createBlockData(), Material.END_STONE.createBlockData(), Material.END_ROD.createBlockData()})
            .add(3, new BlockData[]{Material.END_STONE.createBlockData(), Material.BEDROCK.createBlockData()});
    /*
    public static final WeightedChoice<BlockData[]> iceColumn = new WeightedChoice<BlockData[]>()
            .add(76, new BlockData[]{TARDISConstants.WATER, TARDISConstants.WATER})
            .add(5, new BlockData[]{Material.BLUE_ICE.createBlockData(), Material.BLUE_ICE.createBlockData(), Material.ICE_CRYSTAL.createBlockData()})
            .add(1, new BlockData[]{Material.BLUE_ICE.createBlockData(), Material.BLUE_ICE.createBlockData(), Material.ICICLE.createBlockData()})
            .add(1, new BlockData[]{Material.CALCITE_PILLAR.createBlockData(), Material.CALCITE_PILLAR.createBlockData(), Material.CHISELED_SOULSHALE.createBlockData()})
            .add(3, new BlockData[]{Material.WHITE_WOOL.createBlockData(), Material.WHITE_WOOL.createBlockData(), Material.END_ROD.createBlockData()})
            .add(3, new BlockData[]{Material.WHITE_WOOL.createBlockData(), Material.WHITE_WOOL.createBlockData()})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=1]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=2]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=3]"), TARDISConstants.WATER})
            .add(3, new BlockData[]{Material.SEA_PICKLE.createBlockData("[waterlogged=true,pickles=4]"), TARDISConstants.WATER});
     */
}
