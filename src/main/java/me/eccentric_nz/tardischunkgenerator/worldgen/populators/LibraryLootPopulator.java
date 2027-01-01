package me.eccentric_nz.tardischunkgenerator.worldgen.populators;

import me.eccentric_nz.tardischunkgenerator.worldgen.utils.LibraryPlan;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Chest;
import org.bukkit.block.ChiseledBookshelf;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.block.Lectern;
import org.bukkit.block.spawner.SpawnRule;
import org.bukkit.block.spawner.SpawnerEntry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.loot.LootTables;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

/**
 * Fills the containers that the generator placed.
 */
public class LibraryLootPopulator extends BlockPopulator {

    private static final String[][] BOOKS = {
            {"A Guide to the Stacks", "Keep one hand on the left wall. If you pass the same lantern twice, try the other hand."},
            {"Overdue Notices", "The borrower of volume nine is reminded that four hundred years is beyond the usual loan."},
            {"On Quiet", "Silence is requested in all corridors. The shelves are light sleepers."},
            {"Shadow and Light", "The Vashta Nerada live in the darkness. They cast shadows when they enter the light. If you have an extra shadow, it is already too late!"},
            {"Catalogue, Part One", "Aisle 1: maps. Aisle 2: maps of the maps. Aisle 3: presently missing."}
    };

    private final LibraryPlan plan;
    private final int originX, originZ;

    public LibraryLootPopulator(LibraryPlan plan, int originX, int originZ) {
        this.plan = plan;
        this.originX = originX;
        this.originZ = originZ;
    }

    @Override
    public void populate(@NotNull WorldInfo info, @NotNull Random random, int chunkX, int chunkZ, @NotNull LimitedRegion region) {
        for (int cx = 0; cx < 16; cx++) {
            for (int cz = 0; cz < 16; cz++) {
                int wx = (chunkX << 4) + cx, wz = (chunkZ << 4) + cz;
                int x = wx - originX, z = wz - originZ;
                byte type = plan.type(x, z);
                int[] tower = plan.tower(x, z);
                if (type != LibraryPlan.WALL && type != LibraryPlan.SQUARE && tower == null) {
                    continue;
                }
                int ground = plan.height(x, z);
                int top = tower == null ? ground + 8 : tower[2] + tower[3] * 6;
                for (int y = ground + 1; y <= top; y++) {
                    Material material = region.getType(wx, y, wz);
                    if (material == Material.SPAWNER) {
                        CreatureSpawner spawner = (CreatureSpawner) region.getBlockState(wx, y, wz);
                        EntitySnapshot zombie = Bukkit.getEntityFactory().createEntitySnapshot("{id:\"minecraft:zombie\"}");
                        // block light min and max, then sky light min and max
                        spawner.setSpawnedEntity(new SpawnerEntry(zombie, 1, new SpawnRule(0, 15, 0, 15)));
                        spawner.update(true, false);
                    } else if (material == Material.CHEST) {
                        Chest chest = (Chest) region.getBlockState(wx, y, wz);
                        LootTables table = random.nextInt(4) == 0 ? LootTables.STRONGHOLD_CORRIDOR : LootTables.STRONGHOLD_LIBRARY;
                        chest.setLootTable(table.getLootTable(), random.nextLong());
                        chest.update(true, false);
                    } else if (material == Material.CHISELED_BOOKSHELF) {
                        fillShelf(region, random, wx, y, wz);
                    } else if (material == Material.LECTERN) {
                        Lectern lectern = (Lectern) region.getBlockState(wx, y, wz);
                        lectern.getSnapshotInventory().setItem(0, book(random));
                        lectern.update(true, false);
                    }
                }
            }
        }
    }

    private void fillShelf(LimitedRegion region, Random random, int x, int y, int z) {
        ChiseledBookshelf shelf = (ChiseledBookshelf) region.getBlockState(x, y, z);
        org.bukkit.block.data.type.ChiseledBookshelf data = (org.bukkit.block.data.type.ChiseledBookshelf) shelf.getBlockData();
        for (int slot : data.getOccupiedSlots()) {
            ItemStack item = new ItemStack(Material.BOOK);
            if (random.nextInt(100) < 3) {
                item = new ItemStack(Material.ENCHANTED_BOOK);
                EnchantmentStorageMeta meta = (EnchantmentStorageMeta) item.getItemMeta();
                Enchantment[] choices = {Enchantment.MENDING, Enchantment.UNBREAKING, Enchantment.EFFICIENCY};
                meta.addStoredEnchant(choices[random.nextInt(choices.length)], 1, true);
                item.setItemMeta(meta);
            }
            shelf.getSnapshotInventory().setItem(slot, item);
        }
        shelf.update(true, false);
    }

    private ItemStack book(Random random) {
        String[] text = BOOKS[random.nextInt(BOOKS.length)];
        ItemStack item = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) item.getItemMeta();
        meta.setTitle(text[0]);
        meta.setAuthor("The Librarian");
        meta.addPages(Component.text(text[1]));
        item.setItemMeta(meta);
        return item;
    }
}
