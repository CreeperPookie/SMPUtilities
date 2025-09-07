package creeperpookie.smputils;

import creeperpookie.smputils.util.DefaultTextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

import static net.kyori.adventure.text.format.TextDecoration.State.TRUE;

@SuppressWarnings("DataFlowIssue")
public class CustomNameColor
{
	public static File configFile;
	
	private static final ArrayList<CustomNameColor> customNameColors = new ArrayList<>();
	
	private final OfflinePlayer player;
	private TextColor color;
	private TextColor gradientFrom = null;
	private TextColor gradientTo = null;
	private boolean gradient = false;
	private boolean bold = false;
	private boolean italic = false;
	private boolean underlined = false;
	
	public CustomNameColor(OfflinePlayer player)
	{
		this.player = player;
	}
	
	public CustomNameColor(OfflinePlayer player, TextColor color)
	{
		this(player);
		this.color = color;
	}
	
	public CustomNameColor(OfflinePlayer player, TextColor gradientFrom, TextColor gradientTo)
	{
		this(player);
		gradient = true;
		this.gradientFrom = gradientFrom;
		this.gradientTo = gradientTo;
	}
	
	public CustomNameColor(OfflinePlayer player, TextColor color, boolean bold, boolean italic, boolean underlined)
	{
		this(player, color);
		this.bold = bold;
		this.italic = italic;
		this.underlined = underlined;
	}
	
	public CustomNameColor(OfflinePlayer player, TextColor gradientFrom, TextColor gradientTo, boolean bold, boolean italic, boolean underlined)
	{
		this(player, gradientFrom, gradientTo);
		this.bold = bold;
		this.italic = italic;
		this.underlined = underlined;
	}

	public OfflinePlayer getPlayer()
	{
		return player;
	}

	public boolean isBold()
	{
		return bold;
	}

	public void setBold(boolean bold)
	{
		this.bold = bold;
	}

	public boolean isItalic()
	{
		return italic;
	}

	public void setItalic(boolean italic)
	{
		this.italic = italic;
	}

	public boolean isUnderlined()
	{
		return underlined;
	}

	public void setUnderlined(boolean underlined)
	{
		this.underlined = underlined;
	}

	public boolean isGradient()
	{
		return gradient;
	}

	public TextColor getGradientFrom()
	{
		return gradientFrom;
	}

	public TextColor getGradientTo()
	{
		return gradientTo;
	}

	public void setGradient(TextColor gradientFrom, TextColor gradientTo)
	{
		gradient = true;
		this.gradientFrom = gradientFrom;
		this.gradientTo = gradientTo;
	}

	public TextColor getColor()
	{
		return color;
	}

	public void setColor(TextColor color)
	{
		gradient = false;
		this.color = color;
	}

	public Component getFormattedName()
	{
		Component result;
		if (gradient)
		{
			result = DefaultTextColor.gradient(player.getName(), gradientFrom.value(), gradientTo.value());
		}
		else
		{
			result = Component.text(player.getName()).color(color);
		}
		if (bold)
		{
			result = result.decoration(TextDecoration.BOLD, TRUE);
		}
		if (italic)
		{
			result = result.decoration(TextDecoration.ITALIC, TRUE);
		}
		if (underlined)
		{
			result = result.decoration(TextDecoration.UNDERLINED, TRUE);
		}
		return result;
	}

	public void resetAll()
	{
		resetColor();
		resetStyle();
	}
	
	public void resetColor()
	{
		gradient = false;
		gradientFrom = null;
		gradientTo = null;
		color = DefaultTextColor.WHITE;
	}
	
	public void resetStyle()
	{
		bold = false;
		italic = false;
		underlined = false;
	}
	
	public static boolean hasCustomColor(OfflinePlayer player)
	{
		for (CustomNameColor customNameColor : customNameColors)
		{
			if (customNameColor.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				return true;
			}
		}
		return false;
	}

	public static void addCustomColor(CustomNameColor customNameColor)
	{
		if (customNameColors.contains(customNameColor) || hasCustomColor(customNameColor.getPlayer()))
		{
			return;
		}
		customNameColors.add(customNameColor);
		saveConfig();
	}

	public static void removeCustomColor(CustomNameColor customNameColor)
	{
		if (!customNameColors.contains(customNameColor) || !hasCustomColor(customNameColor.getPlayer()))
		{
			return;
		}
		customNameColors.remove(customNameColor);
		saveConfig();
	}

	public static void clearCustomColor(OfflinePlayer player)
	{
		if (!hasCustomColor(player))
		{
			return;
		}
		removeCustomColor(getPlayerCustomNameColor(player));
		saveConfig();
	}

