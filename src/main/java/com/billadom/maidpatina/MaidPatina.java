package com.billadom.maidpatina;

import com.billadom.maidpatina.compat.ClothConfigCompat;
import com.billadom.maidpatina.compat.JadeCompat;
import com.billadom.maidpatina.config.MaidPatinaConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(MaidPatina.MOD_ID)
public final class MaidPatina {
    public static final String MOD_ID = "maidpatina";

    public MaidPatina() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MaidPatinaConfig.SPEC, "maidpatina-common.toml");
        if (ModList.get().isLoaded("jade")) {
            JadeCompat.register();
        }
        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("cloth_config")) {
            ClothConfigCompat.register();
        }
    }
}
