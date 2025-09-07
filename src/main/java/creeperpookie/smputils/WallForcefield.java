package creeperpookie.smputils;

import creeperpookie.smputils.util.Utility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

public class WallForcefield
{
	public static File configFile;


	private static final ArrayList<WallForcefield> forcefields = new ArrayList<>();

	private ArrayList<OfflinePlayer> trustedPlayers = new ArrayList<>();
	private final OfflinePlayer owner;
	private final Location pos1;
	private final Location pos2;
	private final boolean horizontal;
	private boolean state = true;


	public WallForcefield(OfflinePlayer owner, Location pos1, Location pos2)
	{
		this.owner = owner;
		this.pos1 = pos1;
		this.pos2 = pos2;
		this.horizontal = pos1.getBlockX() != pos2.getBlockX() && pos1.getBlockZ() != pos2.getBlockZ() && pos1.getBlockY() == pos2.getBlockY();
	}

	public WallForcefield(OfflinePlayer owner, Location pos1, Location pos2, boolean state)
	{
		this(owner, pos1, pos2);
		this.state = state;
	}

	public WallForcefield(OfflinePlayer owner, Location pos1, Location pos2, boolean state, ArrayList<OfflinePlayer> trustedPlayers)
	{
		this(owner, pos1, pos2, state);
		this.trustedPlayers = trustedPlayers;
	}

	public OfflinePlayer getOwner()
	{
		return owner;
	}

	public boolean isNotOwner(OfflinePlayer player)
	{
		return !owner.getUniqueId().equals(player.getUniqueId());
	}

	public Location getPos1()
	{
		return pos1;
	}

	public Location getPos2()
	{
		return pos2;
	}

	public boolean isHorizontal()
	{
		return horizontal;
	}

	public boolean getState()
	{
		return state;
	}

	public void setState(boolean state)
	{
		if (this.state != state)
		{
			this.state = state;
			saveConfig();
		}
	}

	public void addTrustedPlayer(OfflinePlayer player)
	{
		if (trustedPlayers.contains(player))
		{
			return;
		}
		trustedPlayers.add(player);
		saveConfig();
	}

	public void removeTrustedPlayer(OfflinePlayer player)
	{
		if (!trustedPlayers.contains(player))
		{
			return;
		}
		trustedPlayers.remove(player);
		saveConfig();
	}

	public OfflinePlayer[] getTrustedPlayers()
	{
		return trustedPlayers.toArray(new OfflinePlayer[0]);
	}

	public boolean isTrustedPlayer(OfflinePlayer player)
	{
		return trustedPlayers.contains(player);
	}

	public boolean includesBlock(Block block)
	{
		return Utility.areaContainsBlock(pos1, pos2, block);
	}

	public boolean intersects()
	{
		for (WallForcefield forcefield : forcefields)
		{
			if (forcefield == this) continue;
			for (int x = pos1.getBlockX(); (pos2.getBlockX() < pos1.getBlockX() ? x >= pos2.getBlockX() : x <= pos2.getBlockX()); x += (pos2.getBlockX() < pos1.getBlockX() ? -1 : 1))
			{
				for (int y = pos1.getBlockY(); (pos2.getBlockY() < pos1.getBlockY() ? y >= pos2.getBlockY() : y <= pos2.getBlockY()); y += (pos2.getBlockY() < pos1.getBlockY() ? -1 : 1))
				{
					for (int z = pos1.getBlockZ(); (pos2.getBlockZ() < pos1.getBlockZ() ? z >= pos2.getBlockZ() : z <= pos2.getBlockZ()); z += (pos2.getBlockZ() < pos1.getBlockZ() ? -1 : 1))
					{
						if (Utility.areaContainsBlock(forcefield.getPos1(), forcefield.getPos2(), forcefield.getPos1().getWorld().getBlockAt(x, y, z)))
						{
							return true;
						}
					}
				}
			}
		}
		return false;
	}

	public static WallForcefield[] getForcefields()
	{
		return forcefields.toArray(new WallForcefield[0]);
	}

	public static int getForcefieldCount()
	{
		return forcefields.size();
	}

	public static boolean isValidForcefield(Location pos1, Location pos2)
	{
		return (pos1.getBlockY() != pos2.getBlockY() && (pos1.getBlockX() == pos2.getBlockX() || pos1.getBlockZ() == pos2.getBlockZ())) || (pos1.getBlockX() != pos2.getBlockX() && pos1.getBlockZ() != pos2.getBlockZ() && pos1.getBlockY() == pos2.getBlockY());
	}

