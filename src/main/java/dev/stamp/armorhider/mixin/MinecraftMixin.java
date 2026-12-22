package dev.stamp.armorhider.mixin;

import dev.stamp.armorhider.ArmorHider;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "handleKeybinds()V", at = @At("TAIL"))
	private void handleKeys(CallbackInfo ci) {
		ArmorHider.handleKeys((Minecraft) (Object) this);
	}
}
