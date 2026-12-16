package com.billadom.maidpatina;

import com.billadom.maidpatina.compat.JadeCompat;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MaidPatina.MOD_ID)
public final class MaidPatina {
    public static final String MOD_ID = "maidpatina";
    public static final Logger LOGGER = LoggerFactory.getLogger(MaidPatina.class);

    public MaidPatina() {
        // Optional integration: JadeCompat references Jade API classes, so it must not load when
        // Jade is absent (the JVM resolves those references only at class load).
        if (ModList.get().isLoaded("jade")) {
            JadeCompat.register();
        }
    }
}
