package creeperpookie.smputils.handlers;

import creeperpookie.smputils.Event;
import com.destroystokyo.paper.event.server.ServerTickStartEvent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Date;

public class EventsHandler implements Listener
{
	public static final ArrayList<Player> playersInEvents = new ArrayList<>();

	@EventHandler
	public void serverTickStartEvent(ServerTickStartEvent event)
	{
		for (Event scheduledEvent : Event.getEvents())
		{
			if (scheduledEvent.getDate().compareTo(new Date(System.currentTimeMillis())) <= 0)
			{
				scheduledEvent.run();
			}
		}
	}

	@EventHandler
	public void inventoryClickEvent(InventoryClickEvent event)
	{
		ItemStack clickedItem = event.getCurrentItem();
		ItemStack itemOnCursor = event.getCursor();
		Player whoClicked = (Player) event.getWhoClicked();
		Inventory openInventory = whoClicked.getOpenInventory().getTopInventory();
		if (playersInEvents.contains(whoClicked) && (clickedItem != null && clickedItem.getType() == Material.PAPER || itemOnCursor.getType() == Material.PAPER))
		{
			event.setCancelled(true);
		}
	}

	@EventHandler
	public void inventoryCloseEvent(InventoryCloseEvent event)
	{
		Player player = (Player) event.getPlayer();
		if (playersInEvents.contains(player))
		{
			playersInEvents.remove(player);
			event.getInventory().clear();
		}
	}
}
