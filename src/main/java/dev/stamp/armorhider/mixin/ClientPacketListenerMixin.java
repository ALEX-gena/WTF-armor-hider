package dev.stamp.armorhider.mixin;

import dev.stamp.armorhider.ArmorHider;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
	@Shadow
	private ClientLevel level;

	@Inject(method = "handleDamageEvent", at = @At("TAIL"))
	private void trackCombat(ClientboundDamageEventPacket packet, CallbackInfo ci) {
		ArmorHider.trackHit(level.getEntity(packet.entityId()), level.getEntity(packet.sourceCauseId()));
	}
}
