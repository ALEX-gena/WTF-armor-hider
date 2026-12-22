package dev.stamp.armorhider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.world.entity.EquipmentSlot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ArmorConfigTest {
	@TempDir
	Path dir;

	@Test
	void hidesOnlySelectedSlots() {
		ArmorConfig config = new ArmorConfig(dir.resolve("none"));
		config.setHidden(EquipmentSlot.HEAD, false);
		assertFalse(config.hides(EquipmentSlot.HEAD, false));
		assertTrue(config.hides(EquipmentSlot.CHEST, false));
		config.enabled = false;
		assertFalse(config.hides(EquipmentSlot.CHEST, false));
	}

	@Test
	void combatShowsArmorOnlyWhenOptedIn() {
		ArmorConfig config = new ArmorConfig(dir.resolve("none"));
		assertTrue(config.hides(EquipmentSlot.CHEST, true));
		config.showInCombat = true;
		assertFalse(config.hides(EquipmentSlot.CHEST, true));
		assertTrue(config.hides(EquipmentSlot.CHEST, false));
	}

	@Test
	void survivesSaveAndLoad() {
		Path file = dir.resolve("config/test.properties");
		ArmorConfig config = new ArmorConfig(file);
		config.enabled = false;
		config.showInCombat = true;
		config.combatSeconds = 30;
		config.setHidden(EquipmentSlot.FEET, false);
		config.save();

		ArmorConfig loaded = new ArmorConfig(file);
		assertFalse(loaded.enabled);
		assertTrue(loaded.showInCombat);
		assertEquals(30, loaded.combatSeconds);
		assertEquals(config.hidden, loaded.hidden);
	}

	@Test
	void toleratesBadValues() throws IOException {
		Path file = Files.writeString(dir.resolve("bad"), "combatSeconds=abc\nhide.head=false\n");
		ArmorConfig config = new ArmorConfig(file);
		assertEquals(10, config.combatSeconds);
		assertFalse(config.hidden.contains(EquipmentSlot.HEAD));
		assertEquals(300, new ArmorConfig(Files.writeString(file, "combatSeconds=99999")).combatSeconds);
	}
}
