package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.skins.Skin;
import me.eccentric_nz.tardisregeneration.ElixirOfLife;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Mannequin;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MainHand;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class KarnSisterhoodMazePopulator extends BlockPopulator {

    private final TARDIS plugin;
    private static final int SIZE = 15; // 8 walls, 7 corridors
    private static final int WALL_HEIGHT = 4;
    private final ItemStack elixir;
    public static final Skin SISTER = new Skin("Sister of Karn", "ewogICJ0aW1lc3RhbXAiIDogMTc5NjU1MDc0Mzk3MCwKICAicHJvZmlsZUlkIiA6ICJmODY0ZjY3ZGJlN2Y0OTBlYTZlODQzMjg2M2NkZWMxOCIsCiAgInByb2ZpbGVOYW1lIiA6ICJCb3lmcmllbmQ1MDY1IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzMyYjI0N2ExMzYzNzNhZTBmMzU0NmQ3MjBmNWJmMzk0YTgxNjFmNTM3NDI1NDg2ZTQ4M2QzOGQ5ZDQ0ZDVjYzAiCiAgICB9CiAgfQp9",
            "https://textures.minecraft.net/texture/32b247a136373ae0f3546d720f5bf394a8161f537425486e483d38d9d44d5cc0",
            "ZnJBPR036c7NF+gbU5tY5SDdOWVWuVux1r9jYN3IMCZ3E6WJDqbegEiGqwFY0alr1buKuhEEYFJjZVtr1H8e1U7UrGnGjTqKdBxiBIQcif0t3drV1N7qkC09GnyhSABjTIbfHvdqGMutCacDJnz4cCfRG41tU+gSoe0VcZVwNHUmJuNbPkfKpaK65eFt4qkXpoaZdR9U2fkeChchrSqbJmI2X40Ya0c5mYO4Cv94LCzVSbOxegqTCy+gRP71ZxzLOsBf2o/+wVc3X9SQT6Lg7i7TZUnIUlz0sgxSEmfHRsvXTANA6DWkD61oMHfBh0qECMbsXJwr5SEkhnu9BdXaZvnYdKWGjGFYPO2kCs8ZK9IU7VeqmbXB2eTQ3ZmkEkrOGFOHrxgTltI5H4ryncgFLwMrR2hBGW4bGOd01FHa6nBLedE+vT9lBpRMxWbIE2RstRolekLldJJtKuRutp2vFecoW0NDkMoL1xUtyi9aZ7y4xrk+QLcgutttVr9DwJX3vuvFvMgsVsPo/XUCQTb46DJRv4xPVXSYj1sJEBWldBrmJkpMwLEOlRS6IcX2AxkXe34x41i3fi3yznsHWoW+5MdqUUWwfQKyhR+AaO9ofkav+af7XP7JGDic5Pcx7TVVQyQI85hj2N+Y8SjBJbPXyuqsA/Vnji6euBayyjGziZ4="
    );

    public KarnSisterhoodMazePopulator(TARDIS plugin) {
        this.plugin = plugin;
        this.elixir = ElixirOfLife.create();
    }

    @Override
    public void populate(@NotNull WorldInfo worldInfo, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion limitedRegion) {
        // add a spawn chance so mazes don't generate in every single chunk
        if (random.nextInt(250) > 1) {
            return;
        }
        int startX = chunkX * 16;
        int startZ = chunkZ * 16;
        // determine the wall material based on the maze's center surface block
        int centerSurfaceY = getHighestSolidY(limitedRegion, startX + 7, startZ + 7);
        if (centerSurfaceY <= worldInfo.getMinHeight()) {
            return;
        }
        Material surfaceMat = limitedRegion.getType(startX + 7, centerSurfaceY, startZ + 7);
        Material wallMaterial = getWallMaterial(surfaceMat);
        // skip water, lava, or invalid biomes
        if (wallMaterial == null) {
            return;
        }
        // generate the 15x15 maze layout (true = wall, false = corridor)
        boolean[][] maze = new boolean[SIZE][SIZE];
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                maze[x][z] = true;
            }
        }
        // start carving from an odd coordinate (1, 1)
        carveMaze(maze, 1, 1, random);
        // clear the 3x3 center destination (indices 6, 7, 8)
        for (int x = 6; x <= 8; x++) {
            for (int z = 6; z <= 8; z++) {
                maze[x][z] = false;
            }
        }
        // create an entrance on the North edge (z = 0) connecting to the first corridor (z = 1)
        int[] possibleEntrances = {1, 3, 5, 7, 9, 11, 13};
        int entranceX = possibleEntrances[random.nextInt(possibleEntrances.length)];
        maze[entranceX][0] = false;
        // place the maze into the world, conforming to the terrain height
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                int worldX = startX + x;
                int worldZ = startZ + z;
                int surfaceY = getHighestSolidY(limitedRegion, worldX, worldZ);
                if (maze[x][z]) {
                    // build 4-block tall wall on top of the terrain
                    for (int y = 1; y <= WALL_HEIGHT; y++) {
                        limitedRegion.setType(worldX, surfaceY + y, worldZ, wallMaterial);
                    }
                } else {
                    // clear foliage/trees above corridors so the path is walkable
                    for (int y = 1; y <= WALL_HEIGHT + 2; y++) {
                        Material above = limitedRegion.getType(worldX, surfaceY + y, worldZ);
                        if (!above.isAir()) {
                            limitedRegion.setType(worldX, surfaceY + y, worldZ, Material.AIR);
                        }
                    }
                }
            }
        }
        // spawn a Mannequin in the centre of the maze (index 7, 7)
        int centerX = startX + 7;
        int centerZ = startZ + 7;
        int centerFloorY = getHighestSolidY(limitedRegion, centerX, centerZ);
        // +0.5 centers the entity on the block; +1 places it on top of the solid floor block
        Location spawnLoc = new Location(
                Bukkit.getWorld(worldInfo.getUID()),
                centerX + 0.5,
                centerFloorY + 1,
                centerZ + 0.5
        );
        limitedRegion.spawn(spawnLoc, Mannequin.class, mannequin -> {
            mannequin.setProfile(ResolvableProfile.resolvableProfile().name("").uuid(UUID.randomUUID())
                    .addProperty(new ProfileProperty("textures", SISTER.value(), SISTER.signature()))
                    .build()
            );
            mannequin.setPersistent(true);
            mannequin.setSilent(true);
            mannequin.setAI(false);
            mannequin.setImmovable(true);
            mannequin.setMainHand(MainHand.RIGHT);
            mannequin.getEquipment().setItemInMainHand(elixir);
            // set trade in PDC
            mannequin.getPersistentDataContainer().set(plugin.getTimeLordUuidKey(), PersistentDataType.STRING, "elixir");
            mannequin.getPersistentDataContainer().set(plugin.getTradesKey(), PersistentDataType.INTEGER, 0);
            mannequin.getPersistentDataContainer().set(plugin.getDestroyKey(), PersistentDataType.LONG, System.currentTimeMillis());
        });
    }

    private void carveMaze(boolean[][] maze, int x, int z, Random random) {
        maze[x][z] = false;
        // directions: North, South, East, West (stepping by 2 to leave walls between)
        List<int[]> directions = new ArrayList<>(List.of(
                new int[]{0, -2},
                new int[]{0, 2},
                new int[]{2, 0},
                new int[]{-2, 0}
        ));
        Collections.shuffle(directions, random);
        for (int[] dir : directions) {
            int nextX = x + dir[0];
            int nextZ = z + dir[1];
            if (nextX > 0 && nextX < SIZE - 1 && nextZ > 0 && nextZ < SIZE - 1 && maze[nextX][nextZ]) {
                // knock down the wall between the current cell and the next cell
                maze[x + dir[0] / 2][z + dir[1] / 2] = false;
                carveMaze(maze, nextX, nextZ, random);
            }
        }
    }

    private int getHighestSolidY(LimitedRegion region, int x, int z) {
        // scan downward from max build height to find true terrain (ignoring trees/leaves)
        for (int y = region.getWorld().getMaxHeight() - 1; y > region.getWorld().getMinHeight(); y--) {
            Material mat = region.getType(x, y, z);
            if (mat.isSolid() && !mat.name().contains("LEAVES") && !mat.name().contains("LOG") && !mat.name().contains("CACTUS")) {
                return y;
            }
        }
        return region.getWorld().getMinHeight();
    }

    private Material getWallMaterial(Material surfaceBlock) {
        return switch (surfaceBlock) {
            case RED_SAND -> Material.RED_SANDSTONE;
            case SAND -> Material.SANDSTONE;
            case GRASS_BLOCK, DIRT, PODZOL -> Material.MOSSY_COBBLESTONE;
            case STONE, ANDESITE, DIORITE, GRANITE -> Material.STONE_BRICKS;
            case SNOW_BLOCK, POWDER_SNOW -> Material.PACKED_ICE;
            case MYCELIUM -> Material.MUSHROOM_STEM;
            case TERRACOTTA, RED_TERRACOTTA, ORANGE_TERRACOTTA -> Material.TERRACOTTA;
            case NETHERRACK, CRIMSON_NYLIUM, WARPED_NYLIUM -> Material.NETHER_BRICKS;
            case END_STONE -> Material.END_STONE_BRICKS;
            // prevent spawning in oceans, rivers, or unsupported blocks
            default -> null;
        };
    }
}
