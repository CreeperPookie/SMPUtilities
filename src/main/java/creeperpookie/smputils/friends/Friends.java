package creeperpookie.smputils.friends;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.util.DefaultTextColor;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class Friends
{
	public static void openGUI(Player player)
	{
		FriendsData friendData = new FriendsData(player);
		Book friends = Book.book(Component.text("Friends"), Component.text("Minehut"), friendData.getFriendPages());
		player.openBook(friends);
	}

	public static void openSecondaryGUI(Player player, String friendName)
	{
		player.openBook
		(
				Book.book
				(
						Component.text(friendName),
						Component.text("Minehut"),
						Component.text(friendName)
								.style(Style.style(DefaultTextColor.BLACK, TextDecoration.UNDERLINED))
						.appendNewline()
						.appendNewline()
						.append((Component.text("▶ [Teleport]")
								.color(DefaultTextColor.DARK_AQUA)
								.clickEvent(ClickEvent.callback(audience ->
								{
										player.closeInventory();
										player.chat("/tpa " + friendName);
								}))))
								.hoverEvent(Component.text("Click to teleport to " + friendName).color(DefaultTextColor.AQUA))
						.appendNewline()
						.append((Component.text("▶ [Message]")
								.color(DefaultTextColor.DARK_AQUA))
								.clickEvent(ClickEvent.suggestCommand("/msg " + friendName + " "))
								.hoverEvent(Component.text("Click to message " + friendName).color(DefaultTextColor.AQUA)))
						.appendNewline()
						.append((Component.text("▶ [Remove]")
								.color(DefaultTextColor.DARK_RED))
								.clickEvent(ClickEvent.callback(audience -> player.chat("/friends remove " + friendName))))
								.hoverEvent(Component.text("Click to remove " + friendName + " as a friend.").color(DefaultTextColor.RED))
						.appendNewline()
						.appendNewline()
						.append((Component.text("◀ Go Back")
								.color(DefaultTextColor.DARK_BLUE))
								.clickEvent(ClickEvent.callback(audience ->
								{
									player.closeInventory();
									Bukkit.getScheduler().runTask(Main.getInstance(), () -> openGUI(player));
								})))
								.hoverEvent(Component.text("Click to return to friends list. ").color(DefaultTextColor.DARK_BLUE))
				)
		);
	}
}
