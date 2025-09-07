package creeperpookie.smputils.entitylist;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.Objects;
import java.util.UUID;

public class EntityEntry
{
	private final UUID id;
	private final World world;
	private final long creationTime;
	private Location lastLocation;

	public EntityEntry(UUID id, World world, Location initialLocation)
	{
		this.id = id;
		this.world = world;
		this.creationTime = System.currentTimeMillis();
		this.lastLocation = initialLocation;
	}

	public UUID getID()
	{
		return id;
	}

	public World getWorld()
	{
		return world;
	}

	public long getCreationTime()
	{
		return creationTime;
	}

	public Location getLastLocation()
	{
		return lastLocation;
	}

	public boolean hasMoved(Location location)
	{
		if (!lastLocation.equals(location))
		{
			lastLocation = location;
			return true;
		}
		return false;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		EntityEntry that = (EntityEntry) o;
		return creationTime == that.creationTime && Objects.equals(id, that.id) && Objects.equals(lastLocation, that.lastLocation);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(id, creationTime, lastLocation);
	}
}
