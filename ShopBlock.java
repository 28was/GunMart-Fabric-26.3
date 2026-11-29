package com.gunmart;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Gun Mart counter.
 * Right-click: buy the selected item. Sneak + right-click: cycle to the next item.
 * Currency: gold ingots.
 */
public class ShopBlock extends Block {
	public static final MapCodec<ShopBlock> CODEC = simpleCodec(ShopBlock::new);

	private record Entry(Item item, int count, int price) {}

	private static List<Entry> catalog() {
		return List.of(
				new Entry(ModItems.PISTOL, 1, 8),
				new Entry(ModItems.SMG, 1, 16),
				new Entry(ModItems.ASSAULT_RIFLE, 1, 24),
				new Entry(ModItems.SHOTGUN, 1, 20),
				new Entry(ModItems.SNIPER, 1, 32),
				new Entry(ModItems.ROCKET_LAUNCHER, 1, 48),
				new Entry(ModItems.BULLET, 32, 3),
				new Entry(ModItems.SNIPER_ROUND, 16, 4),
				new Entry(ModItems.SHELL, 16, 3),
				new Entry(ModItems.ROCKET, 4, 8));
	}

	private static final Map<UUID, Integer> SELECTION = new HashMap<>();

	public ShopBlock(Properties props) {
		super(props);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hit) {
		if (level.isClientSide()) return InteractionResult.SUCCESS;

		List<Entry> catalog = catalog();
		int idx = SELECTION.getOrDefault(player.getUUID(), 0) % catalog.size();

		if (player.isShiftKeyDown()) {
			idx = (idx + 1) % catalog.size();
			SELECTION.put(player.getUUID(), idx);
			show(player, catalog.get(idx), "Selected: ");
			return InteractionResult.SUCCESS;
		}

		Entry e = catalog.get(idx);
		if (!player.getAbilities().instabuild && countGold(player) < e.price()) {
			player.displayClientMessage(Component.literal("Need " + e.price() + " gold ingots!"), true);
			level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 1f, 1f);
			return InteractionResult.SUCCESS;
		}
		if (!player.getAbilities().instabuild) takeGold(player, e.price());
		player.addItem(new ItemStack(e.item(), e.count()));
		level.playSound(null, pos, SoundEvents.VILLAGER_YES, SoundSource.BLOCKS, 1f, 1f);
		show(player, e, "Bought: ");
		return InteractionResult.SUCCESS;
	}

	private static void show(Player player, Entry e, String prefix) {
		Component name = new ItemStack(e.item()).getHoverName();
		player.displayClientMessage(Component.literal(prefix + e.count() + "x ")
				.append(name)
				.append(Component.literal(" - " + e.price() + " gold  (sneak+click = next item)")), true);
	}

	private static int countGold(Player player) {
		int n = 0;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack s = player.getInventory().getItem(i);
			if (s.is(Items.GOLD_INGOT)) n += s.getCount();
		}
		return n;
	}

	private static void takeGold(Player player, int amount) {
		for (int i = 0; i < player.getInventory().getContainerSize() && amount > 0; i++) {
			ItemStack s = player.getInventory().getItem(i);
			if (s.is(Items.GOLD_INGOT)) {
				int take = Math.min(amount, s.getCount());
				s.shrink(take);
				amount -= take;
			}
		}
	}
}
