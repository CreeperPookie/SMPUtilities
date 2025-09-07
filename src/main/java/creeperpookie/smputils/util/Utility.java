package creeperpookie.smputils.util;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.misc.InstantTNTItem;
import de.tr7zw.nbtapi.NBT;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;

import static net.kyori.adventure.text.format.TextDecoration.State.FALSE;

public class Utility
{
	public static String formatText(String message)
	{
		StringBuilder newMessage = new StringBuilder();
		String[] itemTypeSegments = message.split("_");
		for (int i = 0; i < itemTypeSegments.length; i++)
		{
			if (itemTypeSegments[i].equalsIgnoreCase("to") || itemTypeSegments[i].equalsIgnoreCase("and") || itemTypeSegments[i].equalsIgnoreCase("or") || itemTypeSegments[i].equalsIgnoreCase("a"))
			{
				itemTypeSegments[i] = itemTypeSegments[i].toLowerCase();
			}
			else
			{
				itemTypeSegments[i] = itemTypeSegments[i].substring(0, 1).toUpperCase() + itemTypeSegments[i].substring(1).toLowerCase();
			}
			newMessage.append(itemTypeSegments[i]);
			if (i < itemTypeSegments.length - 1)
			{
				newMessage.append(" ");
			}
		}
		return newMessage.toString();
	}

	public static <T> boolean arrayContains(T[] array, T value)
	{
		for (T arrayValue : array)
		{
			if (array instanceof String[] && value instanceof String && ((String) arrayValue).equalsIgnoreCase((String) value))
			{
				return true;
			}
			else if (arrayValue.equals(value))
			{
				return true;
			}
		}
		return false;
	}

	public static boolean areaContainsBlock(Location pos1, Location pos2, Block block)
	{
		boolean withinX = false;
		boolean withinY = false;
		boolean withinZ = false;
		if (pos2.getBlockX() < pos1.getBlockX())
		{
			for (int x = pos1.getBlockX(); x >= pos2.getBlockX(); x--)
			{
				if (x == block.getLocation().getBlockX())
				{
					withinX = true;
					break;
				}
			}
		}
		else if (pos1.getBlockX() == pos2.getBlockX() && block.getLocation().getBlockX() == pos1.getBlockX())
		{
			withinX = true;
		}
		else if (pos2.getBlockX() > pos1.getBlockX())
		{
			for (int x = pos1.getBlockX(); x <= pos2.getBlockX(); x++)
			{
				if (x == block.getLocation().getBlockX())
				{
					withinX = true;
					break;
				}
			}
		}
		if (!withinX)
		{
			return false;
		}
		else if (pos2.getBlockY() < pos1.getBlockY())
		{
			for (int y = pos1.getBlockY(); y >= pos2.getBlockY(); y--)
			{
				if (y == block.getLocation().getBlockY())
				{
					withinY = true;
					break;
				}
			}
		}
		else if (pos1.getBlockY() == pos2.getBlockY() && block.getLocation().getBlockY() == pos1.getBlockY())
		{
			withinY = true;
		}
		else if (pos2.getBlockY() > pos1.getBlockY())
		{
			for (int y = pos1.getBlockY(); y <= pos2.getBlockY(); y++)
			{
				if (y == block.getLocation().getBlockY())
				{
					withinY = true;
					break;
				}
			}
		}
		if (!withinY)
		{
			return false;
		}
		else if (pos2.getBlockZ() < pos1.getBlockZ())
		{
			for (int z = pos1.getBlockZ(); z >= pos2.getBlockZ(); z--)
			{
				if (z == block.getLocation().getBlockZ())
				{
					withinZ = true;
					break;
				}
			}
		}
		else if (pos1.getBlockZ() == pos2.getBlockZ() && block.getLocation().getBlockZ() == pos1.getBlockZ())
		{
			withinZ = true;
		}
		else if (pos2.getBlockZ() > pos1.getBlockZ())
		{
			for (int z = pos1.getBlockZ(); z <= pos2.getBlockZ(); z++)
			{
				if (z == block.getLocation().getBlockZ())
				{
					withinZ = true;
					break;
				}
			}
		}
		return withinZ;
	}

