package creeperpookie.smputils.friends;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import creeperpookie.smputils.Main;
import creeperpookie.smputils.util.DefaultTextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class FriendsData
{
	private final Player player;
	private final ArrayList<Component> friendPages = new ArrayList<>();

	public FriendsData(Player player)
	{
		this.player = player;
		try
		{
			JsonArray ranks = JsonParser.parseString(getRanks()).getAsJsonArray();
			JsonArray friends = JsonParser.parseString(getFriends(player)).getAsJsonObject().getAsJsonArray("friends");
			Component friendPage = Component.empty();
			for (int i = 0; i < friends.size(); i++)
			{
				if (friends.get(i).getAsJsonObject().getAsJsonPrimitive("online").getAsBoolean())
				{
					friendPage = friendPage.append(Component.text("•").color(DefaultTextColor.GREEN));
				}
				else
				{
					friendPage = friendPage.append(Component.text("•").color(DefaultTextColor.GRAY));
				}
				String friendName = friends.get(i).getAsJsonObject().get("name").getAsString();
				Field textColor = DefaultTextColor.class.getDeclaredField(getRankByName(friends.get(i).getAsJsonObject().get("rank").getAsString(), ranks).get("color").getAsString().toUpperCase());
				friendPage = friendPage.appendSpace().append(Component.text(friendName).color((TextColor) textColor.get(null)).clickEvent(ClickEvent.callback(audience ->
				{
					player.closeInventory();
					Bukkit.getScheduler().runTask(Main.getInstance(), () -> Friends.openSecondaryGUI(player, friendName));
				})).hoverEvent(Component.text("Click to show options for " + friendName).color(DefaultTextColor.AQUA)));
				if ((i + 1) % 14 != 0)
				{
					friendPage = friendPage.appendNewline();
				}
				else
				{
					friendPages.add(friendPage);
					friendPage = Component.empty();
				}
			}
		}
		catch (Exception ignored) {}
	}

	public Player getPlayer()
	{
		return player;
	}

	public ArrayList<Component> getFriendPages()
	{
		return (ArrayList<Component>) friendPages.clone();
	}

	private JsonObject getRankByName(String name, JsonArray ranks)
	{
		for (JsonElement rank : ranks)
		{
			if (rank.getAsJsonObject().getAsJsonPrimitive("id").getAsString().equalsIgnoreCase(name))
			{
				return rank.getAsJsonObject();
			}
		}
		JsonObject fallbackRank = new JsonObject();
		fallbackRank.addProperty("id", "UNKNOWN");
		fallbackRank.addProperty("color", "white");
		return fallbackRank;
	}

	private String getRanks() throws IOException
	{
		HttpURLConnection connection = (HttpURLConnection) new URL("https://api.minehut.com/network/ranks").openConnection();
		connection.setRequestMethod("GET");
		connection.setRequestProperty("Content-Type", "application/json");
		connection.setRequestProperty("User-Agent", "PookieMinehut/1.0");
		connection.setDoInput(true);
		connection.connect();
		InputStream in = connection.getInputStream();
		StringBuilder result = new StringBuilder();
		BufferedReader reader = new BufferedReader(new InputStreamReader(in));
		String line = reader.readLine();
		while (line != null)
		{
			result.append(line);
			line = reader.readLine();
		}
		return result.toString();
	}

	private String getFriends(Player player) throws IOException
	{
		HttpURLConnection connection = (HttpURLConnection) new URL("https://api.minehut.com/network/player/" + player.getUniqueId() + "/friends").openConnection();
		connection.setRequestMethod("GET");
		connection.setRequestProperty("Content-Type", "application/json");
		connection.setRequestProperty("User-Agent", "PookieMinehut/1.0");
		connection.setDoInput(true);
		connection.connect();
		InputStream in = connection.getInputStream();
		StringBuilder result = new StringBuilder();
		BufferedReader reader = new BufferedReader(new InputStreamReader(in));
		String line = reader.readLine();
		while (line != null)
		{
			result.append(line);
			line = reader.readLine();
		}
		return result.toString();
	}
}
