package creeperpookie.smputils.origins;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.origins.dolphin.DolphinPlayerData;
import creeperpookie.smputils.origins.enums.OriginType;
import creeperpookie.smputils.util.DefaultTextColor;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;
import java.util.UUID;

@SuppressWarnings("DataFlowIssue")
public class Origin
{
	private final OfflinePlayer player;
	private final Random random = new Random();
	private OriginType originType;
	private int abilityCooldownSeconds;
	private long lastAbilityRunTime;

	private void initialize()
	{
		if (player.isOnline())
		{
			switch (originType)
			{
				case CREEPER ->
				{
					player.getPlayer().getPlayer().setAllowFlight(false);
					if (player.getPlayer().getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue() == 30)
					{
						player.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(20);
					}
					if (player.getPlayer().getMaximumAir() == (20 * 4))
					{
						player.getPlayer().setMaximumAir(20);
					}
				}
				case ENDERMAN ->
				{
					player.getPlayer().setAllowFlight(false);
					if (player.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue() == 20)
					{
						player.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(30);
					}
					if (player.getPlayer().getMaximumAir() == (20 * 4))
					{
						player.getPlayer().setMaximumAir(20);
					}
				}
				case BLAZE ->
				{
					if (player.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue() == 30)
					{
						player.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(20);
					}
					if (player.getPlayer().getMaximumAir() == (20 * 4))
					{
						player.getPlayer().setMaximumAir(20);
					}
					player.getPlayer().setAllowFlight(true);
				}
				case DOLPHIN ->
				{
					player.getPlayer().setAllowFlight(false);
					if (player.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue() == 30)
					{
						player.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(20);
					}
					if (player.getPlayer().getMaximumAir() == 20)
					{
						player.getPlayer().setMaximumAir(20 * 4);
					}
				}
			}
		}
		abilityCooldownSeconds = OriginType.defaultCooldown(originType);
	}

	private static final ArrayList<Origin> origins = new ArrayList<>();

	public Origin(OfflinePlayer player, OriginType originType)
	{
		this.player = player;
		this.originType = originType;
		abilityCooldownSeconds = OriginType.defaultCooldown(originType);
		initialize();
	}

	public Origin(OfflinePlayer player, OriginType originType, int abilityCooldownSeconds)
	{
		this(player, originType);
		this.abilityCooldownSeconds = abilityCooldownSeconds;
	}

	public OfflinePlayer getPlayer()
	{
		return player;
	}

	public OriginType getOriginType()
	{
		return originType;
	}

	public void setOriginType(OriginType originType)
	{
		this.originType = originType;
	}

	public int getCooldown()
	{
		return abilityCooldownSeconds;
	}

	public void setCooldown(int cooldown)
	{
		this.abilityCooldownSeconds = cooldown;
	}

