package creeperpookie.smputils.handlers;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.ingredients.CompressedNetheriteItem;
import creeperpookie.smputils.items.ingredients.EnchantedNetherStarItem;
import creeperpookie.smputils.items.misc.AttributeDowngradeItem;
import creeperpookie.smputils.items.misc.AttributeUpgradeItem;
import creeperpookie.smputils.items.misc.BlockHiderItem;
import creeperpookie.smputils.items.misc.MailboxItem;
import creeperpookie.smputils.items.origins.OriginActivatorItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantBootsItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantChestplateItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantHelmetItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantLeggingsItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofBootsItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofChestplateItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofHelmetItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofLeggingsItem;
import creeperpookie.smputils.items.recipes.BarrierItem;
import creeperpookie.smputils.items.recipes.NameTagItem;
import creeperpookie.smputils.origins.Origin;
import creeperpookie.smputils.origins.dolphin.DolphinPlayerData;
import creeperpookie.smputils.origins.enums.OriginItemType;
import creeperpookie.smputils.origins.enums.OriginType;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Utility;

import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.RayTraceResult;

import java.util.ArrayList;

public class OriginsHandler implements Listener
{
	private static ItemStack creeperOrigin;
	private static ItemStack endermanOrigin;
	private static ItemStack blazeOrigin;
	private static ItemStack dolphinOrigin;
	
	public static final ArrayList<Player> playersInGUI = new ArrayList<>();

	public static void openOriginGUI(Player player)
	{
		Inventory inventory = Bukkit.createInventory(null, 9, Component.text("Origins").color(DefaultTextColor.AQUA));
		inventory.setItem(0, creeperOrigin);
		inventory.setItem(1, endermanOrigin);
		inventory.setItem(2, blazeOrigin);
		inventory.setItem(3, dolphinOrigin);
		player.openInventory(inventory);
		if (!playersInGUI.contains(player))
		{
			playersInGUI.add(player);
		}
	}
	
