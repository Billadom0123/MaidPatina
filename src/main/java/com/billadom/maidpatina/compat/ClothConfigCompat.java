package com.billadom.maidpatina.compat;

import com.billadom.maidpatina.config.MaidPatinaConfig;
import com.github.tartaricacid.touhoulittlemaid.api.event.client.AddClothConfigEvent;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;

/**
 * Optional Cloth Config integration: appends a MaidPatina category to TLM's own config screen.
 * Registered only on the client and only when Cloth Config is loaded, since this class (and
 * TLM's AddClothConfigEvent) reference Cloth Config API types.
 */
public final class ClothConfigCompat {
    private ClothConfigCompat() {
    }

    public static void register() {
        // TLM 1.5.3 posts AddClothConfigEvent on the Forge event bus after building its own categories.
        MinecraftForge.EVENT_BUS.addListener(ClothConfigCompat::onAddClothConfig);
    }

    private static void onAddClothConfig(AddClothConfigEvent event) {
        ConfigBuilder root = event.getRoot();
        ConfigEntryBuilder entries = event.getEntryBuilder();
        ConfigCategory category = root.getOrCreateCategory(Component.translatable("config.maidpatina.title"));
        category.addEntry(entries.startDoubleField(
                        Component.translatable("config.maidpatina.advanced_honey_cooldown"),
                        MaidPatinaConfig.ADVANCED_HONEY_COOLDOWN_MINUTES.get())
                .setDefaultValue(MaidPatinaConfig.DEFAULT_ADVANCED_HONEY_COOLDOWN_MINUTES)
                .setMin(MaidPatinaConfig.MIN_ADVANCED_HONEY_COOLDOWN_MINUTES)
                .setMax(MaidPatinaConfig.MAX_ADVANCED_HONEY_COOLDOWN_MINUTES)
                .setTooltip(Component.translatable("config.maidpatina.advanced_honey_cooldown.tooltip"))
                .setSaveConsumer(MaidPatinaConfig.ADVANCED_HONEY_COOLDOWN_MINUTES::set)
                .build());
        root.setSavingRunnable(MaidPatinaConfig.SPEC::save);
    }
}
