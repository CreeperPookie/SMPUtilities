package creeperpookie.smputils.items.origins;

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
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;

public class OriginActivatorItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack activatorItem = new ItemStack(Material.NETHER_STAR);
		ItemMeta itemMeta = activatorItem.getItemMeta();
		itemMeta.displayName(Component.text("Ability Activator").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.AQUA));
		ArrayList<Component> lore = new ArrayList<>();
		lore.add(Component.text("Right click to activate your origins ability").decoration(TextDecoration.ITALIC, false));
		itemMeta.lore(lore);
		activatorItem.setItemMeta(itemMeta);
		activatorItem.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ENCHANTS);
		activatorItem.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return activatorItem;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "activator_item"), getItemStack())
				.shape
				(
						"DID",
						"ISI",
						"DID"
				)
				.setIngredient('D', Material.DIAMOND)
				.setIngredient('I', Material.IRON_INGOT)
				.setIngredient('S', new ItemStack(Material.NETHER_STAR));
	}
}
