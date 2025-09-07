package creeperpookie.smputils.handlers;

import creeperpookie.smputils.CustomNameColor;
import creeperpookie.smputils.blocks.Mailbox;
import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.misc.MailboxItem;
import creeperpookie.smputils.util.CustomBlock;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Pair;
import creeperpookie.smputils.util.Utility;
import creeperpookie.smputils.util.enums.CustomBlockType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;

public class MailboxHandler implements Listener
{
	public static final ArrayList<Pair<OfflinePlayer, OfflinePlayer>> playersSendingMail = new ArrayList<>();
	public static final ArrayList<OfflinePlayer> playersInMailboxes = new ArrayList<>();

	@EventHandler
	public void blockPlaceEvent(BlockPlaceEvent event)
	{
		if (CustomItem.isCustomItem(event.getItemInHand(), MailboxItem.class))
		{
			if (Mailbox.playerHasMailbox(event.getPlayer()))
			{
				event.setCancelled(true);
				event.getPlayer().playSound(event.getPlayer(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 10, 0);
				event.getPlayer().sendMessage(Component.text("You already placed a mailbox! (location: " + Utility.locationAsString(Mailbox.getPlayerMailbox(event.getPlayer()).getMailbox().getLocation()) + ")").color(DefaultTextColor.RED));
			}
			else
			{
				Mailbox.add(new Mailbox(event.getPlayer(), new CustomBlock(CustomBlockType.MAILBOX, event.getBlockPlaced().getLocation())));
			}
		}
	}

	@EventHandler
	public void blockBreakEvent(BlockBreakEvent event)
	{
		if (CustomBlock.isCustomBlock(event.getBlock()) && CustomBlock.getCustomBlockByBlock(event.getBlock()).getBlockType() == CustomBlockType.MAILBOX)
		{
			if (!Mailbox.getMailboxByBlock(event.getBlock()).isOwner(event.getPlayer()))
			{
				event.setCancelled(true);
				event.getPlayer().playSound(event.getPlayer(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 10, 0);
				event.getPlayer().sendMessage(Component.text("You are not the owner of that mailbox! (" + Mailbox.getMailboxByBlock(event.getBlock()).getOwner().getName() + ")").color(DefaultTextColor.RED));
			}
			else
			{
				Mailbox.removePlayerMailbox(event.getPlayer());
			}
		}
	}

	@EventHandler
	public void playerInteractEvent(PlayerInteractEvent event)
	{
		if (event.getAction() == Action.RIGHT_CLICK_BLOCK && CustomBlock.isCustomBlock(event.getClickedBlock()) && CustomBlock.getCustomBlockByBlock(event.getClickedBlock()).getBlockType() == CustomBlockType.MAILBOX)
		{
			event.setCancelled(true);
			if (Mailbox.getMailboxByBlock(event.getClickedBlock()).isOwner(event.getPlayer()))
			{
				event.setCancelled(true);
				Mailbox.openMainGUI(event.getPlayer());
			}
			else
			{
				event.getPlayer().playSound(event.getPlayer(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 10, 0);
				event.getPlayer().sendMessage(Component.text("You cannot open other players' mailboxes!").color(DefaultTextColor.RED));
			}
		}
	}

	@EventHandler
	public void inventoryClickEvent(InventoryClickEvent event)
	{
		if (event.getCurrentItem() == null) return;
		ItemStack clickedItem = event.getCurrentItem();
		ItemStack itemOnCursor = event.getCursor();
		Inventory openInventory = event.getWhoClicked().getOpenInventory().getTopInventory();
		Player whoClicked = (Player) event.getWhoClicked();
		if (playersInMailboxes.contains(whoClicked))
		{
			if (clickedItem.equals(Utility.stringAsItemStack(CustomBlockType.asMaterial(CustomBlockType.MAILBOX).name() + " 1", "Incoming Mail")) || itemOnCursor.equals(Utility.stringAsItemStack(CustomBlockType.asMaterial(CustomBlockType.MAILBOX).name() + " 1", "Incoming Mail")))
			{
				event.setCancelled(true);
				Bukkit.getScheduler().runTask(Main.getInstance(), () -> whoClicked.closeInventory(InventoryCloseEvent.Reason.PLUGIN));
				if (!Mailbox.getPlayerMailbox(whoClicked).hasIncomingMail())
				{
					whoClicked.playSound(event.getWhoClicked(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 10, 0);
					event.getWhoClicked().sendMessage(Component.text("You don't have any incoming mail!").color(DefaultTextColor.RED));
					playersInMailboxes.remove(whoClicked);
				}
				else
				{
					Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> Mailbox.openIncomingGUI(whoClicked), 1);
				}
			}
			else if (clickedItem.equals(Utility.stringAsItemStack("brown_shulker_box 1", "Send mail")) || itemOnCursor.equals(Utility.stringAsItemStack("brown_shulker_box 1", "Send mail")))
			{
				event.setCancelled(true);
				Bukkit.getScheduler().runTask(Main.getInstance(), () ->
				{
					openInventory.clear();
					event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				});
				Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> Mailbox.openOutgoingGUI(whoClicked), 1);
			}
			else if (clickedItem.getType() == Material.PLAYER_HEAD || itemOnCursor.getType() == Material.PLAYER_HEAD)
			{
				openInventory.clear();
				ItemStack itemStack = ((itemOnCursor.getAmount() == 0 || itemOnCursor.getType() == Material.AIR) ? clickedItem : itemOnCursor).clone();
				Bukkit.getScheduler().runTask(Main.getInstance(), () -> event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN));
				Bukkit.getScheduler().runTaskLater(Main.getInstance(), () ->
				{
					ArrayList<ItemStack> receivedItems = Mailbox.getPlayerIncomingMail(whoClicked, ((SkullMeta) itemStack.getItemMeta()).getOwningPlayer());
					Inventory inventory = Bukkit.createInventory(null, (int) Math.ceil(receivedItems.size() / 9.0) * 9, Component.text("Sent items"));
					for (int i = 0; i < receivedItems.size(); i++)
					{
						inventory.setItem(i, receivedItems.get(i));
					}
					whoClicked.openInventory(inventory);
					Mailbox.removeIncomingMailByPlayer(whoClicked, new Pair<>(((SkullMeta) itemStack.getItemMeta()).getOwningPlayer(), receivedItems));
					playersInMailboxes.remove(whoClicked);
				}, 1);
			}
			else if (event.getClickedInventory() instanceof AnvilInventory)
			{
				ItemStack itemStack = (itemOnCursor.getType().equals(Material.AIR) ? clickedItem : itemOnCursor).clone();
				String name = PlainTextComponentSerializer.plainText().serialize(itemStack.displayName());
				name = name.substring(1, name.length() - 1);
				OfflinePlayer target = Bukkit.getOfflinePlayer(name);
				if (!Mailbox.playerHasMailbox(target))
				{
					whoClicked.playSound(event.getWhoClicked(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 5, 0);
					Bukkit.getScheduler().runTask(Main.getInstance(), () -> event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN));
					event.getWhoClicked().sendMessage(Component.text(target.getName() + " hasn't set up their mailbox yet!").color(DefaultTextColor.RED));
					playersInMailboxes.remove(whoClicked);
					openInventory.clear();
				}
				else
				{
					openInventory.clear();
					Bukkit.getScheduler().runTask(Main.getInstance(), () -> event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN));
					Bukkit.getScheduler().runTaskLater(Main.getInstance(), () ->
					{
						Inventory inventory = Bukkit.createInventory(null, 27, Component.text("Put items here"));
						event.getWhoClicked().openInventory(inventory);
						if (!playersSendingMail.contains(new Pair<>((OfflinePlayer) whoClicked, target)))
						{
							playersSendingMail.add(new Pair<>(whoClicked, target));
						}
					}, 2);
				}
			}
		}
	}

