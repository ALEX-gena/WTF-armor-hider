package dev.stamp.armorhider;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

public final class ArmorHider {
	public static final ArmorConfig CONFIG = new ArmorConfig(
		FabricLoader.getInstance().getConfigDir().resolve("wtfarmorhider.properties")
	);

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath("wtfarmorhider", "main")
	);
	public static final KeyMapping TOGGLE_KEY = new KeyMapping("key.wtfarmorhider.toggle", InputConstants.KEY_K, CATEGORY);
	public static final KeyMapping SETTINGS_KEY = new KeyMapping("key.wtfarmorhider.settings", InputConstants.KEY_J, CATEGORY);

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

	public static void handleKeys(Minecraft minecraft) {
		while (TOGGLE_KEY.consumeClick()) {
			CONFIG.enabled = !CONFIG.enabled;
			CONFIG.save();
			minecraft.player.displayClientMessage(
				CommonComponents.optionStatus(Component.translatable("wtfarmorhider.enabled"), CONFIG.enabled),
				true
			);
		}
		if (SETTINGS_KEY.consumeClick()) {
			minecraft.setScreen(new ArmorHiderScreen());
		}
	}
}
