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

public class HeatResistantChestplateItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack chestplate = new ItemStack(Material.LEATHER_CHESTPLATE);
		LeatherArmorMeta armorMeta = (LeatherArmorMeta) chestplate.getItemMeta();
		armorMeta.setColor(HEAT_RESISTANT_ARMOR_COLOR);
		armorMeta.displayName(Component.text("Heat-Resistant Chestplate").decoration(TextDecoration.ITALIC, TextDecoration.State.FALSE).color(DefaultTextColor.BLUE));
		chestplate.setItemMeta(armorMeta);
		chestplate.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_DYE);
		chestplate.addEnchantment(Enchantment.PROTECTION_FIRE, 2);
		chestplate.addUnsafeEnchantment(Enchantment.DURABILITY, 25);
		return chestplate;
	}

	@Override
	public Recipe getRecipe()
	{
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.getInstance(), "heat_resistant_chestplate"), getItemStack())
				.shape
				(
						"LBL",
						"LLL",
						"NLN"
				)
				.setIngredient('L', Material.LEATHER)
				.setIngredient('B', Material.LAVA_BUCKET)
				.setIngredient('N', Material.NETHERRACK);
		recipe.setCategory(CraftingBookCategory.EQUIPMENT);
		return recipe;
	}
}
