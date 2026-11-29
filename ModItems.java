package com.gunmart;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModItems {
	public static final List<Item> ALL_ITEMS = new ArrayList<>();

	// Ammo
	public static final Item BULLET = item("bullet", Item::new, 64);
	public static final Item SNIPER_ROUND = item("sniper_round", Item::new, 32);
	public static final Item SHELL = item("shell", Item::new, 32);
	public static final Item ROCKET = item("rocket", Item::new, 8);

	// Guns: damage, cooldown ticks, range, pellets, spread, explosion, ammo, sound, pitch
	public static final Item PISTOL = gun("pistol", 6f, 8, 60, 1, 0.01, 0f, BULLET, 1.6f);
	public static final Item SMG = gun("smg", 4f, 2, 50, 1, 0.04, 0f, BULLET, 1.9f);
	public static final Item ASSAULT_RIFLE = gun("assault_rifle", 7f, 4, 90, 1, 0.02, 0f, BULLET, 1.3f);
	public static final Item SHOTGUN = gun("shotgun", 3.5f, 22, 20, 8, 0.12, 0f, SHELL, 0.7f);
	public static final Item SNIPER = gun("sniper", 24f, 40, 200, 1, 0.0, 0f, SNIPER_ROUND, 0.5f);
	public static final Item ROCKET_LAUNCHER = gun("rocket_launcher", 8f, 60, 120, 1, 0.0, 3f, ROCKET, 0.8f);

	// Shop block
	public static final Block SHOP_BLOCK = Registry.register(BuiltInRegistries.BLOCK, id("gun_mart_shop"),
			new ShopBlock(BlockBehaviour.Properties.of()
					.setId(ResourceKey.create(Registries.BLOCK, id("gun_mart_shop")))
					.strength(3.0f)));
	public static final Item SHOP_ITEM = Registry.register(BuiltInRegistries.ITEM, id("gun_mart_shop"),
			new BlockItem(SHOP_BLOCK, new Item.Properties()
					.setId(ResourceKey.create(Registries.ITEM, id("gun_mart_shop")))
					.useBlockDescriptionPrefix()));

	static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(GunMart.MOD_ID, path);
	}

	static Item item(String name, Function<Item.Properties, Item> factory, int stack) {
		Item.Properties props = new Item.Properties()
				.setId(ResourceKey.create(Registries.ITEM, id(name)))
				.stacksTo(stack);
		Item item = Registry.register(BuiltInRegistries.ITEM, id(name), factory.apply(props));
		ALL_ITEMS.add(item);
		return item;
	}

	static Item gun(String name, float dmg, int cd, double range, int pellets, double spread,
			float explosion, Item ammo, float pitch) {
		return item(name, p -> new GunItem(p, dmg, cd, range, pellets, spread, explosion, ammo,
				explosion > 0 ? SoundEvents.FIREWORK_ROCKET_LAUNCH : SoundEvents.FIREWORK_ROCKET_BLAST, pitch), 1);
	}

	public static void init() {
		// Referencing this class runs the static registrations above.
	}
}
