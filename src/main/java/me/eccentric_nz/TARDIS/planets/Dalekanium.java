package me.eccentric_nz.TARDIS.planets;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistrySet;
import me.eccentric_nz.TARDIS.TARDIS;
import me.eccentric_nz.TARDIS.custommodels.keys.Whoniverse;
import me.eccentric_nz.TARDIS.utility.ComponentUtils;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.Base64;

/**
 * Dalekanium — also spelt Dalekenium, and known to the Thals as Skaronium — is the metal of which Dalek casings are made,
 * as well as ships of the Dalek Fleet.
 *
 * @author eccentric_nz
 */
public class Dalekanium {

    private static final String SERIALIZED = "H4sIAAAAAAAA/2WPTW4CMQyF30Ch07ADsWLbU7DmDN2OrIwBi8RGiQd6m161YQUSG0uWP7+fAMyxOpDTD5cqpsDmr8dMRqyzKMdCR98Xug9STOdYRJvUAXQBIVq+mrJ67fD9pFnjmdRzOwynJG3ajUuRkdvT9snFqbrlQSlzh6U4JYno8eH86wgHSnwhlSn3D9dkBYv7WZwRsHsTyTZyGsbW4wuf1YvoqfaPmK9Cbf8Hzo1+QfAAAAA=";
    public static ItemStack DALEKANIUM = ItemStack.deserializeBytes(Base64.getDecoder().decode(SERIALIZED));

    public ItemStack getDalekanium() {
        ItemStack DALEKANIUM = ItemStack.of(Material.RAW_IRON);
        DALEKANIUM.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium"));
        DALEKANIUM.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium")
                .build());
        DALEKANIUM.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        return DALEKANIUM;
    }

    public String serialise(ItemStack is) {
        return Base64.getEncoder().encodeToString(is.serializeAsBytes());
    }

    /**
     * Creates recipes for Dalekanium armour.
     * Sets durability, midway between Diamond and Netherite
     * Helmet - 365
     * Chestplate - 560
     * Leggings - 525
     * Boots - 455
     */
    public void addRecipes(TARDIS plugin) {
        // helmet
        ItemStack helmet = ItemStack.of(Material.RAW_COPPER, 1);
        helmet.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium Helmet"));
        helmet.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium Helmet")
                .build());
        helmet.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        helmet.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(EquipmentSlot.HEAD)
                .allowedEntities(RegistrySet.keySet(RegistryKey.ENTITY_TYPE, TypedKey.create(RegistryKey.ENTITY_TYPE, EntityType.PLAYER.getKey())))
                .assetId(Whoniverse.DALEKANIUM.getKey())
                .dispensable(true)
                .build());
        helmet.setData(DataComponentTypes.MAX_DAMAGE, 365);
        helmet.setData(DataComponentTypes.DAMAGE, 0);
        NamespacedKey helmetKey = new NamespacedKey(plugin, "dalekanium_helmet");
        ShapedRecipe helmetRecipe = new ShapedRecipe(helmetKey, helmet);
        helmetRecipe.shape("HHH", "H H", "   ");
        helmetRecipe.setIngredient('H', RecipeChoice.exactChoice(DALEKANIUM));
        plugin.getServer().addRecipe(helmetRecipe);
        plugin.getFigura().getShapedRecipes().put("Dalekanium Helmet", helmetRecipe);
        // chestplate
        ItemStack chestplate = ItemStack.of(Material.RAW_COPPER, 1);
        chestplate.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium Chestplate"));
        chestplate.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium Chestplate")
                .build());
        chestplate.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        chestplate.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(EquipmentSlot.CHEST)
                .allowedEntities(RegistrySet.keySet(RegistryKey.ENTITY_TYPE, TypedKey.create(RegistryKey.ENTITY_TYPE, EntityType.PLAYER.getKey())))
                .assetId(Whoniverse.DALEKANIUM.getKey())
                .dispensable(true)
                .build());
        chestplate.setData(DataComponentTypes.MAX_DAMAGE, 560);
        chestplate.setData(DataComponentTypes.DAMAGE, 0);
        NamespacedKey chesplateKey = new NamespacedKey(plugin, "dalekanium_chestplate");
        ShapedRecipe chestplateRecipe = new ShapedRecipe(chesplateKey, chestplate);
        chestplateRecipe.shape("C C", "CCC", "CCC");
        chestplateRecipe.setIngredient('C', RecipeChoice.exactChoice(DALEKANIUM));
        plugin.getServer().addRecipe(chestplateRecipe);
        plugin.getFigura().getShapedRecipes().put("Dalekanium Chestplate", chestplateRecipe);
        // leggings
        ItemStack leggings = ItemStack.of(Material.RAW_COPPER, 1);
        leggings.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium Leggings"));
        leggings.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium Leggings")
                .build());
        leggings.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        leggings.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(EquipmentSlot.LEGS)
                .assetId(Whoniverse.DALEKANIUM_LEGGINGS.getKey())
                .allowedEntities(RegistrySet.keySet(RegistryKey.ENTITY_TYPE, TypedKey.create(RegistryKey.ENTITY_TYPE, EntityType.PLAYER.getKey())))
                .dispensable(true)
                .build());
        leggings.setData(DataComponentTypes.MAX_DAMAGE, 525);
        leggings.setData(DataComponentTypes.DAMAGE, 0);
        NamespacedKey leggingsKey = new NamespacedKey(plugin, "dalekanium_leggings");
        ShapedRecipe leggingsRecipe = new ShapedRecipe(leggingsKey, leggings);
        leggingsRecipe.shape("LLL", "L L", "L L");
        leggingsRecipe.setIngredient('L', RecipeChoice.exactChoice(DALEKANIUM));
        plugin.getServer().addRecipe(leggingsRecipe);
        plugin.getFigura().getShapedRecipes().put("Dalekanium Leggings", leggingsRecipe);
        // boots
        ItemStack boots = ItemStack.of(Material.RAW_COPPER, 1);
        boots.setData(DataComponentTypes.CUSTOM_NAME, ComponentUtils.toWhite("Dalekanium Boots"));
        boots.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addString("Dalekanium Boots")
                .build());
        boots.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        boots.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(EquipmentSlot.LEGS)
                .assetId(Whoniverse.DALEKANIUM_BOOTS.getKey())
                .allowedEntities(RegistrySet.keySet(RegistryKey.ENTITY_TYPE, TypedKey.create(RegistryKey.ENTITY_TYPE, EntityType.PLAYER.getKey())))
                .dispensable(true)
                .build());
        boots.setData(DataComponentTypes.MAX_DAMAGE, 455);
        boots.setData(DataComponentTypes.DAMAGE, 0);
        NamespacedKey bootsKey = new NamespacedKey(plugin, "dalekanium_boots");
        ShapedRecipe bootsRecipe = new ShapedRecipe(bootsKey, boots);
        bootsRecipe.shape("   ", "B B", "B B");
        bootsRecipe.setIngredient('B', RecipeChoice.exactChoice(DALEKANIUM));
        plugin.getServer().addRecipe(bootsRecipe);
        plugin.getFigura().getShapedRecipes().put("Dalekanium Boots", bootsRecipe);
    }
}
