package com.gunmart;

import java.util.Optional;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A hitscan gun. Right-click to fire; uses one ammo item per shot. */
public class GunItem extends Item {
	private final float damage;
	private final int cooldown;
	private final double range;
	private final int pellets;
	private final double spread;
	private final float explosion;
	private final Item ammo;
	private final SoundEvent sound;
	private final float pitch;

	public GunItem(Properties props, float damage, int cooldown, double range, int pellets, double spread,
			float explosion, Item ammo, SoundEvent sound, float pitch) {
		super(props);
		this.damage = damage;
		this.cooldown = cooldown;
		this.range = range;
		this.pellets = pellets;
		this.spread = spread;
		this.explosion = explosion;
		this.ammo = ammo;
		this.sound = sound;
		this.pitch = pitch;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack gun = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel server)) {
			return InteractionResult.SUCCESS;
		}
		if (!takeAmmo(player)) {
			server.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8f, 1.5f);
			return InteractionResult.FAIL;
		}
		player.getCooldowns().addCooldown(gun, cooldown);
		server.playSound(null, player.getX(), player.getY(), player.getZ(),
				sound, SoundSource.PLAYERS, 1.5f, pitch);

		Vec3 start = player.getEyePosition();
		for (int i = 0; i < pellets; i++) {
			Vec3 dir = player.getLookAngle().add(
					server.getRandom().nextGaussian() * spread,
					server.getRandom().nextGaussian() * spread,
					server.getRandom().nextGaussian() * spread).normalize();
			fire(server, player, start, dir);
		}
		return InteractionResult.SUCCESS;
	}

	private boolean takeAmmo(Player player) {
		if (player.getAbilities().instabuild) return true;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack s = player.getInventory().getItem(i);
			if (s.is(ammo)) {
				s.shrink(1);
				return true;
			}
		}
		return false;
	}

	private void fire(ServerLevel server, Player player, Vec3 start, Vec3 dir) {
		Vec3 end = start.add(dir.scale(range));
		BlockHitResult blockHit = server.clip(new ClipContext(start, end,
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (blockHit.getType() != HitResult.Type.MISS) {
			end = blockHit.getLocation();
		}

		// Find the nearest living entity along the ray.
		LivingEntity target = null;
		double best = Double.MAX_VALUE;
		AABB box = new AABB(start, end).inflate(1.0);
		for (Entity e : server.getEntities(player, box, x -> x instanceof LivingEntity && x.isAlive())) {
			Optional<Vec3> hit = e.getBoundingBox().inflate(0.3).clip(start, end);
			if (hit.isPresent()) {
				double d = start.distanceToSqr(hit.get());
				if (d < best) {
					best = d;
					target = (LivingEntity) e;
					end = hit.get();
				}
			}
		}
		if (target != null) {
			target.hurtServer(server, server.damageSources().playerAttack(player), damage);
		}

		// Tracer + impact effects.
		double len = start.distanceTo(end);
		for (double t = 1.5; t < len; t += 1.5) {
			Vec3 p = start.add(dir.scale(t));
			server.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
		server.sendParticles(ParticleTypes.SMOKE, end.x, end.y, end.z, 4, 0.05, 0.05, 0.05, 0.01);
		if (explosion > 0) {
			server.explode(player, end.x, end.y, end.z, explosion, Level.ExplosionInteraction.NONE);
		}
	}
}
