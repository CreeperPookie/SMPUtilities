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

public class CompressedNetheriteItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack compressedNetherite = new ItemStack(Material.NETHERITE_BLOCK);
		NBT.modify(compressedNetherite, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text("Compressed Netherite").decoration(TextDecoration.ITALIC, FALSE)));
		});
		compressedNetherite.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ITEM_SPECIFICS);
		compressedNetherite.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return compressedNetherite;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "compressed_netherite"), getItemStack())
				.shape
						(
								"NON",
								"OEO",
								"NON"
						)
				.setIngredient('N', new ItemStack(Material.NETHERITE_INGOT, 2))
				.setIngredient('O', Material.OBSIDIAN)
				.setIngredient('E', Material.NETHERITE_INGOT);
	}
}
