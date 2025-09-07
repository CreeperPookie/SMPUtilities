package creeperpookie.smputils.blocks;

import creeperpookie.smputils.handlers.MailboxHandler;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.misc.MailboxItem;
import creeperpookie.smputils.util.CustomBlock;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Pair;
import creeperpookie.smputils.util.Utility;
import creeperpookie.smputils.util.enums.CustomBlockType;
import de.tr7zw.nbtapi.NBT;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.io.*;
import java.util.*;

import static net.kyori.adventure.text.format.TextDecoration.State.FALSE;

public class Mailbox
{
	public static File configFile;

	private static final ArrayList<Mailbox> mailboxes = new ArrayList<>();

	private final OfflinePlayer owner;
	private final CustomBlock mailbox;
	private ArrayList<Pair<OfflinePlayer, ArrayList<ItemStack>>> incomingMail = new ArrayList<>();

	public Mailbox(OfflinePlayer owner, CustomBlock mailbox)
	{
		this.owner = owner;
		this.mailbox = mailbox;
	}

	public boolean isOwner(OfflinePlayer player)
	{
		return owner.getUniqueId().equals(player.getUniqueId());
	}

	public OfflinePlayer getOwner()
	{
		return owner;
	}

	public CustomBlock getMailbox()
	{
		return mailbox;
	}

	public boolean hasIncomingMail()
	{
		return !incomingMail.isEmpty();
	}

	public ArrayList<Pair<OfflinePlayer, ArrayList<ItemStack>>> getIncomingMail()
	{

		return (ArrayList<Pair<OfflinePlayer, ArrayList<ItemStack>>>) incomingMail.clone();
	}

	private void addIncomingMail(Pair<OfflinePlayer, ArrayList<ItemStack>> incomingMail)
	{
		if (getIncomingMail().contains(incomingMail))
		{
			return;
		}
		this.incomingMail.add(incomingMail);
		saveConfig();
	}

	private void removeIncomingMail(Pair<OfflinePlayer, ArrayList<ItemStack>> incomingMail)
	{
		if (!getIncomingMail().contains(incomingMail))
		{
			return;
		}
		this.incomingMail.remove(incomingMail);
		saveConfig();
	}

	public static Mailbox[] getMailboxes()
	{
		return mailboxes.toArray(new Mailbox[0]);
	}

	public static int getMailboxesCount()
	{
		return mailboxes.size();
	}

	public static Mailbox getMailboxByBlock(Block block)
	{
		for (Mailbox mailbox : mailboxes)
		{
			if (mailbox.getMailbox().getLocation().equals(block.getLocation()))
			{
				return mailbox;
			}
		}
		return null;
	}

	public static Mailbox getMailboxByLocation(Location location)
	{
		for (Mailbox mailbox : mailboxes)
		{
			if (mailbox.getMailbox().getLocation().equals(location))
			{
				return mailbox;
			}
		}
		return null;
	}

	public static boolean playerHasMailbox(OfflinePlayer player)
	{
		for (Mailbox mailbox : mailboxes)
		{
			if (mailbox.isOwner(player))
			{
				return true;
			}
		}
		return false;
	}

	public static Mailbox getPlayerMailbox(OfflinePlayer player)
	{
		for (Mailbox mailbox : mailboxes)
		{
			if (mailbox.isOwner(player))
			{
				return mailbox;
			}
		}
		return null;
	}

	public static void removePlayerMailbox(OfflinePlayer player)
	{
		if (!playerHasMailbox(player))
		{
			return;
		}
		Mailbox playerMailbox = getPlayerMailbox(player);
		CustomBlock.remove(playerMailbox.getMailbox());
		remove(playerMailbox);
		playerMailbox.getMailbox().getLocation().getBlock().setType(Material.AIR);
		playerMailbox.getMailbox().getLocation().getWorld().dropItemNaturally(playerMailbox.getMailbox().getLocation(), CustomItem.getItem(MailboxItem.class).getItemStack());
		saveConfig();
	}