	public static CustomNameColor getPlayerCustomNameColor(OfflinePlayer player)
	{
		for (CustomNameColor customNameColor : customNameColors)
		{
			if (customNameColor.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				return customNameColor;
			}
		}
		return null;
	}
	
	public static Component getFormattedPlayerName(OfflinePlayer player)
	{
		for (CustomNameColor customNameColor : customNameColors)
		{
			if (customNameColor.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				return customNameColor.getFormattedName();
			}
		}
		return null;
	}
	
	public static boolean setCustomColorByPlayer(OfflinePlayer player, TextColor color)
	{
		CustomNameColor target = null;
		for (CustomNameColor customNameColor : customNameColors)
		{
			if (customNameColor.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				target = customNameColor;
			}
		}
		if (target == null)
		{
			return false;
		}
		customNameColors.remove(target);
		target.setColor(color);
		customNameColors.add(target);
		saveConfig();
		return true;
	}

	public static boolean setCustomColorByPlayer(OfflinePlayer player, TextColor color, boolean bold, boolean italic, boolean underlined)
	{
		CustomNameColor target = null;
		for (CustomNameColor customNameColor : customNameColors)
		{
			if (customNameColor.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				target = customNameColor;
			}
		}
		if (target == null)
		{
			return false;
		}
		customNameColors.remove(target);
		target.setColor(color);
		target.bold = bold;
		target.italic = italic;
		target.underlined = underlined;
		customNameColors.add(target);
		saveConfig();
		return true;
	}

	public static boolean setCustomColorByPlayer(OfflinePlayer player, TextColor gradientFrom, TextColor gradientTo)
	{
		CustomNameColor target = null;
		for (CustomNameColor customNameColor : customNameColors)
		{
			if (customNameColor.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				target = customNameColor;
			}
		}
		if (target == null)
		{
			return false;
		}
		customNameColors.remove(target);
		target.setGradient(gradientFrom, gradientTo);
		customNameColors.add(target);
		saveConfig();
		return true;
	}

	public static boolean setCustomColorByPlayer(OfflinePlayer player, TextColor gradientFrom, TextColor gradientTo, boolean bold, boolean italic, boolean underlined)
	{
		CustomNameColor target = null;
		for (CustomNameColor customNameColor : customNameColors)
		{
			if (customNameColor.getPlayer().getUniqueId().equals(player.getUniqueId()))
			{
				target = customNameColor;
			}
		}
		if (target == null)
		{
			return false;
		}
		customNameColors.remove(target);
		target.setGradient(gradientFrom, gradientTo);
		target.bold = bold;
		target.italic = italic;
		target.underlined = underlined;
		customNameColors.add(target);
		saveConfig();
		return true;
	}

	public static void loadConfig()
	{
		customNameColors.clear();
		try
		{
			Scanner forcefieldIn = new Scanner(configFile);
			while (forcefieldIn.hasNextLine())
			{
				String[] lineSegments = forcefieldIn.nextLine().split(" ");
				boolean isGradient = Boolean.parseBoolean(lineSegments[4]);
				if (isGradient)
				{
					customNameColors.add(new CustomNameColor(Bukkit.getOfflinePlayer(UUID.fromString(lineSegments[0])), TextColor.color(Integer.parseInt(lineSegments[5])), TextColor.color(Integer.parseInt(lineSegments[6])), Boolean.parseBoolean(lineSegments[1]), Boolean.parseBoolean(lineSegments[2]), Boolean.parseBoolean(lineSegments[3])));
				}
				else
				{
					customNameColors.add(new CustomNameColor(Bukkit.getOfflinePlayer(UUID.fromString(lineSegments[0])), TextColor.color(Integer.parseInt(lineSegments[5])), Boolean.parseBoolean(lineSegments[1]), Boolean.parseBoolean(lineSegments[2]), Boolean.parseBoolean(lineSegments[3])));
				}
			}
			forcefieldIn.close();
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
			for (int i = 0; i < customNameColors.size(); i++)
			{
				fileWriter.append(customNameColors.get(i).getPlayer().getUniqueId().toString());
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(customNameColors.get(i).isBold()));
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(customNameColors.get(i).isItalic()));
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(customNameColors.get(i).isUnderlined()));
				fileWriter.append(" ");
				fileWriter.append(String.valueOf(customNameColors.get(i).isGradient()));
				fileWriter.append(" ");
				if (customNameColors.get(i).isGradient())
				{
					fileWriter.append(String.valueOf(customNameColors.get(i).getGradientFrom().value()));
					fileWriter.append(" ");
					fileWriter.append(String.valueOf(customNameColors.get(i).getGradientTo().value()));
				}
				else
				{
					fileWriter.append(String.valueOf(customNameColors.get(i).getColor().value()));
				}
				if (i < customNameColors.size() - 1)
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