	public static void addForcefield(WallForcefield forcefield)
	{
		if (forcefields.contains(forcefield))
		{
			return;
		}
		forcefields.add(forcefield);
		saveConfig();
	}

	public static void removeForcefield(WallForcefield forcefield)
	{
		if (!forcefields.contains(forcefield))
		{
			return;
		}
		forcefields.remove(forcefield);
		saveConfig();
	}

	public static WallForcefield getForcefieldByBlock(Block block)
	{
		for (WallForcefield forcefield : forcefields)
		{
			if (Utility.areaContainsBlock(forcefield.getPos1(), forcefield.getPos2(), block))
			{
				return forcefield;
			}
		}
		return null;
	}

	public static ArrayList<WallForcefield> getForcefieldsByPlayer(OfflinePlayer player)
	{
		ArrayList<WallForcefield> playerForcefields = new ArrayList<>();
		for (WallForcefield forcefield : forcefields)
		{
			if (forcefield.getOwner().getUniqueId().equals(player.getUniqueId()))
			{
				playerForcefields.add(forcefield);
			}
		}
		return playerForcefields;
	}

	public static void clearForcefieldsByPlayer(OfflinePlayer player)
	{
		ArrayList<WallForcefield> forcefieldsToRemove = new ArrayList<>();
		for (WallForcefield forcefield : forcefields)
		{
			if (forcefield.getOwner().getUniqueId().equals(player.getUniqueId()))
			{
				forcefieldsToRemove.add(forcefield);
			}
		}
		if (forcefieldsToRemove.isEmpty())
		{
			return;
		}
		while (!forcefieldsToRemove.isEmpty())
		{
			forcefields.remove(forcefieldsToRemove.remove(0));
		}
		saveConfig();
	}

	public static void loadConfig()
	{
		forcefields.clear();
		try
		{
			Scanner forcefieldIn = new Scanner(configFile);
			while (forcefieldIn.hasNextLine())
			{
				String[] lineSegments = forcefieldIn.nextLine().split(" ");
				ArrayList<OfflinePlayer> trustedPlayers = new ArrayList<>();
				Location pos1 = Utility.stringAsLocation(Bukkit.getWorld(lineSegments[1]), (lineSegments[2] + " " + lineSegments[3] + " " + lineSegments[4]));
				Location pos2 = Utility.stringAsLocation(Bukkit.getWorld(lineSegments[1]), (lineSegments[5] + " " + lineSegments[6] + " " + lineSegments[7]));
				if (lineSegments.length == 10)
				{
					for (String trustedPlayerUUID : lineSegments[9].split(","))
					{
						trustedPlayers.add(Bukkit.getOfflinePlayer(UUID.fromString(trustedPlayerUUID)));
					}
				}
				forcefields.add(new WallForcefield(Bukkit.getOfflinePlayer(UUID.fromString(lineSegments[0])), pos1, pos2, Boolean.parseBoolean(lineSegments[8]), trustedPlayers));
			}
			forcefieldIn.close();
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	public static void saveConfig()
	{
		try(FileWriter fileWriter = new FileWriter(configFile))
		{
			fileWriter.write("");
			for (int i = 0; i < forcefields.size(); i++)
			{
				fileWriter.append(forcefields.get(i).getOwner().getUniqueId().toString());
				fileWriter.append(" ");
				fileWriter.append(Utility.locationAsString(forcefields.get(i).getPos1()));
				fileWriter.append(" ");
				fileWriter.append(Utility.locationAsString(forcefields.get(i).getPos2(), true, false));
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(forcefields.get(i).getState()));
				if (forcefields.get(i).getTrustedPlayers().length > 0)
				{
					fileWriter.append(" ");
				}
				for (int j = 0; j < forcefields.get(i).getTrustedPlayers().length; j++)
				{
					fileWriter.append(forcefields.get(i).getTrustedPlayers()[j].getUniqueId().toString());
					if (j < forcefields.get(i).getTrustedPlayers().length - 1)
					{
						fileWriter.append(",");
					}
				}
				if (i < forcefields.size() - 1)
				{
					fileWriter.append("\n");
				}
			}
			fileWriter.flush();
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}
}
