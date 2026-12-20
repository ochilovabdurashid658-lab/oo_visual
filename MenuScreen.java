package oo.visuals;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
	private static final float[] SIZES = {0.1f, 0.2f, 0.3f, 0.4f, 0.5f, 0.6f};
	private int x, w = 190, h = 20, y;

	public MenuScreen() {
		super(Text.literal("o.o_visuals"));
	}

	private static Text label(String name, boolean on) {
		return Text.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
		addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			b.setMessage(label(name, get.getAsBoolean()));
		}).dimensions(x, y, w, h).build());
		y += 23;
	}

	@Override
	protected void init() {
		x = width / 2 - w / 2;
		y = Math.max(28, height / 2 - 125);

		toggle("Hitbox ESP", () -> Settings.hitboxEsp, v -> Settings.hitboxEsp = v);
		toggle("Hitbox Expand", () -> Settings.hitboxExpand, v -> Settings.hitboxExpand = v);

		addDrawableChild(ButtonWidget.builder(Text.literal("Hitbox Size: " + Settings.hitboxSize), b -> {
			int idx = 0;
			for (int i = 0; i < SIZES.length; i++) if (Math.abs(SIZES[i] - Settings.hitboxSize) < 0.001f) idx = i;
			Settings.hitboxSize = SIZES[(idx + 1) % SIZES.length];
			b.setMessage(Text.literal("Hitbox Size: " + Settings.hitboxSize));
		}).dimensions(x, y, w, h).build());
		y += 23;

		toggle("Sprint", () -> Settings.sprint, v -> Settings.sprint = v);
		toggle("AutoAim", () -> Settings.autoAim, v -> Settings.autoAim = v);
		toggle("FPS Booster", () -> Settings.fpsBooster, v -> OOVisuals.setFps(v));
		toggle("Target HUD", () -> Settings.targetHud, v -> Settings.targetHud = v);
		toggle("Nametags (18 chunk)", () -> Settings.nametags, v -> Settings.nametags = v);

		addDrawableChild(ButtonWidget.builder(Text.literal("Swing: " + Settings.SWING_NAMES[Settings.swingMode]), b -> {
			Settings.swingMode = (Settings.swingMode + 1) % Settings.SWING_NAMES.length;
			b.setMessage(Text.literal("Swing: " + Settings.SWING_NAMES[Settings.swingMode]));
		}).dimensions(x, y, w, h).build());
		y += 23;

		addDrawableChild(ButtonWidget.builder(Text.literal("Yopish (P)"), b -> close())
			.dimensions(x, y, w, h).build());
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		ctx.drawCenteredTextWithShadow(textRenderer, "o.o_visuals", width / 2, Math.max(28, height / 2 - 125) - 16, 0xFF55FFFF);
		ctx.drawCenteredTextWithShadow(textRenderer, Settings.CREDIT, width / 2, height - 14, 0xFFAAAAAA);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == GLFW.GLFW_KEY_P) {
			close();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
