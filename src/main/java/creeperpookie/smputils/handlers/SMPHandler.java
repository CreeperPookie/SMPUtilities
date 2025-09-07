package creeperpookie.smputils.handlers;

import creeperpookie.smputils.*;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.ingredients.CompressedNetheriteItem;
import creeperpookie.smputils.items.ingredients.EnchantedNetherStarItem;
import creeperpookie.smputils.items.misc.*;
import creeperpookie.smputils.items.misc.axe.ExplosiveNetheriteAxeItem;
import creeperpookie.smputils.items.recipes.BarrierItem;
import creeperpookie.smputils.items.recipes.NameTagItem;
import creeperpookie.smputils.lifesteal.LifeStealData;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Pair;
import creeperpookie.smputils.util.Utility;
import creeperpookie.smputils.util.enums.AttributeType;
import creeperpookie.smputils.util.enums.GravityType;
import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.server.BroadcastMessageEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.potion.*;
import org.bukkit.util.Vector;

import java.util.*;

public class SMPHandler implements Listener
{
	public static final ArrayList<OfflinePlayer> playersInRules = new ArrayList<>();
	public static final ArrayList<OfflinePlayer> playersInRecipes = new ArrayList<>();
	public static final ArrayList<OfflinePlayer> playersInCustomCommands = new ArrayList<>();
	public static final ArrayList<OfflinePlayer> reclaimablePlayers = new ArrayList<>();
	public static final ArrayList<OfflinePlayer> trustedPlayers = new ArrayList<>();
	public static final HashMap<OfflinePlayer, Pair<String[], Long>> lastCommandRan = new HashMap<>();
	public static final ArrayList<Pair<OfflinePlayer, Integer>> playersWithForcefields = new ArrayList<>();
	public static int gravityStrength;
	public static GravityType gravity = GravityType.DOWN;

	public static boolean isPlayerNotTrusted(CommandSender sender)
	{
		if (sender instanceof ConsoleCommandSender) return false;
		if (!(sender instanceof Player)) return true;
		if (Main.isOwner(sender))
		{
			return false;
		}
		for (OfflinePlayer trustedPlayer : trustedPlayers)
		{
			if (trustedPlayer.getUniqueId().equals(((Player) sender).getUniqueId()))
			{
				return false;
			}
		}
		return true;
	}

