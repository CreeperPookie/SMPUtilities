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

import java.util.ArrayList;

public class InstantTNTItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack tnt = new ItemStack(Material.TNT);
		NBT.modify(tnt, nbt ->
		{
			ArrayList<Component> lore = new ArrayList<>();
			lore.add(Component.text("Detonates instantly when dropped or placed!").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.GOLD));
			lore.add(Component.text("Use with extreme caution!").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.RED));
			nbt.modifyMeta((readOnlyNBT, meta) ->
			{
				meta.displayName(Component.text("Instant TNT").decoration(TextDecoration.ITALIC, false));
				meta.lore(lore);
			});
		});
		tnt.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		tnt.addItemFlags(ItemFlag.HIDE_ENCHANTS);
		return tnt;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "instant_tnt"), getItemStack())
				.shape
				(
					"TSD",
					"HRH",
					"DST"
				)
				.setIngredient('T', new ItemStack(Material.TNT))
				.setIngredient('S', Material.STRING)
				.setIngredient('D', new ItemStack(Material.DIAMOND))
				.setIngredient('H', Material.TRIPWIRE_HOOK)
				.setIngredient('R', Material.REDSTONE);
	}
}
