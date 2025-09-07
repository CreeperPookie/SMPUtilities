package creeperpookie.smputils.items.misc;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.util.enums.CustomBlockType;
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

public class MailboxItem implements CustomItem
{
	@Override
	public ItemStack getItemStack()
	{
		ItemStack mailbox = new ItemStack(CustomBlockType.asMaterial(CustomBlockType.MAILBOX));
		NBT.modify(mailbox, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text("Mailbox").decoration(TextDecoration.ITALIC, FALSE)));
		});
		mailbox.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ITEM_SPECIFICS);
		mailbox.addUnsafeEnchantment(Enchantment.ARROW_INFINITE, 1);
		return mailbox;
	}

	@Override
	public Recipe getRecipe()
	{
		return new ShapedRecipe(new NamespacedKey(Main.getInstance(), "mailbox"), getItemStack())
				.shape
				(
						"PCP",
						"CRC",
						"PCP"
				)
				.setIngredient('P', Material.PAPER)
				.setIngredient('C', Material.CHEST)
				.setIngredient('R', Material.REDSTONE);
	}
}