	public OriginsHandler()
	{
		ArrayList<Component> creeperOriginLore = new ArrayList<>();
		creeperOriginLore.add(Component.text("Allows you to explode like a Creeper."));
		creeperOriginLore.add(Component.text("After exploding, you become invisible for a"));
		creeperOriginLore.add(Component.text("short time and you won't take "));
		creeperOriginLore.add(Component.text("damage from your own explosion."));
		creeperOriginLore.add(Component.text("This origin type does not have any negative aspects").color(DefaultTextColor.GREEN));
		creeperOriginLore.add(Component.newline());
		creeperOriginLore.add(Component.text("Ability cooldown:").appendSpace().append(Component.text(OriginType.defaultCooldown(OriginType.CREEPER))).append(Component.text("s")));
		ArrayList<Component> endermanOriginLore = new ArrayList<>();
		endermanOriginLore.add(Component.text("Allows you to teleport to a block within 16 blocks of you,"));
		endermanOriginLore.add(Component.text("similarly to chorus fruit"));
		endermanOriginLore.add(Component.text("you also get 1.5x health."));
		endermanOriginLore.add(Component.text("Looking at an enderman will not aggravate them"));
		endermanOriginLore.add(Component.newline());
		endermanOriginLore.add(Component.text("Negatives:").color(DefaultTextColor.RED));
		endermanOriginLore.add(Component.text("Water is extremely toxic;"));
		endermanOriginLore.add(Component.text("To go out in rain or"));
		endermanOriginLore.add(Component.text("be underwater, you must wear a full"));
		endermanOriginLore.add(Component.text("set of waterproof armor"));
		endermanOriginLore.add(Component.text("(see /customrecipes)").color(DefaultTextColor.GRAY));
		endermanOriginLore.add(Component.newline());
		endermanOriginLore.add(Component.text("Ability cooldown:").appendSpace().append(Component.text(OriginType.defaultCooldown(OriginType.ENDERMAN))).append(Component.text("s")));
		ArrayList<Component> blazeOriginLore = new ArrayList<>();
		blazeOriginLore.add(Component.text("Allows you to shoot fireballs"));
		blazeOriginLore.add(Component.text("in the direction you are looking;"));
		blazeOriginLore.add(Component.text("you also have the ability to fly."));
		blazeOriginLore.add(Component.newline());
		blazeOriginLore.add(Component.text("Negatives:").color(DefaultTextColor.RED));
		blazeOriginLore.add(Component.text("Similarly to the Enderman ability, water is extremely harmful"));
		blazeOriginLore.add(Component.text("and you must wear a full Waterproof Armor set"));
		blazeOriginLore.add(Component.text("to be able to touch it."));
		blazeOriginLore.add(Component.text("(see /customrecipes)").color(DefaultTextColor.GRAY));
		blazeOriginLore.add(Component.newline());
		blazeOriginLore.add(Component.text("Ability cooldown:").appendSpace().append(Component.text(OriginType.defaultCooldown(OriginType.BLAZE))).append(Component.text("s")));
		ArrayList<Component> dolphinOriginLore = new ArrayList<>();
		dolphinOriginLore.add(Component.text("Allows you to travel quickly"));
		dolphinOriginLore.add(Component.text("underwater, giving you a massive speed boost"));
		dolphinOriginLore.add(Component.newline());
		dolphinOriginLore.add(Component.text("You also have an infinite air supply and cannot drown."));
		dolphinOriginLore.add(Component.text("While in water, you regenerate"));
		dolphinOriginLore.add(Component.text("health twice as fast and deal 25% more damage."));
		dolphinOriginLore.add(Component.newline());
		dolphinOriginLore.add(Component.text("Negatives:").color(DefaultTextColor.RED));
		dolphinOriginLore.add(Component.text("On land, you are 50% slower"));
		dolphinOriginLore.add(Component.text("and cannot go deep underground for more than 15 minutes."));
		dolphinOriginLore.add(Component.text("Lava does double damage,"));
		dolphinOriginLore.add(Component.text("and the Nether requires you to drink water often"));
		dolphinOriginLore.add(Component.text("or wear heat-resistant armor."));
		dolphinOriginLore.add(Component.text("(see /customrecipes)").color(DefaultTextColor.GRAY));
		dolphinOriginLore.add(Component.newline());
		dolphinOriginLore.add(Component.text("Ability cooldown:").appendSpace().append(Component.text(OriginType.defaultCooldown(OriginType.DOLPHIN))).append(Component.text("s")));
		creeperOrigin = Utility.stringAsItemStack("creeper_head 1", "Creeper", creeperOriginLore);
		endermanOrigin = Utility.stringAsItemStack("ender_pearl 1", "Enderman", endermanOriginLore);
		blazeOrigin = Utility.stringAsItemStack("blaze_rod 1", "Blaze", blazeOriginLore);
		dolphinOrigin = Utility.stringAsItemStack("water_bucket 1", "Dolphin", dolphinOriginLore);
	}

