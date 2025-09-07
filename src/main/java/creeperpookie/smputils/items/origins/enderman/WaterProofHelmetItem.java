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

public class WaterProofHelmetItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
		LeatherArmorMeta armorMeta = (LeatherArmorMeta) helmet.getItemMeta();
		armorMeta.setColor(WATERPROOF_ARMOR_COLOR);
		armorMeta.displayName(Component.text("Waterproof Helmet").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.BLUE));
		helmet.setItemMeta(armorMeta);
		helmet.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DYE);
		helmet.addEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 2);
		helmet.addUnsafeEnchantment(Enchantment.DURABILITY, 25);
		return helmet;
	}

	@Override
	public Recipe getRecipe()
	{
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.getInstance(), "waterproof_helmet"), getItemStack())
				.shape
				(
						"PLP",
						"LWL"
				)
				.setIngredient('P', Material.GLASS_PANE)
				.setIngredient('L', Material.LEATHER)
				.setIngredient('W', Material.WATER_BUCKET);
		recipe.setCategory(CraftingBookCategory.EQUIPMENT);
		return recipe;
	}
}
