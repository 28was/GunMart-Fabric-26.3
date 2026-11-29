package com.gunmart;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;

public class GunMart implements ModInitializer {
	public static final String MOD_ID = "gunmart";

	@Override
	public void onInitialize() {
		ModItems.init();
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
			entries.accept(ModItems.SHOP_ITEM);
			ModItems.ALL_ITEMS.forEach(entries::accept);
		});
	}
}
