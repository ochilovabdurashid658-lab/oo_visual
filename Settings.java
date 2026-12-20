package oo.visuals;

import net.minecraft.entity.Entity;

public final class Settings {
	public static boolean hitboxEsp = false;
	public static boolean hitboxExpand = false;
	public static boolean sprint = false;
	public static boolean autoAim = false;
	public static boolean fpsBooster = false;
	public static boolean targetHud = true;
	public static boolean nametags = true;

	public static float hitboxSize = 0.3f;
	public static double aimRange = 4.2;
	public static float aimSpeed = 0.35f;
	public static double nametagRange = 18 * 16; // 18 chunk

	public static int swingMode = 0;
	public static final String[] SWING_NAMES = {"Vanilla", "Slash", "Stab", "Chop", "Spin", "Smooth"};

	public static final String CREDIT = "edit by Gemini";

	public static Entity lastTarget;
	public static long lastHit;

	private Settings() {}
}
