package dev.stamp.armorhider;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

public final class ArmorHider {
	public static final ArmorConfig CONFIG = new ArmorConfig(
		FabricLoader.getInstance().getConfigDir().resolve("wtfarmorhider.properties")
	);

	private static long lastHitMillis;

	private ArmorHider() {
	}

	public static boolean hides(EquipmentSlot slot) {
		return CONFIG.hides(slot, System.currentTimeMillis() - lastHitMillis < CONFIG.combatSeconds * 1000L);
	}

	public static void trackHit(Entity victim, Entity attacker) {
		Player self = Minecraft.getInstance().player;
		if (victim != attacker && victim instanceof Player && attacker instanceof Player
			&& (victim == self || attacker == self)) {
			lastHitMillis = System.currentTimeMillis();
		}
	}
}
