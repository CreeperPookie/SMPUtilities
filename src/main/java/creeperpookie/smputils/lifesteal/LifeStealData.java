package creeperpookie.smputils.lifesteal;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

public class LifeStealData
{
	public static File configFile;
	private static final ArrayList<LifeStealData> lifeStealData = new ArrayList<>();

	private final Player player;
	private LifeStealTempItems tempItems;
	private double hearts;

	public LifeStealData(Player player, double hearts)
	{
		this.player = player;
		this.hearts = hearts;
		if (!hasData(player)) lifeStealData.add(this);
		saveConfig();
	}

	public Player getPlayer()
	{
		return player;
	}

	public boolean hasTempItems()
	{
		return tempItems != null;
	}

	@Nullable
	public LifeStealTempItems getTempItems()
	{
		return tempItems;
	}

	public void removeEntry()
	{
		lifeStealData.remove(this);
	}

	public void addTempItems(int slot)
	{
		if (!hasTempItems())
		{
			tempItems = new LifeStealTempItems(player, System.currentTimeMillis());
		}
		tempItems.addLostItem(slot);
	}

	public void setTempItems(LifeStealTempItems tempItems)
	{
		removeEntry();
		this.tempItems = tempItems;
		lifeStealData.add(this);
		saveConfig();
	}

	public void clearTempItems()
	{
		if (!hasTempItems()) return;
		removeEntry();
		tempItems = null;
		lifeStealData.add(this);
	}

	public double getHearts()
	{
		return hearts;
	}

	public void setHearts(double hearts)
	{
		removeEntry();
		this.hearts = hearts;
		lifeStealData.add(this);
		saveConfig();
	}

	public static boolean hasData(Player player)
	{
		return getDataByPlayer(player) != null;
	}

	public static LifeStealData[] getData()
	{
		return lifeStealData.toArray(lifeStealData.toArray(new LifeStealData[0]));
	}

	@Nullable
	public static LifeStealData getDataByPlayer(Player player)
	{
		for (LifeStealData lsData : lifeStealData)
		{
			if (lsData.player == player)
			{
				return lsData;
			}
		}
		return null;
	}

	public static void loadConfig()
	{
		try
		{
			Scanner lsDataIn = new Scanner(configFile);
			while (lsDataIn.hasNextLine())
			{
				String[] lsData = lsDataIn.nextLine().split(" ");
				Player player = Bukkit.getPlayer(UUID.fromString(lsData[0]));
				if (player == null)
				{
					continue;
				}
				double hearts = Double.parseDouble(lsData[1]);
				new LifeStealData(player, hearts);
			}
			lsDataIn.close();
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
			for (int i = 0; i < lifeStealData.size(); i++)
			{
				LifeStealData lsData = lifeStealData.get(i);
				fileWriter.append(lsData.player.getUniqueId().toString());
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(lsData.hearts));
				if (i < lifeStealData.size() - 1)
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
