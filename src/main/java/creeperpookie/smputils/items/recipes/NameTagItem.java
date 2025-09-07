package creeperpookie.smputils.items.recipes;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;

public class NameTagItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		return new ItemStack(Material.NAME_TAG);
	}

	@Override
	public Recipe getRecipe()
	{
		ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Main.getInstance(), "name_tag"), getItemStack())
				.shape
				(
						"IPP",
						"LBP",
						"LLI"
				)
				.setIngredient('I', Material.IRON_INGOT)
				.setIngredient('P', Material.PAPER)
				.setIngredient('L', Material.LEATHER)
				.setIngredient('B', Material.BLACK_DYE);
		recipe.setCategory(CraftingBookCategory.EQUIPMENT);
		return recipe;
	}
}
