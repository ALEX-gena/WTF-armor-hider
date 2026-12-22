package dev.stamp.armorhider;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import net.minecraft.world.entity.EquipmentSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ArmorConfig {
	public static final List<EquipmentSlot> SLOTS = List.of(
		EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
	);
	private static final Logger LOGGER = LoggerFactory.getLogger("wtfarmorhider");

	public boolean enabled = true;
	public boolean showInCombat = false;
	public int combatSeconds = 10;
	public final Set<EquipmentSlot> hidden = EnumSet.copyOf(SLOTS);

	private final Path file;

	public ArmorConfig(Path file) {
		this.file = file;
		if (Files.exists(file)) {
			load();
		}
	}

	public boolean hides(EquipmentSlot slot, boolean inCombat) {
		return enabled && hidden.contains(slot) && !(showInCombat && inCombat);
	}

	public void setHidden(EquipmentSlot slot, boolean hide) {
		if (hide) {
			hidden.add(slot);
		} else {
			hidden.remove(slot);
		}
	}

	private void load() {
		Properties props = new Properties();
		try (Reader reader = Files.newBufferedReader(file)) {
			props.load(reader);
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.warn("Could not read {}, using defaults", file, e);
			return;
		}
		enabled = bool(props, "enabled", enabled);
		showInCombat = bool(props, "showInCombat", showInCombat);
		try {
			combatSeconds = Math.clamp(Integer.parseInt(props.getProperty("combatSeconds", "10").trim()), 1, 300);
		} catch (NumberFormatException e) {
			LOGGER.warn("Bad combatSeconds in {}, using {}", file, combatSeconds);
		}
		for (EquipmentSlot slot : SLOTS) {
			setHidden(slot, bool(props, "hide." + slot.getName(), true));
		}
	}

	private static boolean bool(Properties props, String key, boolean fallback) {
		return Boolean.parseBoolean(props.getProperty(key, Boolean.toString(fallback)).trim());
	}

	public void save() {
		Properties props = new Properties();
		props.setProperty("enabled", Boolean.toString(enabled));
		props.setProperty("showInCombat", Boolean.toString(showInCombat));
		props.setProperty("combatSeconds", Integer.toString(combatSeconds));
		for (EquipmentSlot slot : SLOTS) {
			props.setProperty("hide." + slot.getName(), Boolean.toString(hidden.contains(slot)));
		}
		try {
			Files.createDirectories(file.getParent());
			try (Writer writer = Files.newBufferedWriter(file)) {
				props.store(writer, null);
			}
		} catch (IOException e) {
			LOGGER.warn("Could not save {}", file, e);
		}
	}
}
