package creeperpookie.smputils.origins.enums;

import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Utility;
import net.kyori.adventure.text.Component;
import org.bukkit.GameRule;
import org.bukkit.World;

@SuppressWarnings("DataFlowIssue")
public enum OriginType
{
	CREEPER,
	ENDERMAN,
	BLAZE,
	DOLPHIN;
	public static int defaultCooldown(OriginType originType)
	{
		return switch (originType)
		{
			case CREEPER, ENDERMAN -> 15;
			case BLAZE -> 2;
			case DOLPHIN -> 30;
		};
	}

	public static Component getInfo(OriginType originType, World world)
	{
		return Component.text(Utility.formatText(originType.name())).color(DefaultTextColor.AQUA).append(Component.text(":")).appendSpace().append
		(
			switch (originType)
			{
				case CREEPER ->
					Component.text("Allows you to explode nearby entities").appendSpace()
									.append(Component.text(world.getGameRuleValue(GameRule.MOB_GRIEFING) ? "and blocks" : "")).append(Component.text(";")).appendNewline()
							.append(Component.text("After exploding, you become invisible")).appendNewline()
							.append(Component.text("for a short time and")).appendNewline()
							.append(Component.text("you won't take damage")).appendNewline()
							.append(Component.text("from your own explosion.")).appendNewline()
							.append(Component.text("This origin type does not").color(DefaultTextColor.GREEN)).appendNewline()
							.append(Component.text("have any negative aspects").color(DefaultTextColor.GREEN)).appendNewline();
				case ENDERMAN ->
					Component.text("Allows you to teleport to").appendNewline()
							.append(Component.text("a block within 16 blocks of you,")).appendNewline()
							.append(Component.text("similarly to chorus fruit;")).appendNewline()
							.append(Component.text("you also get double default health.")).appendNewline()
							.append(Component.text("Looking at an enderman will")).appendNewline()
							.append(Component.text("not aggravate them")).appendNewline()
							.appendNewline()
							.append(Component.text("Negatives:").appendSpace().color(DefaultTextColor.RED)).appendNewline()
							.append(Component.text("Water is extremely toxic;")).appendNewline()
							.append(Component.text("To go out in rain or")).appendNewline()
							.append(Component.text("be underwater, you must wear a full")).appendNewline()
							.append(Component.text("set of waterproof armor")).appendNewline()
							.append(Component.text("(see /customrecipes)").color(DefaultTextColor.GRAY)).appendNewline();
				case BLAZE ->
					Component.text("Allows you to shoot fireballs").appendNewline()
							.append(Component.text("in the direction you are looking;")).appendNewline()
							.append(Component.text("you also have the ability to fly.")).appendNewline()
							.appendNewline()
							.append(Component.text("Negatives:").appendSpace().color(DefaultTextColor.RED)).appendNewline()
							.append(Component.text("Similarly to the Enderman ability, water is extremely harmful")).appendNewline()
							.append(Component.text("and you must wear a full Waterproof Armor set")).appendNewline()
							.append(Component.text("to be able to touch it.")).appendNewline()
							.append(Component.text("(see /customrecipes)").color(DefaultTextColor.GRAY)).appendNewline();
				case DOLPHIN ->
					Component.text("Allows you to travel quickly").appendNewline()
							.append(Component.text("underwater, giving you a")).appendNewline()
							.append(Component.text("massive speed boost.")).appendNewline()
							.appendNewline()
							.append(Component.text("You also have an infinite air supply")).appendNewline()
							.append(Component.text("and cannot drown.")).appendNewline()
							.append(Component.text("While in water, you regenerate")).appendNewline()
							.append(Component.text("health twice as fast and")).appendNewline()
							.append(Component.text("deal 25% more damage.")).appendNewline()
							.appendNewline()
							.append(Component.text("Negatives:").appendSpace().color(DefaultTextColor.RED)).appendNewline()
							.append(Component.text("On land, you are 50% slower")).appendNewline()
							.append(Component.text("and cannot go deep underground")).appendNewline()
							.append(Component.text("for more than 15 minutes.")).appendNewline()
							.append(Component.text("Lava does double damage,")).appendNewline()
							.append(Component.text("and the Nether requires you")).appendNewline()
							.append(Component.text("to drink water often,")).appendNewline()
							.append(Component.text("or wear heat-resistant armor.")).appendNewline()
							.append(Component.text("(see /customrecipes)").color(DefaultTextColor.GRAY)).appendNewline();
			}
		).appendNewline().append(Component.text("Ability cooldown:")).appendSpace().append(Component.text(defaultCooldown(originType))).append(Component.text("s"));
	}
}
