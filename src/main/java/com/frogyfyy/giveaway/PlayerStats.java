package com.frogyfyy.giveaway;

/** Session statistics. Persistence and server economy integration are future work. */
public final class PlayerStats {
    private PlayerStats() {}
    public static int currentStreak = 0;
    public static int bestStreak = 0;
    public static long dailyProfit = 0L;
    public static long balance = 0L;
    public static void win() { currentStreak++; if (currentStreak > bestStreak) bestStreak = currentStreak; }
    public static void lose() { currentStreak--; }
    public static String compact(long value) {
        long abs = Math.abs(value);
        if (abs >= 1_000_000_000L) return String.format(java.util.Locale.ROOT, "%.2fB", value / 1_000_000_000.0);
        if (abs >= 1_000_000L) return String.format(java.util.Locale.ROOT, "%.0fM", value / 1_000_000.0);
        if (abs >= 1_000L) return String.format(java.util.Locale.ROOT, "%.1fK", value / 1_000.0);
        return Long.toString(value);
    }
}
