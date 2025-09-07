package creeperpookie.smputils.blocks;

import creeperpookie.smputils.handlers.HiddenBlockHandler;
import creeperpookie.smputils.util.Pair;
import creeperpookie.smputils.util.Utility;
import de.tr7zw.nbtapi.NBT;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

@SuppressWarnings("DataFlowIssue")
public class HiddenBlock
{
	public static File configFile;

	private static final ArrayList<HiddenBlock> hiddenBlocks = new ArrayList<>();
	private final OfflinePlayer owner;
	private final Block block;
	private Material fakeMaterial;

	public HiddenBlock(OfflinePlayer owner, Block block, Material fakeMaterial)
	{
		this.owner = owner;
		this.block = block;
		this.fakeMaterial = fakeMaterial;
	}

	public HiddenBlock(OfflinePlayer owner, Location location, Material fakeMaterial)
	{
		this(owner, location.getBlock(), fakeMaterial);
	}

	public boolean isOwner(OfflinePlayer player)
	{
		return owner.getUniqueId().equals(player.getUniqueId());
	}

	public OfflinePlayer getOwner()
	{
		return owner;
	}

	public Block getBlock()
	{
		return block;
	}

	public Location getLocation()
	{
		return block.getLocation();
	}

	public Material getFakeMaterial()
	{
		return fakeMaterial;
	}
	public void setFakeMaterial(Material fakeMaterial)
{
	this.fakeMaterial = fakeMaterial;
}

	public static HiddenBlock[] getHiddenBlocks()
	{
		return hiddenBlocks.toArray(new HiddenBlock[0]);
	}

	public static HiddenBlock[] getHiddenBlocksByPlayer(OfflinePlayer player)
	{
		ArrayList<HiddenBlock> playerHiddenBlocks = new ArrayList<>();
		for (HiddenBlock hiddenBlock : hiddenBlocks)
		{
			if (hiddenBlock.getOwner().getUniqueId().equals(player.getUniqueId()))
			{
				playerHiddenBlocks.add(hiddenBlock);
			}
		}
		return playerHiddenBlocks.toArray(new HiddenBlock[0]);
	}

	public static int getHiddenBlocksCountByPlayer(OfflinePlayer player)
	{
		return getHiddenBlocksByPlayer(player).length;
	}

	public static int getHiddenBlocksCount()
	{
		return hiddenBlocks.size();
	}



	public static void add(HiddenBlock hiddenBlock)
	{
		if (hiddenBlocks.contains(hiddenBlock))
		{
			return;
		}
		hiddenBlocks.add(hiddenBlock);
		saveConfig();
	}

	public static void remove(HiddenBlock hiddenBlock)
	{
		if (!hiddenBlocks.contains(hiddenBlock))
		{
			return;
		}
		hiddenBlocks.remove(hiddenBlock);
		saveConfig();
	}

	public static boolean isBlockHidden(Block block)
	{
		for (HiddenBlock hiddenBlock : hiddenBlocks)
		{
			if (hiddenBlock.getBlock().getLocation().equals(block.getLocation()))
			{
				return true;
			}
		}
		return false;
	}

	public static boolean isLocationHidden(Location location)
	{
		for (HiddenBlock hiddenBlock : hiddenBlocks)
		{
			if (hiddenBlock.getBlock().getLocation().equals(location))
			{
				return true;
			}
		}
		return false;
	}

	public static HiddenBlock getByBlock(Block block)
	{
		return getHiddenBlockByLocation(block.getLocation());
	}

	public static HiddenBlock getHiddenBlockByLocation(Location location)
	{
		for (HiddenBlock hiddenBlock : hiddenBlocks)
		{
			if (hiddenBlock.getBlock().getLocation().equals(location))
			{
				return hiddenBlock;
			}
		}
		return null;
	}

	public static void removeByBlock(Block block)
	{
		removeByLocation(block.getLocation());
	}

	public static void removeByLocation(Location location)
	{
		remove(getHiddenBlockByLocation(location));
	}

	public static void openMaterialSelectionGUI(Player player, Block blockAgainst)
	{
		AnvilInventory anvilInventory = (AnvilInventory) player.openAnvil(null, true).getTopInventory();
		anvilInventory.setRepairCost(1);
		player.setLevel(player.getLevel() + 1);
		ItemStack firstItem = new ItemStack(Material.PAPER);
		NBT.modify(firstItem, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) -> meta.displayName(Component.text("Rename to the material type to fake")));
		});
		firstItem.addItemFlags(ItemFlag.HIDE_ITEM_SPECIFICS);
		anvilInventory.setFirstItem(firstItem);
		for (Pair<OfflinePlayer, Block> pair : HiddenBlockHandler.playersInHiddenBlocksSelector)
		{
			if (pair.getLeft().getUniqueId().equals(player.getUniqueId()))
			{
				return;
			}
		}
		HiddenBlockHandler.playersInHiddenBlocksSelector.add(new Pair<>(player, blockAgainst));
	}

	public static void loadConfig()
	{
		try
		{
			Scanner hiddenBlocksIn = new Scanner(configFile);
			while (hiddenBlocksIn.hasNextLine())
			{
				String[] hiddenBlock = hiddenBlocksIn.nextLine().split(" ");
				OfflinePlayer claimer = Bukkit.getOfflinePlayer(UUID.fromString(hiddenBlock[0]));
				Location location = new Location(Bukkit.getWorld(hiddenBlock[1]), Integer.parseInt(hiddenBlock[2]), Integer.parseInt(hiddenBlock[3]), Integer.parseInt(hiddenBlock[4]));
				Material fakeMaterial = Material.matchMaterial(hiddenBlock[5]);
				hiddenBlocks.add(new HiddenBlock(claimer, location, fakeMaterial));
			}
			hiddenBlocksIn.close();
		}
		catch (FileNotFoundException e)
		{
			throw new RuntimeException(e);
		}

	}

	public static void saveConfig()
	{
		try (FileWriter fileWriter = new FileWriter(configFile, false))
		{
			fileWriter.write("");
			for (int i = 0; i < getHiddenBlocksCount(); i++)
			{
				HiddenBlock hiddenBlock = hiddenBlocks.get(i);
				fileWriter.append(hiddenBlock.getOwner().getUniqueId().toString());
				fileWriter.append(" ");
				fileWriter.append(Utility.locationAsString(hiddenBlock.getBlock().getLocation()));
				fileWriter.append(" ");
				fileWriter.append(hiddenBlock.getFakeMaterial().name().toLowerCase());
				if (i < getHiddenBlocksCount() - 1)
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
