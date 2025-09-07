package creeperpookie.smputils.items.origins.dolphin;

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

public class HeatResistantLeggingsItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack leggings = new ItemStack(Material.LEATHER_LEGGINGS);
		LeatherArmorMeta armorMeta = (LeatherArmorMeta) leggings.getItemMeta();
		armorMeta.setColor(HEAT_RESISTANT_ARMOR_COLOR);
		armorMeta.displayName(Component.text("Heat-Resistant Leggings").decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE).color(DefaultTextColor.BLUE));
		leggings.setItemMeta(armorMeta);
		leggings.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DYE);
		leggings.addEnchantment(Enchantment.PROTECTION_FIRE, 2);
		leggings.addUnsafeEnchantment(Enchantment.DURABILITY, 25);
		return leggings;
	}

	@Override
	public Recipe getRecipe()
	{
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.getInstance(), "heat_resistant_leggings"), getItemStack())
				.shape
				(
						"LLL",
						"LBL",
						"LNL"
				)
				.setIngredient('L', Material.LEATHER)
				.setIngredient('B', Material.LAVA_BUCKET)
				.setIngredient('N', Material.NETHERRACK);
		recipe.setCategory(CraftingBookCategory.EQUIPMENT);
		return recipe;
	}
}
