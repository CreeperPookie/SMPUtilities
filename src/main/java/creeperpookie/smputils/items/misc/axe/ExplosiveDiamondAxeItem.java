package creeperpookie.smputils.items.misc.axe;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Utility;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;

import java.util.ArrayList;
import java.util.List;

public class ExplosiveDiamondAxeItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack axe = Utility.stringAsItemStack("diamond_axe 1", "Explosive Diamond Axe");
		axe.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		List<Component> lore = axe.lore() != null ? axe.lore() : new ArrayList<>();
		lore.add(0, Component.text("Explosive I").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.GRAY));
		axe.lore(lore);
		return axe;
	}

	@Override
	public Recipe getRecipe()
	{
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.getInstance(), "explosive_diamond_axe"), getItemStack())
				.shape
				(
						"TRT",
						"DAD",
						"TRT"
				)
				.setIngredient('T', new ItemStack(Material.TNT))
				.setIngredient('R', Material.REDSTONE)
				.setIngredient('D', Material.DIAMOND)
				.setIngredient('A', Material.DIAMOND_AXE);
		recipe.setCategory(CraftingBookCategory.EQUIPMENT);
		return recipe;
	}
}
