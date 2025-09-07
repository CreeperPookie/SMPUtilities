package creeperpookie.smputils;

import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.misc.AttributeDowngradeItem;
import creeperpookie.smputils.items.misc.AttributeUpgradeItem;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.InvalidAttributeException;
import creeperpookie.smputils.util.Utility;
import creeperpookie.smputils.util.enums.AttributeType;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public record AttributeChange(Player player, AttributeType attributeType)
{
	private static final ArrayList<AttributeChange> attributeChanges = new ArrayList<>();

	private double getChange(Attribute attribute)
	{
		return switch (attribute)
		{
			case GENERIC_MOVEMENT_SPEED, GENERIC_FLYING_SPEED -> 0.05;
			case GENERIC_ATTACK_SPEED, GENERIC_ATTACK_KNOCKBACK, GENERIC_KNOCKBACK_RESISTANCE -> 0.1;
			case GENERIC_ATTACK_DAMAGE -> 0.5;
			case GENERIC_ARMOR_TOUGHNESS -> 0.25;
			default -> throw new InvalidAttributeException(attribute);
		};
	}
	
	public void activate(Attribute attribute)
	{
		double change;
		try
		{
			change = getChange(attribute);
		}
		catch (InvalidAttributeException e)
		{
			return;
		}
		ItemStack modifierItem = player.getInventory().getItemInMainHand();
		if (!CustomItem.isCustomItem(modifierItem, attributeType == AttributeType.DOWNGRADE ? AttributeDowngradeItem.class : AttributeUpgradeItem.class))
		{
			for (ItemStack itemStack : player.getInventory())
			{
				if (CustomItem.isCustomItem(modifierItem, attributeType == AttributeType.DOWNGRADE ? AttributeDowngradeItem.class : AttributeUpgradeItem.class))
				{
					modifierItem = itemStack;
					break;
				}
			}
		}
		switch (attributeType)
		{
			case UPGRADE ->
					player.getAttribute(attribute).setBaseValue(player.getAttribute(attribute).getBaseValue() + change);
			case DOWNGRADE ->
					player.getAttribute(attribute).setBaseValue(player.getAttribute(attribute).getBaseValue() - change);
		}
		modifierItem.setAmount(modifierItem.getAmount() - 1);
		player.sendMessage("Successfully " + attributeType.name().toLowerCase() + "d your " + Utility.formatText(attribute.name().substring(7)) + " attribute");
		remove(this);
	}

	public static AttributeChange getAttributeGUIByPlayer(OfflinePlayer player)
	{
		for (AttributeChange attributeChange : attributeChanges)
		{
			if (attributeChange.player().getUniqueId().equals(player.getUniqueId()))
			{
				return attributeChange;
			}
		}
		return null;
	}

	public static void add(AttributeChange attributeChange)
	{
		if (attributeChanges.contains(attributeChange)) return;
		attributeChanges.add(attributeChange);
		Inventory inventory = Bukkit.createInventory(null, 9, Component.text("Attribute Types").color(DefaultTextColor.GOLD));
		inventory.setItem(0, Utility.stringAsItemStack("firework_rocket 1", "Walking Speed"));
		inventory.setItem(1, Utility.stringAsItemStack("elytra 1", "Flying Speed"));
		inventory.setItem(2, Utility.stringAsItemStack("netherite_sword 1", "Attack Speed"));
		inventory.setItem(3, Utility.stringAsItemStack("slime_ball 1", "Knockback"));
		inventory.setItem(4, Utility.stringAsItemStack("shield 1", "Knockback Resistance"));
		inventory.setItem(5, Utility.stringAsItemStack("netherite_axe 1", "Attack Damage"));
		inventory.setItem(6, Utility.stringAsItemStack("netherite_chestplate 1", "Armor Toughness"));
		attributeChange.player().openInventory(inventory);
	}

	public static void remove(AttributeChange attributeChange)
	{
		attributeChanges.remove(attributeChange);
	}

	public static boolean hasPlayer(OfflinePlayer player)
	{
		for (AttributeChange attributeChange : attributeChanges)
		{
			if (attributeChange.player().getUniqueId().equals(player.getUniqueId()))
			{
				return true;
			}
		}
		return false;
	}

	public static void setAttributeByPlayer(OfflinePlayer player, Attribute attribute)
	{
		if (!hasPlayer(player)) return;
		getAttributeGUIByPlayer(player).activate(attribute);
	}
}
