package creeperpookie.smputils.handlers;

import creeperpookie.smputils.Claim;
import creeperpookie.smputils.Main;
import creeperpookie.smputils.PlayerSitStatus;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.misc.InstantTNTItem;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Pair;
import creeperpookie.smputils.util.Utility;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.HashMap;

public class BlockHandler implements Listener
{
	public static final HashMap<OfflinePlayer, Pair<Block, Long>> lastBlockPlaced = new HashMap<>();

	@EventHandler
	public void blockPlaceEvent(BlockPlaceEvent event)
	{
		for (Claim claim : Claim.getClaims())
		{
			if (event.canBuild() && claim.includesBlock(event.getBlockPlaced()) && (event.getPlayer() != claim.getClaimOwner() && !event.getPlayer().hasPermission("smphandler.claims.override")))
			{
				event.setCancelled(true);
				event.getPlayer().sendMessage(Component.text("You do not have permission to build in this area!").color(DefaultTextColor.RED));
				return;
			}
			else if (lastBlockPlaced.containsKey(event.getPlayer()) && SMPHandler.isPlayerNotTrusted(event.getPlayer()) && System.currentTimeMillis() - lastBlockPlaced.get(event.getPlayer()).getRight() < 250)
			{
				event.setCancelled(true);
				event.getPlayer().sendMessage(Component.text("You cannot place blocks that quickly!").color(DefaultTextColor.RED));
				return;
			}
		}
		if (Main.isMaterialBlacklisted(event.getBlockPlaced().getType()) && SMPHandler.isPlayerNotTrusted(event.getPlayer()))
		{
			event.setCancelled(true);
			event.getPlayer().sendMessage(Component.text("You are not allowed to place " + Utility.formatText(event.getBlockPlaced().getType().name()) + "!").color(DefaultTextColor.RED));
			return;
		}
		else if (CustomItem.isCustomItem(event.getItemInHand(), InstantTNTItem.class))
		{
			event.setCancelled(true);
			event.getItemInHand().setAmount(event.getItemInHand().getAmount() - 1);
			Utility.spawnInstantTNT(event.getBlockPlaced().getLocation(), event.getItemInHand().getAmount());
		}
		else if (event.getBlockPlaced().getType().name().contains("COMMAND_BLOCK") && !Main.commandBlockLocations.contains(event.getBlockPlaced().getLocation()))
		{
			Main.commandBlockLocations.add(event.getBlockPlaced().getLocation());
		}
		else if ((event.getBlockPlaced().getType() == Material.CHEST || event.getBlockPlaced().getType() == Material.TRAPPED_CHEST || event.getBlockPlaced().getType() == Material.BARREL || event.getBlockPlaced().getType() == Material.HOPPER || event.getBlockPlaced().getType() == Material.DROPPER || event.getBlockPlaced().getType() == Material.DISPENSER || event.getBlockPlaced().getType().name().contains("FURNACE") || event.getBlockPlaced().getType() == Material.SMOKER || event.getBlockPlaced().getType().name().contains("SHULKER_BOX") || event.getBlockPlaced().getType() == Material.BREWING_STAND) && !Main.containerLocations.contains(event.getBlockPlaced().getLocation()))
		{
			Main.containerLocations.add(event.getBlockPlaced().getLocation());
		}
		lastBlockPlaced.put(event.getPlayer(), new Pair<>(event.getBlock(), System.currentTimeMillis()));
	}

	@EventHandler
	public void blockBreakEvent(BlockBreakEvent event)
	{
		for (Claim claim : Claim.getClaims())
		{
			if (claim.includesBlock(event.getBlock()) && (event.getPlayer() != claim.getClaimOwner() && !event.getPlayer().hasPermission("smphandler.claims.override")))
			{
				event.setCancelled(true);
			}
			else if (!claim.includesBlock(event.getBlock()) && isOre(event.getBlock().getType()))
			{
				removeSurroundingOres(event.getBlock());
			}
		}
		Main.commandBlockLocations.remove(event.getBlock().getLocation());
		Main.containerLocations.remove(event.getBlock().getLocation());
	}

	@EventHandler
	public void blockBurnEvent(BlockBurnEvent event)
	{
		for (Claim claim : Claim.getClaims())
		{
			if (claim.includesBlock(event.getBlock()))
			{
				event.setCancelled(true);
			}
		}
	}

	@EventHandler
	public void blockPistonExtendEvent(BlockPistonExtendEvent event)
	{
		for (Claim claim : Claim.getClaims())
		{
			for (Block block : event.getBlocks())
			{
				if (claim.includesBlock(block))
				{
					event.setCancelled(true);
					return;
				}
			}
		}
		for (Block block : event.getBlocks())
		{
			if (block.getType().name().contains("SHULKER_BOX"))
			{
				Main.containerLocations.remove(block.getLocation());
			}
		}
	}

