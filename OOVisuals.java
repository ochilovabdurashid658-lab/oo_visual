package oo.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class OOVisuals implements ClientModInitializer {
	private static final String CAT = "o.o_visuals";

	private static KeyBinding kMenu, kHitbox, kExpand, kSprint, kAim, kFps, kSwing, kNames, kTarget;

	private static ParticlesMode oldParticles;
	private static CloudRenderMode oldClouds;
	private static Boolean oldShadows;
	private static GraphicsMode oldGraphics;
	private static Integer oldBlend;
	private static Double oldEntityScale;

	private static KeyBinding key(String name, int code) {
		return KeyBindingHelper.registerKeyBinding(
			new KeyBinding("key.oo_visuals." + name, InputUtil.Type.KEYSYM, code, CAT));
	}

	@Override
	public void onInitializeClient() {
		kMenu = key("menu", GLFW.GLFW_KEY_P);
		kHitbox = key("hitbox", GLFW.GLFW_KEY_H);
		kExpand = key("expand", GLFW.GLFW_KEY_J);
		kSprint = key("sprint", GLFW.GLFW_KEY_K);
		kAim = key("autoaim", GLFW.GLFW_KEY_R);
		kFps = key("fps", GLFW.GLFW_KEY_O);
		kSwing = key("swing", GLFW.GLFW_KEY_V);
		kNames = key("nametags", GLFW.GLFW_KEY_N);
		kTarget = key("target", GLFW.GLFW_KEY_G);

		Esp.register();
		Hud.register();

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClient) {
				Settings.lastTarget = entity;
				Settings.lastHit = System.currentTimeMillis();
			}
			return ActionResult.PASS;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (kMenu.wasPressed()) {
				if (client.currentScreen == null) client.setScreen(new MenuScreen());
			}
			while (kHitbox.wasPressed()) { Settings.hitboxEsp = !Settings.hitboxEsp; msg(client, "Hitbox ESP", Settings.hitboxEsp); }
			while (kExpand.wasPressed()) { Settings.hitboxExpand = !Settings.hitboxExpand; msg(client, "Hitbox Expand", Settings.hitboxExpand); }
			while (kSprint.wasPressed()) { Settings.sprint = !Settings.sprint; msg(client, "Sprint", Settings.sprint); }
			while (kAim.wasPressed()) { Settings.autoAim = !Settings.autoAim; msg(client, "AutoAim", Settings.autoAim); }
			while (kFps.wasPressed()) { setFps(!Settings.fpsBooster); msg(client, "FPS Booster", Settings.fpsBooster); }
			while (kNames.wasPressed()) { Settings.nametags = !Settings.nametags; msg(client, "Nametags", Settings.nametags); }
			while (kTarget.wasPressed()) { Settings.targetHud = !Settings.targetHud; msg(client, "Target HUD", Settings.targetHud); }
			while (kSwing.wasPressed()) {
				Settings.swingMode = (Settings.swingMode + 1) % Settings.SWING_NAMES.length;
				if (client.player != null) {
					client.player.sendMessage(Text.literal("Swing: " + Settings.SWING_NAMES[Settings.swingMode]), true);
				}
			}

			ClientPlayerEntity p = client.player;
			if (p == null || client.world == null) return;
			if (Settings.sprint) doSprint(client, p);
			if (Settings.autoAim) doAim(client, p);
		});
	}

	private static void msg(MinecraftClient c, String name, boolean on) {
		if (c.player != null) {
			c.player.sendMessage(Text.literal(name + ": " + (on ? "ON" : "OFF")), true);
		}
	}

	private static void doSprint(MinecraftClient c, ClientPlayerEntity p) {
		if (c.options.forwardKey.isPressed() && !p.isSneaking() && !p.horizontalCollision
			&& !p.isUsingItem() && p.getHungerManager().getFoodLevel() > 6) {
			p.setSprinting(true);
		}
	}

	private static void doAim(MinecraftClient c, ClientPlayerEntity p) {
		if (c.currentScreen != null || !c.options.attackKey.isPressed()) return;
		PlayerEntity best = null;
		double bestD = Settings.aimRange * Settings.aimRange;
		for (PlayerEntity o : c.world.getPlayers()) {
			if (o == p || !o.isAlive() || o.isSpectator() || !p.canSee(o)) continue;
			double d = p.squaredDistanceTo(o);
			if (d < bestD) { bestD = d; best = o; }
		}
		if (best == null) return;
		Vec3d eye = p.getEyePos();
		Vec3d t = best.getPos().add(0, best.getHeight() * 0.6, 0);
		double dx = t.x - eye.x, dy = t.y - eye.y, dz = t.z - eye.z;
		double h = Math.sqrt(dx * dx + dz * dz);
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, h));
		p.setYaw(p.getYaw() + MathHelper.wrapDegrees(yaw - p.getYaw()) * Settings.aimSpeed);
		p.setPitch(MathHelper.clamp(p.getPitch() + (pitch - p.getPitch()) * Settings.aimSpeed, -90f, 90f));
	}

	public static void setFps(boolean on) {
		MinecraftClient c = MinecraftClient.getInstance();
		GameOptions o = c.options;
		if (on == Settings.fpsBooster) return;
		Settings.fpsBooster = on;
		if (on) {
			oldParticles = o.getParticles().getValue();
			oldClouds = o.getCloudRenderMode().getValue();
			oldShadows = o.getEntityShadows().getValue();
			oldGraphics = o.getGraphicsMode().getValue();
			oldBlend = o.getBiomeBlendRadius().getValue();
			oldEntityScale = o.getEntityDistanceScaling().getValue();
			o.getParticles().setValue(ParticlesMode.MINIMAL);
			o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
			o.getEntityShadows().setValue(false);
			o.getGraphicsMode().setValue(GraphicsMode.FAST);
			o.getBiomeBlendRadius().setValue(0);
			o.getEntityDistanceScaling().setValue(0.75);
		} else {
			if (oldParticles != null) o.getParticles().setValue(oldParticles);
			if (oldClouds != null) o.getCloudRenderMode().setValue(oldClouds);
			if (oldShadows != null) o.getEntityShadows().setValue(oldShadows);
			if (oldGraphics != null) o.getGraphicsMode().setValue(oldGraphics);
			if (oldBlend != null) o.getBiomeBlendRadius().setValue(oldBlend);
			if (oldEntityScale != null) o.getEntityDistanceScaling().setValue(oldEntityScale);
		}
	}
}
