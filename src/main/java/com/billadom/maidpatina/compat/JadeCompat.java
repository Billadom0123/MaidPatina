package com.billadom.maidpatina.compat;

import com.billadom.maidpatina.task.AdvancedHoneyTask;
import com.billadom.maidpatina.task.behavior.MaidAdvancedHoneyTask;
import com.github.tartaricacid.touhoulittlemaid.api.event.AddJadeInfoEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;
import snownee.jade.api.ITooltip;

import java.util.OptionalLong;

/**
 * Jade tooltip extension for the advanced honey task. TLM's MaidProvider fires AddJadeInfoEvent
 * right after its task-mode line and before the schedule line, so a line added here renders
 * directly below the "mode" line. This class references Jade API types and must only be loaded
 * when Jade is present: MaidPatina's constructor calls {@link #register()} only when
 * ModList.isLoaded("jade").
 */
public final class JadeCompat {
    private JadeCompat() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(JadeCompat::onAddJadeInfo);
    }

    private static void onAddJadeInfo(AddJadeInfoEvent event) {
        EntityMaid maid = event.getMaid();
        if (maid.getTask() == null || !AdvancedHoneyTask.UID.equals(maid.getTask().getUid())) {
            return;
        }

        OptionalLong remainingTicks = MaidAdvancedHoneyTask.getActiveCooldownTicks(maid.level().getGameTime());
        ITooltip tooltip = event.getTooltip();
        if (remainingTicks.isPresent()) {
            tooltip.add(Component.translatable("jade.maidpatina.advanced_honey_cd",
                    formatCountdown(remainingTicks.getAsLong())));
        } else {
            tooltip.add(Component.translatable("jade.maidpatina.advanced_honey_ready"));
        }
    }

    private static String formatCountdown(long ticks) {
        long seconds = ticks / 20;
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
