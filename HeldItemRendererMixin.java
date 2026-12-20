package oo.visuals.mixin;

import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import oo.visuals.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
	@Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
	private void oo$swing(MatrixStack m, Arm arm, float s, CallbackInfo ci) {
		int mode = Settings.swingMode;
		if (mode == 0) return;

		float i = arm == Arm.RIGHT ? 1f : -1f;
		float pi = (float) Math.PI;
		float sinS = MathHelper.sin(s * pi);
		float sinSq = MathHelper.sin(MathHelper.sqrt(s) * pi);

		switch (mode) {
			case 1 -> { // Slash
				m.translate(i * -0.15f * sinSq, 0.1f * sinSq, -0.2f * sinSq);
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * (45f + 40f * sinSq)));
				m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * -70f * sinS));
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-20f * sinSq));
			}
			case 2 -> { // Stab
				m.translate(0f, 0.05f * sinS, -0.9f * sinS);
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * (45f - 20f * sinS)));
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10f * sinS));
			}
			case 3 -> { // Chop
				m.translate(0f, 0.25f * sinSq, -0.3f * sinSq);
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * 45f));
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-95f * sinSq));
				m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * -15f * sinS));
			}
			case 4 -> { // Spin
				m.translate(0f, 0f, -0.2f * sinS);
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * 45f));
				m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * s * 360f));
			}
			default -> { // Smooth
				m.translate(i * -0.1f * sinS, -0.05f * sinS, -0.3f * sinS);
				m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * (45f + 30f * sinS)));
				m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-45f * sinS));
				m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * -30f * sinS));
			}
		}
		ci.cancel();
	}
}