	public static void addIncomingMailByPlayer(OfflinePlayer owner, Pair<OfflinePlayer, ArrayList<ItemStack>> incomingMail)
	{
		if (!playerHasMailbox(owner))
		{
			return;
		}
		getPlayerMailbox(owner).addIncomingMail(incomingMail);
	}

	public static void removeIncomingMailByPlayer(OfflinePlayer owner, Pair<OfflinePlayer, ArrayList<ItemStack>> incomingMail)
	{
		if (!playerHasMailbox(owner))
		{
			return;
		}
		getPlayerMailbox(owner).removeIncomingMail(incomingMail);
	}

	public static ArrayList<ItemStack> getPlayerIncomingMail(OfflinePlayer owner, OfflinePlayer target)
	{
		for (Mailbox mailbox : mailboxes)
		{
			if (mailbox.isOwner(owner))
			{
				for (Pair<OfflinePlayer, ArrayList<ItemStack>> pair : mailbox.getIncomingMail())
				{
					if (pair.getLeft().getUniqueId().equals(target.getUniqueId()))
					{
						return pair.getRight();
					}
				}
			}
		}
		return null;
	}

	public static void add(Mailbox mailbox)
	{
		if (mailboxes.contains(mailbox))
		{
			return;
		}
		mailboxes.add(mailbox);
		CustomBlock.add(mailbox.getMailbox());
		saveConfig();
	}

	public static void remove(Mailbox mailbox)
	{
		if (!mailboxes.contains(mailbox))
		{
			return;
		}
		mailboxes.remove(mailbox);
		CustomBlock.remove(mailbox.getMailbox());
		saveConfig();
	}

	public static void openMainGUI(Player player)
	{
		Inventory inventory = Bukkit.createInventory(null, 9, Component.text(player.getName()).color(DefaultTextColor.BLUE).append(Component.text("'s Mailbox").color(DefaultTextColor.DARK_GREEN)));
		inventory.setItem(0, Utility.stringAsItemStack(CustomBlockType.asMaterial(CustomBlockType.MAILBOX).name() + " 1", "Incoming Mail"));
		inventory.setItem(1, Utility.stringAsItemStack("brown_shulker_box 1", "Send mail"));
		player.openInventory(inventory);
		if (!MailboxHandler.playersInMailboxes.contains(player))
		{
			MailboxHandler.playersInMailboxes.add(player);
		}
	}

