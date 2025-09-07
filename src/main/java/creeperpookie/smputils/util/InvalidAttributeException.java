package creeperpookie.smputils.util;

import org.bukkit.attribute.Attribute;

public class InvalidAttributeException extends RuntimeException
{
	public InvalidAttributeException(Attribute attribute)
	{
		super("Attribute " + Utility.formatText(attribute.name()) + " is not valid option");
	}
}
