package com.billadom.maidpatina;

import com.billadom.maidpatina.compat.JadeCompat;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod(MaidPatina.MOD_ID)
public final class MaidPatina {
    public static final String MOD_ID = "maidpatina";

    public MaidPatina() {
        if (ModList.get().isLoaded("jade")) {
            JadeCompat.register();
        }
    }
}