	@EventHandler
	public void blockPistonRetractEvent(BlockPistonRetractEvent event)
	{
		for (Claim claim : Claim.getClaims())
		{
			for (Block block : event.getBlocks())
			{
				if (claim.includesBlock(block))
				{
					event.setCancelled(true);
					return;
				}
			}
		}
	}

	@EventHandler
	public void playerInteractEvent(PlayerInteractEvent event)
	{
		if (event.getAction() == Action.RIGHT_CLICK_BLOCK)
		{
			Block clickedBlock = event.getClickedBlock();
			if (PlayerSitStatus.getPlayerStatus(event.getPlayer()) && clickedBlock.getType().name().contains("STAIR") || clickedBlock.getType().name().contains("SLAB") || clickedBlock.getType().name().contains("CARPET"))
			{
				Arrow seat = (Arrow) clickedBlock.getWorld().spawnEntity(clickedBlock.getLocation().toCenterLocation(), EntityType.ARROW);
				seat.setHitSound(Sound.INTENTIONALLY_EMPTY);
				seat.setGravity(false);
				seat.setPersistent(true);
				seat.addPassenger(event.getPlayer());
			}
			else if (clickedBlock.getType().name().contains("COMMAND_BLOCK") && !Main.commandBlockLocations.contains(clickedBlock.getLocation()))
			{
				Main.commandBlockLocations.add(clickedBlock.getLocation());
			}
			else if ((clickedBlock.getType() == Material.CHEST || clickedBlock.getType() == Material.TRAPPED_CHEST || clickedBlock.getType() == Material.BARREL || clickedBlock.getType() == Material.HOPPER || clickedBlock.getType() == Material.DROPPER || clickedBlock.getType() == Material.DISPENSER || clickedBlock.getType().name().contains("FURNACE") || clickedBlock.getType() == Material.SMOKER || clickedBlock.getType().name().contains("SHULKER_BOX") || clickedBlock.getType() == Material.BREWING_STAND) && Main.containerLocations.contains(clickedBlock.getLocation()))
			{
				Main.containerLocations.add(clickedBlock.getLocation());
			}
		}
	}

	private void removeSurroundingOres(Block block)
	{
		if (block.getType() == Material.AIR)
		{
			return;
		}
		Bukkit.getConsoleSender().sendMessage("Attempting to recursively remove ores, blockLocation=" + Utility.locationAsString(block.getLocation()));
		Material oreType = block.getType();
		block.breakNaturally();
		block.setType(Material.AIR);
		for (int x = block.getX() - 1; x <= block.getX() + 1; x++)
		{
			for (int y = block.getY() - 1; y <= block.getY() + 1; y++)
			{
				for (int z = block.getZ() - 1; z <= block.getZ() + 1; z++)
				{
					if (!block.getLocation().equals(new Location(block.getWorld(), x, y, z)) && isOre(oreType) && block.getWorld().getBlockAt(x, y, z).getType() == oreType)
					{
						removeSurroundingOres(block, block.getWorld().getBlockAt(x, y, z), 1);
					}
				}
			}
		}

	}
	
	private void removeSurroundingOres(Block lastBlock, Block block, int level)
	{
		if (level > 250)
		{
			return;
		}
		if (lastBlock.getLocation().equals(block.getLocation()))
		{
			return;
		}
		else if (block.getType() == Material.AIR)
		{
			return;
		}
		Bukkit.getConsoleSender().sendMessage("Attempting to recursively remove ores, blockLocation=" + Utility.locationAsString(block.getLocation()));
		Material oreType = block.getType();
		block.breakNaturally();
		block.setType(Material.AIR);
		for (int x = block.getX() - 1; x <= block.getX() + 1; x++)
		{
			for (int y = block.getY() - 1; y <= block.getY() + 1; y++)
			{
				for (int z = block.getZ() - 1; z <= block.getZ() + 1; z++)
				{
					if (!block.getLocation().equals(new Location(block.getWorld(), x, y, z)) && isOre(oreType) && block.getWorld().getBlockAt(x, y, z).getType() == oreType)
					{
						removeSurroundingOres(block, block.getWorld().getBlockAt(x, y, z), level + 1);
					}
				}
			}
		}
	}

	private boolean isOre(Material material)
	{
		return switch (material)
		{
			case COAL_ORE,
				IRON_ORE,
				GOLD_ORE,
				LAPIS_ORE,
				REDSTONE_ORE,
				DIAMOND_ORE,
				EMERALD_ORE,
				DEEPSLATE_COAL_ORE,
				DEEPSLATE_IRON_ORE,
				DEEPSLATE_GOLD_ORE,
				DEEPSLATE_LAPIS_ORE, 
				DEEPSLATE_REDSTONE_ORE,
				DEEPSLATE_DIAMOND_ORE,
				DEEPSLATE_EMERALD_ORE,
				NETHER_QUARTZ_ORE,
				NETHER_GOLD_ORE,
				ANCIENT_DEBRIS -> true;
			default -> false;
		};
	}
}
