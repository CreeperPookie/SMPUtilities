package creeperpookie.smputils.lifesteal;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

@SuppressWarnings("DataFlowIssue")
public class LifeStealTempItems
{
	private final Player player;
	private final long time;
	private final ArrayList<ItemStack> lostItems = new ArrayList<>();


	private ArrayList<Integer> getEmptySlots(int startSlot, ArrayList<Integer> emptySlots)
	{
		if (startSlot > player.getInventory().getSize())
		{
			return emptySlots;
		}
		if (player.getInventory().getItem(startSlot) == null || player.getInventory().getItem(startSlot).getType() == Material.AIR)
		{
			emptySlots.add(startSlot);
		}
		return getEmptySlots(startSlot + 1, emptySlots);
	}

	public LifeStealTempItems(Player player, long time)
	{
		this.player = player;
		this.time = time;
	}

	public Player getPlayer()
	{
		return player;
	}

	public void addLostItem(int slot)
	{
		ItemStack itemStack = player.getInventory().getItem(slot);
		if (itemStack != null)
		{
			lostItems.add(itemStack);
		}
	}

	public boolean hasLostItem(ItemStack lostItem)
	{
		return lostItems.contains(lostItem);
	}

	public ItemStack[] getLostItems()
	{
		return lostItems.toArray(new ItemStack[0]);
	}

	public long getTime()
	{
		return time;
	}

	public boolean hasEnoughSpace()
	{
		return player.getInventory().firstEmpty() != -1;
	}

	public int reclaim()
	{
		if (!hasEnoughSpace())
		{
			return lostItems.size();
		}
		ArrayList<Integer> emptySlots = getEmptySlots(0, new ArrayList<>());
		int removedItems = 0;
		for (int i = 0; i < lostItems.size(); i++)
		{
			if (i > emptySlots.size())
			{
				break;
			}
			player.getInventory().setItem(emptySlots.get(i), lostItems.get(i));
			removedItems++;
		}
		while (removedItems > 0)
		{
			lostItems.remove(0);
			removedItems--;
		}
		return lostItems.size();

	}

	@Nullable
	public static LifeStealTempItems getTempItemsByPlayer(Player player)
	{
		LifeStealData lsData = LifeStealData.getDataByPlayer(player);
		if (lsData != null && lsData.hasTempItems())
		{
			return lsData.getTempItems();
		}
		return null;
	}
}
