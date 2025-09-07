package creeperpookie.smputils;

import creeperpookie.smputils.blocks.HiddenBlock;
import creeperpookie.smputils.blocks.Mailbox;
import creeperpookie.smputils.handlers.*;
import creeperpookie.smputils.items.CustomItem;
import creeperpookie.smputils.items.ingredients.CompressedNetheriteItem;
import creeperpookie.smputils.items.ingredients.EnchantedNetherStarItem;
import creeperpookie.smputils.items.misc.*;
import creeperpookie.smputils.items.misc.axe.ExplosiveNetheriteAxeItem;
import creeperpookie.smputils.items.origins.OriginActivatorItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantBootsItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantChestplateItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantHelmetItem;
import creeperpookie.smputils.items.origins.dolphin.HeatResistantLeggingsItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofBootsItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofChestplateItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofHelmetItem;
import creeperpookie.smputils.items.origins.enderman.WaterProofLeggingsItem;
import creeperpookie.smputils.items.recipes.BarrierItem;
import creeperpookie.smputils.items.recipes.NameTagItem;
import creeperpookie.smputils.lifesteal.LifeStealData;
import creeperpookie.smputils.lifesteal.LifeStealTempItems;
import creeperpookie.smputils.origins.enums.OriginType;
import creeperpookie.smputils.util.CustomBlock;
import creeperpookie.smputils.util.DefaultTextColor;
import creeperpookie.smputils.util.Pair;
import creeperpookie.smputils.util.Utility;
import creeperpookie.smputils.util.enums.GravityType;
import creeperpookie.smputils.util.enums.PermissionLevel;
import creeperpookie.smputils.util.enums.RequestType;
import creeperpookie.smputils.origins.Origin;
import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import de.tr7zw.nbtapi.NBT;
import dev.jorel.commandapi.*;
import dev.jorel.commandapi.arguments.*;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.*;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.util.*;


public class Main extends JavaPlugin implements Listener
{
	private static Main instance;

	private final File lastJoinedPlayerFile = new File(getDataFolder(), "lastJoinedPlayer.txt");
	private final File trustedPlayersFile = new File(getDataFolder(), "trusted_players.txt");
	private final File offlineReportsFile = new File(getDataFolder(), "offline_reports.txt");
	private final File suggestionsFile = new File(getDataFolder(), "suggestions.txt");
	private final File eventsFile = new File(getDataFolder(), "events.txt");
	private final File playerSitStatusesFile = new File(getDataFolder(), "sitstatus.yml");
	private final File playerCustomNameColorsFile = new File(getDataFolder(), "player_name_colors.cfg");
	private final File hiddenBlocksFile = new File(getDataFolder(), "hidden_blocks.cfg");
	private final File customBlocksFile = new File(getDataFolder(), "custom_blocks.cfg");
	private final File mailboxesFile = new File(getDataFolder(), "mailboxes.cfg");
	private final File wallForcefieldsFile = new File(getDataFolder(), "player_wall_forcefields.cfg");
	private final File originsFile = new File(getDataFolder(), "player_origins.cfg");
	private final File claimsFile = new File(getDataFolder(), "claims.cfg");
	private final File lifeStealDataFile = new File(getDataFolder(), "ls_data.cfg");


	public static int restartTimer = -1;
	public static Request activeRequest = null;
	public static boolean saveConfigValues = false;
	public static OfflinePlayer lastJoinedPlayer = null;

	public static final String IP = "PookieTest";
	public static final ArrayList<ItemStack> rules = new ArrayList<>();
	public static final ArrayList<ItemStack> customCommands = new ArrayList<>();
	public static final ArrayList<Location> containerLocations = new ArrayList<>();
	public static final ArrayList<Location> commandBlockLocations = new ArrayList<>();
	public static final ArrayList<InventoryHolder> entitiesWithInventory = new ArrayList<>();
	public static final ArrayList<Pair<OfflinePlayer, String>> suggestions = new ArrayList<>(); // [[suggester, suggestion], ...]
	public static final ArrayList<Pair<OfflinePlayer, String>> offlineReports = new ArrayList<>(); // [[reporter, message], ...]
	public static final HashMap<OfflinePlayer, Pair<OfflinePlayer, Long>> reportInfo = new HashMap<>(); // {Player=reporter: [reportedPlayer, reportTime]}
	public static final HashMap<OfflinePlayer, Pair<Pair<Material, Integer>, Pair<Material, Integer>>> activeTrades = new HashMap<>(); // {Player=trader: [[costMaterial, costAmount], [toMaterial, toAmount]]}

