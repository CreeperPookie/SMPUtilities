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

public class AttributeUpgradeItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack upgrade = new ItemStack(Material.SPECTRAL_ARROW);
		NBT.modify(upgrade, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text("Attribute Upgrade").decoration(TextDecoration.ITALIC, FALSE).color(DefaultTextColor.GREEN)));
		});
		upgrade.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ITEM_SPECIFICS);
		upgrade.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return upgrade;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "attribute_upgrade"), getItemStack())
				.shape
				(
						"DED",
						"NAN",
						"DED"
				)
				.setIngredient('D', Material.DIAMOND)
				.setIngredient('E', Material.EMERALD)
				.setIngredient('N', Material.NETHERITE_SCRAP)
				.setIngredient('A', Material.AMETHYST_SHARD);
	}
}
