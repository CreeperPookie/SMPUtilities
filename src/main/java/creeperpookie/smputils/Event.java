package creeperpookie.smputils;

import creeperpookie.smputils.util.DefaultTextColor;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Event
{
	public static File configFile;

	private static final ArrayList<Event> events = new ArrayList<>();

	private final String event;
	private Date date;

	public Event(String event, Date date)
	{
		this.event = event;
		this.date = date;
	}

	public String getEvent()
	{
		return event;
	}

	public Date getDate()
	{
		return date;
	}

	public void setDate(Date date)
	{
		this.date = date;
	}

	public void run()
	{
		Bukkit.broadcast(Component.text("A").appendSpace().append(Component.text(event)).appendSpace().append(Component.text("is starting now!")).color(DefaultTextColor.AQUA));
		//...
		remove(this);
	}

	public static boolean reschedule(Event event, Date newDate)
	{
		if (!hasEvent(event) || event.getDate().equals(newDate))
		{
			return false;
		}
		event.setDate(newDate);
		saveConfig();
		return true;
	}

	public static boolean hasEvent(Event event)
	{
		return events.contains(event);
	}

	public static boolean hasEvent(String event)
	{
		return getEvents(event).length > 0;
	}

	public static Event[] getEvents()
	{
		return events.toArray(new Event[0]);
	}

	public static Event[] getEvents(String event)
	{
		ArrayList<Event> eventList = new ArrayList<>();
		for (Event savedEvent : events)
		{
			if (savedEvent.getEvent().equals(event))
			{
				eventList.add(savedEvent);
			}
		}
		return eventList.toArray(new Event[0]);
	}

	public static Event[] getUpcomingEvents()
	{
		return getUpcomingEvents(1000 * 60 * 60 * 24 * 7); // 1 week
	}

	public static Event[] getUpcomingEvents(long timeMilliseconds)
	{
		ArrayList<Event> eventList = new ArrayList<>();
		long currentTime = System.currentTimeMillis();
		for (Event savedEvent : events)
		{
			if (savedEvent.getDate().getTime() - currentTime < timeMilliseconds)
			{
				eventList.add(savedEvent);
			}
		}
		return eventList.toArray(new Event[0]);
	}

	public static int getEventsCount()
	{
		return events.size();
	}

	public static void add(Event event)
	{
		if (events.contains(event))
		{
			return;
		}
		events.add(event);
		saveConfig();
	}

	public static void remove(Event event)
	{
		if (!events.contains(event))
		{
			return;
		}
		events.remove(event);
		saveConfig();
	}

	public static void loadConfig()
	{
		try
		{
			Scanner eventsIn = new Scanner(configFile);
			while (eventsIn.hasNextLine())
			{
				String[] event = eventsIn.nextLine().split(" ");
				String eventName = event[0].replaceAll("\\[space]", " ");
				long eventDate = Long.parseLong(event[1]);
				events.add(new Event(eventName, new Date(eventDate)));
			}
			eventsIn.close();
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	public static void saveConfig()
	{
		try (FileWriter fileWriter = new FileWriter(configFile, false))
		{
			fileWriter.write("");
			for (int i = 0; i < getEventsCount(); i++)
			{
				Event event = events.get(i);
				fileWriter.append(event.getEvent().replaceAll(" ", "[space]"));
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(event.getDate()));
				if (i < getEventsCount() - 1)
				{
					fileWriter.append("\n");
				}
			}
		}
		catch (IOException e)
		{
			Bukkit.getLogger().severe(e.getMessage());
		}
	}
}
