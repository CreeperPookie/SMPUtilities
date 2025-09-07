package creeperpookie.smputils;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;

public record PlayerSitStatus(OfflinePlayer player)
{
	public static File configFile;

	private static FileConfiguration config;
	private static final ArrayList<PlayerSitStatus> statuses = new ArrayList<>();


	public static PlayerSitStatus getPlayerSitStatus(OfflinePlayer player)
	{
		for (PlayerSitStatus playerSitStatus : statuses)
		{
			if (playerSitStatus.player().getUniqueId().equals(player.getUniqueId()))
			{
				return playerSitStatus;
			}
		}
		return null;
	}

	public static boolean getPlayerStatus(OfflinePlayer player)
	{
		for (PlayerSitStatus playerSitStatus : statuses)
		{
			if (playerSitStatus.player().getUniqueId().equals(player.getUniqueId()))
			{
				return true;
			}
		}
		return false;
	}

	public static void setPlayerStatus(OfflinePlayer player, boolean newStatus)
	{
		if (getPlayerStatus(player) && !newStatus)
		{
			statuses.remove(getPlayerSitStatus(player));
			saveConfig();
		}
		else if (!getPlayerStatus(player) && newStatus)
		{
			statuses.add(getPlayerSitStatus(player));
			saveConfig();
		}
	}

	public static void loadConfig()
	{
		config = YamlConfiguration.loadConfiguration(configFile);
		config.getComments("A list of UUIDs for which right click block sitting is enabled");
		config.addDefault("enabled-players", new ArrayList<String>());
		ArrayList<String> uuids = new ArrayList<>(config.getStringList("enabled-players"));
		for (String uuid : uuids)
		{
			statuses.add(new PlayerSitStatus(Bukkit.getOfflinePlayer(UUID.fromString(uuid))));
		}
	}

	public static void saveConfig()
	{
		ArrayList<String> uuids = new ArrayList<>();
		for (PlayerSitStatus playerSitStatus : statuses)
		{
			uuids.add(playerSitStatus.player().getUniqueId().toString());
		}
		config.set("enabled_players", uuids);
		try
		{
			config.save(configFile);
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}
}