	@EventHandler
	public void inventoryCloseEvent(InventoryCloseEvent event)
	{
		Inventory topInventory = event.getPlayer().getOpenInventory().getTopInventory();
		if (playersInMailboxes.contains((Player) event.getPlayer()) && topInventory instanceof AnvilInventory)
		{
			topInventory.clear();
		}
		if (event.getReason() != InventoryCloseEvent.Reason.PLUGIN)
		{
			playersInMailboxes.remove(((Player) event.getPlayer()));
		}
		for (Pair<OfflinePlayer, OfflinePlayer> pair : playersSendingMail)
		{
			if (pair.getLeft().getUniqueId().equals(event.getPlayer().getUniqueId()))
			{
				ArrayList<ItemStack> items = new ArrayList<>();
				for (ItemStack itemStack : topInventory)
				{
					if (itemStack != null && itemStack.getType() != Material.AIR)
					{
						items.add(itemStack.clone());
					}
				}
				Mailbox.addIncomingMailByPlayer(pair.getRight(), new Pair<>(((Player) event.getPlayer()), items));
				topInventory.clear();
				((Player) event.getPlayer()).playSound(event.getPlayer(), Sound.BLOCK_NOTE_BLOCK_PLING, SoundCategory.PLAYERS, 10, 1.5f);
				Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> ((Player) event.getPlayer()).playSound(event.getPlayer(), Sound.BLOCK_NOTE_BLOCK_PLING, SoundCategory.PLAYERS, 10, 2f), 2);
				event.getPlayer().sendMessage(Component.text("Successfully sent mail to").color(DefaultTextColor.GREEN).appendSpace().append(CustomNameColor.hasCustomColor(pair.getRight()) ? CustomNameColor.getFormattedPlayerName(pair.getRight()) : Component.text(pair.getRight().getName())));
				playersSendingMail.remove(pair);
				break;
			}
		}
	}
}
