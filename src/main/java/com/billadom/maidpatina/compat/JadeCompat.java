package com.billadom.maidpatina.compat;

import com.billadom.maidpatina.task.AdvancedHoneyTask;
import com.billadom.maidpatina.task.behavior.MaidAdvancedHoneyTask;
import com.github.tartaricacid.touhoulittlemaid.api.event.AddJadeInfoEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import snownee.jade.api.ITooltip;

import java.util.OptionalLong;

/**
 * Optional Jade integration: shows the Advanced Honey Gathering cooldown directly below TLM's
 * "mode" line. Registered only when Jade is loaded, so this class never loads without it.
 */
public final class JadeCompat {
    private JadeCompat() {
    }

    public static void register() {
        // TLM 1.5.3 fires AddJadeInfoEvent on the Forge event bus right after its task-mode line.
        MinecraftForge.EVENT_BUS.addListener(JadeCompat::onAddJadeInfo);
    }

    private static void onAddJadeInfo(AddJadeInfoEvent event) {
        EntityMaid maid = event.getMaid();
        if (maid.getTask() == null || !AdvancedHoneyTask.UID.equals(maid.getTask().getUid())) {
            return;
        }
        OptionalLong remaining = MaidAdvancedHoneyTask.getActiveCooldownTicks(maid.level().getGameTime());
        ITooltip tooltip = event.getTooltip();
        if (remaining.isPresent()) {
            tooltip.add(Component.translatable("jade.maidpatina.advanced_honey_cd",
                    formatCountdown(remaining.getAsLong())));
        } else {
            tooltip.add(Component.translatable("jade.maidpatina.advanced_honey_ready"));
        }
    }

    private static String formatCountdown(long ticks) {
        long seconds = ticks / 20L;
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
