package me.eccentric_nz.TARDIS.transmat;

import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.commands.tardis.TransmatUtility;
import me.eccentric_nz.TARDIS.enumeration.TardisModule;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;

/**
 * Hazandra, the Ghost of Love and Wishes, as named by the Apocalypse monks of the Andurax, is an "intuitive" gemstone
 * that can draw energy from the nearest star to fulfil the desires of its owner. It is formed in the heart of a red
 * hole and stabilised in pure dwarf star crystal. As of 1992, only four such stones remain in the universe.
 * <p>
 * The Twelfth Doctor planned to use the Hazandra as a power source for his "time distortion equaliser thingy". He gave
 * the stone to a young Grant. However, mistaking the Doctor's instructions as meaning that the stone was medicine for
 * his cold, Grant ingested it and gained "superpowers" which helped form his alter-ego, the Ghost.
 */
public class HazandraTransmatListener implements Listener {

    private final TARDIS plugin;
    private final HashMap<UUID, Location> PORTALS = new HashMap<>();

    public HazandraTransmatListener(TARDIS plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) {
            return;
        }
        UUID uuid = event.getPlayer().getUniqueId();
        if (!PORTALS.containsKey(uuid)) {
            return;
        }
        Location gateLocation = PORTALS.get(uuid);
        Location to = event.getTo().getBlock().getLocation();
        if (to.equals(gateLocation)) {
            // transmat to interior
            TransmatUtility.transmat(plugin, event.getPlayer());
            PORTALS.remove(uuid);
        }
    }

    @EventHandler
    public void onClickTransmatDevice(PlayerInteractEvent event) {
        if (event.getHand() == null || !event.getHand().equals(EquipmentSlot.HAND)) {
            return;
        }
        if (!event.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            return;
        }
        ItemStack is = event.getItem();
        if (is == null) {
            return;
        }
        if (!isTransmatCircuit(is)) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.BLUE_WOOL) {
            return;
        }
        Location portal = detectTransmatGate(block);
        if (portal == null) {
            return;
        }
        Player player = event.getPlayer();
        // activate portal
        PORTALS.put(player.getUniqueId(), portal);
        // message player
        plugin.getMessenger().send(player, TardisModule.TARDIS, "TRANSMAT_PORTAL");
        // destroy single use circuit
        player.getInventory().setItemInMainHand(null);
    }

    private boolean isTransmatCircuit(ItemStack is) {
        return is != null && is.getType() == Material.GLOWSTONE_DUST && ComponentUtils.isNamed(is, "Transmat Circuit");
    }

    /**
     * Looks for an upright inverted-U gate that contains the clicked block:
     * <p>
     * X X X
     * X . X
     * X D X      D = lower doorway block (returned)
     *
     * @return the block location of D, or null if no gate was found
     */
    private Location detectTransmatGate(Block block) {
        Material frame = block.getType();
        if (frame.isAir()) {
            return null;
        }
        // frame blocks as {sideways, up}, relative to the lower doorway block
        int[][] offsets = {
                {-1, 0}, {-1, 1}, {-1, 2},
                {0, 2},
                {1, 2}, {1, 1}, {1, 0}
        };
        // the shape is symmetrical, so only the X and Z axes need checking
        for (BlockFace side : new BlockFace[]{BlockFace.EAST, BlockFace.SOUTH}) {
            // assume the clicked block is each part of the frame in turn
            for (int[] clicked : offsets) {
                Block doorway = block.getRelative(side, -clicked[0]).getRelative(BlockFace.UP, -clicked[1]);
                if (!doorway.isEmpty() || !doorway.getRelative(BlockFace.UP).isEmpty()) {
                    continue;
                }
                boolean complete = Arrays.stream(offsets).allMatch(o -> doorway.getRelative(side, o[0]).getRelative(BlockFace.UP, o[1]).getType() == frame);
                if (complete) {
                    return doorway.getLocation();
                }
            }
        }
        return null;
    }
}
