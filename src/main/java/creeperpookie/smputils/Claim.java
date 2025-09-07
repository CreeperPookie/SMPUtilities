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
import java.util.Objects;
import java.util.Scanner;
import java.util.UUID;

public class Claim
{
	public static File configFile;

	private static final ArrayList<Claim> claims = new ArrayList<>();


	private OfflinePlayer lastPlayerInClaim;
	private final OfflinePlayer player;
	private final Location pos1;
	private final Location pos2;

	public Claim(OfflinePlayer player, Location pos1, Location pos2)
	{
		this.player = player;
		this.pos1 = pos1;
		this.pos2 = pos2;
	}

	public Claim(OfflinePlayer player, Location pos1, Location pos2, OfflinePlayer lastPlayerInClaim)
	{
		this(player, pos1, pos2);
		this.lastPlayerInClaim = lastPlayerInClaim;
	}

	public OfflinePlayer getClaimOwner()
	{
		return player;
	}

	public boolean isClaimOwner(OfflinePlayer player)
	{
		return this.player.getUniqueId().equals(player.getUniqueId());
	}
	public Location getPos1()
	{
		return pos1;
	}

	public Location getPos2()
	{
		return pos2;
	}

	public OfflinePlayer getLastPlayerInClaim()
	{
		return lastPlayerInClaim;
	}

	public void setLastPlayerInClaim(OfflinePlayer lastPlayerInClaim)
	{
		this.lastPlayerInClaim = lastPlayerInClaim;
		saveConfig();
	}

	public boolean areaEquals(Location pos1, Location pos2)
	{
		return this.pos1.equals(pos1) && this.pos2.equals(pos2);
	}
	
	public boolean areaIntersectsClaim(Claim otherClaim)
	{
		if (this.getPos1().getWorld() != otherClaim.getPos1().getWorld())
		{
			return false;
		}
		else if (this.areaEquals(otherClaim.getPos1(), otherClaim.getPos2()))
		{
			return true;
		}
		for (int x = pos1.getBlockX(); (pos2.getBlockX() < pos1.getBlockX() ? x >= pos2.getBlockX() : x <= pos2.getBlockX()); x += (pos2.getBlockX() < pos1.getBlockX() ? -1 : 1))
		{
			for (int y = pos1.getBlockY(); (pos2.getBlockY() < pos1.getBlockY() ? y >= pos2.getBlockY() : y <= pos2.getBlockY()); y += (pos2.getBlockY() < pos1.getBlockY() ? -1 : 1))
			{
				for (int z = pos1.getBlockZ(); (pos2.getBlockZ() < pos1.getBlockZ() ? z >= pos2.getBlockZ() : z <= pos2.getBlockZ()); z += (pos2.getBlockZ() < pos1.getBlockZ() ? -1 : 1))
				{
					if (Utility.areaContainsBlock(otherClaim.getPos1(), otherClaim.getPos2(), otherClaim.getPos1().getWorld().getBlockAt(x, y, z)))
					{
						return true;
					}
				}
			}
		}
		return false;
	}

	public boolean includesBlock(Block block)
	{
		return Utility.areaContainsBlock(pos1, pos2, block);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(player, pos1, pos2);
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		Claim claim = (Claim) o;
		return player.equals(claim.getClaimOwner()) && pos1.equals(claim.getPos1()) && pos2.equals(claim.getPos2());
	}

	public static void addClaim(Claim claim)
	{
		if (claims.contains(claim)) return;
		claims.add(claim);
		saveConfig();
	}

	public static void removeClaim(Claim claim)
	{
		if (!claims.contains(claim)) return;
		claims.remove(claim);
		saveConfig();
	}

	public static ArrayList<Claim> getClaimsByPlayer(OfflinePlayer player)
	{
		ArrayList<Claim> playerClaims = new ArrayList<>();
		for (Claim claim : claims)
		{
			if (claim.getClaimOwner().getUniqueId().equals(player.getUniqueId()))
			{
				playerClaims.add(claim);
			}
		}
		return playerClaims;
	}

	public static void removeClaimsByPlayer(OfflinePlayer player)
	{
		ArrayList<Claim> claimsToRemove = new ArrayList<>();
		for (Claim claim : claims)
		{
			if (claim.getClaimOwner().getUniqueId().equals(player.getUniqueId()))
			{
				claimsToRemove.add(claim);
			}
		}
		if (claimsToRemove.isEmpty()) return;
		while (!claimsToRemove.isEmpty())
		{
			claims.remove(claimsToRemove.remove(0));
		}
	}

	public static Claim[] getClaims()
	{
		return claims.toArray(new Claim[0]);
	}

	public static int getClaimsCount()
	{
		return claims.size();
	}

	public static void loadConfig()
	{
		try
		{
			Scanner claimsIn = new Scanner(configFile);
			while (claimsIn.hasNextLine())
			{
				String[] claim = claimsIn.nextLine().split(" ");
				OfflinePlayer claimer = Bukkit.getOfflinePlayer(UUID.fromString(claim[0]));
				Location pos1 = new Location(Bukkit.getWorld(claim[1]), Integer.parseInt(claim[2]), Integer.parseInt(claim[3]), Integer.parseInt(claim[4]));
				Location pos2 = new Location(Bukkit.getWorld(claim[1]), Integer.parseInt(claim[5]), Integer.parseInt(claim[6]), Integer.parseInt(claim[7]));
				OfflinePlayer lastPlayerInClaim = claim[8].equals("null") ? null : Bukkit.getOfflinePlayer(UUID.fromString(claim[8]));
				claims.add(new Claim(claimer, pos1, pos2, lastPlayerInClaim));
			}
			claimsIn.close();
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
			for (int i = 0; i < claims.size(); i++)
			{
				Claim claim = claims.get(i);
				fileWriter.append(claim.getClaimOwner().getUniqueId().toString());
				fileWriter.append(" ");
				fileWriter.append(Utility.locationAsString(claim.getPos1()));
				fileWriter.append(" ");
				fileWriter.append(Utility.locationAsString(claim.getPos2(), true, false));
				fileWriter.append(" ");
				fileWriter.append(claim.getLastPlayerInClaim() == null ? "null" : claim.getLastPlayerInClaim().getUniqueId().toString());
				if (i < claims.size() - 1)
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