	@EventHandler
	public void serverTickStartEvent(ServerTickStartEvent event)
	{
		for (Player player : Bukkit.getOnlinePlayers())
		{
			Origin origin = Origin.getOriginByPlayer(player);
			if (origin != null)
			{
				if (origin.getOriginType() == OriginType.BLAZE)
				{
					player.setAllowFlight(true);
				}
				//Location playerLocation = player.getLocation().clone();
				if ((origin.getOriginType() == OriginType.ENDERMAN || origin.getOriginType() == OriginType.BLAZE) && /*(*/isNotWearing(player, OriginItemType.WATERPROOF_ARMOR) && player.isInWaterOrRainOrBubbleColumn()/*(playerLocation.getY() > playerLocation.getWorld().getHighestBlockYAt(playerLocation) && !playerLocation.getWorld().isClearWeather()) || (playerLocation.getBlock().getType() == Material.WATER || (playerLocation.getBlock().getType() == Material.WATER_CAULDRON)))*/ && event.getTickNumber() % 10 == 0) // Nested if to allow for expansion
				{
					player.addScoreboardTag("in_water");
					player.damage(1);
				}
				else if (origin.getOriginType() == OriginType.DOLPHIN && DolphinPlayerData.hasDolphinData(player) && event.getTickNumber() % (20 * 5) == 0)
				{
					DolphinPlayerData dolphinPlayerData = DolphinPlayerData.getDolphinDataByPlayer(player);
					if (dolphinPlayerData.getLastUndergroundTime() != -1 && isNotWearing(player, OriginItemType.HEAT_RESISTANT_ARMOR) && System.currentTimeMillis() - dolphinPlayerData.getLastUndergroundTime() > (1000 * 60 * 15))
					{
						player.addScoreboardTag("suffocating_underground");
						player.damage(1);
					}
					if (dolphinPlayerData.getLastDrinkTime() != -1 && System.currentTimeMillis() - dolphinPlayerData.getLastDrinkTime() > (1000 * 60 * 5) && player.getWorld().getEnvironment() == World.Environment.NETHER)
					{
						player.addScoreboardTag("overheating");
						player.damage(1);
					}
				}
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
		if (playersInGUI.contains(((Player) event.getWhoClicked())))
		{
			if (CustomItem.isCustomItem(clickedItem, NameTagItem.class) || CustomItem.isCustomItem(itemOnCursor, NameTagItem.class)) showRecipe(event, NameTagItem.class);
			else if (CustomItem.isCustomItem(clickedItem, EnchantedNetherStarItem.class) || CustomItem.isCustomItem(itemOnCursor, EnchantedNetherStarItem.class)) showRecipe(event, EnchantedNetherStarItem.class);
			else if (CustomItem.isCustomItem(clickedItem, CompressedNetheriteItem.class) || CustomItem.isCustomItem(itemOnCursor, CompressedNetheriteItem.class)) showRecipe(event, CompressedNetheriteItem.class);
			else if (CustomItem.isCustomItem(clickedItem, BarrierItem.class) || CustomItem.isCustomItem(itemOnCursor, BarrierItem.class)) showRecipe(event, BarrierItem.class);
			else if (CustomItem.isCustomItem(clickedItem, AttributeUpgradeItem.class) || CustomItem.isCustomItem(itemOnCursor, AttributeUpgradeItem.class)) showRecipe(event, AttributeUpgradeItem.class);
			else if (CustomItem.isCustomItem(clickedItem, AttributeDowngradeItem.class) || CustomItem.isCustomItem(itemOnCursor, AttributeDowngradeItem.class)) showRecipe(event, AttributeDowngradeItem.class);
			else if (CustomItem.isCustomItem(clickedItem, BlockHiderItem.class) || CustomItem.isCustomItem(itemOnCursor, BlockHiderItem.class)) showRecipe(event, BlockHiderItem.class);
			else if (CustomItem.isCustomItem(clickedItem, MailboxItem.class) || CustomItem.isCustomItem(itemOnCursor, MailboxItem.class)) showRecipe(event, MailboxItem.class);
			else if (event.getClickedInventory() instanceof CraftingInventory && openInventory instanceof CraftingInventory) event.setCancelled(true);
			else if
			(
			  clickedItem.equals(creeperOrigin) || itemOnCursor.equals(creeperOrigin) ||
			  clickedItem.equals(endermanOrigin) || itemOnCursor.equals(endermanOrigin) ||
			  clickedItem.equals(blazeOrigin) || itemOnCursor.equals(blazeOrigin) ||
			  clickedItem.equals(dolphinOrigin) || itemOnCursor.equals(dolphinOrigin)
			)
			{
				event.setCancelled(true);
			}
		}
	}

	@EventHandler
	public void inventoryCloseEvent(InventoryCloseEvent event)
	{
		if (playersInGUI.contains((Player) event.getPlayer()) && event.getInventory() instanceof CraftingInventory)
		{
			event.getInventory().clear();
			if (event.getReason() != InventoryCloseEvent.Reason.PLUGIN)
			{
				playersInGUI.remove((Player) event.getPlayer());
			}
		}
	}
	
	@EventHandler
	public void playerMoveEvent(PlayerMoveEvent event)
	{
		if (DolphinPlayerData.hasDolphinData(event.getPlayer()) && event.getTo().getWorld().getEnvironment() != World.Environment.NETHER)
		{
			if (event.getFrom().getY() > event.getPlayer().getWorld().getHighestBlockYAt(event.getFrom()) && event.getTo().getY() < event.getPlayer().getWorld().getHighestBlockYAt(event.getTo()))
			{
				DolphinPlayerData.setUndergroundTimeByPlayer(event.getPlayer(), System.currentTimeMillis());
			}
			else if (event.getTo().getY() > event.getPlayer().getWorld().getHighestBlockYAt(event.getTo()) && DolphinPlayerData.getDolphinDataByPlayer(event.getPlayer()).getLastUndergroundTime() != -1)
			{
				DolphinPlayerData.resetPlayerUndergroundTime(event.getPlayer());
			}
		}
	}
	
	@EventHandler
	public void playerInteractEvent(PlayerInteractEvent event)
	{
		ItemStack heldItem = event.getPlayer().getInventory().getItemInMainHand();
		if (event.getAction() == Action.LEFT_CLICK_AIR && Origin.hasOrigin(event.getPlayer()) && Origin.getOriginByPlayer(event.getPlayer()).getOriginType() == OriginType.ENDERMAN)
		{
			RayTraceResult rayTraceResult = event.getPlayer().rayTraceEntities(7);
			if (rayTraceResult != null && !rayTraceResult.getHitEntity().isDead() && rayTraceResult.getHitEntity().getType() != EntityType.CREEPER && event.getPlayer().getLocation().toCenterLocation().distanceSquared(rayTraceResult.getHitEntity().getLocation().toCenterLocation()) > Math.pow(2.5, 2))
			{
				Entity entity = rayTraceResult.getHitEntity();
				boolean playerCritAttacking = Utility.isPlayerCritAttacking(event.getPlayer());
				double damage = Utility.getAttackDamage(heldItem.clone(), (LivingEntity) entity, event.getPlayer().getActivePotionEffects(), playerCritAttacking);
				((LivingEntity) entity).damage(damage, event.getPlayer());
				Location entityCenterLocation = new Location(entity.getWorld(), entity.getBoundingBox().getCenterX(), entity.getBoundingBox().getCenterY(), entity.getBoundingBox().getCenterZ());
				if (!heldItem.getEnchantments().keySet().isEmpty())
				{
					entity.getWorld().spawnParticle(Particle.CRIT_MAGIC, entityCenterLocation, 10);
				}
				if (playerCritAttacking)
				{
					event.getPlayer().playSound(event.getPlayer(), Sound.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1, 1);
					entity.getWorld().spawnParticle(Particle.CRIT, entityCenterLocation, 10);
				}
				else
				{
					event.getPlayer().playSound(event.getPlayer(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1, 1);
				}
			}
		}
		else if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)
		{
			Origin playerOrigin = Origin.getOriginByPlayer(event.getPlayer());
			if (playerOrigin != null && playerOrigin.getOriginType() == OriginType.ENDERMAN && event.getPlayer().getInventory().getItemInMainHand().getType() == Material.ENDER_PEARL)
			{
				heldItem.setAmount(heldItem.getAmount() + 1);
			}
			else if (Origin.hasOrigin(event.getPlayer()) && CustomItem.isCustomItem(heldItem, OriginActivatorItem.class))
			{
				Origin.getOriginByPlayer(event.getPlayer()).useAbility();
			}
		}
	}
	
	@EventHandler
	public void playerDeathEvent(PlayerDeathEvent event)
	{
		if (DolphinPlayerData.hasDolphinData(event.getPlayer()) && event.getPlayer().getScoreboardTags().contains("in_water"))
		{
			event.deathMessage(Component.text(event.getPlayer().getName()).appendSpace().append(Component.text("forgot they were allergic to water")));
		}
		else if (DolphinPlayerData.hasDolphinData(event.getPlayer()) && event.getPlayer().getScoreboardTags().contains("suffocating_underground"))
		{
			if (DolphinPlayerData.hasDolphinData(event.getPlayer()))
			{
				DolphinPlayerData.resetPlayerUndergroundTime(event.getPlayer());
			}
			event.deathMessage(Component.text(event.getPlayer().getName()).appendSpace().append(Component.text("suffocated underground")));
		}
		else if (Origin.hasOrigin(event.getPlayer()) && Origin.getOriginByPlayer(event.getPlayer()).getOriginType() == OriginType.BLAZE && event.getPlayer().getScoreboardTags().contains("overheating"))
		{
			event.deathMessage(Component.text(event.getPlayer().getName()).appendSpace().append(Component.text("couldn't survive the heat of the Nether")));
		}
		event.getPlayer().removeScoreboardTag("in_water");
		event.getPlayer().removeScoreboardTag("overheating");
		event.getPlayer().removeScoreboardTag("suffocating_underground");
	}

	@EventHandler
	public void playerChangedWorldEvent(PlayerChangedWorldEvent event)
	{
		if (event.getFrom().getEnvironment() == World.Environment.NORMAL && event.getPlayer().getWorld().getEnvironment() == World.Environment.NETHER && DolphinPlayerData.hasDolphinData(event.getPlayer()))
		{
			event.getPlayer().removeScoreboardTag("suffocating_underground");
			DolphinPlayerData.resetPlayerUndergroundTime(event.getPlayer());
			DolphinPlayerData.setDrinkTimeByPlayer(event.getPlayer(), System.currentTimeMillis());
		}
		if (event.getFrom().getEnvironment() == World.Environment.NETHER && event.getPlayer().getWorld().getEnvironment() == World.Environment.NORMAL && DolphinPlayerData.hasDolphinData(event.getPlayer()))
		{
			event.getPlayer().removeScoreboardTag("overheating");
			DolphinPlayerData.resetPlayerDrinkTime(event.getPlayer());
		}
	}

	@EventHandler
	public void playerItemConsumeEvent(PlayerItemConsumeEvent event)
	{
		ItemStack waterBottle = new ItemStack(Material.POTION);
		PotionMeta potionMeta = (PotionMeta) waterBottle.getItemMeta();
		potionMeta.setBasePotionData(new PotionData(PotionType.WATER));
		waterBottle.setItemMeta(potionMeta);
		ItemStack consumedItem = event.getItem();
		if (consumedItem.isSimilar(waterBottle) && DolphinPlayerData.hasDolphinData(event.getPlayer()))
		{
			DolphinPlayerData.setDrinkTimeByPlayer(event.getPlayer(), System.currentTimeMillis());
		}
	}
	
	@EventHandler
	public void entityDamageEvent(EntityDamageEvent event)
	{
		if (event.getEntity().getScoreboardTags().contains("exploding"))
		{
			event.getEntity().removeScoreboardTag("exploding");
			event.setCancelled(true);
		}
		if ((event.getCause() == EntityDamageEvent.DamageCause.FIRE || event.getCause() == EntityDamageEvent.DamageCause.LAVA) && event.getEntityType() == EntityType.PLAYER && Origin.hasOrigin(((Player) event.getEntity())) && Origin.getOriginByPlayer(((Player) event.getEntity())).getOriginType() == OriginType.BLAZE)
		{
			event.setCancelled(true);
		}
		else if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION && event.getEntityType() == EntityType.PLAYER && Origin.hasOrigin(((Player) event.getEntity())) && Origin.getOriginByPlayer(((Player) event.getEntity())).getOriginType() == OriginType.BLAZE)
		{
			event.setDamage(event.getDamage() / 4.0);
		}
		else if (event.getCause() == EntityDamageEvent.DamageCause.LAVA && event.getEntityType() == EntityType.PLAYER && DolphinPlayerData.hasDolphinData(((Player) event.getEntity())))
		{
			event.setDamage(event.getFinalDamage() * 2);
		}
	}
	
	@EventHandler(priority = EventPriority.LOW)
	public void entityDamageByEntityEvent(EntityDamageByEntityEvent event)
	{
		if (event.getDamager().getType() == EntityType.PLAYER && event.getDamager().isInWater() && DolphinPlayerData.hasDolphinData((Player) event.getDamager()))
		{
			event.setDamage(event.getDamage() * 1.25);
		}
	}

	@EventHandler
	public void entityTargetLivingEntityEvent(EntityTargetLivingEntityEvent event)
	{
		if (event.getEntityType() == EntityType.ENDERMAN && event.getTarget() instanceof Player && !event.getEntity().getScoreboardTags().contains("target_override") && Origin.hasOrigin((Player) event.getTarget()) && Origin.getOriginByPlayer((Player) event.getTarget()).getOriginType() == OriginType.ENDERMAN)
		{
			event.setCancelled(true);
		}
	}

	@EventHandler
	public void entityAirChangeEvent(EntityAirChangeEvent event)
	{
		if (event.getEntityType() == EntityType.PLAYER && (Origin.hasOrigin((Player) event.getEntity()) && Origin.getOriginByPlayer(((Player) event.getEntity())).getOriginType() == OriginType.DOLPHIN))
		{
			event.setCancelled(true);
		}
	}

	@EventHandler
	public void entityRegainHealthEvent(EntityRegainHealthEvent event)
	{
		if ((event.getRegainReason() == EntityRegainHealthEvent.RegainReason.EATING || event.getRegainReason() == EntityRegainHealthEvent.RegainReason.SATIATED || event.getRegainReason() == EntityRegainHealthEvent.RegainReason.REGEN) && event.getEntityType() == EntityType.PLAYER && event.getEntity().isInWater() && ((Origin.hasOrigin((Player) event.getEntity()) && Origin.getOriginByPlayer(((Player) event.getEntity())).getOriginType() == OriginType.DOLPHIN)))
		{
			event.setAmount(event.getAmount() * 2);
		}
	}
	
	private boolean isNotWearing(Player player, OriginItemType itemType)
	{
		ItemStack helmet = player.getInventory().getHelmet();
		ItemStack chestplate = player.getInventory().getChestplate();
		ItemStack leggings = player.getInventory().getLeggings();
		ItemStack boots = player.getInventory().getBoots();
		if (boots == null || leggings == null || chestplate == null || helmet == null)
		{
			return true;
		}
		return !switch (itemType)
		{
			case WATERPROOF_ARMOR -> CustomItem.isCustomItem(helmet, WaterProofHelmetItem.class) && CustomItem.isCustomItem(chestplate, WaterProofChestplateItem.class) && CustomItem.isCustomItem(leggings, WaterProofLeggingsItem.class) && CustomItem.isCustomItem(boots, WaterProofBootsItem.class);
			case HEAT_RESISTANT_ARMOR -> CustomItem.isCustomItem(helmet, HeatResistantHelmetItem.class) && CustomItem.isCustomItem(chestplate, HeatResistantChestplateItem.class) && CustomItem.isCustomItem(leggings, HeatResistantLeggingsItem.class) && CustomItem.isCustomItem(boots, HeatResistantBootsItem.class);
		};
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