	public static void openIncomingGUI(Player player)
	{
		Inventory inventory = Bukkit.createInventory(null, (int) Math.ceil(Mailbox.getPlayerMailbox(player).getIncomingMail().size() / 9.0) * 9, Component.text(player.getName()).color(DefaultTextColor.BLUE).append(Component.text("'s Mailbox").color(DefaultTextColor.DARK_GREEN)));
		for (int i = 0; i < Mailbox.getPlayerMailbox(player).getIncomingMail().size(); i++)
		{
			ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
			SkullMeta skullMeta = (SkullMeta) playerHead.getItemMeta();
			Pair<OfflinePlayer, ArrayList<ItemStack>> playerMail = Mailbox.getPlayerMailbox(player).getIncomingMail().get(i);
			skullMeta.setOwningPlayer(playerMail.getLeft());
			skullMeta.displayName(Component.text(playerMail.getLeft().getName()).decoration(TextDecoration.ITALIC, FALSE));
			playerHead.setItemMeta(skullMeta);
			playerHead.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS);
			inventory.setItem(i, playerHead);
		}
		player.openInventory(inventory);
	}

	public static void openOutgoingGUI(Player player)
	{
		AnvilInventory anvilInventory = (AnvilInventory) player.openAnvil(null, true).getTopInventory();
		anvilInventory.setRepairCost(1);
		player.setLevel(player.getLevel() + 1);
		anvilInventory.setFirstItem(new ItemStack(Material.PAPER));
	}

	public static void loadConfig()
	{
		try
		{
			Scanner mailboxesIn = new Scanner(configFile);
			while (mailboxesIn.hasNextLine())
			{
				String[] mailbox = mailboxesIn.nextLine().split(" ", 6);
				OfflinePlayer owner = Bukkit.getOfflinePlayer(UUID.fromString(mailbox[0]));
				Location location = new Location(Bukkit.getWorld(mailbox[1]), Integer.parseInt(mailbox[2]), Integer.parseInt(mailbox[3]), Integer.parseInt(mailbox[4]));
				String incomingMailData = null;
				if (mailbox.length == 6)
				{
					incomingMailData = mailbox[5];
				}
				Mailbox savedMailbox = new Mailbox(owner, new CustomBlock(CustomBlockType.MAILBOX, location));
				if (incomingMailData != null)
				{
					ArrayList<Pair<OfflinePlayer, ArrayList<ItemStack>>> incomingMail = new ArrayList<>();
					outer: for (String sentItemData : incomingMailData.split("!#\\[\\$%\\$]#!"))
					{
						String[] data = sentItemData.split(":", 4);
						OfflinePlayer sender = Bukkit.getOfflinePlayer(UUID.fromString(data[0]));
						ItemStack sentItem = new ItemStack(Material.matchMaterial(data[1]), Integer.parseInt(data[2]));
						NBT.modify(sentItem, nbt ->
						{
							nbt.mergeCompound(NBT.parseNBT(data[3]));
						});
						for (Pair<OfflinePlayer, ArrayList<ItemStack>> incomingItem : incomingMail)
						{
							if (sender.getUniqueId().equals(incomingItem.getLeft().getUniqueId()))
							{
								incomingItem.getRight().add(sentItem);
								continue outer;
							}
						}
						incomingMail.add(new Pair<>(sender, new ArrayList<>(Collections.singleton(sentItem))));
					}
					savedMailbox.incomingMail = incomingMail;
				}
				mailboxes.add(savedMailbox);
			}
			mailboxesIn.close();
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	public static void saveConfig()
	{
		try (FileWriter fileWriter = new FileWriter(configFile, false))
		{
			fileWriter.write("");
			for (int mailboxIndex = 0; mailboxIndex < getMailboxesCount(); mailboxIndex++)
			{
				Mailbox mailbox = mailboxes.get(mailboxIndex);
				fileWriter.append(mailbox.getOwner().getUniqueId().toString());
				fileWriter.append(" ");
				fileWriter.append(Utility.locationAsString(mailbox.getMailbox().getLocation()));
				for (int incomingMailIndex = 0; incomingMailIndex < mailbox.incomingMail.size(); incomingMailIndex++)
				{
					fileWriter.append(" ");
					for (int incomingMailItemIndex = 0; incomingMailItemIndex < mailbox.incomingMail.get(incomingMailIndex).getRight().size(); incomingMailItemIndex++)
					{
						int finalIncomingMailIndex = incomingMailIndex;
						ItemStack mailedItem = mailbox.incomingMail.get(incomingMailIndex).getRight().get(incomingMailItemIndex);
						NBT.get(mailedItem, nbt ->
						{
							try
							{
								fileWriter.write(mailbox.incomingMail.get(finalIncomingMailIndex).getLeft().getUniqueId() + ":" + mailedItem.getType().name().toLowerCase() + ":" + mailedItem.getAmount() + ":" + nbt.toString());
							}
							catch (IOException e)
							{
								Bukkit.getLogger().severe(e.getMessage());
							}
						});
						if (incomingMailItemIndex < mailbox.incomingMail.get(incomingMailIndex).getRight().size() - 1 && incomingMailIndex < mailbox.incomingMail.size() - 1)
						{
							fileWriter.append("!#[$%$]#!");
						}
					}
					if (incomingMailIndex < mailbox.incomingMail.size() - 1)
					{
						fileWriter.append("!#[$%$]#!");
					}
				}
				if (mailboxIndex < getMailboxesCount() - 1)
				{
					fileWriter.append("\n");
				}
			}
		}
		catch (IOException e)
		{
			Bukkit.getLogger().severe(e.getMessage());
		}
	}
}
