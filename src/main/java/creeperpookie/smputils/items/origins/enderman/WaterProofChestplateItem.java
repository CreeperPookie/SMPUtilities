package creeperpookie.smputils.items.origins.enderman;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.util.DefaultTextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.recipe.CraftingBookCategory;

public class WaterProofChestplateItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack chestplate = new ItemStack(Material.LEATHER_CHESTPLATE);
		LeatherArmorMeta armorMeta = (LeatherArmorMeta) chestplate.getItemMeta();
		armorMeta.setColor(WATERPROOF_ARMOR_COLOR);
		armorMeta.displayName(Component.text("Waterproof Chestplate").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.BLUE));
		chestplate.setItemMeta(armorMeta);
		chestplate.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DYE);
		chestplate.addEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 2);
		chestplate.addUnsafeEnchantment(Enchantment.DURABILITY, 25);
		return chestplate;
	}

	@Override
	public Recipe getRecipe()
	{
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.getInstance(), "waterproof_chestplate"), getItemStack())
				.shape
				(
						"LWL",
						"LLL",
						"PLP"
				)
				.setIngredient('L', Material.LEATHER)
				.setIngredient('W', Material.WATER_BUCKET)
				.setIngredient('P', Material.GLASS_PANE);
		recipe.setCategory(CraftingBookCategory.EQUIPMENT);
		return recipe;
	}
}
