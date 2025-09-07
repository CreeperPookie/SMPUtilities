package creeperpookie.smputils.entitylist;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.UUID;

public class EntityList
{
	private final ArrayList<EntityEntry> entityEntries = new ArrayList<>();

	public boolean isEmpty()
	{
		return entityEntries.isEmpty();
	}

	public boolean hasMoved(UUID id, Location newLocation)
	{
		if (!hasEntry(id))
		{
			throw new IllegalArgumentException("Cannot check entity movement state before saving");
		}
		return getEntryByUUID(id).hasMoved(newLocation);
	}

	public boolean hasEntry(UUID id)
	{
		return getEntryByUUID(id) != null;
	}

	public EntityEntry getEntryByUUID(UUID id)
	{
		for (EntityEntry entityEntry : entityEntries)
		{
			if (entityEntry.getID().equals(id))
			{
				return entityEntry;
			}
		}
		return null;
	}

	public void addEntry(UUID id, World world, Location initialLocation)
	{
		EntityEntry entityEntry = new EntityEntry(id, world, initialLocation);
		if (!entityEntries.contains(entityEntry))
		{
			entityEntries.add(entityEntry);
		}
	}

	public void removeEntry(UUID id)
	{
		entityEntries.remove(getEntryByUUID(id));
	}
}
