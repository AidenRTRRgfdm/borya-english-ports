package net.donila.friend.compat;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;

public final class WorldTime {
    private WorldTime() {}
    public static long dayTime(Level level) { return level.getDayTime(); }
    public static boolean isBright(Level level) { return level.getSkyDarken() < 4 && !level.dimensionType().hasFixedTime(); }
    public static boolean isDark(Level level) { return !level.dimensionType().hasFixedTime() && !isBright(level); }
    public static double sunAngle(Level level) { return Math.toRadians(level.environmentAttributes().getDimensionValue(EnvironmentAttributes.SUN_ANGLE)); }
    public static int moon(Level level) { return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.MOON_PHASE).index(); }
}
