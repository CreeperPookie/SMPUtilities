package creeperpookie.smputils.origins.dolphin;

import org.bukkit.OfflinePlayer;

import java.util.ArrayList;

@SuppressWarnings("DataFlowIssue")
public class DolphinPlayerData
{
	private final OfflinePlayer player;
	private long lastUndergroundTime;
	private long lastDrinkTime;

	public static final ArrayList<DolphinPlayerData> dolphinPlayerDataList = new ArrayList<>();

	public DolphinPlayerData(OfflinePlayer player)
	{
		this.player = player;
		lastUndergroundTime = -1;
		lastDrinkTime = -1;
	}

	public OfflinePlayer getPlayer()
	{
		return player;
	}

	public long getLastUndergroundTime()
	{
		return lastUndergroundTime;
	}

	public void setLastUndergroundTime(long lastUndergroundTime)
	{
		this.lastUndergroundTime = lastUndergroundTime;
	}

	public long getLastDrinkTime()
	{
		return lastDrinkTime;
	}

	public void setLastDrinkTime(long lastDrinkTime)
	{
		this.lastDrinkTime = lastDrinkTime;
	}

	public static boolean hasDolphinData(OfflinePlayer player)
	{
		return getDolphinDataByPlayer(player) != null;
	}

	public static void addDolphinData(DolphinPlayerData dolphinPlayerData)
	{
		if (dolphinPlayerDataList.contains(dolphinPlayerData))
		{
			return;
		}
		dolphinPlayerDataList.add(dolphinPlayerData);
	}

	public static void removeDolphinData(DolphinPlayerData dolphinPlayerData)
	{
		if (!dolphinPlayerDataList.contains(dolphinPlayerData))
		{
			return;
		}
		dolphinPlayerDataList.remove(dolphinPlayerData);
	}

	public static void removePlayerDolphinData(OfflinePlayer player)
	{
		if (!hasDolphinData(player))
		{
			return;
		}
		removeDolphinData(getDolphinDataByPlayer(player));
	}

	public static DolphinPlayerData getDolphinDataByPlayer(OfflinePlayer player)
	{
		for (DolphinPlayerData dolphinPlayerData : dolphinPlayerDataList)
		{
			if (dolphinPlayerData.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				return dolphinPlayerData;
			}
		}
		return null;
	}

	public static void setUndergroundTimeByPlayer(OfflinePlayer player, long lastUndergroundTime)
	{
		if (!hasDolphinData(player))
		{
			return;
		}
		DolphinPlayerData dolphinPlayerData = getDolphinDataByPlayer(player);
		dolphinPlayerDataList.remove(dolphinPlayerData);
		dolphinPlayerData.setLastUndergroundTime(lastUndergroundTime);
		dolphinPlayerDataList.add(dolphinPlayerData);
	}

	public static void resetPlayerUndergroundTime(OfflinePlayer player)
	{
		if (!hasDolphinData(player))
		{
			return;
		}
		setUndergroundTimeByPlayer(player, -1);
	}

	public static void setDrinkTimeByPlayer(OfflinePlayer player, long lastDrinkTime)
	{
		if (!hasDolphinData(player))
		{
			return;
		}
		DolphinPlayerData dolphinPlayerData = getDolphinDataByPlayer(player);
		dolphinPlayerDataList.remove(dolphinPlayerData);
		dolphinPlayerData.setLastDrinkTime(lastDrinkTime);
		dolphinPlayerDataList.add(dolphinPlayerData);
	}

	public static void resetPlayerDrinkTime(OfflinePlayer player)
	{
		if (!hasDolphinData(player))
		{
			return;
		}
		setDrinkTimeByPlayer(player, -1);
	}
}
