package creeperpookie.smputils.handlers;

import creeperpookie.smputils.blocks.HiddenBlock;
import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.misc.BlockHiderItem;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Pair;
import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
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

import java.util.ArrayList;
import java.util.Collections;

@SuppressWarnings("DataFlowIssue")
public class HiddenBlockHandler implements Listener
{
	public static final ArrayList<Pair<OfflinePlayer, Block>> playersInHiddenBlocksSelector = new ArrayList<>();

	@EventHandler
	public void serverTickStartEvent(ServerTickStartEvent event)
	{
		ArrayList<HiddenBlock> hiddenBlocksToRemove = new ArrayList<>();
		for (HiddenBlock hiddenBlock : HiddenBlock.getHiddenBlocks())
		{
			for (Player player : Bukkit.getOnlinePlayers())
			{
				if (!hiddenBlock.isOwner(player) && player.getWorld() == hiddenBlock.getLocation().getWorld() && player.getLocation().distanceSquared(hiddenBlock.getLocation()) < Math.pow(50, 2))
				{
					player.sendBlockChange(hiddenBlock.getLocation(), Bukkit.createBlockData(hiddenBlock.getFakeMaterial()));
				}
				else if (hiddenBlock.isOwner(player))
				{
					if (hiddenBlock.getOwner().getName().startsWith(".") && event.getTickNumber() % 10 == 0)
					{
						for (int x = hiddenBlock.getLocation().getBlockX(); x <= hiddenBlock.getLocation().getBlockX() + 1; x++)
						{
							for (int y = hiddenBlock.getLocation().getBlockY(); y <= hiddenBlock.getLocation().getBlockY() + 1; y++)
							{
								for (int z = hiddenBlock.getLocation().getBlockZ(); x <= hiddenBlock.getLocation().getBlockZ() + 1; z++)
								{
									hiddenBlock.getLocation().getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, new ArrayList<>(Collections.singleton(player)), null, x, y, z, 1, 0, 0, 0, 0, new Particle.DustTransition(Color.WHITE, Color.WHITE, 1));
								}
							}
						}
					}
					else
					{
						for (int x = hiddenBlock.getLocation().getBlockX(); x <= hiddenBlock.getLocation().getBlockX() + 1; x++)
						{
							for (int y = hiddenBlock.getLocation().getBlockY(); y <= hiddenBlock.getLocation().getBlockY() + 1; y++)
							{
								for (int z = hiddenBlock.getLocation().getBlockZ(); z <= hiddenBlock.getLocation().getBlockZ() + 1; z++)
								{
									hiddenBlock.getLocation().getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, new Location(hiddenBlock.getLocation().getWorld(), x, y, z), 1, new Particle.DustTransition(Color.WHITE, Color.WHITE, 1));
								}
							}
						}
					}
				}
			}
			if (hiddenBlock.getLocation().getBlock().getType() == Material.AIR)
			{
				hiddenBlocksToRemove.add(hiddenBlock);
			}
		}
		while (!hiddenBlocksToRemove.isEmpty())
		{
			HiddenBlock.remove(hiddenBlocksToRemove.remove(0));
		}
	}

	@EventHandler
	public void playerInteractEvent(PlayerInteractEvent event)
	{
		if (event.getPlayer().isSneaking() && event.getAction() == Action.RIGHT_CLICK_BLOCK && HiddenBlock.isBlockHidden(event.getClickedBlock()) && HiddenBlock.getByBlock(event.getClickedBlock()).isOwner(event.getPlayer()))
		{
			HiddenBlock.removeByBlock(event.getClickedBlock());
			event.getClickedBlock().getLocation().getWorld().dropItemNaturally(event.getClickedBlock().getLocation(), CustomItem.getItem(BlockHiderItem.class).getItemStack());
			for (Player player : Bukkit.getOnlinePlayers())
			{
				if (player.getLocation().distanceSquared(event.getClickedBlock().getLocation()) < Math.pow(50, 2))
				{
					player.sendBlockChange(event.getClickedBlock().getLocation(), event.getClickedBlock().getBlockData());
				}
			}
		}
	}

	@EventHandler
	public void blockPlaceEvent(BlockPlaceEvent event)
	{
		if (CustomItem.isCustomItem(event.getItemInHand(), BlockHiderItem.class))
		{
			event.setCancelled(true);
			HiddenBlock.openMaterialSelectionGUI(event.getPlayer(), event.getBlockAgainst());
		}
	}

	@EventHandler
	public void blockBreakEvent(BlockBreakEvent event)
	{
		if (HiddenBlock.isBlockHidden(event.getBlock()))
		{
			HiddenBlock.removeByBlock(event.getBlock());
			event.getBlock().getLocation().getWorld().dropItemNaturally(event.getBlock().getLocation(), CustomItem.getItem(BlockHiderItem.class).getItemStack());
			for (Player player : Bukkit.getOnlinePlayers())
			{
				if (player.getLocation().distanceSquared(event.getBlock().getLocation()) < Math.pow(50, 2))
				{
					player.sendBlockChange(event.getBlock().getLocation(), event.getBlock().getBlockData());
				}
			}
		}
	}

	@EventHandler
	public void inventoryClickEvent(InventoryClickEvent event)
	{
		ItemStack clickedItem = event.getCurrentItem();
		Player whoClicked = (Player) event.getWhoClicked();
		Inventory openInventory = whoClicked.getOpenInventory().getTopInventory();
		for (var pair : playersInHiddenBlocksSelector)
		{
			if (!MailboxHandler.playersInMailboxes.contains(whoClicked) && pair.getLeft().getUniqueId().equals(whoClicked.getUniqueId()) && event.getClickedInventory() instanceof AnvilInventory && clickedItem != null)
			{
				event.setCancelled(true);
				ItemStack itemStack = clickedItem.clone();
				String name = PlainTextComponentSerializer.plainText().serialize(itemStack.displayName());
				name = name.substring(1, name.length() - 1);
				Material material = Material.matchMaterial(name);
				if (itemStack.getType() != Material.PAPER)
				{
					Bukkit.getScheduler().runTask(Main.getInstance(), () ->
					{
						whoClicked.playSound(event.getWhoClicked(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 10, 0);
						openInventory.clear();
						whoClicked.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
						event.getWhoClicked().sendMessage(Component.text("Please only click the paper in the anvil").color(DefaultTextColor.RED));
						playersInHiddenBlocksSelector.remove(pair);
					});
				}
				else if (material == null || !material.isBlock())
				{
					String finalName = name;
					Bukkit.getScheduler().runTask(Main.getInstance(), () ->
					{
						whoClicked.playSound(event.getWhoClicked(), Sound.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 10, 0);
						openInventory.clear();
						whoClicked.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
						event.getWhoClicked().sendMessage(Component.text("\"").append(Component.text(finalName)).append(Component.text("\"")).appendSpace().append(Component.text("is not a valid material").color(DefaultTextColor.RED)));
						playersInHiddenBlocksSelector.remove(pair);
					});
				}
				else if (itemStack.getType() == Material.PAPER && material.isBlock())
				{
					HiddenBlock.add(new HiddenBlock(pair.getLeft(), pair.getRight(), material));
					Bukkit.getScheduler().runTask(Main.getInstance(), () ->
					{
						openInventory.clear();
						whoClicked.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
						playersInHiddenBlocksSelector.remove(pair);
						whoClicked.playSound(whoClicked, Sound.BLOCK_NOTE_BLOCK_PLING, SoundCategory.PLAYERS, 10, 1.5f);
						Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> whoClicked.playSound(whoClicked, Sound.BLOCK_NOTE_BLOCK_PLING, SoundCategory.PLAYERS, 10, 2f), 2);
					});
				}
				break;
			}
		}
	}

	@EventHandler
	public void inventoryCloseEvent(InventoryCloseEvent event)
	{
		for (Pair<OfflinePlayer, Block> pair : playersInHiddenBlocksSelector)
		{
			if (!MailboxHandler.playersInMailboxes.contains(pair.getLeft()) && pair.getLeft().getUniqueId().equals(event.getPlayer().getUniqueId()) && event.getInventory() instanceof AnvilInventory)
			{
				event.getInventory().clear();
			}
		}
	}
}
