package creeperpookie.smputils.util;

import creeperpookie.smputils.util.enums.CustomBlockType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Scanner;

public class CustomBlock
{
	public static File configFile;
	private static final ArrayList<CustomBlock> customBlocks = new ArrayList<>();
	private CustomBlockType blockType;
	private final Location location;

	public CustomBlock(CustomBlockType blockType, Location location)
	{
		this.blockType = blockType;
		this.location = location;
	}

	public CustomBlockType getBlockType()
	{
		return blockType;
	}

	public void setBlockType(CustomBlockType blockType)
	{
		this.blockType = blockType;
	}

	public Location getLocation()
	{
		return location;
	}

	@Override
	public String toString()
	{
		return "CustomBlock{" + "blockType=" + blockType + ", location=" + location + "}";
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		CustomBlock that = (CustomBlock) o;
		return this.blockType == that.blockType && Objects.equals(this.location, that.location);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(blockType, location);
	}

	public static CustomBlock[] getCustomBlocks()
	{
		return customBlocks.toArray(new CustomBlock[0]);
	}

	public static int getCustomBlocksCount()
	{
		return customBlocks.size();
	}

	public static boolean isCustomBlock(Block block)
	{
		return getCustomBlockByBlock(block) != null;
	}

	public static boolean isCustomBlock(Location location)
	{
		return getCustomBlockByLocation(location) != null;
	}

	public static CustomBlock getCustomBlockByBlock(Block block)
	{
		for (CustomBlock customBlock : customBlocks)
		{
			if (customBlock.getLocation().equals(block.getLocation()))
			{
				return customBlock;
			}
		}
		return null;
	}

	public static CustomBlock getCustomBlockByLocation(Location location)
	{
		return getCustomBlockByBlock(location.getBlock());
	}

	public static void add(CustomBlock customBlock)
	{
		if (customBlocks.contains(customBlock))
		{
			return;
		}
		customBlocks.add(customBlock);
		saveConfig();
	}

	public static void remove(CustomBlock customBlock)
	{
		if (!customBlocks.contains(customBlock))
		{
			return;
		}
		customBlocks.remove(customBlock);
		saveConfig();
	}

	public static ArrayList<CustomBlock> getCustomBlocksByType(CustomBlockType blockType)
	{
		ArrayList<CustomBlock> blocks = new ArrayList<>();
		for (CustomBlock block : customBlocks)
		{
			if (block.getBlockType() == blockType)
			{
				blocks.add(block);
			}
		}
		return blocks;
	}

	public static void loadConfig()
	{
		try
		{
			Scanner customBlocksIn = new Scanner(configFile);
			while (customBlocksIn.hasNextLine())
			{
				String[] customBlock = customBlocksIn.nextLine().split(" ");
				CustomBlockType customBlockType = CustomBlockType.valueOf(customBlock[0].toUpperCase());
				Location location = new Location(Bukkit.getWorld(customBlock[1]), Integer.parseInt(customBlock[2]), Integer.parseInt(customBlock[3]), Integer.parseInt(customBlock[4]));
				customBlocks.add(new CustomBlock(customBlockType, location));
			}
			customBlocksIn.close();
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	public static void saveConfig()
	{
		try(FileWriter fileWriter = new FileWriter(configFile, false))
		{
			for (int i = 0; i < getCustomBlocksCount(); i++)
			{
				CustomBlock customBlock = customBlocks.get(i);
				fileWriter.append(customBlock.getBlockType().name().toLowerCase());
				fileWriter.append(" ");
				fileWriter.append(Utility.locationAsString(customBlock.getLocation()));
				if (i < getCustomBlocksCount() - 1)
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