	public static String locationAsString(Location location)
	{
		return locationAsString(location, true, true);
	}

	public static String locationAsString(Location location, boolean asBlock, boolean withWorldName)
	{
		String output = "";
		if (withWorldName)
		{
			output += location.getWorld().getName() + " ";
		}
		if (asBlock)
		{
			output += location.getBlockX() + " " + location.getBlockY() + " " + location.getBlockZ();
		}
		else
		{
			output += location.getX() + " " + location.getY() + " " + location.getZ();
		}
		return output;
	}

	public static Location stringAsLocation(World world, String location) // valid formats: "world, x, y, z"; "world,x,y,z"; "world x y z" |
	{
		if (world == null || location == null)
		{
			return null;
		}
		String[] type1 = location.split(", ");
		if (type1.length != 3)
		{
			String[] type2 = location.split(",");
			if (type2.length != 3)
			{
				String[] type3 = location.split(" ");
				if (type3.length != 3)
				{
					return null;
				}
				double x, y, z;
				try
				{
					x = Double.parseDouble(type3[0]);
					y = Double.parseDouble(type3[1]);
					z = Double.parseDouble(type3[2]);
				}
				catch (NumberFormatException e)
				{
					return null;
				}
				return new Location(world, x, y, z);
			}
			else
			{
				double x, y, z;
				try
				{
					x = Double.parseDouble(type2[0]);
					y = Double.parseDouble(type2[1]);
					z = Double.parseDouble(type2[2]);
				}
				catch (NumberFormatException e)
				{
					return null;
				}
				return new Location(world, x, y, z);
			}
		}
		else
		{
			double x, y, z;
			try
			{
				x = Double.parseDouble(type1[0]);
				y = Double.parseDouble(type1[1]);
				z = Double.parseDouble(type1[2]);
			}
			catch (NumberFormatException e)
			{
				return null;
			}
			return new Location(world, x, y, z);
		}
	}

	public static ItemStack stringAsItemStack(String itemStack)
	{
		String materialName = itemStack.split(", ")[0];
		if (materialName.equals(itemStack))
		{
			materialName = itemStack.split(",")[0];
			if (materialName.equals(itemStack))
			{
				materialName = itemStack.split(" ")[0];
				if (materialName.equals(itemStack))
				{
					throw new InvalidNameException("String " + itemStack + " is not a valid material");
				}
			}
		}
		return stringAsItemStack(itemStack, formatText(materialName));
	}
	
	public static ItemStack stringAsItemStack(String itemStack, String name)
	{
		return stringAsItemStack(itemStack, name, new ArrayList<>());
	}

