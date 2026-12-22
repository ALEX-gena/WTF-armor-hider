package dev.stamp.armorhider.mixin;

import dev.stamp.armorhider.ArmorHider;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class OptionsMixin {
	@Shadow
	@Final
	@Mutable
	public KeyMapping[] keyMappings;

	// The constructor calls load() last, so the keys are in place before options.txt is read.
	@Inject(method = "load()V", at = @At("HEAD"))
	private void addKeys(CallbackInfo ci) {
		if (Arrays.asList(keyMappings).contains(ArmorHider.TOGGLE_KEY)) {
			return;
		}
		int count = keyMappings.length;
		KeyMapping[] keys = Arrays.copyOf(keyMappings, count + 2);
		keys[count] = ArmorHider.TOGGLE_KEY;
		keys[count + 1] = ArmorHider.SETTINGS_KEY;
		keyMappings = keys;
	}
}
