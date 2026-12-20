package oo.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import oo.visuals.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getTargetingMargin", at = @At("HEAD"), cancellable = true)
	private void oo$margin(CallbackInfoReturnable<Float> cir) {
		if (!Settings.hitboxExpand) return;
		Entity self = (Entity) (Object) this;
		if (self instanceof PlayerEntity && self != MinecraftClient.getInstance().player) {
			cir.setReturnValue(Settings.hitboxSize);
		}
	}
}
