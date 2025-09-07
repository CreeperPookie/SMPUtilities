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
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;

import java.util.ArrayList;

public class HeartItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack heart = new ItemStack(Material.RED_DYE);
		NBT.modify(heart, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) ->
			{
				ArrayList<Component> lore = new ArrayList<>();
				lore.add(Component.text("A heart that has the ability to increase your max health.").decoration(TextDecoration.ITALIC, false));
				lore.add(Component.text("Cannot be duped!").decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.GOLD));
				meta.lore(lore);
				meta.displayName(Component.text("Heart").decoration(TextDecoration.ITALIC, false).decoration(TextDecoration.BOLD, true).color(DefaultTextColor.RED));
			});
		});
		heart.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return heart;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "heart"), getItemStack())
				.shape
				(
						"DND",
						"ASA",
						"DUD"
				)
				.setIngredient('D', Material.DIAMOND_BLOCK)
				.setIngredient('N', Material.NETHERITE_BLOCK)
				.setIngredient('A', Material.GOLDEN_APPLE)
				.setIngredient('S', new ItemStack(Material.NETHER_STAR))
				.setIngredient('U', CustomItem.getItem(AttributeUpgradeItem.class).getItemStack());
	}
}