	@EventHandler
	public void serverTickStartEvent(ServerTickStartEvent event)
	{
		ArrayList<LifeStealData> removedTempItems = new ArrayList<>();
		for (LifeStealData lsData : LifeStealData.getData())
		{
			if (lsData.hasTempItems() && System.currentTimeMillis() - lsData.getTempItems().getTime() >= (1000 * 60 * 5))
			{
				removedTempItems.add(lsData);
				lsData.getPlayer().sendMessage(Component.text("You ran out of time!").color(DefaultTextColor.GOLD));
				lsData.getPlayer().sendMessage(Component.text("Your saved items were deleted.").color(DefaultTextColor.RED));
			}
		}
		while (!removedTempItems.isEmpty())
		{
			removedTempItems.remove(0).clearTempItems();
		}
		for (WallForcefield wallForcefield : WallForcefield.getForcefields())
		{
			Location pos1 = wallForcefield.getPos1();
			Location pos2 = wallForcefield.getPos2();
			ArrayList<Player> javaPlayers = new ArrayList<>();
			ArrayList<Player> bedrockPlayers = new ArrayList<>();
			for (Player player : pos1.getNearbyPlayers(25))
			{
				if (!player.getName().startsWith("."))
				{
					javaPlayers.add(player);
				}
				else
				{
					bedrockPlayers.add(player);
				}
			}
			for (Player player : pos2.getNearbyPlayers(25))
			{
				if (!player.getName().startsWith(".") && !javaPlayers.contains(player))
				{
					javaPlayers.add(player);
				}
				else if (player.getName().startsWith(".") && !bedrockPlayers.contains(player))
				{
					bedrockPlayers.add(player);
				}
			}
			double change = 0.5;
			double blockX1 = pos1.getBlockX() + 0.5;
			double blockX2 = pos2.getBlockX() + 0.5;
			double blockY1 = wallForcefield.isHorizontal() ? 0.5 : pos1.getBlockY() + 1.0;
			double blockY2 = wallForcefield.isHorizontal() ? 0.5 : pos2.getBlockY() + 0.0;
			double blockZ1 = pos1.getBlockZ() + 0.5;
			double blockZ2 = pos2.getBlockZ() + 0.5;
			if (!javaPlayers.isEmpty())
			{
				for (double x = blockX1; (blockX2 < blockX1 ? x >= blockX2 : x <= blockX2); x += (blockX2 < blockX1 ? -1 * change : change))
				{
					for (double y = blockY1; (blockY2 < blockY1 ? y >= blockY2 : y <= blockY2); y += (blockY2 < blockY1 ? -1 * change : change))
					{
						for (double z = blockZ1; (blockZ2 < blockZ1 ? z >= blockZ2 : z <= blockZ2); z += (blockZ2 < blockZ1 ? -1 * change : change))
						{
							if (!wallForcefield.getState() && Math.random() < 0.75)
							{
								continue;
							}
							pos1.getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, javaPlayers, null, x, y, z, 1, 0, 0, 0, 0, new Particle.DustTransition(wallForcefield.getState() ? Color.fromRGB(200, 200, 200) : Color.fromRGB(50, 50, 50), wallForcefield.getState() ? Color.fromRGB(200, 200, 200) : Color.fromRGB(50, 50, 50), 0.5f), false);
						}
					}
				}
			}
			if (!bedrockPlayers.isEmpty() && event.getTickNumber() % 10 == 0)
			{
				change = 0.75;
				for (double x = blockX1; (blockX2 < blockX1 ? x >= blockX2 : x <= blockX2); x += (blockX2 < blockX1 ? -1 * change : change))
				{
					for (double y = blockY1; (blockY2 < blockY1 ? y >= blockY2 : y <= blockY2); y += (blockY2 < blockY1 ? -1 * change : change))
					{
						for (double z = blockZ1; (blockZ2 < blockZ1 ? z >= blockZ2 : z <= blockZ2); z += (blockZ2 < blockZ1 ? -1 * change : change))
						{
							if (!wallForcefield.getState() && Math.random() < 0.85)
							{
								continue;
							}
							pos1.getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, bedrockPlayers, null, x, y, z, 1, 0, 0, 0, 0, new Particle.DustTransition(wallForcefield.getState() ? Color.fromRGB(200, 200, 200) : Color.fromRGB(50, 50, 50), wallForcefield.getState() ? Color.fromRGB(200, 200, 200) : Color.fromRGB(50, 50, 50), 0.5f), false);
						}
					}
				}
			}
		}
		ArrayList<World> activeWorlds = new ArrayList<>();
		for (Player player : Bukkit.getOnlinePlayers())
		{
			if (isPlayerNotTrusted(player))
			{
				for (int i = 0; i < player.getInventory().getSize(); i++)
				{
					ItemStack currentItem = player.getInventory().getItem(i);
					if (currentItem != null)
					{
						if (Main.isMaterialBlacklisted(currentItem.getType()))
						{
							player.getInventory().clear(i);
						}
						else if (currentItem.getType().name().contains("SPAWN_EGG") || currentItem.getType() == Material.BEEHIVE)
						{
							player.getInventory().setItem(i, new ItemStack(currentItem.getType(), currentItem.getAmount()));
						}
						else if (currentItem.getType() == Material.WRITABLE_BOOK || currentItem.getType() == Material.WRITTEN_BOOK)
						{
							BookMeta bookMeta = (BookMeta) currentItem.getItemMeta();
							outer:
							for (int page = 1; page <= bookMeta.getPageCount(); page++)
							{
								String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
								for (int j = 0; j < pageText.length(); j++)
								{
									char currentChar = pageText.charAt(j);
									if (currentChar < 32 || currentChar == 127 || (currentChar >= 128 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
									{
										player.getInventory().clear(i);
										break outer;
									}
								}
							}
						}
					}
				}
				for (int i = 0; i < player.getEnderChest().getSize(); i++)
				{
					ItemStack currentItem = player.getEnderChest().getItem(i);
					if (currentItem != null)
					{
						if (Main.isMaterialBlacklisted(currentItem.getType()))
						{
							player.getEnderChest().clear(i);
						}
						else if (currentItem.getType().name().contains("SPAWN_EGG") || currentItem.getType() == Material.BEEHIVE)
						{
							player.getEnderChest().setItem(i, new ItemStack(currentItem.getType(), currentItem.getAmount()));
						}
						else if (currentItem.getType() == Material.WRITABLE_BOOK || currentItem.getType() == Material.WRITTEN_BOOK)
						{
							BookMeta bookMeta = (BookMeta) currentItem.getItemMeta();
							outer:
							for (int page = 1; page <= bookMeta.getPageCount(); page++)
							{
								String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
								for (int j = 0; j < pageText.length(); j++)
								{
									char currentChar = pageText.charAt(j);
									if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
									{
										player.getEnderChest().clear(i);
										break outer;
									}
								}
							}
						}
					}
				}
			}
			if (!activeWorlds.contains(player.getWorld()))
			{
				activeWorlds.add(player.getWorld());
			}
		}
		for (World world : activeWorlds)
		{
			for (Entity entity : world.getEntities())
			{
				if (!entity.isDead())
				{
					if (entity instanceof Player && event.getTickNumber() % 2 == 0)
					{
						for (Pair<OfflinePlayer, Integer> pair : playersWithForcefields)
						{
							if (pair.getLeft().getUniqueId().equals(((OfflinePlayer) entity).getUniqueId()))
							{
								double interval = Math.toRadians(24);
								Location center = new Location(entity.getWorld(), entity.getLocation().getX(), entity.getLocation().getY(), entity.getLocation().getZ());
								for (double theta = 0; theta <= 2 * Math.PI; theta += interval)
								{
									for (double phi = 0; phi < Math.PI; phi += interval)
									{
										double x = pair.getRight() * Math.sin(theta) * Math.cos(phi);
										double y = pair.getRight() * Math.cos(theta);
										double z = pair.getRight() * Math.sin(theta) * Math.sin(phi);
										Location location = center.clone().add(new Vector(x, y, z));
										if (location.getBlock().getType() == Material.AIR)
										{
											entity.getWorld().spawnParticle(Particle.DUST_COLOR_TRANSITION, location, 1, new Particle.DustTransition(Color.fromRGB(127, 127, 127), Color.fromRGB(127, 127, 127), 1));
										}
									}
								}
								for (Entity nearbyEntity : ((Player) pair.getLeft()).getNearbyEntities(pair.getRight(), pair.getRight(), pair.getRight()))
								{
									if (((Player) pair.getLeft()).getLocation().distance(nearbyEntity.getLocation()) <= pair.getRight() && nearbyEntity.getType() != EntityType.DROPPED_ITEM && !nearbyEntity.hasPermission("smputilities.forcefield.immune"))
									{
										nearbyEntity.setVelocity(nearbyEntity.getLocation().toVector().subtract(((Player) pair.getLeft()).getLocation().toVector()).add(new Vector(0, 2, 0)).multiply(2));
									}
								}
							}
						}
					}
					if (gravity == GravityType.DOWN)
					{
						entity.setGravity(true);
						if (entity instanceof LivingEntity && (!entity.hasGravity() || ((LivingEntity) entity).hasPotionEffect(PotionEffectType.LEVITATION)))
						{
							if (gravityStrength < 3)
							{
								((LivingEntity) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, PotionEffect.INFINITE_DURATION, gravityStrength));
							}
							else
							{
								((LivingEntity) entity).removePotionEffect(PotionEffectType.LEVITATION);
							}
						}
					}
					else if (gravity == GravityType.NONE)
					{
						entity.setGravity(false);
						boolean hasStartVelocity = false;
						Set<String> tags = entity.getScoreboardTags();
						Vector velocity = new Vector();
						for (String string : tags)
						{
							if (string.startsWith("startVelocity"))
							{
								hasStartVelocity = true;
								switch (string.substring(13).charAt(0))
								{
									case 'X' -> velocity.setX(Double.parseDouble(string.substring(15)));
									case 'Y' -> velocity.setY(Double.parseDouble(string.substring(15)));
									case 'Z' -> velocity.setZ(Double.parseDouble(string.substring(15)));
								}
							}
						}
						if (hasStartVelocity)
						{
							entity.setVelocity(velocity);
						}
						if (entity instanceof LivingEntity)
						{
							((LivingEntity) entity).removePotionEffect(PotionEffectType.LEVITATION);
							((LivingEntity) entity).removePotionEffect(PotionEffectType.SLOW_FALLING);
						}
					}
					else if (gravity == GravityType.UP)
					{
						entity.setGravity(true);
						if (entity instanceof LivingEntity)
						{
							((LivingEntity) entity).removePotionEffect(PotionEffectType.SLOW_FALLING);
							if (entity.getType() != EntityType.CREEPER)
							{
								((LivingEntity) entity).addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 1000000, gravityStrength));
								if (entity.getLocation().getY() > 320 + 256 && event.getTickNumber() % 20 == 0)
								{
									((LivingEntity) entity).damage(2);
								}
							}
						}
					}
				}
			}
		}
	}

	@EventHandler
	public void entitySpawnEvent(EntitySpawnEvent event)
	{
		if (gravity == GravityType.DOWN && event.getEntity() instanceof LivingEntity && gravityStrength < 3)
		{
			((LivingEntity) event.getEntity()).addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 1000000, gravityStrength));
		}
		if (gravity == GravityType.NONE)
		{
			event.getEntity().setGravity(false);
			event.getEntity().addScoreboardTag("startVelocityX=" + event.getEntity().getVelocity().getX());
			event.getEntity().addScoreboardTag("startVelocityY=" + event.getEntity().getVelocity().getY());
			event.getEntity().addScoreboardTag("startVelocityZ=" + event.getEntity().getVelocity().getZ());
		}
		else if (gravity == GravityType.UP && event.getEntity() instanceof LivingEntity && (event.getEntityType() != EntityType.PLAYER && event.getEntityType() != EntityType.CREEPER) && event.getEntity().getWorld().getEnvironment() != World.Environment.THE_END)
		{
			((LivingEntity) event.getEntity()).addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 1000000, gravityStrength));
		}
	}

	@EventHandler
	public void entityDamageEvent(EntityDamageEvent event)
	{
		if (event.getEntityType() == EntityType.PLAYER && (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION || event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) && event.getEntity().getScoreboardTags().contains("usingExplodingAxe"))
		{
			event.setCancelled(true);
			event.getEntity().removeScoreboardTag("usingExplodingAxe");
		}
	}

	@EventHandler
	public void entityDamageByEntityEvent(EntityDamageByEntityEvent event)
	{
		if (event.getEntityType() == EntityType.ENDERMAN && event.getDamager() instanceof Player) event.getEntity().addScoreboardTag("target_override");
		if (event.getDamager().getType() != EntityType.PLAYER) return;
		if (((Player) event.getDamager()).getInventory().getItemInMainHand().lore() != null && ((Player) event.getDamager()).getInventory().getItemInMainHand().containsEnchantment(Enchantment.ARROW_INFINITE) && Utility.isPlayerCritAttacking((Player) event.getDamager()))
		{
			for (Component component : ((Player) event.getDamager()).getInventory().getItemInMainHand().lore())
			{
				if (PlainTextComponentSerializer.plainText().serialize(component).contains("Explosive I"))
				{
					event.getDamager().addScoreboardTag("usingExplodingAxe");
					event.getEntity().getWorld().createExplosion(event.getEntity().getLocation(), 2, false, false);
					break;
				}
			}
		}
		if (event.getEntityType() != EntityType.PLAYER) return;
		if ((((Player) event.getEntity()).getHealth() - event.getFinalDamage() <= 0))
		{
			LifeStealData killerLSData = LifeStealData.getDataByPlayer((Player) event.getDamager());
			if (killerLSData == null)
			{
				killerLSData = new LifeStealData((Player) event.getDamager(), ((Player) event.getDamager()).getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
			}
			if (killerLSData.hasTempItems())
			{
				if (killerLSData.getTempItems().hasEnoughSpace())
				{
					int itemCount = killerLSData.getTempItems().getLostItems().length;
					int remainingItems = killerLSData.getTempItems().reclaim();
					if (remainingItems == 0)
					{
						event.getDamager().sendMessage("Successfully reclaimed your " + itemCount + " item" + (itemCount == 1 ? "" : "s"));
						LifeStealData.getDataByPlayer((Player) event.getDamager()).clearTempItems();
					}
					else
					{
						event.getDamager().sendMessage
								(
										Component.text("Successfully reclaimed").appendSpace()
												.append(Component.text((itemCount - remainingItems))).appendSpace()
												.append(Component.text("item"))
												.append(Component.text(itemCount == 1 ? "" : "s"))
												.append(Component.text(";")).appendNewline()
												.append(Component.text("To reclaim the remaining")).appendSpace()
												.append(Component.text(remainingItems)).appendSpace()
												.append(Component.text(remainingItems == 1 ? "" : "s")).appendSpace()
												.append(Component.text(",")).appendNewline()
												.append(Component.text("Clear more inventory space and")).appendNewline()
												.append(Component.text("run /reclaim."))
								);
						if (!reclaimablePlayers.contains((Player) event.getDamager()))
						{
							reclaimablePlayers.add(((Player) event.getDamager()));
						}
					}
				}
				else
				{
					event.getDamager().sendMessage
							(
									Component.text("You don't have enough free space").color(DefaultTextColor.RED).appendNewline()
											.append(Component.text("to reclaim your items!").color(DefaultTextColor.RED)).appendNewline()
											.append(Component.text("However, you can use the /reclaim command")).appendNewline()
											.append(Component.text("to retrieve your items once you have")).appendNewline()
											.append(Component.text("cleared enough space (" + killerLSData.getTempItems().getLostItems().length + " slots)"))
							);
					if (!reclaimablePlayers.contains((Player) event.getDamager()))
					{
						reclaimablePlayers.add(((Player) event.getDamager()));
					}
				}
			}
			LifeStealData lsData;
			if (!LifeStealData.hasData((Player) event.getEntity()))
			{
				lsData = new LifeStealData((Player) event.getEntity(), ((Player) event.getEntity()).getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
			}
			else
			{
				lsData = LifeStealData.getDataByPlayer((Player) event.getEntity());
			}
			if (lsData.getHearts() - 2 <= 0)
			{
				event.getEntity().sendMessage
						(
								Component.text("You lost all your hearts!").color(DefaultTextColor.RED).appendNewline()
										.append(Component.text("Because of this, your")).appendNewline()
										.append(Component.text("walking speed will be reduced").color(DefaultTextColor.GOLD)).appendNewline()
										.append(Component.text("and there is a small chance that")).appendNewline()
										.append(Component.text("some of your items will be moved to temp storage.").color(DefaultTextColor.RED)).appendNewline()
										.append(Component.text("To get them back, you have to kill another player!").color(DefaultTextColor.AQUA)).appendNewline()
										.append(Component.text("If you don't kill a player within 5 minutes,")).appendNewline()
										.append(Component.text("they will be removed.").color(TextColor.color(DefaultTextColor.RED)))
						);
				((Player) event.getEntity()).getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(((Player) event.getEntity()).getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).getValue() * 0.90);
				for (int i = 0; i < ((Player) event.getEntity()).getInventory().getSize(); i++)
				{
					if (Math.random() < 0.25 && ((Player) event.getEntity()).getInventory().getItem(i) != null)
					{
						lsData.addTempItems(i);
						((Player) event.getEntity()).getInventory().clear(i);
					}
				}
			}
			else
			{
				lsData.setHearts(lsData.getHearts() - 2);
				((Player) event.getEntity()).getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(lsData.getHearts());
			}
			killerLSData.setHearts(killerLSData.getHearts() + 2);
			((Player) event.getDamager()).getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(killerLSData.getHearts());
			((Player) event.getDamager()).getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(((Player) event.getDamager()).getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).getValue() * (1 / .975));
			ItemStack playerHead = new ItemStack(Material.PLAYER_HEAD);
			SkullMeta meta = (SkullMeta) playerHead.getItemMeta();
			meta.setOwningPlayer((Player) event.getEntity());
			playerHead.setItemMeta(meta);
			event.getEntity().getWorld().dropItemNaturally(event.getEntity().getLocation(), playerHead);
		}
	}

	@EventHandler
	public void potionSplashEvent(PotionSplashEvent event)
	{
		for (PotionEffect potionEffect : event.getPotion().getEffects())
		{
			Bukkit.getConsoleSender().sendMessage("new splash potion, potion = " + Utility.formatText(potionEffect.getType().getName()) + ":" + potionEffect.getAmplifier());
			if (potionEffect.getType().getName().equals(PotionEffectType.HEAL.getName()) && potionEffect.getAmplifier() > 32)
			{
				Bukkit.getConsoleSender().sendMessage("Illegal healing potion detected, potion = " + Utility.formatText(potionEffect.getType().getName()) + ":" + potionEffect.getAmplifier());
				event.setCancelled(true);
			}
		}
	}

	@EventHandler
	public void inventoryClickEvent(InventoryClickEvent event)
	{
		if (event.getCurrentItem() == null) return;
		ItemStack clickedItem = event.getCurrentItem();
		ItemStack itemOnCursor = event.getCursor();
		Inventory openInventory = event.getWhoClicked().getOpenInventory().getTopInventory();
		if (playersInRecipes.contains((Player) event.getWhoClicked()))
		{
			if (CustomItem.isCustomItem(clickedItem, NameTagItem.class) || CustomItem.isCustomItem(itemOnCursor, NameTagItem.class))
				showRecipe(event, NameTagItem.class);
			else if (CustomItem.isCustomItem(clickedItem, EnchantedNetherStarItem.class) || CustomItem.isCustomItem(itemOnCursor, EnchantedNetherStarItem.class))
				showRecipe(event, EnchantedNetherStarItem.class);
			else if (CustomItem.isCustomItem(clickedItem, CompressedNetheriteItem.class) || CustomItem.isCustomItem(itemOnCursor, CompressedNetheriteItem.class))
				showRecipe(event, CompressedNetheriteItem.class);
			else if (CustomItem.isCustomItem(clickedItem, BarrierItem.class) || CustomItem.isCustomItem(itemOnCursor, BarrierItem.class))
				showRecipe(event, BarrierItem.class);
			else if (CustomItem.isCustomItem(clickedItem, AttributeUpgradeItem.class) || CustomItem.isCustomItem(itemOnCursor, AttributeUpgradeItem.class))
				showRecipe(event, AttributeUpgradeItem.class);
			else if (CustomItem.isCustomItem(clickedItem, AttributeDowngradeItem.class) || CustomItem.isCustomItem(itemOnCursor, AttributeDowngradeItem.class))
				showRecipe(event, AttributeDowngradeItem.class);
			else if (CustomItem.isCustomItem(clickedItem, BlockHiderItem.class) || CustomItem.isCustomItem(itemOnCursor, BlockHiderItem.class))
				showRecipe(event, BlockHiderItem.class);
			else if (CustomItem.isCustomItem(clickedItem, MailboxItem.class) || CustomItem.isCustomItem(itemOnCursor, MailboxItem.class))
				showRecipe(event, MailboxItem.class);
			else if (CustomItem.isCustomItem(clickedItem, InstantTNTItem.class) || CustomItem.isCustomItem(itemOnCursor, InstantTNTItem.class))
				showRecipe(event, InstantTNTItem.class);
			else if (CustomItem.isCustomItem(clickedItem, ExplosiveNetheriteAxeItem.class) || CustomItem.isCustomItem(itemOnCursor, ExplosiveNetheriteAxeItem.class))
				showRecipe(event, ExplosiveNetheriteAxeItem.class);
			else if (event.getClickedInventory() instanceof CraftingInventory && openInventory instanceof CraftingInventory)
				event.setCancelled(true);
		}
		else if
		(
				(playersInRules.contains(((Player) event.getWhoClicked())) && Main.rules.contains(clickedItem) || Main.rules.contains(itemOnCursor)) ||
				(playersInCustomCommands.contains(((Player) event.getWhoClicked())) && Main.customCommands.contains(clickedItem) || Main.customCommands.contains(itemOnCursor))
		)
		{
			event.setCancelled(true);
		}
		else if (!playersInRecipes.contains((Player) event.getWhoClicked()) && CustomItem.isCustomItem(clickedItem, InstantTNTItem.class) && event.getClick() != ClickType.CREATIVE && !event.isRightClick()) Utility.spawnInstantTNT(event.getWhoClicked().getEyeLocation(), clickedItem.getAmount());
		else if (AttributeChange.hasPlayer((Player) event.getWhoClicked()) && clickedItem.equals(Utility.stringAsItemStack("firework_rocket 1", "Walking Speed")) || itemOnCursor.equals(Utility.stringAsItemStack("firework_rocket 1", "Walking Speed")))
		{
			event.setCancelled(true);
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				AttributeChange.setAttributeByPlayer((Player) event.getWhoClicked(), Attribute.GENERIC_MOVEMENT_SPEED);
			});
		}
		else if (clickedItem.isSimilar(Utility.stringAsItemStack("elytra 1", "Flying Speed")) || itemOnCursor.equals(Utility.stringAsItemStack("elytra 1", "Flying Speed")))
		{
			event.setCancelled(true);
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				AttributeChange.setAttributeByPlayer((Player) event.getWhoClicked(), Attribute.GENERIC_FLYING_SPEED);
			});
		}
		else if (clickedItem.isSimilar(Utility.stringAsItemStack("netherite_sword 1", "Attack Speed")) || itemOnCursor.equals(Utility.stringAsItemStack("netherite_sword 1", "Attack Speed")))
		{
			event.setCancelled(true);
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				AttributeChange.setAttributeByPlayer((Player) event.getWhoClicked(), Attribute.GENERIC_ATTACK_SPEED);
			});
		}
		else if (clickedItem.isSimilar(Utility.stringAsItemStack("slime_ball 1", "Knockback")) || itemOnCursor.equals(Utility.stringAsItemStack("slime_ball 1", "Knockback")))
		{
			event.setCancelled(true);
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				AttributeChange.setAttributeByPlayer((Player) event.getWhoClicked(), Attribute.GENERIC_ATTACK_KNOCKBACK);
			});
		}
		else if (clickedItem.isSimilar(Utility.stringAsItemStack("shield 1", "Knockback Resistance")) || itemOnCursor.equals(Utility.stringAsItemStack("shield 1", "Knockback Resistance")))
		{
			event.setCancelled(true);
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				AttributeChange.setAttributeByPlayer((Player) event.getWhoClicked(), Attribute.GENERIC_KNOCKBACK_RESISTANCE);
			});
		}
		else if (clickedItem.isSimilar(Utility.stringAsItemStack("netherite_axe 1", "Attack Damage")) || itemOnCursor.equals(Utility.stringAsItemStack("netherite_axe 1", "Attack Damage")))
		{
			event.setCancelled(true);
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				AttributeChange.setAttributeByPlayer((Player) event.getWhoClicked(), Attribute.GENERIC_ATTACK_DAMAGE);
			});
		}
		else if (clickedItem.isSimilar(Utility.stringAsItemStack("netherite_chestplate 1", "Armor Toughness")) || itemOnCursor.equals(Utility.stringAsItemStack("netherite_chestplate 1", "Armor Toughness")))
		{
			event.setCancelled(true);
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				AttributeChange.setAttributeByPlayer((Player) event.getWhoClicked(), Attribute.GENERIC_ARMOR_TOUGHNESS);
			});
		}
	}

	@EventHandler
	public void inventoryCloseEvent(InventoryCloseEvent event)
	{
		Player player = (Player) event.getPlayer();
		if (playersInRecipes.contains(player) && event.getInventory() instanceof CraftingInventory)
		{
			event.getInventory().clear();
			if (event.getReason() != InventoryCloseEvent.Reason.PLUGIN)
			{
				playersInRecipes.remove(player);
			}
		}
		else if (playersInRules.contains(player) && !(event.getInventory() instanceof PlayerInventory))
		{
			event.getInventory().clear();
			if (event.getReason() != InventoryCloseEvent.Reason.PLUGIN)
			{
				playersInRules.remove(player);
			}
		}
		else if (playersInCustomCommands.contains(player) && !(event.getInventory() instanceof PlayerInventory))
		{
			event.getInventory().clear();
			if (event.getReason() != InventoryCloseEvent.Reason.PLUGIN)
			{
				playersInCustomCommands.remove(player);
			}
		}
		else if (AttributeChange.hasPlayer(player) && !(event.getInventory() instanceof PlayerInventory))
		{
			event.getInventory().clear();
		}
	}

	@EventHandler
	public void projectileHitEvent(ProjectileHitEvent event)
	{
		if (event.getEntityType() == EntityType.FIREBALL && event.getEntity().getScoreboardTags().contains("origin_fireball"))
		{
			event.getHitEntity().setFireTicks(40);
		}
	}

































	@EventHandler
	public void playerDeathEvent(PlayerDeathEvent event)
	{
		for (String tag : event.getPlayer().getScoreboardTags())
		{
			if (tag.startsWith("inForcefieldAt") && System.currentTimeMillis() - Long.parseLong(tag.substring(15)) < (1000 * 2))
			{
				event.deathMessage(Component.text(event.getPlayer().getName()).appendSpace().append(Component.text("tried to pass through a forcefield")));
				event.getPlayer().removeScoreboardTag(tag);
				break;
			}
		}
	}

	@EventHandler
	public void playerJoinEvent(PlayerJoinEvent event)
	{
		if (Main.isOwner(event.getPlayer()))
		{
			event.joinMessage(DefaultTextColor.gradient(event.getPlayer().getName(), 0xFF7000, 0xFF9000).appendSpace().append(Component.text("joined the game").color(DefaultTextColor.YELLOW)));
			event.getPlayer().setOp(true);
			if (Main.lastJoinedPlayer != null)
			{
				event.getPlayer().sendMessage("The last player that joined was " + Main.lastJoinedPlayer.getName());
				Main.lastJoinedPlayer = null;
				Main.saveConfigValues = true;
			}
			if (!Main.offlineReports.isEmpty())
			{
				event.getPlayer().sendMessage("While you were offline, you received " + Main.offlineReports.size() + " report" + (Main.offlineReports.size() == 1 ? "s" : "") + ": ");
				for (Pair<OfflinePlayer, String> report : Main.offlineReports)
				{
					event.getPlayer().sendMessage(Component.text("[").append(Component.text("Report").color(DefaultTextColor.DARK_GRAY).append(Component.text("] ")).append(Component.text(report.getLeft().getName()).color(DefaultTextColor.BLUE)).append(Component.text(": ")).append(Component.text(report.getRight()).color(DefaultTextColor.AQUA))));
				}
				Main.offlineReports.clear();
				Main.saveConfigValues = true;
			}
			if (!Main.suggestions.isEmpty())
			{
				event.getPlayer().sendMessage("You received " + Main.suggestions.size() + " suggestion" + (Main.suggestions.size() == 1 ? "s" : "") + ": ");
				for (Pair<OfflinePlayer, String> report : Main.suggestions)
				{
					event.getPlayer().sendMessage(Component.text("[").append(Component.text("Suggestion").color(DefaultTextColor.BLUE).append(Component.text("] ")).append(Component.text(report.getLeft().getName()).color(DefaultTextColor.GOLD)).append(Component.text(": ")).append(Component.text(report.getRight()).color(DefaultTextColor.AQUA))));
				}
				Main.suggestions.clear();
				Main.saveConfigValues = true;
			}
		}
		else if (!Main.isOwner(event.getPlayer()))
		{
			event.joinMessage(CustomNameColor.hasCustomColor(event.getPlayer()) ? CustomNameColor.getFormattedPlayerName(event.getPlayer()) : Component.text(event.getPlayer().getName()).color(DefaultTextColor.YELLOW).appendSpace().append(Component.text("joined the game").color(DefaultTextColor.YELLOW)));
			Main.lastJoinedPlayer = event.getPlayer();
			Main.saveConfigValues = true;
		}
		else if (!event.getPlayer().hasPlayedBefore())
		{
			event.getPlayer().sendMessage(Component.text("Welcome to " + Main.IP + "!"));
			event.getPlayer().sendMessage(Component.newline());
			event.getPlayer().chat("/info");
			event.getPlayer().sendMessage(Component.newline());
			event.getPlayer().sendMessage(Component.text("I hope you enjoy your time here!"));
		}
		if (LifeStealData.hasData(event.getPlayer()))
		{
			event.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(LifeStealData.getDataByPlayer(event.getPlayer()).getHearts() * 2);
		}
	}

	@EventHandler
	public void playerQuitEvent(PlayerQuitEvent event)
	{
		if (Main.isOwner(event.getPlayer()))
		{
			event.quitMessage(DefaultTextColor.gradient(event.getPlayer().getName(), 0xFF7000, 0xFF9000).appendSpace().append(Component.text("left the game").color(DefaultTextColor.YELLOW)));
		}
		else
		{
			event.quitMessage((CustomNameColor.hasCustomColor(event.getPlayer()) ? CustomNameColor.getFormattedPlayerName(event.getPlayer()) : Component.text(event.getPlayer().getName()).color(DefaultTextColor.YELLOW)).appendSpace().append(Component.text("left the game").color(DefaultTextColor.YELLOW)));
		}
	}

	@EventHandler
	public void playerMoveEvent(PlayerMoveEvent event)
	{
		for (Claim claim : Claim.getClaims())
		{
			if (claim.isClaimOwner(event.getPlayer()) && claim.getLastPlayerInClaim() != null && (!claim.getLastPlayerInClaim().isOnline() || !claim.includesBlock((claim.getLastPlayerInClaim().getPlayer()).getLocation().toBlockLocation().getBlock())))
			{
				event.getPlayer().sendMessage("The last player to enter your claim was " + claim.getLastPlayerInClaim().getName());
				claim.setLastPlayerInClaim(null);
				break;
			}
			else if (!claim.isClaimOwner(event.getPlayer()) && claim.includesBlock(event.getTo().toBlockLocation().getBlock()))
			{
				claim.setLastPlayerInClaim(event.getPlayer());
				break;
			}
		}
		for (WallForcefield wallForcefield : WallForcefield.getForcefields())
		{
			if (wallForcefield.getState() && !wallForcefield.includesBlock(event.getFrom().getBlock()) && wallForcefield.includesBlock(event.getTo().toBlockLocation().getBlock()) && wallForcefield.isNotOwner(event.getPlayer()) && !wallForcefield.isTrustedPlayer(event.getPlayer()))
			{
				event.getPlayer().setVelocity(new Vector());
				for (String tag : new HashSet<>(event.getPlayer().getScoreboardTags()))
				{
					if (tag.startsWith("inForcefieldAt="))
					{
						event.getPlayer().removeScoreboardTag(tag);
					}
				}
				Vector velocity = new Vector();
				Block forceFieldIntersection;
				if (wallForcefield.isHorizontal())
				{
					for (int y = wallForcefield.getPos1().getBlockY(); (wallForcefield.getPos2().getBlockY() < wallForcefield.getPos1().getBlockY() ? y >= wallForcefield.getPos2().getBlockY() : y <= wallForcefield.getPos2().getBlockY()); y += (wallForcefield.getPos2().getBlockY() < wallForcefield.getPos1().getBlockY() ? -1 : 1))
					{
						if (event.getTo().getBlockY() == y)
						{
							forceFieldIntersection = wallForcefield.getPos1().getWorld().getBlockAt(event.getTo().getBlockX(), y, event.getTo().getBlockZ());
							velocity.setY(event.getFrom().getBlockY() < forceFieldIntersection.getLocation().getBlockY() ? -1 : 1);
						}
					}
				}
				else if (wallForcefield.getPos1().getBlockX() != wallForcefield.getPos2().getBlockX())
				{
					velocity.setY(0.1);
					for (int x = wallForcefield.getPos1().getBlockX(); (wallForcefield.getPos2().getBlockX() < wallForcefield.getPos1().getBlockX() ? x >= wallForcefield.getPos2().getBlockX() : x <= wallForcefield.getPos2().getBlockX()); x += (wallForcefield.getPos2().getBlockX() < wallForcefield.getPos1().getBlockX() ? -1 : 1))
					{
						if (event.getTo().getBlockX() == x)
						{
							forceFieldIntersection = wallForcefield.getPos1().getWorld().getBlockAt(x, event.getTo().getBlockY(), event.getTo().getBlockZ());
							velocity.setZ(event.getFrom().getBlockZ() < forceFieldIntersection.getLocation().getBlockZ() ? -1 : 1);
						}
					}
				}
				else if (wallForcefield.getPos1().getBlockZ() != wallForcefield.getPos2().getBlockZ())
				{
					for (int z = wallForcefield.getPos1().getBlockZ(); (wallForcefield.getPos2().getBlockZ() < wallForcefield.getPos1().getBlockZ() ? z >= wallForcefield.getPos2().getBlockZ() : z <= wallForcefield.getPos2().getBlockZ()); z += (wallForcefield.getPos2().getBlockZ() < wallForcefield.getPos1().getBlockZ() ? -1 : 1))
					{
						if (event.getTo().getBlockZ() == z)
						{
							forceFieldIntersection = wallForcefield.getPos1().getWorld().getBlockAt(event.getTo().getBlockX(), event.getTo().getBlockY(), z);
							velocity.setX(event.getFrom().getBlockX() < forceFieldIntersection.getLocation().getBlockX() ? -1 : 1);
						}
					}
				}
				event.getPlayer().addScoreboardTag("inForcefieldAt=" + System.currentTimeMillis());
				event.getPlayer().damage(2);
				event.getPlayer().setVelocity(velocity.multiply(0.75));
			}
		}
	}

	@EventHandler
	public void playerInteractEvent(PlayerInteractEvent event)
	{
		ItemStack heldItem = event.getPlayer().getInventory().getItemInMainHand();
		if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)
		{
			if (CustomItem.isCustomItem(heldItem, HeartItem.class))
			{
				LifeStealData lsData;
				heldItem.setAmount(heldItem.getAmount() - 1);
				if (LifeStealData.hasData(event.getPlayer()))
				{
					lsData = LifeStealData.getDataByPlayer(event.getPlayer());
				}
				else
				{
					lsData = new LifeStealData(event.getPlayer(), event.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue());
				}
				lsData.setHearts(lsData.getHearts() + 2);
				event.getPlayer().getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(lsData.getHearts());
				event.getPlayer().sendMessage("+ 1 heart");
			}
			else if (CustomItem.isCustomItem(heldItem, AttributeDowngradeItem.class) && !AttributeChange.hasPlayer(event.getPlayer()))
			{
				AttributeChange.add(new AttributeChange(event.getPlayer(), AttributeType.DOWNGRADE));
			}
			else if (CustomItem.isCustomItem(heldItem, AttributeUpgradeItem.class) && !AttributeChange.hasPlayer(event.getPlayer()))
			{
				AttributeChange.add(new AttributeChange(event.getPlayer(), AttributeType.UPGRADE));
			}

		}
	}

	@EventHandler
	public void playerLoginEvent(PlayerLoginEvent event)
	{
		if (event.getResult() == PlayerLoginEvent.Result.KICK_FULL)
		{
			event.setResult(PlayerLoginEvent.Result.ALLOWED);
		}
	}

	@EventHandler
	public void playerKickEvent(PlayerKickEvent event)
	{
		if (Main.isOwner(event.getPlayer()))
		{
			event.setCancelled(true);
			if (event.getCause() == PlayerKickEvent.Cause.BANNED)
			{
				Bukkit.getBanList(BanList.Type.NAME).pardon(event.getPlayer().getName());
			}
			else if (event.getCause() == PlayerKickEvent.Cause.IP_BANNED)
			{
				Bukkit.unbanIP(event.getPlayer().getAddress().getAddress().getHostAddress());
			}
		}
		else if (event.getCause() == PlayerKickEvent.Cause.UNSIGNED_CHAT || event.getCause() == PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED || event.getCause() == PlayerKickEvent.Cause.FLYING_PLAYER || event.getCause() == PlayerKickEvent.Cause.FLYING_VEHICLE || event.getCause() == PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT || event.getCause() == PlayerKickEvent.Cause.INVALID_VEHICLE_MOVEMENT || event.getCause() == PlayerKickEvent.Cause.ILLEGAL_ACTION || event.getCause() == PlayerKickEvent.Cause.ILLEGAL_CHARACTERS || event.getCause() == PlayerKickEvent.Cause.INVALID_PAYLOAD)
		{
			event.setCancelled(true);
		}
	}

	@EventHandler
	public void playerEditBookEvent(PlayerEditBookEvent event)
	{
		int byteCount = 0;
		BookMeta bookMeta = event.getNewBookMeta(); // Max: 2097152bytes
		if (bookMeta.getPageCount() > 75)
		{
			for (int i = 1; i <= bookMeta.getPageCount(); i++)
			{
				String page = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(i));
				for (int j = 0; j < page.length(); j++)
				{
					char currentChar = page.charAt(j);
					byteCount++;
					if (byteCount > 2097152)
					{
						event.setCancelled(true);
						event.getPlayer().sendMessage("Unable to save written book as its data was too large");
						return;
					}
					else if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
					{
						event.setCancelled(true);
						event.getPlayer().sendMessage("Only standard characters can be written in books");
						return;
					}
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.LOW)
	public void playerCommandPreprocessEvent(PlayerCommandPreprocessEvent event)
	{
		String[] command = event.getMessage().substring(1).split(" ");
		if (command[0].contains(":"))
		{
			command[0] = command[0].substring(command[0].indexOf(":") + 1);
		}
		if (isPlayerNotTrusted(event.getPlayer()) && lastCommandRan.containsKey(event.getPlayer()) && System.currentTimeMillis() - lastCommandRan.get(event.getPlayer()).getRight() < (1000 * 2))
		{
			event.getPlayer().sendMessage(Component.text("You are sending commands too quickly!").color(DefaultTextColor.RED));
			event.setCancelled(true);
			return;
		}
		lastCommandRan.put(event.getPlayer(), new Pair<>(command, System.currentTimeMillis()));
		switch (command[0])
		{
			case "rules", "erules" -> event.setMessage("/serverrules");
			case "info", "einfo" -> event.setMessage("/serverinfo");
			case "hub" -> event.setMessage("/mh");
		}
		String[] restrictedCommands =
				{
						"lp",
						"luckperms",
						"advancement",
						"gamerule",
						"setblock",
						"summon",
						"ban",
						"eban",
						"pardon",
						"epardon",
						"unban",
						"eunban",
						"unbanip",
						"eunbanip",
						"unban-ip",
						"eunban-ip",
						"pardonip",
						"epardonip",
						"pardon-ip",
						"epardon-ip",
						"banip",
						"ebanip",
						"ban-ip",
						"eban-ip",
						"mute",
						"emute",
						"kick",
						"ekick",
						"sethealth",
						"kill",
						"ekill",
						"ci",
						"eci",
						"clear",
						"eclear",
						"clearinventory",
						"eclearinventory",
						"fill",
						"deop",
						"op"
				};
		String[] blockedCommands =
				{
						"kickall",
						"ekickall",
						"killall",
						"ekillall",
						"spawnmob",
						"espawnmob",
						"sudo",
						"esudo"
				};
		if (Utility.arrayContains(blockedCommands, command[0]))
		{
			event.setCancelled(true);
			event.getPlayer().sendMessage("This command has been disabled");
		}
		else if ((command[0].startsWith("/") || (Utility.arrayContains(restrictedCommands, command[0]) && !(Utility.arrayContains(new String[]{"ci", "eci", "clear", "eclear"}, command[0]) && command.length == 1))) && isPlayerNotTrusted(event.getPlayer()))
		{
			event.setCancelled(true);
			event.getPlayer().sendMessage("You are not allowed to run that command!");
		}
	}

	@EventHandler(priority = EventPriority.LOWEST)
	public void asyncChatEvent(AsyncChatEvent event)
	{
		Component result = event.message();
		String serializedMessage = PlainTextComponentSerializer.plainText().serialize(result);
		if (serializedMessage.startsWith("TextComponentImpl{content=\"") && serializedMessage.contains("\", style=StyleImpl"))
		{
			serializedMessage = serializedMessage.substring(27);
			serializedMessage = serializedMessage.substring(0, serializedMessage.indexOf("\", style=StyleImpl")); // actual chat message
			serializedMessage = serializedMessage.replaceAll("\\\\\"", "\"");
		}
		if (serializedMessage.contains("&"))
		{
			serializedMessage = serializedMessage.replaceAll("&", "§").replaceAll("\\\\§", "&");
		}
		if (Main.isOwner(event.getPlayer()))
		{
			result = Component.text("<").append(DefaultTextColor.gradient(event.getPlayer().getName(), 0xFF7000, 0xFF9000)).append(Component.text(">")).appendSpace().append(Component.text(serializedMessage));
		}
		else
		{
			result = Component.text("<").append(CustomNameColor.hasCustomColor(event.getPlayer()) ? CustomNameColor.getFormattedPlayerName(event.getPlayer()) : Component.text(event.getPlayer().getName())).append(Component.text(">")).appendSpace().append(Component.text(serializedMessage));
		}
		event.setCancelled(true);
		Bukkit.broadcast(result);
	}

	@EventHandler
	public void broadcastMessageEvent(BroadcastMessageEvent event)
	{
		Component result = event.message();
		String serializedMessage = PlainTextComponentSerializer.plainText().serialize(result);
		if (serializedMessage.startsWith("TextComponentImpl{content=\"") && serializedMessage.contains("\", style=StyleImpl"))
		{
			serializedMessage = serializedMessage.substring(27);
			serializedMessage = serializedMessage.substring(0, serializedMessage.indexOf("\", style=StyleImpl")); // actual chat message
			serializedMessage = serializedMessage.replaceAll("\\\\\"", "\"");
		}
		if (serializedMessage.equals("You are approaching your daily time limit (30 minutes remaining). To continue playing, upgrade to a paid server plan or wait for the time to reset (1am PST)."))
		{
			event.setCancelled(true);
			for (Player player : Bukkit.getOnlinePlayers())
			{
				if (player.isOp() || player.hasPermission("smputilities.chat.dailylimit")) player.sendMessage(Component.text("Warning: This server is approaching Minehut's daily time limit (30 minutes left);").appendNewline().append(Component.text("Please make sure to save and/or download your work if transferring to another server")).decorate(TextDecoration.BOLD).color(DefaultTextColor.RED));
			}
		}
		else if (serializedMessage.startsWith("<") && serializedMessage.contains(">"))
		{
			String playerName = serializedMessage.substring(1, serializedMessage.indexOf(">"));
			if (serializedMessage.contains("&"))
			{
				serializedMessage = serializedMessage.replaceAll("&", "§").replaceAll("\\\\§", "&");
			}
			if (serializedMessage.startsWith("<CreeperPookie>"))
			{
				result = Component.text("<").append(DefaultTextColor.gradient("CreeperPookie", 0xFF7000, 0xFF9000)).append(Component.text(">")).appendSpace().append(Component.text(serializedMessage.substring(16)));
			}
			else if (serializedMessage.startsWith("<.CreeperPookie>"))
			{
				result = Component.text("<").append(DefaultTextColor.gradient(".CreeperPookie", 0xFF7000, 0xFF9000)).append(Component.text(">")).appendSpace().append(Component.text(serializedMessage.substring(17)));
			}
			else
			{
				result = Component.text("<").append(CustomNameColor.hasCustomColor(Bukkit.getOfflinePlayer(playerName)) ? CustomNameColor.getFormattedPlayerName(Bukkit.getOfflinePlayer(playerName)) : Component.text(Bukkit.getOfflinePlayer(playerName).getName())).append(Component.text(">")).appendSpace().append(Component.text(serializedMessage.substring(serializedMessage.indexOf(">") + 2)));
			}
		}
		if (!event.message().equals(result))
		{
			event.message(result);
		}
	}

	private void showRecipe(InventoryClickEvent event, Class<? extends CustomItem> $class)
	{
		event.setCancelled(true);
		if (!(event.getWhoClicked().getOpenInventory().getTopInventory() instanceof CraftingInventory))
		{
			Bukkit.getScheduler().runTask(Main.getInstance(), () ->
			{
				event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
				Bukkit.getScheduler().runTask(Main.getInstance(), () ->
				{
					CraftingInventory craftingInventory = (CraftingInventory) event.getWhoClicked().openWorkbench(event.getWhoClicked().getLocation(), true).getTopInventory();
					craftingInventory.setMatrix(Utility.getItemsFromRecipe((ShapedRecipe) CustomItem.getItem($class).getRecipe()));
				});
			});
		}
	}
}