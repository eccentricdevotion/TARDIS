package me.eccentric_nz.TARDIS.blueprints;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.TARDISConstants;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import me.eccentric_nz.TARDIS.utility.TARDISStringUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Locale;

public class BlueprintGetter {

    public ItemStack blueprintItem(String item, Player player) {
        String[] split = item.split("_");
        if (split.length < 3) {
            return null;
        }
        try {
            BlueprintType type = BlueprintType.valueOf(split[1].toUpperCase(Locale.ROOT));
            int sub = 11 + split[1].length(); // BLUEPRINT_+length()+_
            String upper = item.toUpperCase(Locale.ROOT).substring(sub);
            String perm;
            switch (type) {
                case CONSOLE -> {
                    BlueprintConsole console = BlueprintConsole.valueOf(upper);
                    perm = console.getPermission();
                }
                case FEATURE -> {
                    BlueprintFeature feature = BlueprintFeature.valueOf(upper);
                    perm = feature.getPermission();
                }
                case PRESET -> {
                    BlueprintPreset preset = BlueprintPreset.valueOf(upper);
                    perm = preset.getPermission();
                }
                case ROOM -> {
                    BlueprintRoom room = BlueprintRoom.valueOf(upper);
                    perm = room.getPermission();
                }
                case SONIC -> {
                    BlueprintSonic sonic = BlueprintSonic.valueOf(upper);
                    perm = sonic.getPermission();
                }
                case TRAVEL -> {
                    BlueprintTravel travel = BlueprintTravel.valueOf(upper);
                    perm = travel.getPermission();
                }
                case SHOP -> {
                    BlueprintShop shop = BlueprintShop.valueOf(upper);
                    perm = shop.getPermission();
                }
                case VORTEX_MANIPULATOR -> {
                    BlueprintVortexManipulator manipulator = BlueprintVortexManipulator.valueOf(upper);
                    perm = manipulator.getPermission();
                }
                case WEEPING_ANGELS -> {
                    BlueprintWeepingAngels angel = BlueprintWeepingAngels.valueOf(upper);
                    perm = angel.getPermission();
                }
                case BLASTER -> {
                    BlueprintBlaster blaster = BlueprintBlaster.valueOf(upper);
                    perm = blaster.getPermission();
                }
                default -> { // BASE
                    BlueprintBase base = BlueprintBase.valueOf(upper);
                    perm = base.getPermission();
                }
            }
            if (perm != null) {
                ItemStack is = ItemStack.of(Material.MUSIC_DISC_MELLOHI, 1);
                is.editPersistentDataContainer(pdc -> {
                    pdc.set(TARDIS.plugin.getTimeLordUuidKey(), TARDIS.plugin.getPersistentDataTypeUUID(), player.getUniqueId());
                    pdc.set(TARDIS.plugin.getBlueprintKey(), PersistentDataType.STRING, perm);
                });
                is.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("TARDIS Blueprint Disk"));
                ItemLore lore = ItemLore.lore()
                        .addLine(Component.text(TARDISStringUtils.capitalise(item)))
                        .addLine(Component.text("Valid only for"))
                        .addLine(Component.text(player.getName()))
                        .build();
                is.setData(DataComponentTypes.LORE, lore);
                is.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                        .addHiddenComponents(TARDISConstants.HIDE)
                        .build());
                return is;
            }
            return null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
