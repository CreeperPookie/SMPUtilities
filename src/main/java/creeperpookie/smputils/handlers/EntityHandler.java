package creeperpookie.smputils.handlers;

import creeperpookie.smputils.Claim;
import creeperpookie.smputils.entitylist.EntityList;
import creeperpookie.smputils.Main;
import creeperpookie.smputils.WallForcefield;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.misc.InstantTNTItem;
import creeperpookie.smputils.util.Utility;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import io.papermc.paper.event.entity.EntityMoveEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.spigotmc.event.entity.EntityDismountEvent;

public class EntityHandler implements Listener
{
	private final EntityList entityList = new EntityList();

	@EventHandler
	public void serverTickStartEvent(ServerTickStartEvent event)
	{
		for (World world : Bukkit.getWorlds())
		{
			for (Entity entity : world.getEntities())
			{
				if (entity instanceof LivingEntity) continue;
				Location previousLocation = null;
				if (entityList.hasEntry(entity.getUniqueId()))
				{
					previousLocation = entityList.getEntryByUUID(entity.getUniqueId()).getLastLocation();
				}
				if (!entityList.hasEntry(entity.getUniqueId()))
				{
					entityList.addEntry(entity.getUniqueId(), world, entity.getLocation());
				}
				else if (entityList.hasMoved(entity.getUniqueId(), entity.getLocation()) && previousLocation != null)
				{
					testForcefieldCollision(entity, previousLocation, entity.getLocation());
					if (entity instanceof Item && CustomItem.isCustomItem(((Item) entity).getItemStack(), InstantTNTItem.class) && entity.isOnGround())
					{
						int count = 1;
						for (String tag : entity.getScoreboardTags())
						{
							if (tag.startsWith("count="))
							{
								count = Integer.parseInt(tag.substring(6));
							}
						}
						for (Entity nearbyEntity : entity.getNearbyEntities(5, 5, 5))
						{
							if (nearbyEntity instanceof Tameable) ((Tameable) nearbyEntity).addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 20 * 5, 5, false, false, false));
						}
						entity.getWorld().createExplosion(entity.getLocation(), (float) (Math.floor((count / 64.0) * 5) + 2), false, false);
						entityList.removeEntry(entity.getUniqueId());
						entity.remove();
					}
				}
			}
		}
	}

	@EventHandler
	public void entityExplodeEvent(EntityExplodeEvent event)
	{
		for (Claim claim : Claim.getClaims())
		{
			for (Block block : event.blockList())
			{
				if (claim.includesBlock(block))
				{
					event.setCancelled(true);
					return;
				}
			}
		}
		for (Block block : event.blockList())
		{
			Main.containerLocations.remove(block.getLocation());
		}
	}


	@EventHandler
	public void entitySpawnEvent(EntitySpawnEvent event)
	{
		if (event.getEntityType() != EntityType.PLAYER && event.getEntity() instanceof InventoryHolder && !Main.entitiesWithInventory.contains((InventoryHolder) event.getEntity()))
		{
			Main.entitiesWithInventory.add((InventoryHolder) event.getEntity());
		}
		entityList.addEntry(event.getEntity().getUniqueId(), event.getEntity().getWorld(), event.getEntity().getLocation());
	}

	@EventHandler
	public void entityMoveEvent(EntityMoveEvent event)
	{
		testForcefieldCollision(event.getEntity(), event.getFrom(), event.getTo());
	}

	@EventHandler
	public void entityDismountEvent(EntityDismountEvent event)
	{
		if (event.getEntity().getType() == EntityType.PLAYER && event.getDismounted().getType() == EntityType.ARROW)
		{
			event.getDismounted().remove();
		}
	}

	@EventHandler
	public void entityDamageEvent(EntityDamageEvent event)
	{
		if (event.getEntityType() == EntityType.ENDER_DRAGON)
		{
			event.setDamage(event.getDamage() / 4.0);
		}
	}

	@EventHandler
	public void entityDeathEvent(EntityDeathEvent event)
	{
		if (event.getEntity() instanceof InventoryHolder)
		{
			Main.entitiesWithInventory.remove((InventoryHolder) event.getEntity());
		}
		entityList.removeEntry(event.getEntity().getUniqueId());
	}

	@EventHandler
	public void entityRemoveFromWorldEvent(EntityRemoveFromWorldEvent event)
	{
		entityList.removeEntry(event.getEntity().getUniqueId());
	}

	@EventHandler
	public void playerInteractAtEntityEvent(PlayerInteractAtEntityEvent event)
	{
		if (event.getRightClicked().getType() != EntityType.PLAYER && event.getRightClicked() instanceof InventoryHolder && !Main.entitiesWithInventory.contains((InventoryHolder) event.getRightClicked()))
		{
			Main.entitiesWithInventory.add((InventoryHolder) event.getRightClicked());
		}
	}

	private void testForcefieldCollision(Entity entity, Location from, Location to)
	{
		for (WallForcefield wallForcefield : WallForcefield.getForcefields())
		{
			if (!(entity instanceof LivingEntity))
			{
				from = entity.getLocation().toBlockLocation();
				int count = 3;
				while (count > 0)
				{
					to = from.clone().add(Utility.vectorAsBlockFace(entity.getVelocity()).getDirection().normalize().multiply(count)).toBlockLocation();
					if (wallForcefield.includesBlock(to.getBlock()))
					{
						break;
					}
					count--;
				}
			}
			if (wallForcefield.getState() /*&& !wallForcefield.includesBlock(from.getBlock())*/ && wallForcefield.includesBlock(to.getBlock()))
			{
				Vector velocity = new Vector();
				Block forceFieldIntersection;
				if (wallForcefield.isHorizontal())
				{
					for (int y = wallForcefield.getPos1().getBlockY(); (wallForcefield.getPos2().getBlockY() < wallForcefield.getPos1().getBlockY() ? y >= wallForcefield.getPos2().getBlockY() : y <= wallForcefield.getPos2().getBlockY()); y += (wallForcefield.getPos2().getBlockY() < wallForcefield.getPos1().getBlockY() ? -1 : 1))
					{
						if (to.getBlockY() == y)
						{
							forceFieldIntersection = wallForcefield.getPos1().getWorld().getBlockAt(to.getBlockX(), y, to.getBlockZ());
							velocity.setY(from.getBlockY() < forceFieldIntersection.getLocation().getBlockY() ? -1 : 1);
						}
					}
				}
				else if (wallForcefield.getPos1().getBlockX() != wallForcefield.getPos2().getBlockX())
				{
					velocity.setY(0.1);
					for (int x = wallForcefield.getPos1().getBlockX(); (wallForcefield.getPos2().getBlockX() < wallForcefield.getPos1().getBlockX() ? x >= wallForcefield.getPos2().getBlockX() : x <= wallForcefield.getPos2().getBlockX()); x += (wallForcefield.getPos2().getBlockX() < wallForcefield.getPos1().getBlockX() ? -1 : 1))
					{
						if (to.getBlockX() == x)
						{
							forceFieldIntersection = wallForcefield.getPos1().getWorld().getBlockAt(x, to.getBlockY(), to.getBlockZ());
							velocity.setZ(from.getBlockZ() < forceFieldIntersection.getLocation().getBlockZ() ? -1 : 1);
						}
					}
				}
				else if (wallForcefield.getPos1().getBlockZ() != wallForcefield.getPos2().getBlockZ())
				{
					for (int z = wallForcefield.getPos1().getBlockZ(); (wallForcefield.getPos2().getBlockZ() < wallForcefield.getPos1().getBlockZ() ? z >= wallForcefield.getPos2().getBlockZ() : z <= wallForcefield.getPos2().getBlockZ()); z += (wallForcefield.getPos2().getBlockZ() < wallForcefield.getPos1().getBlockZ() ? -1 : 1))
					{
						if (to.getBlockZ() == z)
						{
							forceFieldIntersection = wallForcefield.getPos1().getWorld().getBlockAt(to.getBlockX(), to.getBlockY(), z);
							velocity.setX(from.getBlockX() < forceFieldIntersection.getLocation().getBlockX() ? -1 : 1);
						}
					}
				}
				if (entity instanceof LivingEntity && (entity.getType() != EntityType.CREEPER && !(entity instanceof Tameable)))
				{
					((LivingEntity) entity).damage(2);
				}
				entity.setVelocity(velocity.multiply(1.5));
			}
		}
	}
}
