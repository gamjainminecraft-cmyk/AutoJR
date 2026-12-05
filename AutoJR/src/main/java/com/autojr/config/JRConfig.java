package com.autojr.config;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * Persistent configuration for AutoJR.
 * Values are saved to config/autojr.cfg automatically.
 */
public final class JRConfig {

    private static Configuration config;

    // ── Defaults ──────────────────────────────────────────────────────────────
    private static final int     DEFAULT_MIN_DELAY  = 4;
    private static final int     DEFAULT_MAX_DELAY  = 10;
    private static final double  DEFAULT_CHANCE     = 85.0;
    private static final boolean DEFAULT_ENABLED    = true;

    // ── Live values ───────────────────────────────────────────────────────────
    private static int     minDelay;
    private static int     maxDelay;
    private static double  chance;
    private static boolean enabled;

    private JRConfig() {}

    public static void load(File configFile) {
        config  = new Configuration(configFile);
        config.load();

        minDelay = config.getInt(
            "minDelay", Configuration.CATEGORY_GENERAL,
            DEFAULT_MIN_DELAY, 0, 10_000,
            "Minimum delay in milliseconds before the jump is triggered after damage."
        );
        maxDelay = config.getInt(
            "maxDelay", Configuration.CATEGORY_GENERAL,
            DEFAULT_MAX_DELAY, 0, 10_000,
            "Maximum delay in milliseconds before the jump is triggered after damage."
        );
        chance = config.getFloat(
            "chance", Configuration.CATEGORY_GENERAL,
            (float) DEFAULT_CHANCE, 0f, 100f,
            "Percentage chance (0-100) that the AutoJR activates on each damage event."
        );
        enabled = config.getBoolean(
            "enabled", Configuration.CATEGORY_GENERAL,
            DEFAULT_ENABLED,
            "Whether AutoJR is active."
        );

        // Ensure minDelay <= maxDelay after loading
        if (minDelay > maxDelay) {
            maxDelay = minDelay;
        }

        if (config.hasChanged()) {
            config.save();
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public static int     getMinDelay() { return minDelay; }
    public static int     getMaxDelay() { return maxDelay; }
    public static double  getChance()   { return chance;   }
    public static boolean isEnabled()   { return enabled;  }

    // ── Setters (save immediately) ────────────────────────────────────────────

    public static void setMinDelay(int value) {
        minDelay = value;
        if (maxDelay < minDelay) maxDelay = minDelay;
        persist();
    }

    public static void setMaxDelay(int value) {
        maxDelay = value;
        if (minDelay > maxDelay) minDelay = maxDelay;
        persist();
    }

    public static void setChance(double value) {
        chance = value;
        persist();
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        persist();
    }

    public static void toggleEnabled() {
        setEnabled(!enabled);
    }

    // ── Persistence ───────────────────────────────────────────────────────────

    private static void persist() {
        if (config == null) return;
        config.get(Configuration.CATEGORY_GENERAL, "minDelay", DEFAULT_MIN_DELAY).set(minDelay);
        config.get(Configuration.CATEGORY_GENERAL, "maxDelay", DEFAULT_MAX_DELAY).set(maxDelay);
        config.get(Configuration.CATEGORY_GENERAL, "chance",   (float) DEFAULT_CHANCE).set((float) chance);
        config.get(Configuration.CATEGORY_GENERAL, "enabled",  DEFAULT_ENABLED).set(enabled);
        config.save();
    }
}
