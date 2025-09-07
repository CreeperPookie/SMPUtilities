package creeperpookie.smputils.items;

import creeperpookie.smputils.Main;
import creeperpookie.smputils.items.ingredients.CompressedNetheriteItem;
import creeperpookie.smputils.items.ingredients.EnchantedNetherStarItem;
import creeperpookie.smputils.items.misc.*;
import creeperpookie.smputils.items.misc.axe.ExplosiveDiamondAxeItem;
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
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.*;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public interface CustomItem
{
	Color WATERPROOF_ARMOR_COLOR = Color.fromRGB(127, 0, 255);
	Color HEAT_RESISTANT_ARMOR_COLOR = Color.fromRGB(255, 90, 0);
	HashMap<Class<? extends CustomItem>, CustomItem> registeredItems = new HashMap<>();

	ItemStack getItemStack();
	Recipe getRecipe();

	static boolean hasCustomItem(Inventory inventory)
	{
		for (ItemStack item : inventory)
		{
			if (isCustomItem(item)) return true;
		}
		return false;
	}

	static boolean hasCustomItem(Inventory inventory, Class<? extends CustomItem> $class)
	{
		for (ItemStack item : inventory)
		{
			if (isCustomItem(item, $class)) return true;
		}
		return false;
	}

	static boolean isCustomItem(ItemStack item)
	{
		for (Class<? extends CustomItem> $class : registeredItems.keySet())
		{
			if (registeredItems.get($class).getItemStack().isSimilar(item)) return true;
		}
		return false;
	}

	static boolean isCustomItem(ItemStack item, Class<? extends CustomItem> $class)
	{
		return registeredItems.get($class).getItemStack().isSimilar(item);
	}

	@Nullable
	static CustomItem getItem(Class<? extends CustomItem> $class)
	{
		return registeredItems.get($class);
	}

	static int getRegisteredItemCount()
	{
		return registeredItems.size();
	}

	static void registerAll()
	{
		registerItem(new NameTagItem());
		registerItem(new EnchantedNetherStarItem());
		registerItem(new CompressedNetheriteItem());
		registerItem(new AttributeDowngradeItem());
		registerItem(new AttributeUpgradeItem());
		registerItem(new HeartItem());
		registerItem(new BarrierItem());
		registerItem(new BlockHiderItem());
		registerItem(new MailboxItem());
		registerItem(new WaterProofHelmetItem());
		registerItem(new WaterProofChestplateItem());
		registerItem(new WaterProofLeggingsItem());
		registerItem(new WaterProofBootsItem());
		registerItem(new HeatResistantHelmetItem());
		registerItem(new HeatResistantChestplateItem());
		registerItem(new HeatResistantLeggingsItem());
		registerItem(new HeatResistantBootsItem());
		registerItem(new OriginActivatorItem());
		registerItem(new InstantTNTItem());
		registerItem(new ExplosiveDiamondAxeItem());
		registerItem(new ExplosiveNetheriteAxeItem());
		Bukkit.addRecipe(new ShapelessRecipe(new NamespacedKey(Main.getInstance(), "compressed_netherite_fix"), getItem(CompressedNetheriteItem.class).getItemStack()).addIngredient(getItem(CompressedNetheriteItem.class).getItemStack()));
	}

	private static void registerItem(CustomItem customItem)
	{
		Bukkit.addRecipe(customItem.getRecipe());
		registeredItems.put(customItem.getClass(), customItem);
	}
}
