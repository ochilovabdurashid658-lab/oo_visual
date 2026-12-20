package oo.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class Esp {
	public static final Matrix4f view = new Matrix4f();
	public static final Matrix4f proj = new Matrix4f();
	public static Vec3d cam = Vec3d.ZERO;
	public static boolean ready = false;

	private Esp() {}

	public static void register() {
		WorldRenderEvents.AFTER_TRANSLUCENT.register(Esp::render);
	}

	private static void render(WorldRenderContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || mc.player == null) return;

		cam = ctx.camera().getPos();
		view.set(ctx.positionMatrix());
		proj.set(ctx.projectionMatrix());
		ready = true;

		if (!Settings.hitboxEsp) return;
		MatrixStack ms = ctx.matrixStack();
		VertexConsumerProvider vcp = ctx.consumers();
		if (ms == null || vcp == null) return;

		VertexConsumer lines = vcp.getBuffer(RenderLayer.getLines());
		float td = ctx.tickCounter().getTickDelta(false);

		ms.push();
		ms.translate(-cam.x, -cam.y, -cam.z);
		MatrixStack.Entry e = ms.peek();
		for (PlayerEntity p : mc.world.getPlayers()) {
			if (p == mc.player || !p.isAlive()) continue;
			Vec3d off = p.getLerpedPos(td).subtract(p.getPos());
			Box b = p.getBoundingBox().offset(off);
			drawBox(lines, e, b, 1f, 0.2f, 0.2f, 1f);
			if (Settings.hitboxExpand) {
				drawBox(lines, e, b.expand(Settings.hitboxSize), 1f, 1f, 0.2f, 1f);
			}
		}
		ms.pop();
	}

	private static void drawBox(VertexConsumer vc, MatrixStack.Entry e, Box b, float r, float g, float bl, float a) {
		float x1 = (float) b.minX, y1 = (float) b.minY, z1 = (float) b.minZ;
		float x2 = (float) b.maxX, y2 = (float) b.maxY, z2 = (float) b.maxZ;
		// bottom
		line(vc, e, x1, y1, z1, x2, y1, z1, r, g, bl, a);
		line(vc, e, x2, y1, z1, x2, y1, z2, r, g, bl, a);
		line(vc, e, x2, y1, z2, x1, y1, z2, r, g, bl, a);
		line(vc, e, x1, y1, z2, x1, y1, z1, r, g, bl, a);
		// top
		line(vc, e, x1, y2, z1, x2, y2, z1, r, g, bl, a);
		line(vc, e, x2, y2, z1, x2, y2, z2, r, g, bl, a);
		line(vc, e, x2, y2, z2, x1, y2, z2, r, g, bl, a);
		line(vc, e, x1, y2, z2, x1, y2, z1, r, g, bl, a);
		// pillars
		line(vc, e, x1, y1, z1, x1, y2, z1, r, g, bl, a);
		line(vc, e, x2, y1, z1, x2, y2, z1, r, g, bl, a);
		line(vc, e, x2, y1, z2, x2, y2, z2, r, g, bl, a);
		line(vc, e, x1, y1, z2, x1, y2, z2, r, g, bl, a);
	}

	private static void line(VertexConsumer vc, MatrixStack.Entry e,
			float x1, float y1, float z1, float x2, float y2, float z2,
			float r, float g, float b, float a) {
		float nx = x2 - x1, ny = y2 - y1, nz = z2 - z1;
		float len = MathHelper.sqrt(nx * nx + ny * ny + nz * nz);
		if (len == 0f) return;
		nx /= len; ny /= len; nz /= len;
		vc.vertex(e, x1, y1, z1).color(r, g, b, a).normal(e, nx, ny, nz);
		vc.vertex(e, x2, y2, z2).color(r, g, b, a).normal(e, nx, ny, nz);
	}
}
