package creeperpookie.smputils;

import creeperpookie.smputils.handlers.SMPHandler;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Utility;
import creeperpookie.smputils.util.enums.GravityType;
import creeperpookie.smputils.util.enums.RequestType;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;

public class Request
{
	private final Player player;
	private final RequestType requestType;
	private final String data;
	private final long requestTime;
	private int votes = 0;

	public Request(Player player, RequestType requestType, String data)
	{
		this.player = player;
		this.requestType = requestType;
		this.data = data;
		this.requestTime = System.currentTimeMillis();
	}

	public Request(Player player, RequestType requestType, String data, long requestTime)
	{
		this.player = player;
		this.requestType = requestType;
		this.data = data;
		this.requestTime = requestTime;
	}

	public Player getPlayer()
	{
		return player;
	}

	public RequestType getRequestType()
	{
		return requestType;
	}

	public String getData()
	{
		return data;
	}

	public long getRequestTime()
	{
		return requestTime;
	}

	public int addVote()
	{
		return ++this.votes;
	}

	public void approve()
	{
		switch (requestType)
		{
			case CHANGE_TIME ->
			{
				long time = Long.parseLong(data);
				player.getWorld().setTime(time);
				return;
			}
			case GIVE_ITEM ->
			{
				ItemStack itemStack = Utility.stringAsItemStack(data);
				player.getWorld().dropItem(player.getLocation(), itemStack);
				player.getWorld().createExplosion(player.getLocation(), 0, false, false);
				return;
			}
			case GIVE_EFFECT ->
			{
				ArrayList<PotionEffect> potionEffect = new ArrayList<>();
				potionEffect.add(Utility.stringAsPotion(data));
				player.addPotionEffects(potionEffect);
				return;
			}
			case TELEPORT ->
			{
				Location toLocation = Utility.stringAsLocation(player.getWorld(), data);
				player.teleport(toLocation, PlayerTeleportEvent.TeleportCause.PLUGIN);
				return;
			}
			case GRAVITY_CHANGE ->
			{
				SMPHandler.gravity = GravityType.valueOf(data.toUpperCase());
				return;
			}
			case SERVER_RESTART ->
			{
				player.getServer().broadcast(Component.text("The server will shutdown in 5 minutes.").color(DefaultTextColor.GOLD));
				player.getServer().broadcast(Component.text("If the server does not restart,"));
				player.getServer().broadcast(Component.text("please start it manually"));
				player.getServer().broadcast(Component.text("with /join").appendSpace().append(Component.text(Main.IP)));
				player.getServer().broadcast(Component.text("in the Minehut lobby."));
				Main.restartTimer = 20 * 60 * 5;
				return;
			}
			case CANCEL_RESTART ->
			{
				player.getServer().broadcast(Component.text("The server restart has been cancelled").color(DefaultTextColor.LIGHT_PURPLE));
				Main.restartTimer = -1;
				return;
			}
			case CUSTOM ->
			{
				for (Player onlinePlayer : Bukkit.getOnlinePlayers())
				{
					if (Main.isOwner(onlinePlayer))
					{
						onlinePlayer.sendMessage(player.getName() + "'s request \"" + data + "\" was approved by the server members");
					}
				}
				return;
			}
		}
		Main.activeRequest = null;
	}
}
