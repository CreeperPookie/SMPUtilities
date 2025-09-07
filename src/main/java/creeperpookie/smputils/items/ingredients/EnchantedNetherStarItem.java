package creeperpookie.smputils.items.ingredients;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import de.tr7zw.nbtapi.NBT;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;

import static net.kyori.adventure.text.format.TextDecoration.State.FALSE;

public class EnchantedNetherStarItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack netherStar = new ItemStack(Material.NETHER_STAR);
		NBT.modify(netherStar, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text("Enchanted Nether Star").decoration(TextDecoration.ITALIC, FALSE)));
		});
		netherStar.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ITEM_SPECIFICS);
		netherStar.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return netherStar;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "enchanted_nether_star"), getItemStack())
				.shape
				(
						"DSD",
						"IDI",
						"DSD"
				)
				.setIngredient('D', Material.DIAMOND)
				.setIngredient('S', new ItemStack(Material.NETHER_STAR))
				.setIngredient('I', Material.IRON_INGOT);
	}
}
