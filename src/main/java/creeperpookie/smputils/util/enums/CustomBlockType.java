package creeperpookie.smputils.util.enums;

import org.bukkit.Material;

public enum CustomBlockType
{
	MAILBOX,
	ANY; // not to be used as a custom block type, only for comparison

	public static CustomBlockType fromMaterial(Material material)
	{
		return switch (material)
		{
			case BARREL -> CustomBlockType.MAILBOX;
			default -> throw new RuntimeException("Material." + material.name() + " is not a valid custom block base");
		};
	}

	public static Material asMaterial(CustomBlockType blockType)
	{
		return switch (blockType)
		{
			case MAILBOX -> Material.BARREL;
			default -> throw new RuntimeException("CustomBlockType." + blockType.name() + " is not a valid custom block type");
		};
	}
}
