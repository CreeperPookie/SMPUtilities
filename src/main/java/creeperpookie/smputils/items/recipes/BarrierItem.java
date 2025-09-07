package creeperpookie.smputils.items.recipes;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.ingredients.CompressedNetheriteItem;
import creeperpookie.smputils.items.ingredients.EnchantedNetherStarItem;
import creeperpookie.smputils.items.misc.HeartItem;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;

public class BarrierItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		return new ItemStack(Material.BARRIER);
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "barrier"), getItemStack())
				.shape
				(
						"SNS",
						"NHN",
						"SNS"
				)
				.setIngredient('S', CustomItem.getItem(EnchantedNetherStarItem.class).getItemStack())
				.setIngredient('N', CustomItem.getItem(CompressedNetheriteItem.class).getItemStack())
				.setIngredient('H', CustomItem.getItem(HeartItem.class).getItemStack());
	}
}