	@Override
	public void onEnable()
	{
		instance = this;
		registerEventListeners(new SMPHandler(), new OriginsHandler(), new BlockHandler(), new HiddenBlockHandler(), new MailboxHandler(), new EventsHandler(), new EntityHandler());
		ArrayList<Component> rule1Lore = new ArrayList<>();
		rule1Lore.add(Component.text("1: Using hacked clients are allowed, "));
		rule1Lore.add(Component.text("as long as").decoration(TextDecoration.ITALIC, true).append(Component.text(" it doesn't negatively impact")));
		rule1Lore.add(Component.text("the experience of others or the server."));
		rule1Lore.add(Component.text("For example, Flight, Step, and, AutoFish are allowed"));
		rule1Lore.add(Component.text("(as long as you aren't using them"));
		rule1Lore.add(Component.text("for a competitive advantage, like"));
		rule1Lore.add(Component.text("flying out of a PvP battle),"));
		rule1Lore.add(Component.text("but Killaura / TP Aura, Spam, BHop, and"));
		rule1Lore.add(Component.text("any hack designed to lag or crash a server"));
		rule1Lore.add(Component.text("are not; this is not a complete list,"));
		rule1Lore.add(Component.text("but it should give you an idea of"));
		rule1Lore.add(Component.text("the kind of hacks that are generally allowed."));

		ArrayList<Component> rule2Lore = new ArrayList<>();
		rule2Lore.add(Component.text("2: Anything that would obviously fall"));
		rule2Lore.add(Component.text("into the Minecraft chat reporting categories"));
		rule2Lore.add(Component.text("(").append(Component.text("Click here").clickEvent(ClickEvent.openUrl("https://help.minecraft.net/hc/en-us/articles/7149823936781")).append(Component.text(")"))));
		rule2Lore.add(Component.text("will get you muted."));

		ArrayList<Component> rule3Lore = new ArrayList<>();
		rule3Lore.add(Component.text("3: No offensive builds."));
		rule3Lore.add(Component.text("If you make an offensive build,"));
		rule3Lore.add(Component.text("that is an offensive symbol or object, is meant to"));
		rule3Lore.add(Component.text("bypass chat rules or a mute, or directly"));
		rule3Lore.add(Component.text("slanders a player,"));
		rule3Lore.add(Component.text("it will be removed and you"));
		rule3Lore.add(Component.text("you will be punished").color(DefaultTextColor.RED));
		rule3Lore.add(Component.text("based on how offensive your build was.").color(DefaultTextColor.GOLD));

		ArrayList<Component> rule4Lore = new ArrayList<>();
		rule4Lore.add(Component.text("4: No hurting Creepers!"));
		rule4Lore.add(Component.text("I personally don't think Creepers should"));
		rule4Lore.add(Component.text("be killed or hurt as much as they are."));
		rule4Lore.add(Component.text("Because of this, I have blocked that with a plugin."));
		rule4Lore.add(Component.text("Instead of killing them,"));
		rule4Lore.add(Component.text("the best thing to do is run away"));
		rule4Lore.add(Component.text("or block the damage of"));
		rule4Lore.add(Component.text("their explosion with a shield."));
		rule4Lore.add(Component.text("I do realize that their drop, gunpowder,"));
		rule4Lore.add(Component.text("is essential for several items;"));
		rule4Lore.add(Component.text("because of this, I have added a /exchange command"));
		rule4Lore.add(Component.text("that will exchange items for other materials,"));
		rule4Lore.add(Component.text("including gunpowder."));
		rule4Lore.add(Component.text("Keep in mind that attempting to hurt Creepers"));
		rule4Lore.add(Component.text("may result in being /killed.").color(DefaultTextColor.GOLD).decorate(TextDecoration.BOLD));

		ArrayList<Component> rule5Lore = new ArrayList<>();
		rule5Lore.add(Component.text("5: No farming players."));
		rule5Lore.add(Component.text("You are not allowed to").appendSpace().append(Component.text("spam").decorate(TextDecoration.BOLD)).appendSpace().append(Component.text("kill a player")));
		rule5Lore.add(Component.text("with the goal of farming infinite hearts"));
		rule5Lore.add(Component.text("or items. However,").appendSpace().append(Component.text("killing").decorate(TextDecoration.BOLD)).appendSpace().append(Component.text("players normally")));
		rule5Lore.add(Component.text("is allowed").color(DefaultTextColor.GREEN).decorate(TextDecoration.BOLD).append(Component.text(", so be careful!")));

		ArrayList<Component> rule6Lore = new ArrayList<>();
		rule6Lore.add(Component.text("6: Don't abuse powers."));
		rule6Lore.add(Component.text("If you have OP, giving players custom items"));
		rule6Lore.add(Component.text("is fine. However, you shouldn't spam kill,"));
		rule6Lore.add(Component.text("clear, kick, or ban players without cause."));
		rule6Lore.add(Component.text("This includes spam running a command"));
		rule6Lore.add(Component.text("on a player in order to make"));
		rule6Lore.add(Component.text("their gameplay experience worse."));
		rule6Lore.add(Component.text("Doing so could result in a ban.").color(DefaultTextColor.GOLD));

		ArrayList<Component> rule7Lore = new ArrayList<>();
		rule7Lore.add(Component.text("7: Don't grief."));
		rule7Lore.add(Component.text("Testing an explosive item or"));
		rule7Lore.add(Component.text("an auto-mine item can be interesting,"));
		rule7Lore.add(Component.text("but that doesn't mean you can grief"));
		rule7Lore.add(Component.text("spawn or a player's build."));
		rule7Lore.add(Component.text("If you want to test something that does this,"));
		rule7Lore.add(Component.text("please go to the Explosive Test Area and"));
		rule7Lore.add(Component.text("test it there. "));

		rules.add(Utility.stringAsItemStack("paper 1", "Hacking", rule1Lore));
		rules.add(Utility.stringAsItemStack("paper 1", "Chat", rule2Lore));
		rules.add(Utility.stringAsItemStack("paper 1", "Builds", rule3Lore));
		rules.add(Utility.stringAsItemStack("paper 1", "Creepers", rule4Lore));
		rules.add(Utility.stringAsItemStack("paper 1", "Player Farming", rule5Lore));
	    rules.add(Utility.stringAsItemStack("paper 1", "Admin Abuse", rule6Lore));
		rules.add(Utility.stringAsItemStack("paper 1", "Griefing", rule7Lore));

		customCommands.add(generateCustomCommandItem(Component.text("customcommands"), PermissionLevel.EVERYONE, Component.text("Lists all custom commands")));
		customCommands.add(generateCustomCommandItem(Component.text("ip"), PermissionLevel.EVERYONE, Component.text("Prints this server's Minehut IP")));
		customCommands.add(generateCustomCommandItem(Component.text("launch"), PermissionLevel.EVERYONE, Component.text("Launches an entity in the direction you are looking")));
		customCommands.add(generateCustomCommandItem(Component.text("request"), PermissionLevel.EVERYONE, Component.text("Request something that will be granted if everyone online agrees")));
		customCommands.add(generateCustomCommandItem(Component.text("suggest"), PermissionLevel.EVERYONE, Component.text("Sends or saves a suggestion for the server owner")));
		customCommands.add(generateCustomCommandItem(Component.text("report"), PermissionLevel.EVERYONE, Component.text("Reports a player for breaking the rules")));
		customCommands.add(generateCustomCommandItem(Component.text("claim"), PermissionLevel.EVERYONE, Component.text("Claims an area that only you can edit")));
		customCommands.add(generateCustomCommandItem(Component.text("exchange"), PermissionLevel.EVERYONE, Component.text("Allows you to purchase an item")));
		customCommands.add(generateCustomCommandItem(Component.text("chat"), PermissionLevel.PERMISSION, Component.text("Sends a player chat message as a system message in case that chat breaks")));
		customCommands.add(generateCustomCommandItem(Component.text("setvelocity"), PermissionLevel.OPERATORS, Component.text("Change an entity's velocity")));
		customCommands.add(generateCustomCommandItem(Component.text("acreloadconfig"), PermissionLevel.OPERATORS, Component.text("Reloads the server config and updates values instantly")));
		customCommands.add(generateCustomCommandItem(Component.text("freeze"), PermissionLevel.OPERATORS, Component.text("Freezes an entity in place, completely stopping them from being able to move, if they aren't frozen already")));
		customCommands.add(generateCustomCommandItem(Component.text("unfreeze"), PermissionLevel.OPERATORS, Component.text("Unfreezes an entity if they were frozen")));
		customCommands.add(generateCustomCommandItem(Component.text("sethealth"), PermissionLevel.OPERATORS, Component.text("Sets the health of an entity")));
		customCommands.add(generateCustomCommandItem(Component.text("explosivearrows"), PermissionLevel.OPERATORS, Component.text("Controls if arrows should have explosive effects")));
		customCommands.add(generateCustomCommandItem(Component.text("randomdrops"), PermissionLevel.OPERATORS, Component.text("Controls if blocks and mobs should drop random items")));
		customCommands.add(generateCustomCommandItem(Component.text("clearentities"), PermissionLevel.OPERATORS, Component.text("Clears most entities in the active world")));
		customCommands.add(generateCustomCommandItem(Component.text("truenuke"), PermissionLevel.OPERATORS, Component.text("An EssentialsX style nuke that does block damage")));
		customCommands.add(generateCustomCommandItem(Component.text("explosivefireballs"), PermissionLevel.OPERATORS, Component.text("Controls how explosive fireballs are")));
		customCommands.add(generateCustomCommandItem(Component.text("oparmor"), PermissionLevel.OPERATORS, Component.text("Gives extremely OP armor to a player instantly")));
		customCommands.add(generateCustomCommandItem(Component.text("opsword"), PermissionLevel.OPERATORS, Component.text("Gives an extremely OP sword to a player instantly")));
		customCommands.add(generateCustomCommandItem(Component.text("autoop"), PermissionLevel.OWNER, Component.text("Allows me to control if new players are automatically given OP")));
		customCommands.add(generateCustomCommandItem(Component.text("trust"), PermissionLevel.OWNER, Component.text("Allows me to trust a player with specific commands.")));
		customCommands.add(generateCustomCommandItem(Component.text("untrust"), PermissionLevel.OWNER, Component.text("Allows me to remove the trust status of a player")));
		customCommands.add(generateCustomCommandItem(Component.text("wipe"), PermissionLevel.OWNER, Component.text("Allows me to wipe a player if necessary")));
		customCommands.add(generateCustomCommandItem(Component.text("manageblock"), PermissionLevel.OWNER, Component.text("Manages a block's protection status, in order to make it un-removable by survival means")));
		customCommands.add(generateCustomCommandItem(Component.text("blackhole"), PermissionLevel.OWNER, Component.text("Places or removes a black hole at a location")));
		customCommands.add(generateCustomCommandItem(Component.text("destroy"), PermissionLevel.OWNER, Component.text("Completely destroys the surface of an area, by creating surface explosions around the center target block")));
		customCommands.add(generateCustomCommandItem(Component.text("chatasplayer"), PermissionLevel.OWNER, Component.text("Allows me to send a message or command as another player if necessary")));
		customCommands.add(generateCustomCommandItem(Component.text("showcommands"), PermissionLevel.OWNER, Component.text("Allows me to see what commands players run")));
		customCommands.add(generateCustomCommandItem(Component.text("opme"), PermissionLevel.OWNER, Component.text("Provides me with a way to get OP quickly in a bad situation")));
		customCommands.add(generateCustomCommandItem(Component.text("reclaim"), PermissionLevel.MIXED, Component.text("Allows you to reclaim items lost through being killed at one max heart")));
		customCommands.add(generateCustomCommandItem(Component.text("lifesteal"), PermissionLevel.MIXED, Component.text("Manages player LifeSteal values")));
		customCommands.add(generateCustomCommandItem(Component.text("rideplayer"), PermissionLevel.MIXED, Component.text("Allows players to sit on other players' heads")));
		customCommands.add(generateCustomCommandItem(Component.text("swap"), PermissionLevel.MIXED, Component.text("Swaps the locations of two entities")));
		customCommands.add(generateCustomCommandItem(Component.text("forcefield"), PermissionLevel.MIXED, Component.text("Sets the status of a forcefield around the player that repels entities (except items)")));
		customCommands.add(generateCustomCommandItem(Component.text("customtools"), PermissionLevel.MIXED, Component.text("Defines an assortment of custom tools that do various things")));
		customCommands.add(generateCustomCommandItem(Component.text("gravity"), PermissionLevel.MIXED, Component.text("Allows the direction and strength of gravity to be changed")));
		customCommands.add(generateCustomCommandItem(Component.text("dupe"), PermissionLevel.MIXED, Component.text("Duplicates the item in your hand (even stackable items :D)")));
		customCommands.add(generateCustomCommandItem(Component.text("rename"), PermissionLevel.MIXED, Component.text("Renames a player's currently held item")));
		customCommands.add(generateCustomCommandItem(Component.text("enchantunsafe"), PermissionLevel.MIXED, Component.text("Enchants an item with illegal enchantment types or levels")));
		customCommands.add(generateCustomCommandItem(Component.text("origin"), PermissionLevel.MIXED, Component.text("Manages a player's origin")));
		saveDefaultConfig();
		loadConfigValues();
		saveConfig();
		CustomItem.registerAll();
		new BukkitRunnable()
		{
			@Override
			public void run()
			{
				for (Location commandBlockLocation : commandBlockLocations)
				{
					BlockState blockState = commandBlockLocation.getBlock().getState();
					if (blockState instanceof CommandBlock && isBadCommand(((CommandBlock) blockState).getCommand()))
					{
						commandBlockLocation.getBlock().setType(Material.AIR);
						commandBlockLocations.remove(commandBlockLocation);
						return;
					}
				}
				for (Location containerLocation : containerLocations)
				{
					BlockState blockState = containerLocation.getBlock().getState();
					if (blockState.getType() == Material.BARREL)
					{
						Barrel container = (Barrel) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.CHEST || blockState.getType() == Material.TRAPPED_CHEST)
					{
						Chest container = (Chest) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.FURNACE)
					{
						Furnace container = (Furnace) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.BLAST_FURNACE)
					{
						BlastFurnace container = (BlastFurnace) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.SMOKER)
					{
						Smoker container = (Smoker) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.BREWING_STAND)
					{
						BrewingStand container = (BrewingStand) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.DROPPER)
					{
						Dropper container = (Dropper) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.DISPENSER)
					{
						Dispenser container = (Dispenser) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType().name().contains("SHULKER_BOX"))
					{
						ShulkerBox container = (ShulkerBox) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
					else if (blockState.getType() == Material.SMOKER)
					{
						Smoker container = (Smoker) blockState;
						for (int i = 0; i < container.getInventory().getSize(); i++)
						{
							ItemStack itemStack = container.getInventory().getItem(i);
							if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
							{
								container.getInventory().clear(i);
							}
							else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
							{
								container.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
							}
							else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
							{
								BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
								outer:
								for (int page = 1; page <= bookMeta.getPageCount(); page++)
								{
									String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
									for (int j = 0; j < pageText.length(); j++)
									{
										char currentChar = pageText.charAt(j);
										if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
										{
											container.getInventory().clear(i);
											break outer;
										}
									}
								}
							}
						}
					}
				}
				for (InventoryHolder entity : entitiesWithInventory)
				{
					for (int i = 0; i < entity.getInventory().getSize(); i++)
					{
						ItemStack itemStack = entity.getInventory().getItem(i);
						if (itemStack != null && isMaterialBlacklisted(itemStack.getType()))
						{
							entity.getInventory().clear(i);
						}
						else if (itemStack != null && (itemStack.getType().name().contains("SPAWN_EGG") || itemStack.getType() == Material.BEEHIVE))
						{
							entity.getInventory().setItem(i, new ItemStack(itemStack.getType(), itemStack.getAmount()));
						}
						else if (itemStack != null && (itemStack.getType() == Material.WRITABLE_BOOK || itemStack.getType() == Material.WRITTEN_BOOK))
						{
							BookMeta bookMeta = (BookMeta) itemStack.getItemMeta();
							outer:
							for (int page = 1; page <= bookMeta.getPageCount(); page++)
							{
								String pageText = PlainTextComponentSerializer.plainText().serialize(bookMeta.page(page));
								for (int j = 0; j < pageText.length(); j++)
								{
									char currentChar = pageText.charAt(j);
									if (currentChar < 32 || currentChar == 127 || (currentChar > 127 && currentChar <= 160) || currentChar == 173 || currentChar > 255)
									{
										entity.getInventory().clear(i);
										break outer;
									}
								}
							}
						}
					}
				}
			}
		}.runTaskTimer(getInstance(), 0, 0);
		new CommandAPICommand("event")
				.withSubcommand(new CommandAPICommand("list")
						.executesPlayer((sender, args) ->
						{
							Event[] upcomingEvents = Event.getUpcomingEvents();
							if (upcomingEvents.length == 0)
							{
								throw CommandAPI.failWithString("There are no scheduled events");
							}
							Inventory inventory = Bukkit.createInventory(null, (int) Math.ceil(upcomingEvents.length / 9.0) * 9, Component.text("Events").color(DefaultTextColor.LIGHT_PURPLE));
							for (int i = 0; i < upcomingEvents.length; i++)
							{
								inventory.setItem(i, Utility.stringAsItemStack("paper 1", upcomingEvents[i].getEvent() + " Event", new ArrayList<>(Collections.singleton(Component.text("Event date:").appendSpace().append(Component.text(upcomingEvents[i].getDate().toString()).color(DefaultTextColor.AQUA))))));
							}
							if (!EventsHandler.playersInEvents.contains(sender))
							{
								EventsHandler.playersInEvents.add(sender);
							}
						})
				)
				.register();


















































		new CommandAPICommand("event")
				.withSubcommand(new CommandAPICommand("list")
						.withArguments(new TimeArgument("time"))
						.executesPlayer((sender, args) ->
						{
							int time = (int) args.get("time");
							Event[] upcomingEvents = Event.getUpcomingEvents((long)(((time / 20.0) * 1000)));
							if (upcomingEvents.length == 0)
							{
								throw CommandAPI.failWithString("There are no scheduled events within that time range");
							}
							Inventory inventory = Bukkit.createInventory(null, (int) Math.ceil(upcomingEvents.length / 9.0) * 9, Component.text("Events").color(DefaultTextColor.LIGHT_PURPLE));
							for (int i = 0; i < upcomingEvents.length; i++)
							{
								inventory.setItem(i, Utility.stringAsItemStack("paper 1", upcomingEvents[i].getEvent() + " Event", new ArrayList<>(Collections.singleton(Component.text("Event date:").appendSpace().append(Component.text(upcomingEvents[i].getDate().toString()).color(DefaultTextColor.AQUA))))));
							}
							if (!EventsHandler.playersInEvents.contains(sender))
							{
								EventsHandler.playersInEvents.add(sender);
							}
						})
				)
				.withSubcommand(new CommandAPICommand("schedule")
						.withPermission(CommandPermission.OP)
						.withPermission("smputilities.command.event.schedule")
						.withArguments(new TimeArgument("time"))
						.withArguments(new GreedyStringArgument("eventName"))
						.executes((sender, args) ->
						{
							long time = System.currentTimeMillis() + (long) ((((int) args.get("time")) / 20.0) * 1000);
							String eventName = (String) args.get("eventName");
							Event newEvent = new Event(eventName, new Date(time));
							if (Event.hasEvent(newEvent))
							{
								throw CommandAPI.failWithString("That event was already scheduled");
							}
							Event.add(newEvent);
							sender.sendMessage("Successfully scheduled a new " + eventName + " event for " + newEvent.getDate().toString());
						})
				)
				.withSubcommand(new CommandAPICommand("cancel")
						.withPermission(CommandPermission.OP)
						.withPermission("smputilities.command.event.cancel")
						.withArguments(new TimeArgument("time"))
						.withArguments(new GreedyStringArgument("eventName"))
						.executes((sender, args) ->
						{
							long time = System.currentTimeMillis() + (long) ((((int) args.get("time")) / 20.0) * 1000);
							String eventName = (String) args.get("eventName");
							Event newEvent = new Event(eventName, new Date(time));
							if (!Event.hasEvent(newEvent))
							{
								throw CommandAPI.failWithString("That event does not exist");
							}
							Event.remove(newEvent);
							sender.sendMessage("Successfully canceled this " + eventName + " event");
						})
				)
				.register();
		new CommandAPICommand("chat")
				.withPermission("smputilities.command.chat")
				.withArguments(new GreedyStringArgument("message"))
				.executesPlayer((sender, args) ->
				{
					String message = (String) args.get("message");
					Bukkit.broadcast(Component.text("<").append((isOwner(sender) ? DefaultTextColor.gradient("CreeperPookie", 0xFF7000, 0xFF9000) : CustomNameColor.hasCustomColor(sender) ? CustomNameColor.getFormattedPlayerName(sender) : Component.text(sender.getName()))).append(Component.text(">")).appendSpace().append(Component.text(message)));
				})
				.register();
		new CommandAPICommand("togglesit")
				.executesPlayer((sender, args) ->
				{
					boolean newStatus = !PlayerSitStatus.getPlayerStatus(sender);
					PlayerSitStatus.setPlayerStatus(sender, newStatus);
					sender.sendMessage("Successfully set sit status to " + newStatus);
				})
				.register();
		new CommandAPICommand("namecolor")
				.withArguments(new GreedyStringArgument("color"))
				.executesPlayer((sender, args) ->
				{
					String color = (String) args.get("color");
					int from = 0;
					int to;
					CustomNameColor result = CustomNameColor.getPlayerCustomNameColor(sender);
					if (color.toLowerCase().startsWith("gradient"))
					{
						try
						{
							from = HexFormat.fromHexDigits(color.substring(10).substring(0, color.substring(9).indexOf(",") - 1).toUpperCase());
							to = HexFormat.fromHexDigits(color.substring(18).substring(0, color.substring(9).indexOf(",") - 1).toUpperCase());
						}
						catch (IllegalArgumentException e1)
						{
							try
							{
								to = HexFormat.fromHexDigits(color.substring(19).substring(0, color.substring(9).indexOf(",") - 1).toUpperCase());
							}
							catch (IllegalArgumentException e2)
							{
								throw CommandAPIBukkit.failWithAdventureComponent
								(
										Component.text("Invalid gradient syntax;").appendNewline()
												.append(Component.text("Please use a standard color code,")).appendNewline()
												.append(Component.text("a custom color in the format of")).appendNewline()
												.append(Component.text("&#")).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(",")).appendNewline()
												.append(Component.text("or the format")).appendNewline()
												.append(Component.text("gradient(#").color(DefaultTextColor.DARK_GRAY).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(", #")).append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).append(Component.text(")").color(DefaultTextColor.DARK_GRAY))).append(Component.text(",")).appendNewline()
												.append(Component.text("where")).appendSpace()
														.append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).appendSpace()
														.append(Component.text("and")).appendSpace()
														.append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).appendSpace()
														.append(Component.text("are")).appendNewline()
												.append(Component.text("valid hexadecimal colors."))
								);
							}
						}
						if (!CustomNameColor.hasCustomColor(sender))
						{
							result = new CustomNameColor(sender, TextColor.color(from), TextColor.color(to));
						}
						else
						{
							result.setGradient(TextColor.color(from), TextColor.color(to));
						}
					}
					else if (color.startsWith("&"))
					{
						TextColor textColor = DefaultTextColor.WHITE;
						boolean bold = false;
						boolean underlined = false;
						boolean italic = false;
						boolean reset = false;
						switch (color.toUpperCase().charAt(1))
						{
							case '0' -> textColor = DefaultTextColor.BLACK;
							case '1' -> textColor = DefaultTextColor.DARK_BLUE;
							case '2' -> textColor = DefaultTextColor.DARK_GREEN;
							case '3' -> textColor = DefaultTextColor.DARK_AQUA;
							case '4' -> textColor = DefaultTextColor.DARK_RED;
							case '5' -> textColor = DefaultTextColor.DARK_PURPLE;
							case '6' -> textColor = DefaultTextColor.GOLD;
							case '7' -> textColor = DefaultTextColor.GRAY;
							case '8' -> textColor = DefaultTextColor.DARK_GRAY;
							case '9' -> textColor = DefaultTextColor.BLUE;
							case 'A' -> textColor = DefaultTextColor.GREEN;
							case 'B' -> textColor = DefaultTextColor.AQUA;
							case 'C' -> textColor = DefaultTextColor.RED;
							case 'D' -> textColor = DefaultTextColor.LIGHT_PURPLE;
							case 'E' -> textColor = DefaultTextColor.YELLOW;
							case 'F' -> {}
							case 'L' -> bold = true;
							case 'N' -> underlined = true;
							case 'O' -> italic = true;
							case 'R' -> reset = true;
							case '#' ->
							{
								int newColor;
								try
								{
									newColor = HexFormat.fromHexDigits(color.substring(2).substring(0, 6));
								}
								catch (IllegalArgumentException e)
								{
									throw CommandAPIBukkit.failWithAdventureComponent
									(
											Component.text("Invalid hexadecimal color;").appendNewline()
													.append(Component.text("Please use a standard color code,")).appendNewline()
													.append(Component.text("a custom color in the format of")).appendNewline()
													.append(Component.text("&#")).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(",")).appendNewline()
													.append(Component.text("or the format")).appendNewline()
													.append(Component.text("gradient(#").color(DefaultTextColor.DARK_GRAY).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(", #")).append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).append(Component.text(")").color(DefaultTextColor.DARK_GRAY))).append(Component.text(",")).appendNewline()
															.append(Component.text("where")).appendSpace()
															.append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).appendSpace()
															.append(Component.text("and")).appendSpace()
															.append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).appendSpace()
													.append(Component.text("are")).appendNewline()
													.append(Component.text("valid hexadecimal colors."))
									);
								}
								textColor = TextColor.color(newColor);
							}
							default -> throw CommandAPIBukkit.failWithAdventureComponent
							(
									Component.text("Invalid or disabled color code;").appendNewline()
											.append(Component.text("Please use a standard color code,")).appendNewline()
											.append(Component.text("a custom color in the format of")).appendNewline()
											.append(Component.text("&#")).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(",")).appendNewline()
											.append(Component.text("or the format")).appendNewline()
											.append(Component.text("gradient(#").color(DefaultTextColor.DARK_GRAY).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(", #")).append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).append(Component.text(")").color(DefaultTextColor.DARK_GRAY))).append(Component.text(",")).appendNewline()
													.append(Component.text("where")).appendSpace()
													.append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).appendSpace()
													.append(Component.text("and")).appendSpace()
													.append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).appendSpace()
											.append(Component.text("are")).appendNewline()
											.append(Component.text("valid hexadecimal colors."))
							);
						}
						result.setColor(textColor);
						if (reset)
						{
							result.resetAll();
						}
						else
						{
							result.setBold(bold);
							result.setItalic(italic);
							result.setUnderlined(underlined);
						}
					}
					else
					{
						throw CommandAPIBukkit.failWithAdventureComponent
						(
								Component.text("Invalid color;").appendNewline()
										.append(Component.text("Please use a standard color code,")).appendNewline()
										.append(Component.text("a custom color in the format of")).appendNewline()
										.append(Component.text("&#")).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(",")).appendNewline()
										.append(Component.text("or the format")).appendNewline()
										.append(Component.text("gradient(#").color(DefaultTextColor.DARK_GRAY).append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).append(Component.text(", #")).append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).append(Component.text(")").color(DefaultTextColor.DARK_GRAY))).append(Component.text(",")).appendNewline()
												.append(Component.text("where")).appendSpace()
												.append(Component.text("AAAAAA").color(DefaultTextColor.BLUE)).appendSpace()
												.append(Component.text("and")).appendSpace()
												.append(Component.text("BBBBBB").color(DefaultTextColor.AQUA)).appendSpace()
										.append(Component.text("are")).appendNewline()
										.append(Component.text("valid hexadecimal colors."))
						);
					}
					if (!CustomNameColor.hasCustomColor(sender))
					{
						CustomNameColor.clearCustomColor(sender);
					}
					CustomNameColor.addCustomColor(result);
					sender.sendMessage("Successfully updated your name style");
				}).register();
		new CommandAPICommand("customrecipes")
				.executesPlayer((sender, args) ->
				{
					Inventory recipeInventory = Bukkit.createInventory(null, (int) Math.ceil(CustomItem.getRegisteredItemCount() / 9.0) * 9, Component.text("Custom Recipes"));
					recipeInventory.setItem(0  + 0, CustomItem.getItem(WaterProofHelmetItem.class).getItemStack());
					recipeInventory.setItem(0  + 1, CustomItem.getItem(WaterProofChestplateItem.class).getItemStack());
					recipeInventory.setItem(0  + 2, CustomItem.getItem(WaterProofLeggingsItem.class).getItemStack());
					recipeInventory.setItem(0  + 3, CustomItem.getItem(WaterProofBootsItem.class).getItemStack());
					recipeInventory.setItem(0  + 4, CustomItem.getItem(HeartItem.class).getItemStack());
					recipeInventory.setItem(9  - 4, CustomItem.getItem(BlockHiderItem.class).getItemStack());
					recipeInventory.setItem(9  - 3, CustomItem.getItem(AttributeUpgradeItem.class).getItemStack());
					recipeInventory.setItem(9  - 2, CustomItem.getItem(OriginActivatorItem.class).getItemStack());
					recipeInventory.setItem(9  - 1, CustomItem.getItem(NameTagItem.class).getItemStack());
					recipeInventory.setItem(9  + 0, CustomItem.getItem(HeatResistantHelmetItem.class).getItemStack());
					recipeInventory.setItem(9  + 1, CustomItem.getItem(HeatResistantChestplateItem.class).getItemStack());
					recipeInventory.setItem(9  + 2, CustomItem.getItem(HeatResistantLeggingsItem.class).getItemStack());
					recipeInventory.setItem(9  + 3, CustomItem.getItem(HeatResistantBootsItem.class).getItemStack());
					recipeInventory.setItem(9  + 4, CustomItem.getItem(MailboxItem.class).getItemStack());
					recipeInventory.setItem(18 - 4, CustomItem.getItem(AttributeDowngradeItem.class).getItemStack());
					recipeInventory.setItem(18 - 3, CustomItem.getItem(EnchantedNetherStarItem.class).getItemStack());
					recipeInventory.setItem(18 - 2, CustomItem.getItem(CompressedNetheriteItem.class).getItemStack());
					recipeInventory.setItem(18 - 1, CustomItem.getItem(BarrierItem.class).getItemStack());
					recipeInventory.setItem(18 + 0, CustomItem.getItem(ExplosiveNetheriteAxeItem.class).getItemStack());
					recipeInventory.setItem(18 + 1, CustomItem.getItem(InstantTNTItem.class).getItemStack());
					if (!SMPHandler.playersInRecipes.contains(sender))
					{
						SMPHandler.playersInRecipes.add(sender);
					}
					sender.openInventory(recipeInventory);
				})
				.register();
		new CommandAPICommand("wallforcefield")
				.withPermission("smputilities.command.wallforcefield")
				.withSubcommand(new CommandAPICommand("disable")
						.executesPlayer((sender, args) ->
						{
							Vector direction = sender.getFacing().getDirection();
							Location center = sender.getLocation().clone();
							Location blockLocation;
							WallForcefield forcefield = null;
							double distance = 1;
							while (true)
							{
								blockLocation = center.clone();
								if (distance > 5)
								{
									break;
								}
								for (int i = 1; i <= distance; i++)
								{
									blockLocation.add(direction);
								}
								WallForcefield targetForcefield = WallForcefield.getForcefieldByBlock(blockLocation.getBlock());
								if (targetForcefield != null)
								{
									forcefield = targetForcefield;
									break;
								}
								distance++;
							}
							if (forcefield == null)
							{
								throw CommandAPI.failWithString("You are not looking at a forcefield");
							}
							else if (forcefield.isNotOwner(sender))
							{
								throw CommandAPI.failWithString("You do not own that forcefield");
							}
							else if (!forcefield.getState())
							{
								throw CommandAPI.failWithString("That forcefield is already disabled");
							}
							WallForcefield.removeForcefield(forcefield);
							forcefield.setState(false);
							WallForcefield.addForcefield(forcefield);
							sender.sendMessage("Successfully deactivated this forcefield");
						}))
				.withSubcommand(new CommandAPICommand("enable")
						.executesPlayer((sender, args) ->
						{
							Vector direction = sender.getFacing().getDirection();
							Location center = sender.getLocation().clone();
							sender.getLocation().clone();
							Location blockLocation;
							WallForcefield forcefield = null;
							double distance = 1;
							while (true)
							{
								blockLocation = center.clone();
								if (distance > 5)
								{
									break;
								}
								for (int i = 1; i <= distance; i++)
								{
									blockLocation.add(direction);
								}
								WallForcefield targetForcefield = WallForcefield.getForcefieldByBlock(blockLocation.getBlock());
								if (targetForcefield != null)
								{
									forcefield = targetForcefield;
									break;
								}
								distance++;
							}
							if (forcefield == null)
							{
								throw CommandAPI.failWithString("You are not looking at a forcefield");
							}
							else if (forcefield.isNotOwner(sender))
							{
								throw CommandAPI.failWithString("You do not own that forcefield");
							}
							else if (forcefield.getState())
							{
								throw CommandAPI.failWithString("That forcefield is already enabled");
							}
							WallForcefield.removeForcefield(forcefield);
							forcefield.setState(true);
							WallForcefield.addForcefield(forcefield);
							sender.sendMessage("Successfully activated this forcefield");
						}))
				.withSubcommand(new CommandAPICommand("add")
						.withArguments(new LocationArgument("pos1", LocationType.BLOCK_POSITION))
						.withArguments(new LocationArgument("pos2", LocationType.BLOCK_POSITION))
						.executesPlayer((sender, args) ->
						{
							Location pos1 = (Location) args.get("pos1");
							Location pos2 = (Location) args.get("pos2");
							if (!WallForcefield.isValidForcefield(pos1, pos2))
							{
								throw CommandAPI.failWithString("Forcefields must be placed parallel to a block or a wall");
							}
							WallForcefield newForcefield = new WallForcefield(sender, pos1, pos2);
							if (newForcefield.intersects())
							{
								throw CommandAPI.failWithString("That area intersects with another forcefield");
							}
							WallForcefield.addForcefield(newForcefield);
							sender.sendMessage("Successfully registered new forcefield from " + Utility.locationAsString(pos1, true, false) + " to " + Utility.locationAsString(pos2, true, false));
						}))
				.withSubcommand(new CommandAPICommand("remove")
						.executesPlayer((sender, args) ->
						{
							Vector direction = sender.getFacing().getDirection();
							Location center = sender.getLocation().clone();
							Location blockLocation;
							WallForcefield forcefield = null;
							double distance = 1;
							while (true)
							{
								blockLocation = center.clone();
								if (distance > 5)
								{
									break;
								}
								for (int i = 1; i <= distance; i++)
								{
									blockLocation.add(direction);
								}
								WallForcefield targetForcefield = WallForcefield.getForcefieldByBlock(blockLocation.getBlock());
								if (targetForcefield != null)
								{
									forcefield = targetForcefield;
									break;
								}
								distance++;
							}
							if (forcefield == null)
							{
								throw CommandAPI.failWithString("You are not looking at a forcefield");
							}
							else if (forcefield.isNotOwner(sender))
							{
								throw CommandAPI.failWithString("You do not own that forcefield");
							}
							WallForcefield.removeForcefield(forcefield);
							sender.sendMessage("Successfully unregistered this forcefield");
						}))
				.withSubcommand(new CommandAPICommand("remove")
						.withPermission(CommandPermission.OP)
						.withPermission("smputilities.command.wall.forcefield.remove.others")
						.executesPlayer((sender, args) ->
						{
							Vector direction = sender.getFacing().getDirection();
							Location center = sender.getLocation().clone();
							Location blockLocation;
							WallForcefield forcefield = null;
							double distance = 1;
							while (true)
							{
								blockLocation = center.clone();
								if (distance > 5)
								{
									break;
								}
								for (int i = 1; i <= distance; i++)
								{
									blockLocation.add(direction);
								}
								WallForcefield targetForcefield = WallForcefield.getForcefieldByBlock(blockLocation.getBlock());
								if (targetForcefield != null)
								{
									forcefield = targetForcefield;
									break;
								}
								distance++;
							}
							if (forcefield == null)
							{
								throw CommandAPI.failWithString("You are not looking at a forcefield");
							}
							WallForcefield.removeForcefield(forcefield);
							sender.sendMessage("Successfully unregistered this forcefield");
						}))
				.withSubcommand(new CommandAPICommand("clear")
						.executesPlayer((sender, args) ->
						{
							if (WallForcefield.getForcefieldsByPlayer(sender).isEmpty())
							{
								throw CommandAPI.failWithString("You do not have any forcefields");
							}
							WallForcefield.clearForcefieldsByPlayer(sender);
							sender.sendMessage("Successfully unregistered all of your forcefields");
						}))
				.withSubcommand(new CommandAPICommand("clear")
						.withSubcommand(new CommandAPICommand("all")
								.withPermission(CommandPermission.OP)
								.withPermission("smphandler.command.wall.forcefield.clear.others")
								.withArguments(new OfflinePlayerArgument("target"))
								.executesPlayer((sender, args) ->
								{
									OfflinePlayer target = (OfflinePlayer) args.get("target");
									if (WallForcefield.getForcefieldsByPlayer(target).isEmpty())
									{
										throw CommandAPI.failWithString((sender.getUniqueId().equals(target.getUniqueId()) ? "You do not" : target.getName() + " does not") + " have any forcefields");
									}
									WallForcefield.clearForcefieldsByPlayer(target);
									sender.sendMessage("Successfully unregistered all of " + (sender.getUniqueId().equals(target.getUniqueId()) ? "your" : target.getName() + "'s") + " forcefields");
						})))
				.withSubcommand(new CommandAPICommand("trust")
						.withArguments(new OfflinePlayerArgument("target"))
						.executesPlayer((sender, args) ->
						{
							OfflinePlayer target = (OfflinePlayer) args.get("target");
							Vector direction = sender.getFacing().getDirection();
							Location center = sender.getLocation().clone();
							Location blockLocation;
							WallForcefield forcefield = null;
							double distance = 1;
							while (true)
							{
								blockLocation = center.clone();
								if (distance > 5)
								{
									break;
								}
								for (int i = 1; i <= distance; i++)
								{
									blockLocation.add(direction);
								}
								WallForcefield targetForcefield = WallForcefield.getForcefieldByBlock(blockLocation.getBlock());
								if (targetForcefield != null)
								{
									forcefield = targetForcefield;
									break;
								}
								distance++;
							}
							if (forcefield == null)
							{
								throw CommandAPI.failWithString("You are not looking at a forcefield");
							}
							else if (forcefield.isNotOwner(sender))
							{
								throw CommandAPI.failWithString("You do not own that forcefield");
							}
							else if (forcefield.isTrustedPlayer(target))
							{
								throw CommandAPI.failWithString(target.getName() + " is already trusted for this forcefield");
							}
							forcefield.addTrustedPlayer(target);
							sender.sendMessage("Successfully trusted " + target.getName() + " for this forcefield");
						}))
				.withSubcommand(new CommandAPICommand("untrust")
						.withArguments(new OfflinePlayerArgument("target"))
						.executesPlayer((sender, args) ->
						{
							OfflinePlayer target = (OfflinePlayer) args.get("target");
							Vector direction = sender.getFacing().getDirection();
							Location center = sender.getLocation().clone();
							sender.getLocation().clone();
							Location blockLocation;
							WallForcefield forcefield = null;
							double distance = 1;
							while (true)
							{
								blockLocation = center.clone();
								if (distance > 5)
								{
									break;
								}
								for (int i = 1; i <= distance; i++)
								{
									blockLocation.add(direction);
								}
								WallForcefield targetForcefield = WallForcefield.getForcefieldByBlock(blockLocation.getBlock());
								if (targetForcefield != null)
								{
									forcefield = targetForcefield;
									break;
								}
								distance++;
							}
							if (forcefield == null)
							{
								throw CommandAPI.failWithString("You are not looking at a forcefield");
							}
							else if (forcefield.isNotOwner(sender))
							{
								throw CommandAPI.failWithString("You do not own that forcefield");
							}
							else if (!forcefield.isTrustedPlayer(target))
							{
								throw CommandAPI.failWithString(target.getName() + " is already is not trusted for this forcefield");
							}
							forcefield.removeTrustedPlayer(target);
							sender.sendMessage("Successfully untrusted " + target.getName() + " for this forcefield");
						}))
				.register();
		new CommandAPICommand("playerforcefield")
				.withPermission("smputilities.command.player.forcefield")
				.withSubcommand(new CommandAPICommand("disable")
						.executesPlayer((sender, args) ->
						{
							boolean removedForcefield = false;
							for (Pair<OfflinePlayer, Integer> pair : SMPHandler.playersWithForcefields)
							{
								if (pair.equalsLeft(sender))
								{
									SMPHandler.playersWithForcefields.remove(pair);
									removedForcefield = true;
									sender.sendMessage("Successfully deactivated your forcefield");
									break;
								}
							}
							if (!removedForcefield)
							{
								throw CommandAPI.failWithString("You do not have a forcefield active");
							}
						}))
				.withSubcommand(new CommandAPICommand("enable")
					.withArguments(new IntegerArgument("range", 1, 10))
					.executesPlayer((sender, args) ->
					{
						int range = (int) args.get("range");
						for (Pair<OfflinePlayer, Integer> pair : SMPHandler.playersWithForcefields)
						{
							if (pair.equalsLeft(sender))
							{
								throw CommandAPI.failWithString("You already have a forcefield active");
							}
						}
						SMPHandler.playersWithForcefields.add(new Pair<>(sender, range));
						sender.sendMessage("Successfully activated your forcefield");
					}))
				.register();
		new CommandAPICommand("playerforcefield")
				.withPermission(CommandPermission.OP)
				.withPermission("smputilities.command.player.forcefield.others")
				.withSubcommand(new CommandAPICommand("disable")
						.withArguments(new EntitySelectorArgument.OnePlayer("target"))
						.executesPlayer((sender, args) ->
						{
							Player target = (Player) args.get("target");
							boolean removedForcefield = false;
							for (Pair<OfflinePlayer, Integer> pair : SMPHandler.playersWithForcefields)
							{
								if (pair.equalsLeft(target))
								{
									SMPHandler.playersWithForcefields.remove(pair);
									removedForcefield = true;
									sender.sendMessage("Successfully deactivated " + target.getName() + "'s forcefield");
									break;
								}
							}
							if (!removedForcefield)
							{
								throw CommandAPI.failWithString(target.getName() + " does not have a forcefield active");
							}
						}))
				.withSubcommand(new CommandAPICommand("enable")
						.withArguments(new EntitySelectorArgument.OnePlayer("target"))
						.withArguments(new IntegerArgument("range", 1, 10))
						.executesPlayer((sender, args) ->
						{
							Player target = (Player) args.get("target");
							int range = (int) args.get("range");
							for (Pair<OfflinePlayer, Integer> pair : SMPHandler.playersWithForcefields)
							{
								if (pair.equalsLeft(target))
								{
									throw CommandAPI.failWithString(target.getName() + " already has a forcefield active");
								}
							}
							SMPHandler.playersWithForcefields.add(new Pair<>(target, range));
							sender.sendMessage("Successfully activated " + target.getName() + "'s forcefield");
						}))
				.register();
		new CommandAPICommand("origins")
				.withSubcommand(new CommandAPICommand("activator")
						.withPermission("smputilities.command.origins.activator.others")
						.withPermission(CommandPermission.OP)
						.withArguments(new EntitySelectorArgument.OnePlayer("target"))
						.executes((sender, args) ->
						{
							Player target = (Player) args.get("target");
							ItemStack activatorItem = CustomItem.getItem(OriginActivatorItem.class).getItemStack();
							boolean hasActivator = false;
							for (int i = 0; i < target.getInventory().getSize(); i++)
							{
								if (target.getInventory().getItem(i) != null && target.getInventory().getItem(i).isSimilar(activatorItem))
								{
									hasActivator = true;
									break;
								}
							}
							if (hasActivator)
							{
								throw CommandAPI.failWithString((sender == target ? "You already have" : target.getName() + " already has") + " an Ability Activator");
							}
							if (target.getInventory().firstEmpty() == -1)
							{
								throw CommandAPI.failWithString((sender == target ? "You don't" : target.getName() + " doesn't") + " have enough free inventory space");
							}
							target.getInventory().setItem(target.getInventory().firstEmpty(), activatorItem);
							sender.sendMessage("Successfully gave " + (sender == target ? "you" : target.getName()) + " an Ability Activator");
						})
				)
				.register();
		new CommandAPICommand("origins")
				.withAliases("or")
				.executesPlayer((sender, args) -> 
				{
					OriginsHandler.openOriginGUI(sender);
				})
				.withSubcommand(new CommandAPICommand("list")
						.executesPlayer((sender, args) ->
						{
							OriginsHandler.openOriginGUI(sender);
						})
				)
				.withSubcommand(new CommandAPICommand("activator")
						.withPermission("smputilities.command.origins.activator")
						.withPermission(CommandPermission.OP)
						.executesPlayer((sender, args) ->
						{
							boolean hasActivator = false;
							ItemStack activatorItem = CustomItem.getItem(OriginActivatorItem.class).getItemStack();
							for (int i = 0; i < sender.getInventory().getSize(); i++)
							{
								ItemStack currentItem = sender.getInventory().getItem(i);
								if (currentItem != null && currentItem.isSimilar(activatorItem))
								{
									hasActivator = true;
									break;
								}
							}
							if (hasActivator)
							{
								throw CommandAPI.failWithString("You already have an ability activator");
							}
							if (sender.getInventory().firstEmpty() == -1)
							{
								throw CommandAPI.failWithString("You do not have enough free inventory space");
							}
							sender.getInventory().setItem(sender.getInventory().firstEmpty(), activatorItem);
							sender.sendMessage("Successfully gave you an Ability Activator");
						})
				)
				.withSubcommand(new CommandAPICommand("claim")
						.withArguments(new StringArgument("origin").replaceSuggestions(ArgumentSuggestions.strings(info ->
						{
							String[] suggestions = new String[OriginType.values().length];
							for (int i = 0; i < OriginType.values().length; i++)
							{
								suggestions[i] = Utility.formatText(OriginType.values()[i].name());
							}
							return suggestions;
						})))
						.executesPlayer((sender, args) ->
						{
							String originTypeString = (String) args.get("origin");
							OriginType originType;
							try
							{
								originType = OriginType.valueOf(originTypeString.toUpperCase());
							}
							catch (IllegalArgumentException e)
							{
								throw CommandAPI.failWithString(originTypeString + " is not a valid origin type");
							}
							if (Origin.hasOrigin(sender)) throw CommandAPI.failWithString("You have already claimed your origin type");
							else if (sender.getInventory().firstEmpty() == -1) throw CommandAPI.failWithString("You do not have enough free inventory space to claim your activation item");
							Origin.add(new Origin(sender, originType));
							sender.getInventory().setItem(sender.getInventory().firstEmpty(), CustomItem.getItem(OriginActivatorItem.class).getItemStack());
							sender.sendMessage("Successfully claimed the Origin type of " + Utility.formatText(originType.name()));
						})
				)
				.withSubcommand(new CommandAPICommand("get")
						.withArguments(new EntitySelectorArgument.OnePlayer("target"))
						.executes((sender, args) ->
						{
							Player target = (Player) args.get("target");
							if (!Origin.hasOrigin(target))
							{
								throw CommandAPI.failWithString((sender == target ? "You haven't" : target.getName() + " hasn't") + " picked an origin yet");
							}
							sender.sendMessage((sender == target ? "Your" : target.getName() + "'s") + " origin type is currently set to " + Utility.formatText(Origin.getOriginByPlayer(target).getOriginType().name()));
						}))
				.withSubcommand(new CommandAPICommand("set")
						.withPermission(CommandPermission.OP)
						.withPermission("smputilities.command.origins.set")
						.withSubcommand(new CommandAPICommand("cooldown")
								.withArguments(new EntitySelectorArgument.OnePlayer("target"))
								.withArguments(new IntegerArgument("newCooldown", 0, 300))
								.executes((sender, args) ->
								{
									Player target = (Player) args.get("target");
									int cooldown = (int) args.get("newCooldown");
									if (!Origin.hasOrigin(target))
									{
										throw CommandAPI.failWithString((sender == target ? "You haven't" : target.getName() + " hasn't") + " picked an origin yet");
									}
									else if (Origin.getOriginByPlayer(target).getCooldown() == cooldown)
									{
										throw CommandAPI.failWithString((sender == target ? "Your" : target.getName() + "'s") + " cooldown was already set to " + cooldown);
									}
									Origin.setPlayerCooldown(target, cooldown);
									sender.sendMessage("Successfully set " + (sender == target ? "your" : target.getName() + "'s") + " cooldown to " + cooldown + "s");
								})
						)
						.withSubcommand(new CommandAPICommand("ability")
								.withArguments(new EntitySelectorArgument.OnePlayer("target"))
								.withArguments(new StringArgument("newOrigin"))
								.executes((sender, args) ->
								{
									Player target = (Player) args.get("target");
									String originTypeString = (String) args.get("newOrigin");
									OriginType originType;
									try
									{
										originType = OriginType.valueOf(originTypeString.toUpperCase());
									}
									catch (IllegalArgumentException e)
									{
										throw CommandAPI.failWithString(originTypeString + " is not a valid origin type");
									}
									if (!Origin.hasOrigin(target))
									{
										throw CommandAPI.failWithString((sender == target ? "You haven't" : target.getName() + " hasn't") + " picked an origins yet");
									}
									else if (Origin.getOriginByPlayer(target).getOriginType() == originType)
									{
										throw CommandAPI.failWithString((sender == target ? "Your" : target.getName() + "'s") + " origin was already set as " + Utility.formatText(originType.name()));
									}
									else
									{
										Origin.setOriginType(target, originType);
										sender.sendMessage("Successfully set " + (sender == target ? "your" : target.getName() + "'s") + " origin type to " + Utility.formatText(originType.name()));
									}
								}))
						)
				.register();
		new CommandAPICommand("wipe")
				.withArguments(new PlayerArgument("target"))
				.executesPlayer((sender, args) ->
				{
					Player target = (Player) args.get("target");
					if (!isOwner(sender))
					{
						throw CommandAPI.failWithString("You are not allowed to run this command");
					}
					wipePlayer(target);
					sender.sendMessage("Successfully wiped " + target.getName());
				})
				.executesConsole((sender, args) ->
				{
					Player target = (Player) args.get("target");
					wipePlayer(target);
					sender.sendMessage("Successfully wiped " + target.getName());
				})
				.register();
		new CommandAPICommand("gravity")
				.withSubcommand(new CommandAPICommand("status")
						.executes((sender, args) ->
						{
							sender.sendMessage("Gravity is currently set to " + Utility.formatText(SMPHandler.gravity.name()));
						}))
				.withSubcommand(new CommandAPICommand("set")
						.withPermission(CommandPermission.OP)
						.withPermission("smputilities.command.gravity")
						.withSubcommand(new CommandAPICommand("strength")
								.withArguments(new IntegerArgument("gravityStrength", 1, 127))
								.executes((sender, args) ->
								{
									int gravityStrength = (int) args.get("gravityStrength");
									if (gravityStrength != SMPHandler.gravityStrength)
									{
										SMPHandler.gravityStrength = gravityStrength;
										getConfig().set("gravity-strength", gravityStrength);
										saveConfigFiles();
										sender.sendMessage("Gravity strength is now set to " + gravityStrength);
									}
									else
									{
										throw CommandAPI.failWithString("Gravity strength was already set to " + gravityStrength);
									}
								}))
						.withArguments(new StringArgument("status"))
						.executes((sender, args) ->
						{
							String newStatus = (String) args.get("status");
							try
							{
								SMPHandler.gravity = GravityType.valueOf(newStatus.toUpperCase());
								sender.sendMessage("Successfully set gravity to " + Utility.formatText(SMPHandler.gravity.name()));
							}
							catch (IllegalArgumentException e)
							{
								throw CommandAPI.failWithString(newStatus + " is not a valid option!\nPlease use Up, Down, or None");
							}
						})
				)
				.register();
		new CommandAPICommand("trust")
				.withArguments(new PlayerArgument("target"))
				.executesPlayer((sender, args) ->
				{
					Player target = (Player) args.get("target");
					if (!isOwner(sender))
					{
						throw CommandAPI.failWithString("You are not allowed to run this command");
					}
					else if (SMPHandler.trustedPlayers.contains(target))
					{
						throw CommandAPI.failWithString(target.getName() + " is already trusted");
					}
					SMPHandler.trustedPlayers.add(target);
					sender.sendMessage("Successfully trusted " + target.getName());
				})
				.executesConsole((sender, args) ->
				{
					Player target = (Player) args.get("target");
					if (SMPHandler.trustedPlayers.contains(target))
					{
						throw CommandAPI.failWithString(target.getName() + " is already trusted");
					}
					SMPHandler.trustedPlayers.add(target);
					sender.sendMessage("Successfully trusted " + target.getName());
				}) // TODO add per-command trusting
				.register();
		new CommandAPICommand("untrust")
				.withArguments(new PlayerArgument("target"))
				.executesPlayer((sender, args) ->
				{
					Player target = (Player) args.get("target");
					if (!isOwner(sender))
					{
						throw CommandAPI.failWithString("You are not allowed to run this command");
					}
					else if (!SMPHandler.trustedPlayers.contains(target))
					{
						throw CommandAPI.failWithString(target.getName() + " already isn't trusted");
					}
					SMPHandler.trustedPlayers.remove(target);
					saveConfigFiles();
					sender.sendMessage("Successfully untrusted " + target.getName());
				})
				.executesConsole((sender, args) ->
				{
					Player target = (Player) args.get("target");
					if (!SMPHandler.trustedPlayers.contains(target))
					{
						throw CommandAPI.failWithString(target.getName() + " already isn't trusted");
					}
					SMPHandler.trustedPlayers.remove(target);
					saveConfigFiles();
					sender.sendMessage("Successfully untrusted " + target.getName());
				}) // TODO add per-command untrusting
				.register();
		new CommandAPICommand("spawn")
				.executesPlayer((sender, args) ->
				{
					sender.teleport(new Location(Bukkit.getWorld("world"), 80.50, 65.00, -63.50, 0.00F, 0.00F));
					sender.sendMessage("Teleported to spawn");
				})
				.register();
		new CommandAPICommand("rtp") //TODO make async
				.executesPlayer((sender, args) ->
				{
					Location center = new Location(sender.getWorld(), 80.50, 65.00, -63.50, 0.00F, 0.00F);
					Location testLocation = center.clone();
					int attempt = 0;
					do
					{
						attempt++;
						if (attempt > 15)
						{
							throw CommandAPI.failWithString("Unable to find a safe location to teleport to");
						}
						testLocation.setX(center.getX() + ((Math.random() < 0.5 ? -1 : 1) * (Math.round(Math.random() * 5000))));
						testLocation.setZ(center.getZ() + ((Math.random() < 0.5 ? -1 : 1) * (Math.round(Math.random() * 5000))));
						testLocation.setY(center.getWorld().getHighestBlockYAt(center));
					}
					while (!testLocation.getBlock().isLiquid() || testLocation.getWorld().getBlockAt(testLocation.getBlockX(), testLocation.getBlockY() + 1, testLocation.getBlockZ()).getType() != Material.AIR);
					testLocation.getChunk().load();
					Bukkit.getScheduler().runTaskLater(Main.getInstance(), () ->
					{
						sender.teleport(testLocation);
						Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> sender.sendMessage("Successfully teleported to a random block around spawn"), 10);
					}, 20);
				})
				.register();










































		new CommandAPICommand("serverinfo")
				.executes((sender, args) ->
				{
					sender.sendMessage("This is a modded SMP");
					sender.sendMessage("that I use to test plugins");
					sender.sendMessage("and Minecraft mechanics.");
					sender.sendMessage("");
					sender.sendMessage(Component.text("(see /customcommands)").color(DefaultTextColor.DARK_GRAY));
					sender.sendMessage("The nearby crater represents the range");
					sender.sendMessage("you can detect tile entities through");
					sender.sendMessage("the F3 pie chart with 2 render distance.");
					sender.sendMessage("");
					sender.sendMessage("This server does have some rules though,");
					sender.sendMessage(Component.text("(see /rules)").color(DefaultTextColor.DARK_GRAY));
					sender.sendMessage("besides that though, you");
					sender.sendMessage("can do whatever you want here :D");
				})
				.register();
		new CommandAPICommand("customcommands")
				.executesPlayer((sender, args) ->
				{
					openCustomCommandsGUI(sender);
					sender.sendMessage("Non-command additions: ");
					sender.sendMessage("- Players sit on Thrown Ender Pearls");
					sender.sendMessage("- Snowballs deal knockback to entities");
					sender.sendMessage("- Colors are evaluated in chat (use &<color code type> for a color, and \\& for \"&\")");
					sender.sendMessage("- Bad commands against the owner are automatically blocked");
					sender.sendMessage("- Ender Pearls don't damage players when they land");
					sender.sendMessage("- The Ender Pearl cooldown is now 1 tick");
					sender.sendMessage("- You can select your origin");
				})
				.register();
		new CommandAPICommand("reclaim")
				.executesPlayer((sender, args) ->
				{
					LifeStealTempItems playerTempItems = LifeStealTempItems.getTempItemsByPlayer(sender);
					if (playerTempItems == null)
					{
						throw CommandAPI.failWithString("You do not have any lost items");
					}
					else if (!SMPHandler.reclaimablePlayers.contains(sender))
					{
						throw CommandAPI.failWithString("You are not allowed to use this command yet");
					}
					else if (!playerTempItems.hasEnoughSpace())
					{
						throw CommandAPI.failWithString("You do not have enough space to reclaim your items");
					}
					else
					{
						int itemCount = playerTempItems.getLostItems().length;
						int remainingItems = playerTempItems.reclaim();
						if (remainingItems == 0)
						{
							sender.sendMessage("Successfully reclaimed your " + itemCount + " item" + (itemCount == 1 ? "" : "s"));
							SMPHandler.reclaimablePlayers.remove(sender);
						}
						else
						{
							sender.sendMessage
							(
									Component.text("Successfully reclaimed").appendSpace()
												.append(Component.text((itemCount - remainingItems))).appendSpace()
												.append(Component.text("item"))
												.append(Component.text(itemCount == 1 ? "" : "s"))
												.append(Component.text(";")).appendNewline()
											.append(Component.text("To reclaim the remaining")).appendSpace()
												.append(Component.text(remainingItems)).appendSpace()
												.append(Component.text(remainingItems == 1 ? "" : "s")).appendSpace()
												.append(Component.text(",")).appendNewline()
											.append(Component.text("Clear more inventory space and")).appendNewline()
											.append(Component.text("run /reclaim again."))
							);
						}

					}
				})
				.register();
		new CommandAPICommand("lifesteal")
				.withAliases("ls")
				.withSubcommand(new CommandAPICommand("withdraw")
						.withArguments(new IntegerArgument("hearts", 1))
						.executesPlayer((sender, args) ->
						{
							int hearts = (int) args.get("hearts");
							double maxHealth = sender.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
							if ((hearts * 2) >= maxHealth)
							{
								throw CommandAPI.failWithString("You cannot withdraw more hearts than you have");
							}
							else if (hearts == maxHealth)
							{
								throw CommandAPI.failWithString("You cannot withdraw all of your hearts");
							}
							else if ((sender.getInventory().firstEmpty() == -1 && CustomItem.hasCustomItem(sender.getInventory(), HeartItem.class) && sender.getInventory().getItem(sender.getInventory().first(CustomItem.getItem(HeartItem.class).getItemStack())).getAmount() + hearts > 127))
							{
								throw CommandAPI.failWithString("You don't have enough free space for that!");
							}
							sender.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHealth - (hearts * 2));
							if (LifeStealData.hasData(sender))
							{
								LifeStealData.getDataByPlayer(sender).setHearts(maxHealth - (hearts * 2));
							}
							else
							{
								new LifeStealData(sender, maxHealth - (hearts * 2));
							}
							if (CustomItem.hasCustomItem(sender.getInventory(), HeartItem.class))
							{
								ItemStack firstHeart = sender.getInventory().getItem(sender.getInventory().first(CustomItem.getItem(HeartItem.class).getItemStack()));
								firstHeart.setAmount(firstHeart.getAmount() + hearts);
							}
							else
							{
								ItemStack heartsItemStack = CustomItem.getItem(HeartItem.class).getItemStack().clone();
								heartsItemStack.setAmount(hearts);
								sender.getInventory().setItem(sender.getInventory().firstEmpty(), heartsItemStack);
							}
							sender.sendMessage("Successfully withdrew " + hearts + " heart" + (hearts == 1 ? "" : "s"));
						}))
				.withSubcommand(new CommandAPICommand("give")
						.withPermission(CommandPermission.OP)
						.withPermission("smputilities.command.lifesteal.give")
						.withArguments(new EntitySelectorArgument.OnePlayer("target"))
						.withArguments(new IntegerArgument("hearts", 1, 127))
						.executes((sender, args) ->
						{
							Player target = (Player) args.get("target");
							int hearts = (int) args.get("hearts");
							if ((target.getInventory().firstEmpty() == -1 && CustomItem.hasCustomItem(target.getInventory(), HeartItem.class) && target.getInventory().getItem(target.getInventory().first(CustomItem.getItem(HeartItem.class).getItemStack())).getAmount() + hearts > 127))
							{
								throw CommandAPI.failWithString(sender == target ? "You don't" : (target.getName() + " doesn't") + " have enough free space for that!");
							}
							if (CustomItem.hasCustomItem(target.getInventory(), HeartItem.class))
							{
								ItemStack firstHeart = target.getInventory().getItem(target.getInventory().first(CustomItem.getItem(HeartItem.class).getItemStack()));
								firstHeart.setAmount(firstHeart.getAmount() + hearts);
							}
							else
							{
								ItemStack heartsItemStack = CustomItem.getItem(HeartItem.class).getItemStack().clone();
								heartsItemStack.setAmount(hearts);
								target.getInventory().setItem(target.getInventory().firstEmpty(), heartsItemStack);
							}
							sender.sendMessage("Successfully gave " + (sender == target ? "you" : target.getName()) + " " + hearts + " heart" + (hearts == 1 ? "" : "s"));
						}))
				.register();
		new CommandAPICommand("ip")
				.executes((sender, args) ->
				{
					sender.sendMessage("The Minehut IP of this server is " + IP);
				})
				.register();
		new CommandAPICommand("dupe")
				.executesPlayer((sender, args) ->
				{
					ItemStack dupedItem = dupeItem(sender);
					if (dupedItem == null && (SMPHandler.isPlayerNotTrusted(sender) || !sender.hasPermission("smputilities.command.dupe.bypass")))
					{
						throw CommandAPI.failWithString("You cannot dupe that item");
					}
					else if (dupedItem == null && (!SMPHandler.isPlayerNotTrusted(sender) || sender.hasPermission("smputilities.command.dupe.bypass")))
					{
						dupedItem = dupeItem(sender, true);
					}
					ItemMeta meta = dupedItem.getItemMeta();
					if (meta == null)
					{
						meta = new ItemStack(dupedItem.getType()).getItemMeta();
					}
					Component displayNameComponent = meta.displayName();
					if (displayNameComponent == null || PlainTextComponentSerializer.plainText().serialize(displayNameComponent).isEmpty())
					{
						displayNameComponent = Component.text(Utility.formatText(dupedItem.getType().name()));
					}
					sender.sendMessage(Component.text("Successfully duped your \"").append(displayNameComponent).append(Component.text("\"")));
				})
				.register();
		new CommandAPICommand("dupe")
				.withPermission("smputilities.command.dupe.others")
				.withArguments(new EntitySelectorArgument.OnePlayer("target"))
				.executes((sender, args) ->
				{
					Player target = (Player) args.get("target");
					ItemStack dupedItem = dupeItem(target);
					if (dupedItem == null && (SMPHandler.isPlayerNotTrusted(sender) || !sender.hasPermission("smputilities.command.dupe.bypass")))
					{
						throw CommandAPI.failWithString("You cannot dupe that item");
					}
					else if (dupedItem == null && (!SMPHandler.isPlayerNotTrusted(sender) || sender.hasPermission("smputilities.command.dupe.bypass")))
					{
						dupedItem = dupeItem(target, true);
					}
					ItemMeta meta = dupedItem.getItemMeta();
					if (meta == null)
					{
						meta = new ItemStack(dupedItem.getType()).getItemMeta();
					}
					Component displayNameComponent = meta.displayName();
					if (displayNameComponent == null || PlainTextComponentSerializer.plainText().serialize(displayNameComponent).isEmpty())
					{
						displayNameComponent = Component.text(Utility.formatText(dupedItem.getType().name()));
					}
					if (!target.equals(sender))
					{
						target.sendMessage("Your " + displayNameComponent + " was duplicated by " + sender.getName());
					}
					sender.sendMessage("Successfully duped " + (target.equals(sender) ? "your" : target.getName() + "'s") + " \"" + displayNameComponent + "\"");
				})
				.register();
		new CommandAPICommand("request")
				.withSubcommand(new CommandAPICommand("clear")
						.withPermission(CommandPermission.OP)
						.withPermission("smputilities.request.clear")
						.executes((sender, args) ->
						{
							if (activeRequest == null)
							{
								throw CommandAPI.failWithString("There already isn't a request active");
							}
							restartTimer = -1;
							activeRequest = null;
							sender.sendMessage("Successfully cleared the active request");
						}))
				.withArguments(new StringArgument("requestType"))
				.withArguments(new GreedyStringArgument("requestArguments"))
				.executesPlayer((sender, args) ->
				{
					long requestTime = System.currentTimeMillis();
					String stringRequestType = (String) args.get("requestType");
					RequestType requestType;
					try
					{
						requestType = RequestType.valueOf(stringRequestType.toUpperCase());
					}
					catch (IllegalArgumentException e)
					{
						throw CommandAPI.failWithString(stringRequestType + " is not a valid request type!\nValid options:");
					}
					String requestArguments = (String) args.get("requestArguments");
					if (activeRequest != null)
					{
						throw CommandAPIBukkit.failWithAdventureComponent
						(
								Component.text("There is already a request active").color(DefaultTextColor.RED).appendNewline()
								.append(Component.text("Please wait for it to expire").color(DefaultTextColor.RED)).appendNewline()
								.append(Component.text("or ask for it to be cleared").color(DefaultTextColor.RED))
						);
					}
					else if (Bukkit.getOnlinePlayers().size() < 4)
					{
						throw CommandAPI.failWithString("This command requires at least 3 other online players");
					}
					switch (requestType)
					{
						case CHANGE_TIME ->
						{
							try
							{
								long time = Long.parseLong(requestArguments);
								if (time < 0)
								{
									throw CommandAPI.failWithString("Time cannot be negative");
								}
							}
							catch (NumberFormatException e)
							{
								throw CommandAPI.failWithString(requestArguments + " is not a valid number");
							}
						}
						case GIVE_ITEM ->
						{
							ItemStack itemStack = Utility.stringAsItemStack(requestArguments);
							if (itemStack == null)
							{
								throw CommandAPI.failWithString(requestArguments + " is not a valid material or count");
							}
						}
						case GIVE_EFFECT ->
						{
							PotionEffect potionEffect = Utility.stringAsPotion(requestArguments);
							if (potionEffect == null)
							{
								throw CommandAPIBukkit.failWithAdventureComponent
								(
										Component.text(requestArguments)
												.append(Component.text(" is not a valid potion effect;")).appendNewline()
												.append(Component.text("please format effect in the form of")).appendNewline()
												.append(Component.text("potion type, duration, amplifier")).color(DefaultTextColor.RED)
								);
							}
						}
						case TELEPORT ->
						{
							Location toLocation = Utility.stringAsLocation(sender.getWorld(), requestArguments);
							if (toLocation == null)
							{
								throw CommandAPI.failWithString(requestArguments + " is not a valid location");
							}
							else if (toLocation.getWorld().getBlockAt(toLocation).getType() != Material.AIR)
							{
								throw CommandAPI.failWithString("That location would teleport you into the ground");
							}
						}
						case GRAVITY_CHANGE ->
						{
							try
							{
								GravityType gravityType = GravityType.valueOf(requestArguments.toUpperCase());
							}
							catch (IllegalArgumentException e)
							{
								throw CommandAPI.failWithString(requestArguments + " is not a valid gravity type");
							}
						}
						case SERVER_RESTART ->
						{
							if (restartTimer != -1)
							{
								throw CommandAPI.failWithString("There is already a server restart pending");
							}
							boolean ownerOnline = false;
							for (Player player : Bukkit.getOnlinePlayers())
							{
								if (isOwner(player))
								{
									ownerOnline = true;
								}
							}
							if (!ownerOnline)
							{
								sender.sendMessage
								(
												Component.text("Warning: The owner is not currently online.").color(DefaultTextColor.GOLD).appendNewline()
										.append(Component.text("If it is approved, you will have to").color(DefaultTextColor.GOLD)).appendNewline()
										.append(Component.text("start the server manually using").color(DefaultTextColor.GOLD)).appendNewline()
										.append(Component.text("/join").appendSpace().append(Component.text(IP)).appendSpace().color(DefaultTextColor.WHITE))
												.append(Component.text("in the Minehut lobby.").color(DefaultTextColor.GOLD))
								);
							}
						}
						case CANCEL_RESTART ->
						{
							if (restartTimer == -1)
							{
								throw CommandAPI.failWithString("There isn't an active server restart pending");
							}
						}
						case CUSTOM ->
						{
							boolean ownerOnline = false;
							for (Player player : Bukkit.getOnlinePlayers())
							{
								if (isOwner(player))
								{
									ownerOnline = true;
								}
							}
							if (!ownerOnline)
							{
								throw CommandAPI.failWithString("Custom requests require the owner to be online");
							}
						}
					}
					activeRequest = new Request(sender, requestType, requestArguments, requestTime);
					for (Player player : Bukkit.getOnlinePlayers())
					{
						if (player != sender)
						{
							player.sendMessage
							(
										Component.text(sender.getName() + " has requested a " + Utility.formatText(requestType.name()) + " with data " + requestArguments).appendNewline()
										.append(Component.text("Click ")).append(Component.text("here").color(DefaultTextColor.GREEN).clickEvent(ClickEvent.callback(this::onVote))).append(Component.text(" if you support this request"))
							);
						}
					}
					sender.sendMessage("Successfully created a new " + Utility.formatText(requestType.name()) + " request");

				})
				.register();
		new CommandAPICommand("claim")
				.withArguments(new LocationArgument("pos1", LocationType.BLOCK_POSITION))
				.withArguments(new LocationArgument("pos2", LocationType.BLOCK_POSITION))
				.executesPlayer((sender, args) -> 
				{
					Location pos1 = (Location) args.get("pos1");
					Location pos2 = (Location) args.get("pos2");
					Claim newClaim = new Claim(sender, pos1, pos2);
					for (Claim claim : Claim.getClaims())
					{
						if (claim.areaIntersectsClaim(newClaim))
						{
							if (claim.isClaimOwner(sender))
							{
								throw CommandAPI.failWithString("You have already claimed that area!");
							}
							else
							{
								throw CommandAPI.failWithString(claim.getClaimOwner().getName() + " has already claimed that area!");
							}
						}
					}
					Claim.addClaim(newClaim);
					sender.sendMessage("Successfully claimed the area from " + Utility.locationAsString(pos1, true, false) + " to " + Utility.locationAsString(pos2, true, false));
				})
				.register();
		new CommandAPICommand("unclaim")
				.withSubcommand(new CommandAPICommand("all")
						.executesPlayer((sender, args) ->
						{
							ArrayList<Claim> claims = new ArrayList<>();
							for (Claim claim : Claim.getClaims())
							{
								if (!claim.isClaimOwner(sender))
								{
									claims.add(claim);
								}
							}
							if (claims.size() == Claim.getClaimsCount())
							{
								throw CommandAPI.failWithString("You do not have any claims");
							}
							else
							{
								sender.sendMessage("Successfully cleared all of your claims");
							}
							Claim.removeClaimsByPlayer(sender);
						}))
				.withArguments(new LocationArgument("pos1", LocationType.BLOCK_POSITION))
				.withArguments(new LocationArgument("pos2", LocationType.BLOCK_POSITION))
				.executesPlayer((sender, args) ->
				{
					Location pos1 = (Location) args.get("pos1");
					Location pos2 = (Location) args.get("pos2");
					Claim newClaim = new Claim(sender, pos1, pos2);
					ArrayList<Claim> claims = new ArrayList<>();
					for (Claim claim : Claim.getClaims())
					{
						if (!claim.equals(newClaim))
						{
							claims.add(claim);
						}
					}
					if (claims.size() == Claim.getClaimsCount())
					{
						throw CommandAPI.failWithString("You don't have a claim on that area!");
					}
					Claim.removeClaimsByPlayer(sender);
					sender.sendMessage("Successfully unclaimed the area from " + Utility.locationAsString(pos1, true, false) + " to " + Utility.locationAsString(pos2, true, false));
				})
				.register();
		new CommandAPICommand("serverrules")
				.executesPlayer((sender, args) ->
				{
					openRulesGUI(sender);
				})
				.register();
		new CommandAPICommand("exchange")
				.withSubcommand(new CommandAPICommand("confirm")
						.executesPlayer((sender, args) ->
						{
							Pair<Pair<Material, Integer>, Pair<Material, Integer>> lastTrade = activeTrades.get(sender);
							if (lastTrade == null)
							{
								throw CommandAPI.failWithString("You have not made a recent trade to confirm");
							}
							Pair<Material, Integer> cost = lastTrade.getLeft();
							Pair<Material, Integer> want = lastTrade.getRight();
							ArrayList<Material> playerMaterials = new ArrayList<>();
							for (ItemStack itemStack : sender.getInventory())
							{
								if (itemStack != null && !playerMaterials.contains(itemStack.getType()))
								{
									playerMaterials.add(itemStack.getType());
								}
							}
							if (!playerMaterials.contains(cost.getLeft()))
							{
								throw CommandAPI.failWithString("You don't have any " + Utility.formatText(cost.getLeft().name()) + " in your inventory!");
							}
							int totalCount = 0;
							HashMap<Material, Integer> playerMaterialCount = new HashMap<>();
							for (ItemStack itemStack : sender.getInventory())
							{
								if (itemStack != null && itemStack.getType() == cost.getLeft())
								{
									if (!playerMaterialCount.containsKey(cost.getLeft()))
									{
										playerMaterialCount.put(cost.getLeft(), itemStack.getAmount());
									}
									else
									{
										playerMaterialCount.put(cost.getLeft(), playerMaterialCount.get(cost.getLeft()) + itemStack.getAmount());
									}
									totalCount += itemStack.getAmount();
								}
							}
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							
							if (cost.getRight() > totalCount)
							{
								throw CommandAPI.failWithString("You need " + (cost.getRight() - totalCount) + " more " + Utility.formatText(cost.getLeft().name()) + " to fill that area");
							}
							else if (sender.getInventory().firstEmpty() == -1)
							{
								throw CommandAPI.failWithString("You do not have enough free space in your inventory");
							}
							HashMap<Material, Integer> costAmount = new HashMap<>();
							costAmount.put(cost.getLeft(), cost.getRight());
							ArrayList<Material> materials = new ArrayList<>();
							materials.add(cost.getLeft());
							removeResources(sender, materials, costAmount);
							sender.getInventory().setItem(sender.getInventory().firstEmpty(), new ItemStack(want.getLeft(), want.getRight()));
							sender.sendMessage("Successfully completed trade");
							activeTrades.remove(sender, lastTrade);
						})
				)
				.withArguments(new StringArgument("toMaterial"))
				.withArguments(new IntegerArgument("amount", 1, 64))
				.executesPlayer((sender, args) ->
				{
					String toMaterialString = (String) args.get("toMaterial");
					int amount = (int) args.get("amount");
					Material to = Material.matchMaterial(toMaterialString.toUpperCase());
					if (to == null)
					{
						throw CommandAPI.failWithString(toMaterialString + " is not a valid material");
					}
					Pair<Material, Integer> cost = getMaterialIntegerPair(amount, to);
					sender.sendMessage(amount + " " + Utility.formatText(to.name()) + " will cost " + cost.getRight() + " " + Utility.formatText(cost.getLeft().name()));
					sender.sendMessage("If you want to trade, please run /exchange confirm");
					activeTrades.put(sender, new Pair<>(new Pair<>(cost.getLeft(), cost.getRight()), new Pair<>(to, amount)));
				})
				.register();
		new CommandAPICommand("suggest")
				.withArguments(new GreedyStringArgument("suggestion"))
				.executesPlayer((sender, args) ->
				{
					String message = (String) args.get("suggestion");
					boolean ownerOnline = false;
					for (Player player : Bukkit.getOnlinePlayers())
					{
						if (isOwner(player))
						{
							ownerOnline = true;
							player.sendMessage(sender.getName() + " suggests: \"" + message + "\"");
						}
					}
					if (!ownerOnline)
					{
						try(FileWriter fileWriter = new FileWriter(suggestionsFile))
						{
							fileWriter.append("\n");
							fileWriter.append(sender.getUniqueId().toString());
							fileWriter.append(": ");
							fileWriter.append(message);
						}
						catch (IOException e)
						{
							Bukkit.getLogger().severe(e.getMessage());
						}
						sender.sendMessage("The owner is not currently online, \nbut when they next join, they\nwill be notified about your suggestion");
					}
					else
					{
						sender.sendMessage("Successfully suggested \"" + message + "\"");
					}
				})
				.register();
		new CommandAPICommand("report")
				.withArguments(new PlayerArgument("target"))
				.withArguments(new GreedyStringArgument("reason"))
				.executesPlayer((sender, args) ->
				{
					Player target = (Player) args.get("target");
					String message = (String) args.get("reason");
					long reportTime = System.currentTimeMillis();
					if (sender == target)
					{
						throw CommandAPI.failWithString("You cannot report yourself!");
					}
					else if (isOwner(target))
					{
						throw CommandAPI.failWithString("You cannot report the owner!");
					}
					else if (!target.isOnline())
					{
						throw CommandAPIBukkit.failWithAdventureComponent
						(
								Component.text("To report an offline player, please /mail or /msg the owner").appendNewline()
										.append(Component.text("(CreeperPookie or .CreeperPookie) with information about")).appendNewline()
										.append(Component.text("what happened with any proof (if necessary)")).color(DefaultTextColor.RED)
						);
					}
					else if (reportInfo.containsKey(sender) && reportInfo.get(sender).getLeft() == target && (System.currentTimeMillis() - reportInfo.get(sender).getRight()) < 60 * 5 * 1000)
					{
						throw CommandAPI.failWithString("You already reported that player recently!");
					}
					boolean ownerOnline = false;
					for (Player player : Bukkit.getOnlinePlayers())
					{
						if (isOwner(player))
						{
							ownerOnline = true;
							player.sendMessage(sender.getName() + " reported " + target.getName() + " for: \"" + message + "\"");
						}
					}
					if (!ownerOnline)
					{
						try(FileWriter fileWriter = new FileWriter(offlineReportsFile))
						{
							fileWriter.append("\n");
							fileWriter.append(sender.getUniqueId().toString());
							fileWriter.append(": ");
							fileWriter.append(message);
						}
						catch (IOException e)
						{
							Bukkit.getLogger().severe(e.getMessage());
						}
						sender.sendMessage("The owner is not currently online, \nbut when the owner next joins, they\nwill be notified about your report");
					}
					else
					{
						sender.sendMessage("Successfully reported " + target.getName());
						reportInfo.put(sender, new Pair<>(target, reportTime));
					}
				})
				.register();
		new CommandAPICommand("fillarea")
				.withArguments(new LocationArgument("pos1", LocationType.BLOCK_POSITION))
				.withArguments(new LocationArgument("pos2", LocationType.BLOCK_POSITION))
				.withArguments(new GreedyStringArgument("materials"))
				.executesPlayer((sender, args) ->
				{
					Location pos1 = (Location) args.get("pos1");
					Location pos2 = (Location) args.get("pos2");
					int totalSize = getTotalSize(pos1, pos2);
					String materialsString = (String) args.get("materials");
					ArrayList<Material> materials = new ArrayList<>();
					for (String materialString : materialsString.split(" "))
					{
						Material material = Material.getMaterial(materialString.toUpperCase());
						if (material == null || material == Material.AIR || !material.isBlock() || isMaterialBlacklisted(material))
						{
							throw CommandAPI.failWithString(materialString + " is not a valid block material");
						}
						materials.add(material);
					}
					ArrayList<Material> playerMaterials = new ArrayList<>();
					for (ItemStack itemStack : sender.getInventory())
					{
						if (itemStack != null && !playerMaterials.contains(itemStack.getType()))
						{
							playerMaterials.add(itemStack.getType());
						}
					}
					if (!playerMaterials.containsAll(materials))
					{
						throw CommandAPI.failWithString("You don't have all of those material types!");
					}
					int totalCount = 0;
					HashMap<Material, Integer> playerMaterialCount = new HashMap<>();
					for (int materialIndex = 0; materialIndex < materials.size(); materialIndex++)
					{
						for (ItemStack itemStack : sender.getInventory())
						{
							if (itemStack != null && itemStack.getType() == materials.get(materialIndex))
							{
								if (!playerMaterialCount.containsKey(materials.get(materialIndex)))
								{
									playerMaterialCount.put(materials.get(materialIndex), itemStack.getAmount());
								}
								else
								{
									playerMaterialCount.put(materials.get(materialIndex), playerMaterialCount.get(materials.get(materialIndex)) + itemStack.getAmount());
								}
								if (materials.contains(itemStack.getType()))
								{
									totalCount += itemStack.getAmount();
								}
							}
						}
					}
					HashMap<Material, Integer> totalMaterialCount = new HashMap<>();
					if (totalSize > totalCount)
					{
						throw CommandAPI.failWithString("You need " + (totalSize - totalCount) + " more materials to fill that area");
					}
					else
					{
						int blocksRemoved = 0;
						int count = 0;
						int materialIndex = 0;
						outer:
						for (int x = pos1.getBlockX(); (pos2.getBlockX() < pos1.getBlockX() ? x >= pos2.getBlockX() : x <= pos2.getBlockX()); x += (pos2.getBlockX() < pos1.getBlockX() ? -1 : 1))
						{
							for (int y = pos1.getBlockY(); (pos2.getBlockY() < pos1.getBlockY() ? y >= pos2.getBlockY() : y <= pos2.getBlockY()); y += (pos2.getBlockY() < pos1.getBlockY() ? -1 : 1))
							{
								for (int z = pos1.getBlockZ(); (pos2.getBlockZ() < pos1.getBlockZ() ? z >= pos2.getBlockZ() : z <= pos2.getBlockZ()); z += (pos2.getBlockZ() < pos1.getBlockZ() ? -1 : 1))
								{
									if (blocksRemoved > totalSize)
									{
										break outer;
									}
									if (count > playerMaterialCount.get(materials.get(materialIndex)))
									{
										materialIndex++;
										count = 0;
									}
									if (!totalMaterialCount.containsKey(materials.get(materialIndex)))
									{
										totalMaterialCount.put(materials.get(materialIndex), 1);
									}
									else
									{
										totalMaterialCount.put(materials.get(materialIndex), totalMaterialCount.get(materials.get(materialIndex)) + 1);
									}
									if (pos1.getWorld().getBlockAt(x, y, z).getType() != Material.AIR && pos1.getWorld().getBlockAt(x, y, z).getType() != materials.get(materialIndex))
									{
										throw CommandAPI.failWithString("You cannot replace blocks!");
									}
									pos1.getWorld().getBlockAt(x, y, z).setType(materials.get(materialIndex));
									count++;
									blocksRemoved++;
								}
							}
						}
						removeResources(sender, materials, totalMaterialCount);
						sender.sendMessage("Successfully filled " + blocksRemoved + " blocks");
					}
				})
				.register();
		Bukkit.getLogger().info("[SMPUtilities] Enabled SMPUtilities");
	}

	@Override
	public void onDisable()
	{
		saveConfigFiles();
	}

	@NotNull
	private static Pair<Material, Integer> getMaterialIntegerPair(int amount, Material to)
	{
		Pair<Material, Integer> cost = new Pair<>(Material.IRON_INGOT, amount * 4);
		switch (to)
		{
			case GUNPOWDER ->
			{
				cost.setLeft(Material.ROTTEN_FLESH);
				cost.setRight(amount * 8);
			}
			case IRON_INGOT ->
			{
				cost.setLeft(Material.LEATHER);
				cost.setRight(amount * 4);
			}
			case IRON_BLOCK ->
			{
				cost.setLeft(Material.LEATHER);
				cost.setRight(amount * 4 * 8);
			}
			case DIAMOND ->
			{
				cost.setLeft(Material.IRON_INGOT);
				cost.setRight(amount * 12);
			}
			case DIAMOND_BLOCK ->
			{
				cost.setLeft(Material.IRON_INGOT);
				cost.setRight(amount * 12 * 8);
			}
			case NETHERITE_INGOT ->
			{
				cost.setLeft(Material.DIAMOND);
				cost.setRight(amount * 12);
			}
			case NETHERITE_BLOCK ->
			{
				cost.setLeft(Material.DIAMOND);
				cost.setRight(amount * 12 * 8);
			}
		}
		return cost;
	}

	private static int getTotalSize(Location pos1, Location pos2)
	{
		int xCount = 0;
		int yCount = 0;
		int zCount = 0;
		if (pos2.getBlockX() < pos1.getBlockX())
		{
			for (int x = pos1.getBlockX(); x >= pos2.getBlockX(); x--)
			{
				xCount++;
			}
		}
		else if (pos1.getBlockX() == pos2.getBlockX())
		{
			xCount = 1;
		}
		else if (pos2.getBlockX() > pos1.getBlockX())
		{
			for (int x = pos1.getBlockX(); x <= pos2.getBlockX(); x++)
			{
				xCount++;
			}
		}
		if (pos2.getBlockY() < pos1.getBlockY())
		{
			for (int y = pos1.getBlockY(); y >= pos2.getBlockY(); y--)
			{
				yCount++;
			}
		}
		else if (pos1.getBlockY() == pos2.getBlockY())
		{
			yCount = 1;
		}
		else if (pos2.getBlockY() > pos1.getBlockY())
		{
			for (int y = pos1.getBlockY(); y <= pos2.getBlockY(); y++)
			{
				yCount++;
			}
		}
		if (pos2.getBlockZ() < pos1.getBlockZ())
		{
			for (int z = pos1.getBlockZ(); z >= pos2.getBlockZ(); z--)
			{
				zCount++;
			}
		}
		else if (pos1.getBlockZ() == pos2.getBlockZ())
		{
			zCount = 1;
		}
		else if (pos2.getBlockZ() > pos1.getBlockZ())
		{
			for (int z = pos1.getBlockZ(); z <= pos2.getBlockZ(); z++)
			{
				zCount++;
			}
		}
		return xCount * yCount * zCount;
	}

	private void openRulesGUI(Player player)
	{
		Inventory inventory = Bukkit.createInventory(null, (int) Math.ceil(rules.size() / 9.0) * 9, Component.text("Rules").color(DefaultTextColor.LIGHT_PURPLE));
		for (int i = 0; i < rules.size(); i++)
		{
			inventory.setItem(i, rules.get(i));
		}
		player.openInventory(inventory);
		if (!SMPHandler.playersInRules.contains(player))
		{
			SMPHandler.playersInRules.add(player);
		}
	}

	private void openCustomCommandsGUI(Player player)
	{
		Inventory inventory = Bukkit.createInventory(null, (int) Math.ceil(customCommands.size() / 9.0) * 9, Component.text("Custom Commands").color(DefaultTextColor.AQUA));
		for (int i = 0; i < customCommands.size(); i++)
		{
			inventory.setItem(i, customCommands.get(i));
		}
		player.openInventory(inventory);
		if (!SMPHandler.playersInCustomCommands.contains(player))
		{
			SMPHandler.playersInCustomCommands.add(player);
		}
	}

	private void onVote(Audience voter)
	{
		if (activeRequest == null)
		{
			voter.sendMessage
			(
					Component.text("You cannot vote when there").appendNewline()
							.append(Component.text(" is no active request!")).color(DefaultTextColor.RED)
			);
			return;
		}
		int votes = activeRequest.addVote();
		boolean ownerOnline = false;
		for (Player player : Bukkit.getOnlinePlayers())
		{
			if (Main.isOwner(player))
			{
				ownerOnline = true;
				break;
			}
		}
		if ((activeRequest.getRequestType() == RequestType.CUSTOM && ownerOnline && votes == Bukkit.getOnlinePlayers().size()) || (activeRequest.getRequestType() != RequestType.CUSTOM && votes == Bukkit.getOnlinePlayers().size() - 1))
		{
			Bukkit.getServer().broadcast
			(
					Component.text(activeRequest.getPlayer().getName())
							.append(Component.text("'s")).appendSpace()
							.append(Component.text("request was approved!")).color(DefaultTextColor.GREEN)
			);
			activeRequest.approve();
		}
	}







































































	@EventHandler
	public void serverTickEndEvent(ServerTickEndEvent event)
	{
		if (saveConfigValues)
		{
			saveConfigFiles();
			saveConfigValues = false;
		}
		restartTimer--;
		if (restartTimer == 10 * 20)
		{
			Bukkit.getServer().broadcast(Component.text("Restarting in 10 seconds...").color(DefaultTextColor.GOLD));
		}
		else if (restartTimer == 5 * 20)
		{
			Bukkit.getServer().broadcast(Component.text("Restarting in 5 seconds...").color(DefaultTextColor.GOLD));
		}
		else if (restartTimer == 4 * 20)
		{
			Bukkit.getServer().broadcast(Component.text("Restarting in 4 seconds...").color(DefaultTextColor.GOLD));
		}
		else if (restartTimer == 3 * 20)
		{
			Bukkit.getServer().broadcast(Component.text("Restarting in 3 seconds...").color(DefaultTextColor.GOLD));
		}
		else if (restartTimer == 2 * 20)
		{
			Bukkit.getServer().broadcast(Component.text("Restarting in 2 seconds...").color(DefaultTextColor.GOLD));
		}
		else if (restartTimer == 1 * 20) // 1 * to remain consistent
		{
			Bukkit.getServer().broadcast(Component.text("Restarting in 1 second...").color(DefaultTextColor.GOLD));
		}
		else if (restartTimer == 0)
		{
			Bukkit.getServer().broadcast(Component.text("Restarting server...").color(DefaultTextColor.GOLD));
			for (World world : Bukkit.getWorlds())
			{
				world.save();
			}
			Bukkit.getServer().savePlayers();
			Bukkit.getServer().shutdown();
		}
	}

	public static Main getInstance()
	{
		return instance;
	}

	public static boolean isOwner(CommandSender sender)
	{
		return sender instanceof OfflinePlayer && (sender.getName().equals("CreeperPookie") || sender.getName().equals(".CreeperPookie"));
	}

	private void registerEventListeners(Listener... listeners)
	{
		for (Listener listener : listeners)
		{
			getInstance().getServer().getPluginManager().registerEvents(listener, getInstance());
		}
	}

	private boolean isBadCommand(String command)
	{
		if (command.startsWith("/"))
		{
			command = command.substring(1);
		}
		String[] unsafeCommands = new String[]
		{
				"deop",
				"kill",
				"ekill",
				"kick",
				"ekick",
				"ban",
				"eban",
				"ban-ip",
				"eban-ip",
				"banip",
				"ebanip",
				"tempban",
				"tempbanip",
				"etempban",
				"etempbanip"
		};
		String[] blockedCommands =
		{
				"kickall",
				"ekickall",
				"killall",
				"ekillall",
				"spawnmob",
				"espawnmob",
				"sudo",
				"esudo"
		};
		String[] splitCommand = command.split(" ");
		if (splitCommand[0].contains(":"))
		{
			splitCommand[0] = splitCommand[0].substring(splitCommand[0].indexOf(":") + 1);
		}
		return Utility.arrayContains(blockedCommands, splitCommand[0]) || (splitCommand.length > 1 && Utility.arrayContains(unsafeCommands, splitCommand[0]) && (splitCommand[1].contains("CreeperPookie") || splitCommand[1].contains("@e") || splitCommand[1].contains("@a") || splitCommand[1].contains("@r") || splitCommand[1].contains("@p")));
	}

	private void removeResources(Player sender, ArrayList<Material> materials, HashMap<Material, Integer> materialCount)
	{
		HashMap<Material, Integer> playerMaterialCount = (HashMap<Material, Integer>) materialCount.clone();
		for (Material material : materials)
		{
			try
			{
				while (playerMaterialCount.get(material) > 0)
				{
					// DEBUG Bukkit.broadcast(Component.text(Utility.formatText(material.name())).append(Component.text(":")).append(Component.text(playerMaterialCount.get(material))));
					int index = sender.getInventory().first(material);
					ItemStack itemStack = sender.getInventory().getItem(index).clone();
					Bukkit.broadcast(Component.text(itemStack.toString()));
					int remainingMaterials = playerMaterialCount.get(material) - itemStack.getAmount();
					if (remainingMaterials <= 0)
					{
						itemStack.setAmount(-remainingMaterials);
						sender.getInventory().setItem(index, itemStack);
						break;
					}
					else
					{
						itemStack.setType(Material.AIR);
						playerMaterialCount.put(material, remainingMaterials);
					}
					// DEBUG Bukkit.broadcast(Component.text(itemStack.toString()));
					sender.getInventory().setItem(index, itemStack);
				}
			}
			catch (IllegalArgumentException e)
			{
				return;
			}
		}
	}

	private void wipePlayer(Player player)
	{
		player.getOpenInventory().close();
		player.getInventory().clear();
		player.getEnderChest().clear();
		for (PotionEffect potionEffect : player.getActivePotionEffects())
		{
			player.removePotionEffect(potionEffect.getType());
		}
		player.setExp(0);
		player.setGameMode(GameMode.SURVIVAL);
		player.setOp(false);
		SMPHandler.trustedPlayers.remove(player);
		saveConfigFiles();
	}

	public static boolean isMaterialBlacklisted(Material material)
	{
		return switch (material)
		{
			case
					SPAWNER,
					WITHER_SPAWN_EGG,
					ENDER_DRAGON_SPAWN_EGG,
					COMMAND_BLOCK,
					CHAIN_COMMAND_BLOCK,
					REPEATING_COMMAND_BLOCK,
					COMMAND_BLOCK_MINECART -> true;
			default -> false;
		};
	}

	private ItemStack dupeItem(Player target)
	{
		return dupeItem(target, false);
	}

	private ItemStack dupeItem(Player target, boolean override)
	{
		ItemStack item = target.getInventory().getItemInMainHand();
		if (item.getType() == Material.AIR || (!override && !isItemDupeable(item)))
		{
			return null;
		}
		int overflowAmount = (item.getAmount() * 2) - 127;
		if (overflowAmount <= 0)
		{
			item.setAmount(item.getAmount() * 2);
		}
		else
		{
			item.setAmount(127);
			target.getInventory().setItem(target.getInventory().firstEmpty(), new ItemStack(item.getType(), overflowAmount));
		}
		return item;
	}

	private boolean isItemDupeable(ItemStack item)
	{
		return !CustomItem.isCustomItem(item) && item.getType() != Material.PLAYER_HEAD && item.getType() != Material.BEDROCK && item.getType() != Material.BARRIER && item.getType() != Material.LIGHT && item.getType() != Material.DEBUG_STICK && !isMaterialBlacklisted(item.getType());
	}

	private ItemStack generateCustomCommandItem(Component command, PermissionLevel permissionLevel, Component description)
	{
		ItemStack item = new ItemStack(Material.AIR);
		ArrayList<Component> lore = new ArrayList<>();
		switch (permissionLevel)
		{
			case EVERYONE ->
			{
				lore.add(Component.text("No restrictions").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.GREEN));
				item.setType(Material.NAME_TAG);
			}
			case PERMISSION ->
			{
				lore.add(Component.text("Permission required").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.DARK_GREEN));
				item.setType(Material.JIGSAW);
			}
			case OPERATORS ->
			{
				lore.add(Component.text("Operators only").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.GOLD));
				item.setType(Material.COMMAND_BLOCK);
			}
			case OWNER ->
			{
				lore.add(Component.text("Owner only").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.RED));
				item.setType(Material.BARRIER);
			}
			case MIXED ->
			{
				lore.add(Component.text("Depends on subcommands or arguments").decoration(TextDecoration.ITALIC, false).color(DefaultTextColor.LIGHT_PURPLE));
				item.setType(Material.SPECTRAL_ARROW);
			}
		}
		lore.add(description);
		NBT.modify(item, nbt ->
		{
			nbt.modifyMeta((readOnlyNBT, meta) ->
			{
				meta.displayName(Component.text("/").append(command).decoration(TextDecoration.ITALIC, false));
				meta.lore(lore);
			});
		});
		return item;
	}

	private void loadConfigValues()
	{
		reloadConfig();
		Claim.configFile = claimsFile;
		Origin.configFile = originsFile;
		WallForcefield.configFile = wallForcefieldsFile;
		CustomNameColor.configFile = playerCustomNameColorsFile;
		HiddenBlock.configFile = hiddenBlocksFile;
		CustomBlock.configFile = customBlocksFile;
		Mailbox.configFile = mailboxesFile;
		PlayerSitStatus.configFile = playerSitStatusesFile;
		Event.configFile = eventsFile;
		LifeStealData.configFile = lifeStealDataFile;
		SMPHandler.gravity = GravityType.valueOf((getConfig().getString("gravity-direction") == null ? "Down" : getConfig().getString("gravity-direction")).toUpperCase());
		SMPHandler.gravityStrength = getConfig().getInt("gravity-strength");
		try
		{
			if (!offlineReportsFile.createNewFile())
			{
				Scanner reportsIn = new Scanner(offlineReportsFile);
				while (reportsIn.hasNextLine())
				{
					String[] reportStrings = reportsIn.nextLine().split(": ", 2);
					offlineReports.add(new Pair<>(Bukkit.getOfflinePlayer(UUID.fromString(reportStrings[0])), reportStrings[1]));
				}
			}
			if (!suggestionsFile.createNewFile())
			{
				Scanner suggestionsIn = new Scanner(offlineReportsFile);
				while (suggestionsIn.hasNextLine())
				{
					String[] suggestionStrings = suggestionsIn.nextLine().split(": ", 2);
					suggestions.add(new Pair<>(Bukkit.getOfflinePlayer(UUID.fromString(suggestionStrings[0])), suggestionStrings[1]));
				}
			}
			if (!trustedPlayersFile.createNewFile())
			{
				Scanner trustedPlayersIn = new Scanner(trustedPlayersFile);
				while (trustedPlayersIn.hasNextLine())
				{
					SMPHandler.trustedPlayers.add(Bukkit.getOfflinePlayer(UUID.fromString(trustedPlayersIn.nextLine())));
				}
			}
			if (!lastJoinedPlayerFile.createNewFile())
			{
				Scanner lastPlayerJoinedIn = new Scanner(lastJoinedPlayerFile);
				if (lastPlayerJoinedIn.hasNextLine())
				{
					lastJoinedPlayer = Bukkit.getOfflinePlayer(UUID.fromString(lastPlayerJoinedIn.nextLine()));
				}
			}
			claimsFile.createNewFile();
			originsFile.createNewFile();
			wallForcefieldsFile.createNewFile();
			playerCustomNameColorsFile.createNewFile();
			hiddenBlocksFile.createNewFile();
			customBlocksFile.createNewFile();
			mailboxesFile.createNewFile();
			playerSitStatusesFile.createNewFile();
			eventsFile.createNewFile();
			lifeStealDataFile.createNewFile();
			Claim.loadConfig();
			Origin.loadConfig();
			WallForcefield.loadConfig();
			CustomNameColor.loadConfig();
			HiddenBlock.loadConfig();
			CustomBlock.loadConfig();
			Mailbox.loadConfig();
			PlayerSitStatus.loadConfig();
			Event.loadConfig();
			LifeStealData.loadConfig();
		}
		catch (IOException e)
		{
			Bukkit.getLogger().severe(e.getMessage());
		}
	}

	private void saveConfigFiles()
	{
		getConfig().set("gravity-direction", Utility.formatText(SMPHandler.gravity.name()));
		getConfig().set("gravity-strength", SMPHandler.gravityStrength);
		saveConfig();
		Claim.saveConfig();
		Origin.saveConfig();
		WallForcefield.saveConfig();
		CustomNameColor.saveConfig();
		HiddenBlock.saveConfig();
		CustomBlock.saveConfig();
		Mailbox.saveConfig();
		PlayerSitStatus.saveConfig();
		Event.saveConfig();
		LifeStealData.saveConfig();
		try(FileWriter fileWriter = new FileWriter(suggestionsFile, false))
		{
			fileWriter.write("");
			for (int i = 0; i < suggestions.size(); i++)
			{
				fileWriter.append(suggestions.get(i).getLeft().getUniqueId().toString());
				fileWriter.append(": ");
				fileWriter.append(suggestions.get(i).getRight());
				if (i < suggestions.size() - 1)
				{
					fileWriter.append("\n");
				}
			}
		}
		catch (IOException e)
		{
			Bukkit.getLogger().severe(e.getMessage());
		}
		try(FileWriter fileWriter = new FileWriter(offlineReportsFile, false))
		{
			fileWriter.write("");
			for (int i = 0; i < offlineReports.size(); i++)
			{
				fileWriter.append(offlineReports.get(i).getLeft().getUniqueId().toString());
				fileWriter.append(": ");
				fileWriter.append(offlineReports.get(i).getRight());
				if (i < offlineReports.size() - 1)
				{
					fileWriter.append("\n");
				}
			}
		}
		catch (IOException e)
		{
			Bukkit.getLogger().severe(e.getMessage());
		}
		try (FileWriter fileWriter = new FileWriter(trustedPlayersFile, false))
		{
			fileWriter.write("");
			for (int i = 0; i < SMPHandler.trustedPlayers.size(); i++)
			{
				fileWriter.append(SMPHandler.trustedPlayers.get(i).getUniqueId().toString());
				if (i < SMPHandler.trustedPlayers.size() - 1)
				{
					fileWriter.append("\n");
				}
			}
		}
		catch (IOException e)
		{
			Bukkit.getLogger().severe(e.getMessage());
		}
		try (FileWriter fileWriter = new FileWriter(lastJoinedPlayerFile, false))
		{
			fileWriter.write("");
			if (lastJoinedPlayer != null)
			{
				fileWriter.write(lastJoinedPlayer.getUniqueId().toString());
			}
		}
		catch (IOException e)
		{
			Bukkit.getLogger().severe(e.getMessage());
		}
	}
}