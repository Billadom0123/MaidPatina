package com.billadom.maidpatina.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * MaidPatina's NeoForge config. The advanced honey cooldown is also shown in TLM's own config
 * screen through {@code compat/ClothConfigCompat}; both edit the same ConfigValue.
 */
public final class MaidPatinaConfig {
    public static final double DEFAULT_ADVANCED_HONEY_COOLDOWN_MINUTES = 5.0D;
    public static final double MIN_ADVANCED_HONEY_COOLDOWN_MINUTES = 0.0D;
    public static final double MAX_ADVANCED_HONEY_COOLDOWN_MINUTES = 1440.0D;

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue ADVANCED_HONEY_COOLDOWN_MINUTES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("advanced_honey");
        ADVANCED_HONEY_COOLDOWN_MINUTES = builder
                .comment("Cooldown in minutes before a bee can be used again by the Advanced Honey Gathering task.",
                        "Fractional values are allowed; 0 disables the cooldown.")
                .defineInRange("cooldown_minutes", DEFAULT_ADVANCED_HONEY_COOLDOWN_MINUTES,
                        MIN_ADVANCED_HONEY_COOLDOWN_MINUTES, MAX_ADVANCED_HONEY_COOLDOWN_MINUTES);
        builder.pop();
        SPEC = builder.build();
    }

    private MaidPatinaConfig() {
    }

    /**
     * The configured bee cooldown converted to ticks (minutes * 60 * 20).
     */
    public static int advancedHoneyCooldownTicks() {
        return (int) Math.round(ADVANCED_HONEY_COOLDOWN_MINUTES.get() * 60.0D * 20.0D);
    }
}
