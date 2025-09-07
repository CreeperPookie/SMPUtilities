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

public class AttributeDowngradeItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack downgrade = new ItemStack(Material.GOLDEN_CARROT);
		NBT.modify(downgrade, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text("Attribute Downgrade").decoration(TextDecoration.ITALIC, FALSE).color(DefaultTextColor.GOLD)));
		});
		downgrade.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ITEM_SPECIFICS);
		downgrade.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return downgrade;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "attribute_downgrade"), getItemStack())
				.shape
				(
						"IDI",
						"DCD",
						"IDI"
				)
				.setIngredient('I', Material.IRON_INGOT)
				.setIngredient('D', Material.DARK_OAK_LOG)
				.setIngredient('C', Material.COAL);
	}
}
