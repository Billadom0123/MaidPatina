package com.billadom.maidpatina;

import com.billadom.maidpatina.compat.ClothConfigCompat;
import com.billadom.maidpatina.compat.JadeCompat;
import com.billadom.maidpatina.config.MaidPatinaConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MaidPatina.MOD_ID)
public final class MaidPatina {
    public static final String MOD_ID = "maidpatina";
    public static final Logger LOGGER = LoggerFactory.getLogger(MaidPatina.class);

    public MaidPatina(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, MaidPatinaConfig.SPEC, "maidpatina-common.toml");
        // Optional integration: JadeCompat references Jade API classes, so it must not load when
        // Jade is absent (the JVM resolves those references only at class load).
        if (ModList.get().isLoaded("jade")) {
            JadeCompat.register();
        }
        // ClothConfigCompat references Cloth Config API types and TLM's AddClothConfigEvent, so it
        // is only loaded on the client when Cloth Config is present.
        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("cloth_config")) {
            ClothConfigCompat.register();
        }
    }
}
