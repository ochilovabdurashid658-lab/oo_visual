package oo.visuals;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class Hud {
	private static final EquipmentSlot[] SLOTS = {
		EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
	};

	private Hud() {}

	public static void register() {
		HudRenderCallback.EVENT.register(Hud::render);
	}

	private static void render(DrawContext ctx, RenderTickCounter tc) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
		TextRenderer tr = mc.textRenderer;
		Window win = mc.getWindow();
		int sw = win.getScaledWidth(), sh = win.getScaledHeight();

		// module list (top-left)
		List<String> mods = new ArrayList<>();
		if (Settings.hitboxEsp) mods.add("Hitbox ESP");
		if (Settings.hitboxExpand) mods.add("Hitbox +" + Settings.hitboxSize);
		if (Settings.sprint) mods.add("Sprint");
		if (Settings.autoAim) mods.add("AutoAim");
		if (Settings.fpsBooster) mods.add("FPS Booster");
		if (Settings.swingMode != 0) mods.add("Swing: " + Settings.SWING_NAMES[Settings.swingMode]);
		ctx.drawText(tr, "o.o_visuals", 4, 4, 0xFF55FFFF, true);
		int y = 15;
		for (String m : mods) {
			ctx.drawText(tr, m, 4, y, 0xFF55FF55, true);
			y += 10;
		}

		if (Settings.nametags) nametags(ctx, mc, tr, sw, sh);
		if (Settings.targetHud) targetHud(ctx, mc, tr, sw, sh);

		// watermark (bottom)
		String wm = "o.o_visuals | " + Settings.CREDIT;
		ctx.drawText(tr, wm, (sw - tr.getWidth(wm)) / 2, sh - 10, 0xFFAAAAAA, true);
	}

	private static float[] project(Matrix4f vp, Vec3d world, int sw, int sh) {
		Vec3d c = Esp.cam;
		Vector4f v = new Vector4f((float) (world.x - c.x), (float) (world.y - c.y), (float) (world.z - c.z), 1f);
		vp.transform(v);
		if (v.w <= 0.001f) return null;
		float nx = v.x / v.w, ny = v.y / v.w;
		if (Math.abs(nx) > 1.2f || Math.abs(ny) > 1.2f) return null;
		return new float[] {(nx * 0.5f + 0.5f) * sw, (1f - (ny * 0.5f + 0.5f)) * sh};
	}

	private static void nametags(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int sw, int sh) {
		if (!Esp.ready) return;
		Matrix4f vp = new Matrix4f(Esp.proj).mul(Esp.view);
		double range2 = Settings.nametagRange * Settings.nametagRange;

		for (Entity e : mc.world.getEntities()) {
			boolean isPlayer = e instanceof PlayerEntity && e != mc.player;
			boolean isItem = e instanceof ItemEntity;
			if (!isPlayer && !isItem) continue;
			double d2 = mc.player.squaredDistanceTo(e);
			if (d2 > range2) continue;
			int dist = (int) Math.sqrt(d2);

			String label;
			int color;
			Vec3d pos;
			if (isPlayer) {
				PlayerEntity p = (PlayerEntity) e;
				label = p.getName().getString() + " [" + dist + "m]";
				color = 0xFFFFFFFF;
				pos = p.getPos().add(0, p.getHeight() + 0.5, 0);
			} else {
				ItemStack s = ((ItemEntity) e).getStack();
				label = s.getName().getString() + " x" + s.getCount() + " [" + dist + "m]";
				color = 0xFFFFD36B;
				pos = e.getPos().add(0, e.getHeight() + 0.4, 0);
			}
			float[] sc = project(vp, pos, sw, sh);
			if (sc == null) continue;
			int w = tr.getWidth(label);
			int x = (int) sc[0] - w / 2, y = (int) sc[1] - 8;
			ctx.fill(x - 2, y - 1, x + w + 2, y + 9, 0x70000000);
			ctx.drawText(tr, label, x, y, color, true);
		}
	}

	private static void targetHud(DrawContext ctx, MinecraftClient mc, TextRenderer tr, int sw, int sh) {
		LivingEntity t = null;
		if (mc.targetedEntity instanceof LivingEntity le && le != mc.player) {
			t = le;
		} else if (Settings.lastTarget instanceof LivingEntity le2 && le2.isAlive()
			&& System.currentTimeMillis() - Settings.lastHit < 6000) {
			t = le2;
		}
		if (t == null) return;

		int w = 156, h = 72;
		int x = sw / 2 + 24, y = sh / 2 + 24;
		ctx.fill(x, y, x + w, y + h, 0x90000000);
		ctx.drawText(tr, t.getName().getString(), x + 4, y + 4, 0xFFFFFFFF, true);

		float hp = t.getHealth(), max = Math.max(1f, t.getMaxHealth()), abs = t.getAbsorptionAmount();
		float ratio = Math.min(1f, hp / max);
		int bx = x + 4, by = y + 16, bw = w - 8, bh = 7;
		int col = ratio > 0.5f ? 0xFF55FF55 : ratio > 0.25f ? 0xFFFFAA00 : 0xFFFF5555;
		ctx.fill(bx, by, bx + bw, by + bh, 0xFF333333);
		ctx.fill(bx, by, bx + (int) (bw * ratio), by + bh, col);
		String hpText = String.format("%.1f / %.1f HP", hp, max) + (abs > 0 ? String.format(" +%.1f", abs) : "")
			+ "  Armor: " + t.getArmor();
		ctx.drawText(tr, hpText, bx, by + 10, 0xFFFFFFFF, true);

		int ix = x + 4, iy = y + 40;
		for (EquipmentSlot slot : SLOTS) {
			ItemStack s = t.getEquippedStack(slot);
			ctx.drawItem(s, ix, iy);
			ctx.drawStackOverlay(tr, s, ix, iy);
			String pct = "";
			if (!s.isEmpty() && s.isDamageable()) {
				int left = s.getMaxDamage() - s.getDamage();
				pct = (left * 100 / s.getMaxDamage()) + "%";
			}
			ctx.drawText(tr, pct, ix, iy + 19, 0xFFCCCCCC, true);
			ix += 30;
		}
	}
}
