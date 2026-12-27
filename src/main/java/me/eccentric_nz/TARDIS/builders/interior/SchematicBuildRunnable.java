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

import com.google.gson.JsonObject;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.builders.utility.FractalFence;
import me.eccentric_nz.TARDIS.console.ConsoleBuilder;
import me.eccentric_nz.TARDIS.customblocks.TARDISBlockDisplayItem;
import me.eccentric_nz.TARDIS.customblocks.TARDISDisplayItemUtils;
import me.eccentric_nz.TARDIS.enumeration.Schematic;
import me.eccentric_nz.TARDIS.enumeration.UseClay;
import me.eccentric_nz.TARDIS.mobfarming.FollowerSpawner;
import me.eccentric_nz.TARDIS.schematic.setters.*;
import me.eccentric_nz.TARDIS.utility.TARDISBannerData;
import me.eccentric_nz.TARDIS.utility.TARDISBlockSetters;
import me.eccentric_nz.TARDIS.utility.TARDISStaticUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.type.Switch;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.EntityType;

import java.util.*;

/**
 * The block and entity rules for interiors built from a console schematic.
 *
 * @author eccentric_nz
 */
public abstract class SchematicBuildRunnable extends AbstractInteriorBuildRunnable {

    private static final BlockFace[] REPEATER_FACES = {BlockFace.WEST, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST};
    // sync control types, in the same order as the faces
    private static final int[] REPEATER_CONTROLS = {3, 2, 5, 4};

    protected final Schematic schematic;
    protected final String permission;
    private final DeferredBlocks deferred = new DeferredBlocks();
    private final Map<Block, BlockData> carpets = new LinkedHashMap<>();
    private final Map<Block, BlockData> sidratFences = new HashMap<>();
    private final HashMap<Block, JsonObject> signs = new HashMap<>();
    private final HashMap<Block, TARDISBannerData> banners = new HashMap<>();
    private final List<Block> fractals = new ArrayList<>();
    private final List<Block> ice = new ArrayList<>();
    private final List<Block> lights = new ArrayList<>();
    private Block bedrock;
    private Location ender;
    private Location ood;
    private int repeaters = 0;
    private UseClay useClay;

    protected SchematicBuildRunnable(TARDIS plugin, Schematic schematic, World world) {
        super(plugin, world);
        this.schematic = schematic;
        this.permission = schematic.getPermission();
    }

    @Override
    protected SchematicBlocks load() {
        return SchematicBlocks.read(plugin, schematic);
    }

    @Override
    protected void ready() {
        useClay = useClay();
    }

    // ---- what differs between builders ----

    protected int consoleId() {
        return -1;
    }

    protected String consoleOwner() {
        return UUID.randomUUID().toString();
    }

    /**
     * False for players who need real blocks instead of item displays.
     */
    protected boolean useDisplays() {
        return true;
    }

    /**
     * What replaces sponges, infested blocks and villager markers.
     */
    protected Material emptyBlock() {
        return Material.VOID_AIR;
    }

    protected abstract BlockData wool(Material type, BlockData data, int x, int y, int z);

    /**
     * Database records for a block. Called with the schematic's material, before it is placed.
     */
    protected void record(Material type, BlockData data, int x, int y, int z) {
    }

    /**
     * Database records for a repeater.
     *
     * @param control the sync control type
     */
    protected void recordRepeater(int control, int x, int y, int z) {
    }

    protected boolean spawnsOod() {
        return false;
    }

    /**
     * What the beacon blocker becomes once everything is placed.
     */
    protected BlockData bedrockData() {
        return TARDISConstants.POWER;
    }

    /**
     * Places an ordinary block.
     */
    protected void setPlain(Block block, BlockData data) {
        TARDISBlockSetters.setBlock(world, block.getX(), block.getY(), block.getZ(), data);
    }

    // ---- block replacement ----

    protected BlockData displayBlock(BlockData fallback, TARDISBlockDisplayItem item, int x, int y, int z) {
        if (!useDisplays()) {
            return fallback;
        }
        TARDISDisplayItemUtils.set(item, world, x, y, z);
        return TARDISConstants.BARRIER;
    }

