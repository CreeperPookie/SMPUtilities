package creeperpookie.smputils.items.misc;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.util.DefaultTextColor;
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

public class BlockHiderItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack blockHider = new ItemStack(Material.STRUCTURE_VOID);
		NBT.modify(blockHider, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text("Block Hider").decoration(TextDecoration.ITALIC, FALSE).color(DefaultTextColor.AQUA)));
		});
		blockHider.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ITEM_SPECIFICS);
		blockHider.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return blockHider;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "block_hider"), getItemStack())
				.shape
				(
						"DIG",
						"IRI",
						"EID"
				)
				.setIngredient('D', Material.DIAMOND)
				.setIngredient('I', Material.IRON_INGOT)
				.setIngredient('G', Material.GRASS_BLOCK)
				.setIngredient('R', Material.REDSTONE)
				.setIngredient('E', Material.END_STONE);
	}
}
