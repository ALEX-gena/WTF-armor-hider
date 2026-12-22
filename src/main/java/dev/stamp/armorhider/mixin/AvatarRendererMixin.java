package dev.stamp.armorhider.mixin;

import dev.stamp.armorhider.ArmorHider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Strip armor from the render state instead of cancelling the layer, so mods that
// draw their own armor parts from the state (Female Gender Mod etc.) see none either.
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
		at = @At("TAIL")
	)
	private void hideOwnArmor(Avatar entity, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		if (entity != Minecraft.getInstance().player) {
			return;
		}
		state.headEquipment = strip(state.headEquipment, EquipmentSlot.HEAD);
		state.chestEquipment = strip(state.chestEquipment, EquipmentSlot.CHEST);
		state.legsEquipment = strip(state.legsEquipment, EquipmentSlot.LEGS);
		state.feetEquipment = strip(state.feetEquipment, EquipmentSlot.FEET);
	}

	private static ItemStack strip(ItemStack stack, EquipmentSlot slot) {
		// Elytra share the chest slot; WingsLayer still needs them.
		if (!ArmorHider.hides(slot) || stack.has(DataComponents.GLIDER) || !HumanoidArmorLayer.shouldRender(stack, slot)) {
			return stack;
		}
		return ItemStack.EMPTY;
	}
}