	public static ItemStack stringAsItemStack(String itemStack, String name, ArrayList<Component> lore) // valid formats: "material, count"; "material,count"; "material count"
	{
		if (itemStack == null)
		{
			return null;
		}
		String[] type1 = itemStack.split(", ");
		if (type1.length != 2)
		{
			String[] type2 = itemStack.split(",");
			if (type2.length != 2)
			{
				String[] type3 = itemStack.split(" ");
				if (type3.length != 2)
				{
					return null;
				}
				Material material = Material.matchMaterial(type3[0]);
				if (material == null)
				{
					return null;
				}
				int count;
				try
				{
					count = Integer.parseInt(type3[1]);
				}
				catch (NumberFormatException e)
				{
					return null;
				}
				ItemStack item = new ItemStack(material, count);
				NBT.modify(item, nbt ->
				{
					nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text(name).decoration(TextDecoration.ITALIC, FALSE)));
				});
				if (!lore.isEmpty())
				{
					item.lore(lore);
				}
				item.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES);
				return item;
			}
			else
			{
				Material material = Material.matchMaterial(type2[0]);
				if (material == null)
				{
					return null;
				}
				int count;
				try
				{
					count = Integer.parseInt(type2[1]);
				}
				catch (NumberFormatException e)
				{
					return null;
				}
				ItemStack item = new ItemStack(material, count);
				NBT.modify(item, nbt ->
				{
					nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text(name).decoration(TextDecoration.ITALIC, FALSE)));
				});
				if (!lore.isEmpty())
				{
					item.lore(lore);
				}
				item.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES);
				return item;
			}
		}
		else
		{
			Material material = Material.matchMaterial(type1[0]);
			if (material == null)
			{
				return null;
			}
			int count;
			try
			{
				count = Integer.parseInt(type1[1]);
			}
			catch (NumberFormatException e)
			{
				return null;
			}
			ItemStack item = new ItemStack(material, count);
			NBT.modify(item, nbt ->
			{
				nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text(name).decoration(TextDecoration.ITALIC, FALSE)));
			});
			if (!lore.isEmpty())
			{
				item.lore(lore);
			}
			item.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS, ItemFlag.HIDE_ATTRIBUTES);
			return item;
		}
	}

	public static PotionEffect stringAsPotion(String potion) // valid formats: "type, duration, amplifier"; "type,duration,amplifier"; "type duration amplifier";;
	{
		if (potion == null)
		{
			return null;
		}
		String[] type1 = potion.split(", ");
		if (type1.length != 3)
		{
			String[] type2 = potion.split(",");
			if (type2.length != 3)
			{
				String[] type3 = potion.split(" ");
				if (type3.length != 3)
				{
					return null;
				}
				PotionEffectType potionEffectType = PotionEffectType.getByName(type3[0]);
				if (potionEffectType == null)
				{
					return null;
				}
				int duration, amplifier;
				try
				{
					duration = Integer.parseInt(type3[1]);
					amplifier = Integer.parseInt(type3[2]);
				}
				catch (NumberFormatException e)
				{
					return null;
				}
				return potionEffectType.createEffect(duration, amplifier);
			}
			else
			{
				PotionEffectType potionEffectType = PotionEffectType.getByName(type2[0]);
				if (potionEffectType == null)
				{
					return null;
				}
				int duration, amplifier;
				try
				{
					duration = Integer.parseInt(type2[1]);
					amplifier = Integer.parseInt(type2[2]);
				}
				catch (NumberFormatException e)
				{
					return null;
				}
				return potionEffectType.createEffect(duration, amplifier);
			}
		}
		else
		{
			PotionEffectType potionEffectType = PotionEffectType.getByName(type1[0]);
			if (potionEffectType == null)
			{
				return null;
			}
			int duration, amplifier;
			try
			{
				duration = Integer.parseInt(type1[1]);
				amplifier = Integer.parseInt(type1[2]);
			}
			catch (NumberFormatException e)
			{
				return null;
			}
			return potionEffectType.createEffect(duration, amplifier);
		}
	}

	public static ItemStack[] getItemsFromRecipe(ShapedRecipe recipe)
	{
		ArrayList<ItemStack> items = new ArrayList<>();
		for (int i = 0; i < 3; i++)
		{
			if (i >= recipe.getShape().length)
			{
				for (int j = 0; j < 3; j++)
				{
					items.add(new ItemStack(Material.AIR));
				}
				continue;
			}
			for (int j = 0; j < recipe.getShape()[i].length(); j++)
			{
				items.add(recipe.getIngredientMap().get(recipe.getShape()[i].charAt(j)));
			}
		}
		return items.toArray(ItemStack[]::new);
	}

	public static BlockFace vectorAsBlockFace(Vector vector)
	{
		BlockFace[] values = {BlockFace.NORTH, BlockFace.EAST, BlockFace.WEST, BlockFace.SOUTH};
		double[] value = {-vector.getZ(), vector.getX(), -vector.getX(), vector.getZ()};
		int index = 0;
		double max = value[0];
		for (int i = 1; i < value.length; i++)
		{
			if (value[i] > max)
			{
				max = value[i];
				index = i;
			}
		}
		return values[index];
	}

	public static boolean isPassenger(Player player)
	{
		for (Entity entity : player.getWorld().getEntities())
		{
			if (entity != player && entity.getPassengers().contains(player))
			{
				return true;
			}
		}
		return false;
	}

	public static boolean isPlayerCritAttacking(Player player)
	{
		return player.getFallDistance() > 0
				&& player.getLocation().toBlockLocation().getBlock().getType() != Material.LADDER
				&& !player.getLocation().toBlockLocation().getBlock().getType().name().contains("VINE")
				&& !player.isInWater()
				&& !player.hasPotionEffect(PotionEffectType.BLINDNESS)
				&& !player.hasPotionEffect(PotionEffectType.SLOW_FALLING)
				&& !isPassenger(player)
				&& !player.isFlying()
				&& player.getAttackCooldown() >= 0.9;
	}

	public static double getAttackDamage(ItemStack item, LivingEntity target, Collection<PotionEffect> activePotionEffects, boolean isCriticalHit)
	{
		double finalDamage = switch (item.getType())
		{
			case WOODEN_PICKAXE -> 2;
			case WOODEN_AXE, DIAMOND_SWORD -> 7;
			case WOODEN_SWORD, IRON_PICKAXE -> 4;
			case WOODEN_SHOVEL -> 2.5;
			case STONE_PICKAXE -> 3;
			case STONE_AXE, IRON_AXE, DIAMOND_AXE, TRIDENT -> 9;
			case STONE_SWORD, DIAMOND_PICKAXE -> 5;
			case STONE_SHOVEL -> 3.5;
			case IRON_SWORD, NETHERITE_PICKAXE -> 6;
			case IRON_SHOVEL -> 4.5;
			case DIAMOND_SHOVEL -> 5.5;
			case NETHERITE_AXE -> 10;
			case NETHERITE_SWORD -> 8;
			case NETHERITE_SHOVEL -> 6.5;
			default -> 1;
		};
		for (PotionEffect potionEffect : activePotionEffects)
		{
			PotionEffectType potionEffectType = potionEffect.getType();
			if (potionEffectType.equals(PotionEffectType.INCREASE_DAMAGE))
			{
				if (potionEffect.getAmplifier() < 0)
				{
					return 0;
				}
				finalDamage += (3 * (potionEffect.getAmplifier() + 1));
			}
			if (potionEffectType.equals(PotionEffectType.WEAKNESS))
			{
				if (potionEffect.getAmplifier() < 0)
				{
					return 0;
				}
				finalDamage -= (4 * (potionEffect.getAmplifier() + 1));
			}
		}
		if (isCriticalHit)
		{
			finalDamage *= 1.5;
		}
		for (Enchantment enchantment : item.getEnchantments().keySet())
		{
			int level = item.getEnchantmentLevel(enchantment);
			if (enchantment.equals(Enchantment.FIRE_ASPECT))
			{
				Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> target.setFireTicks((80 * level) - 20), 20);
			}
			if (enchantment.equals(Enchantment.DAMAGE_ALL))
			{
				finalDamage += (0.5 * Math.max(0, level - 1)) + 1.0;
			}
			if ((enchantment.equals(Enchantment.DAMAGE_UNDEAD) && target.getCategory() == EntityCategory.UNDEAD) || (enchantment.equals(Enchantment.DAMAGE_ARTHROPODS) && target.getCategory() == EntityCategory.ARTHROPOD))
			{
				finalDamage += level * 2.5;
			}
		}
		return finalDamage;
	}

	public static String formatPlayerList(Player... players)
	{
		if (players.length == 1)
		{
			return players[0].getName();
		}
		StringBuilder playerList = new StringBuilder();
		for (int i = 0; i < players.length; i++)
		{
			playerList.append(players[i].getName());
			if (i == 0 && players.length == 2)
			{
				playerList.append(" and ");
			}
			else if (i < players.length - 2)
			{
				playerList.append(", ");
			}
			else if (i == players.length - 2)
			{
				playerList.append(", and ");
			}
		}
		return playerList.toString();
	}

	public static void spawnInstantTNT(Location location, int amount)
	{
		Item item = location.getWorld().dropItem(location, CustomItem.getItem(InstantTNTItem.class).getItemStack());
		ItemStack itemData = item.getItemStack();
		itemData.setAmount(amount);
		item.setItemStack(itemData);
	}
}