	public void useAbility()
	{
		long currentTime = System.currentTimeMillis();
		int remainingTime = abilityCooldownSeconds - ((int) ((currentTime - lastAbilityRunTime) / 1000.0));
		if (!player.isOnline())
		{
			player.getPlayer().sendMessage(Component.text("Only online players can use their abilities!").color(DefaultTextColor.RED));
			return;
		}
		if (remainingTime > 0)
		{
			player.getPlayer().sendMessage(Component.text("You cannot use this ability for").appendSpace().append(Component.text(remainingTime)).appendSpace().append(Component.text("second")).append(Component.text(remainingTime != 1 ? "s" : "")).append(Component.text("!")).color(DefaultTextColor.GOLD));
			return;
		}
		lastAbilityRunTime = currentTime;
		final Location playerLocation = player.getPlayer().getLocation();
		switch (originType)
		{
			case CREEPER ->
			{
				player.getPlayer().addScoreboardTag("exploding");
				player.getPlayer().getWorld().createExplosion(playerLocation, 2, false, player.getPlayer().getWorld().getGameRuleValue(GameRule.MOB_GRIEFING));
				player.getPlayer().setVelocity(new Vector(0, 0.1, 0));
				player.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 20 * 15, 1, false, false, false));
			}
			case ENDERMAN ->
			{
				Location center = playerLocation.clone();
				Location newLocation = center.clone();
				int radius = 16;
				Block blockAtLocation;
				Block blockBelowLocation;
				int attempt = 0;
				do
				{
					attempt++;
					if (attempt > 250)
					{
						player.getPlayer().sendMessage(Component.text("Could not find any safe teleport locations for your Enderman origin ability").color(DefaultTextColor.RED));
						lastAbilityRunTime = 0;
						return;
					}
					double x = center.getX();
					double z = center.getZ();
					if (random.nextInt(2) == 0)
					{
						x -= random.nextInt(radius) + 1;
					}
					else
					{
						x += random.nextInt(radius) + 1;
					}
					if (random.nextInt(2) == 0)
					{
						z -= random.nextInt(radius) + 1;
					}
					else
					{
						z += random.nextInt(radius) + 1;
					}
					newLocation.setX(x);
					newLocation.setZ(z);
					newLocation.setY(newLocation.getWorld().getHighestBlockYAt(newLocation) + 1);
					blockAtLocation = new Location(newLocation.getWorld(), newLocation.getBlockX(), newLocation.getBlockY(), newLocation.getBlockZ()).getBlock();
					blockBelowLocation = new Location(newLocation.getWorld(), newLocation.getBlockX(), newLocation.getBlockY() - 1, newLocation.getBlockZ()).getBlock();
				}
				while (blockBelowLocation.isLiquid() || blockAtLocation.isLiquid() || blockAtLocation.getType() != Material.AIR || player.getPlayer().getEyeLocation().distance(newLocation) > radius);
				int particleRadius = 1;
				for (double x = playerLocation.getX() - particleRadius; x <= playerLocation.getX() + particleRadius; x += 0.5)
				{
					for (double z = playerLocation.getZ() - particleRadius; z <= playerLocation.getZ() + particleRadius; z += 0.5)
					{
						Location location = new Location(player.getPlayer().getWorld(), x, playerLocation.getY(), z);
						if (playerLocation.distance(location) <= particleRadius)
						{
							location.getWorld().spawnParticle(Particle.PORTAL, location, 1);
						}
					}
				}
				player.getPlayer().teleport(newLocation);
				Bukkit.getScheduler().runTaskLater(Main.getInstance(), () ->
				{
					for (double x = newLocation.getX() - particleRadius; x <= newLocation.getX() + particleRadius; x += 0.5)
					{
						for (double z = newLocation.getZ() - particleRadius; z <= newLocation.getZ() + particleRadius; z += 0.5)
						{
							Location location = new Location(player.getPlayer().getWorld(), x, newLocation.getY(), z);
							if (newLocation.distance(location) <= particleRadius)
							{
								location.getWorld().spawnParticle(Particle.PORTAL, location, 1);
							}
						}
					}
				}, 5);
			}
			case BLAZE ->
			{
				Location playerEyeLocation = player.getPlayer().getEyeLocation();
				double pitchRadians = Math.toRadians(playerEyeLocation.getPitch());
				double yawRadians = Math.toRadians(playerEyeLocation.getYaw());
				double x = -Math.sin(yawRadians) * Math.cos(pitchRadians);
				double y = -Math.sin(pitchRadians);
				double z = Math.cos(yawRadians) * Math.cos(pitchRadians);
				Vector direction = new Vector(x, y, z);
				Location startLocation = playerEyeLocation.clone().add(direction);
				Fireball fireball = (Fireball) player.getPlayer().getWorld().spawnEntity(startLocation, EntityType.FIREBALL);
				fireball.setDirection(direction);
				fireball.setVelocity(direction);
				fireball.setYield(8);
				fireball.addScoreboardTag("origin_fireball");
			}
			case DOLPHIN ->
			{
				for (int i = 0; i < 12; i++)
				{
					Bukkit.getScheduler().runTaskLater(Main.getInstance(), () ->
					{
						Location playerEyeLocation = player.getPlayer().getEyeLocation();
						double pitchRadians = Math.toRadians(playerEyeLocation.getPitch());
						double yawRadians = Math.toRadians(playerEyeLocation.getYaw());
						double x = -Math.sin(yawRadians) * Math.cos(pitchRadians);
						double y = -Math.sin(pitchRadians);
						double z = Math.cos(yawRadians) * Math.cos(pitchRadians);
						Vector direction = new Vector(x, y, z).multiply(2.5);
						if (player.getPlayer().isInWater())
						{
							player.getPlayer().setVelocity(direction);
						}
					}, 5 * i);
				}
			}
		}
	}

	public static File configFile;

	public static boolean hasOrigin(Player player)
	{
		return getOriginByPlayer(player) != null;
	}

	public static void setOriginType(OfflinePlayer player, OriginType originType)
	{
		Origin origin = getOriginByPlayer(player);
		if (origin == null)
		{
			return;
		}
		origins.remove(origin);
		origin.setOriginType(originType);
		origins.add(origin);
		origin.initialize();
		if (origin.getOriginType() == OriginType.DOLPHIN && !DolphinPlayerData.hasDolphinData(origin.getPlayer()))
		{
			DolphinPlayerData.addDolphinData(new DolphinPlayerData(origin.getPlayer()));
		}
		saveConfig();
	}

	public static void setPlayerCooldown(OfflinePlayer player, int cooldown)
	{
		Origin origin = getOriginByPlayer(player);
		if (origin == null)
		{
			return;
		}
		origins.remove(origin);
		origin.setCooldown(cooldown);
		origins.add(origin);
		saveConfig();
	}

	public static Origin getOriginByPlayer(OfflinePlayer player)
	{
		for (Origin origin : origins)
		{
			if (origin.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				return origin;
			}
		}
		return null;
	}

	public static ArrayList<Origin> getOriginsByOriginType(OriginType originType)
	{
		ArrayList<Origin> originsByType = new ArrayList<>();
		for (Origin origin : origins)
		{
			if (origin.getOriginType() == originType)
			{
				originsByType.add(origin);
			}
		}
		return originsByType;
	}

	public static void add(Origin origin)
	{
		if (origin.getOriginType() == OriginType.DOLPHIN)
		{
			DolphinPlayerData.addDolphinData(new DolphinPlayerData(origin.getPlayer()));
		}
		if (!origins.contains(origin))
		{
			origins.add(origin);
			saveConfig();
		}
	}

	public static boolean remove(Origin origin)
	{
		if (origin.getOriginType() == OriginType.DOLPHIN)
		{
			DolphinPlayerData.removePlayerDolphinData(origin.getPlayer());
		}
		if (origins.remove(origin))
		{
			saveConfig();
			return true;
		}
		return false;
	}

	public static void loadConfig()
	{
		origins.clear();
		try
		{
			Scanner playerOriginIn = new Scanner(configFile);
			while (playerOriginIn.hasNextLine())
			{
				String[] lineSegments = playerOriginIn.nextLine().split(" ");
				origins.add(new Origin(Bukkit.getOfflinePlayer(UUID.fromString(lineSegments[0])), OriginType.valueOf(lineSegments[1].toUpperCase()), Integer.parseInt(lineSegments[2])));
			}
			playerOriginIn.close();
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
			for (int i = 0; i < origins.size(); i++)
			{
				fileWriter.append(origins.get(i).getPlayer().getUniqueId().toString());
				fileWriter.append(" ");
				fileWriter.append(origins.get(i).getOriginType().name().toLowerCase());
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(origins.get(i).getCooldown()));
				if (i < origins.size() - 1)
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