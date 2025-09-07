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

public class WaterProofLeggingsItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack leggings = new ItemStack(Material.LEATHER_LEGGINGS);
		LeatherArmorMeta armorMeta = (LeatherArmorMeta) leggings.getItemMeta();
		armorMeta.setColor(WATERPROOF_ARMOR_COLOR);
		armorMeta.displayName(Component.text("Waterproof Leggings").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.BLUE));
		leggings.setItemMeta(armorMeta);
		leggings.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DYE);
		leggings.addEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 2);
		leggings.addUnsafeEnchantment(Enchantment.DURABILITY, 25);
		return leggings;
	}

	@Override
	public Recipe getRecipe()
	{
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.getInstance(), "waterproof_leggings"), getItemStack())
				.shape
				(
						"LLL",
						"LWL",
						"LPL"
				)
				.setIngredient('L', Material.LEATHER)
				.setIngredient('W', Material.WATER_BUCKET)
				.setIngredient('P', Material.GLASS_PANE);
		recipe.setCategory(CraftingBookCategory.EQUIPMENT);
		return recipe;
	}
}