    private boolean isAny(String... permissions) {
        for (String p : permissions) {
            if (permission.equals(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Wool rules for a real TARDIS. A wall or floor type equal to its default means "use the configured clay".
     */
    protected BlockData themedWool(Material type, BlockData data, int x, int y, int z, Material wall, Material defaultWall, Material floor, Material defaultFloor) {
        switch (type) {
            case ORANGE_WOOL -> {
                if (wall != defaultWall) {
                    return wall.createBlockData();
                }
                return switch (useClay) {
                    case TERRACOTTA -> Material.ORANGE_TERRACOTTA.createBlockData();
                    case CONCRETE -> Material.ORANGE_CONCRETE.createBlockData();
                    default -> displayBlock(data, TARDISBlockDisplayItem.HEXAGON, x, y, z);
                };
            }
            case LIGHT_GRAY_WOOL -> {
                if (permission.equals("eleventh")) {
                    return clayVariant(type);
                }
                if (floor != defaultFloor) {
                    return floor.createBlockData();
                }
                return clayVariant(type);
            }
            case BLUE_WOOL -> {
                return switch (useClay) {
                    case TERRACOTTA -> Material.BLUE_TERRACOTTA.createBlockData();
                    case CONCRETE -> Material.BLUE_CONCRETE.createBlockData();
                    default -> displayBlock(data, TARDISBlockDisplayItem.BLUE_BOX, x, y, z);
                };
            }
            default -> {
                return clayVariant(type);
            }
        }
    }

    private BlockData clayVariant(Material wool) {
        Material material = Material.getMaterial(wool.name().replace("WOOL", useClay.toString()));
        return material != null ? material.createBlockData() : TARDISConstants.AIR;
    }

    private boolean isAdvancedConsole(Material type, int x, int y, int z) {
        if (type != Material.JUKEBOX) {
            return false;
        }
        Material below = world.getBlockAt(x, y - 1, z).getType();
        return !(permission.equals("eighth") && below == Material.ANDESITE)
                && !(permission.equals("diner") && below == Material.WHITE_CONCRETE);
    }

    private BlockData replace(Material type, BlockData data, int x, int y, int z) {
        if (Tag.WOOL.isTagged(type)) {
            return wool(type, data, x, y, z);
        }
        switch (type) {
            case NOTE_BLOCK -> {
                return displayBlock(data, TARDISBlockDisplayItem.DISK_STORAGE, x, y, z);
            }
            case DEEPSLATE_REDSTONE_ORE -> {
                if (isAny("division", "hospital")) {
                    if (spawnsOod() && plugin.getConfig().getBoolean("modules.weeping_angels")) {
                        ood = new Location(world, x, y + 1, z);
                    }
                    return (permission.equals("division") ? Material.GRAY_CONCRETE : Material.LIGHT_GRAY_CONCRETE).createBlockData();
                }
            }
            case WHITE_STAINED_GLASS -> {
                if (isAny("war", "diner", "hell_bent")) {
                    return displayBlock(data, TARDISBlockDisplayItem.ROUNDEL, x, y, z);
                }
            }
            case WHITE_TERRACOTTA -> {
                if (isAny("war", "diner", "hell_bent")) {
                    return displayBlock(data, TARDISBlockDisplayItem.ROUNDEL_OFFSET, x, y, z);
                }
            }
            case CAKE -> {
                if (permission.equals("sidrat")) {
                    Switch lever = (Switch) Material.LEVER.createBlockData();
                    lever.setAttachedFace(FaceAttachable.AttachedFace.WALL);
                    lever.setFacing(BlockFace.WEST);
                    return lever;
                }
            }
            case JUKEBOX -> {
                if (isAdvancedConsole(type, x, y, z)) {
                    return displayBlock(data, TARDISBlockDisplayItem.ADVANCED_CONSOLE, x, y, z);
                }
            }
            case COMMAND_BLOCK -> {
                return (switch (permission) {
                    case "ender" -> Material.END_STONE_BRICKS;
                    case "delta", "cursed" -> Material.BLACKSTONE;
                    case "ancient", "bone", "fugitive" -> Material.GRAY_WOOL;
                    case "hospital" -> Material.LIGHT_GRAY_WOOL;
                    case "sidrat" -> Material.RED_CONCRETE;
                    default -> Material.STONE_BRICKS;
                }).createBlockData();
            }
            default -> {
            }
        }
        return data;
    }

    // ---- placement ----

    @Override
    protected void process(SchematicBlocks.Cell cell, int level, int x, int y, int z) {
        BlockData original = cell.data();
        Material type = original.getMaterial();
        if (type == Material.LIGHT_GRAY_CONCRETE && isAny("bone", "rustic", "diner", "hell_bent")) {
            String console = switch (permission) {
                case "bone" -> "console_light_gray";
                case "rustic" -> "console_rustic";
                default -> "console_white";
            };
            new ConsoleBuilder(plugin).create(world.getBlockAt(x, y, z), console, consoleId(), consoleOwner());
        }
        BlockData data = replace(type, original, x, y, z);
        // jukeboxes that are just decoration don't get recorded
        if (type != Material.JUKEBOX || isAdvancedConsole(type, x, y, z)) {
            record(type, original, x, y, z);
        }
        if (level == 0 && type == Material.PINK_STAINED_GLASS && permission.equals("division")) {
            lights.add(world.getBlockAt(x, y - 1, z));
        }
        if (type == Material.BEACON && permission.equals("ender")) {
            ender = new Location(world, x + 0.5d, y + 4, z + 0.5d);
        }
        if ((type == Material.WARPED_FENCE || type == Material.CRIMSON_FENCE) && permission.equals("delta")) {
            fractals.add(world.getBlockAt(x, y, z));
        }
        place(cell, type, data, x, y, z);
    }

    private void place(SchematicBlocks.Cell cell, Material type, BlockData data, int x, int y, int z) {
        Block block = world.getBlockAt(x, y, z);
        JsonObject json = cell.json();
        if (type == Material.PALE_OAK_FENCE && permission.equals("sidrat")) {
            sidratFences.put(block, data);
        } else if (type == Material.ICE && permission.equals("cave")) {
            ice.add(block);
        } else if (deferred.defer(type, block, data)) {
            return;
        } else if (Tag.ALL_SIGNS.isTagged(type)) {
            signs.put(block, json);
        } else if (Tag.BANNERS.isTagged(type)) {
            if (json.has("banner")) {
                banners.put(block, new TARDISBannerData(data, json.getAsJsonObject("banner")));
            }
        } else if (type == Material.PLAYER_HEAD || type == Material.PLAYER_WALL_HEAD) {
            TARDISBlockSetters.setBlock(world, x, y, z, data);
            placeHead(json, block);
        } else if (type == Material.DECORATED_POT) {
            TARDISBlockSetters.setBlock(world, x, y, z, data);
            if (json.has("pot")) {
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> PotSetter.decorate(plugin, json.getAsJsonObject("pot"), block), 1L);
            }
        } else if (Tag.WOODEN_SHELVES.isTagged(type)) {
            TARDISBlockSetters.setBlock(world, x, y, z, data);
            if (json.has("items")) {
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> ShelfSetter.stock(block, json.getAsJsonArray("items")), 3L);
            }
        } else if (TARDISStaticUtils.isInfested(type) || type == Material.SPONGE) {
            TARDISBlockSetters.setBlock(world, x, y, z, emptyBlock());
        } else if (type == Material.MUSHROOM_STEM) {
            placeRepeater(block, x, y, z);
        } else if (type == Material.BEDROCK) {
            bedrock = block;
        } else if (type == Material.BROWN_MUSHROOM && permission.equals("master")) {
            TARDISBlockSetters.setBlock(world, x, y, z, emptyBlock());
            plugin.setTardisSpawn(true);
            world.spawnEntity(new Location(world, x + 0.5, y + 0.25, z + 0.5), EntityType.VILLAGER);
        } else if (type == Material.BLACK_CARPET && permission.equals("master")) {
            carpets.put(block, data);
        } else {
            setPlain(block, data);
        }
    }

    private void placeRepeater(Block block, int x, int y, int z) {
        if (repeaters >= REPEATER_FACES.length) {
            return;
        }
        Directional repeater = (Directional) Material.REPEATER.createBlockData();
        repeater.setFacing(REPEATER_FACES[repeaters]);
        deferred.repeater(block, repeater);
        recordRepeater(REPEATER_CONTROLS[repeaters], x, y, z);
        repeaters++;
    }

    private void placeHead(JsonObject json, Block block) {
        if (!json.has("head")) {
            return;
        }
        JsonObject head = json.getAsJsonObject("head");
        if (head.has("uuid")) {
            try {
                HeadSetter.textureSkull(plugin, UUID.fromString(head.get("uuid").getAsString()), head, block);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    // ---- after the last row ----

    /**
     * Where mannequins, armour stands and paintings are measured from.
     */
    protected Location entityOrigin() {
        return origin;
    }

    protected abstract void itemDisplays(com.google.gson.JsonArray displays);

    protected void placeFinishingTouches() {
        deferred.place();
        SignSetter.setSigns(signs, plugin, consoleId());
        carpets.forEach(Block::setBlockData);
        if (bedrock != null) {
            bedrock.setBlockData(bedrockData());
        }
        if (ood != null) {
            new FollowerSpawner(plugin).spawnDivisionOod(ood);
        }
        lights.forEach((block) -> {
            if (block.getType().isAir()) {
                Levelled light = TARDISConstants.LIGHT;
                light.setLevel(15);
                block.setBlockData(light);
            }
        });
        ice.forEach((block) -> block.setBlockData(TARDISConstants.WATER));
        for (int f = 0; f < fractals.size(); f++) {
            FractalFence.grow(fractals.get(f), f);
        }
        BannerSetter.setBanners(banners);
        SIDRATFenceSetter.update(new HashMap<>(sidratFences));
        if (ender != null) {
            ((EnderCrystal) world.spawnEntity(ender, EntityType.END_CRYSTAL)).setShowingBottom(false);
        }
        spawnEntities();
    }

    private void spawnEntities() {
        JsonObject json = blocks.json();
        Location at = entityOrigin();
        int x = at.getBlockX();
        int y = at.getBlockY();
        int z = at.getBlockZ();
        if (json.has("mannequins")) {
            MannequinSetter.setMannequins(json.getAsJsonArray("mannequins"), world, x, y, z);
        }
        if (json.has("armour_stands")) {
            ArmourStandSetter.setStands(json.getAsJsonArray("armour_stands"), world, x, y, z);
        }
        if (json.has("paintings")) {
            PaintingSetter.setArt(json.getAsJsonArray("paintings"), world, x, y, z);
        }
        if (json.has("item_frames")) {
            ItemFrameSetter.curate(json.getAsJsonArray("item_frames"), origin, consoleId());
        }
        if (json.has("item_displays")) {
            itemDisplays(json.getAsJsonArray("item_displays"));
        }
    }
}
