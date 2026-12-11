package com.ginka.explainstone.neoforge;

import com.ginka.explainstone.Explainstone;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(Explainstone.MODID)
public final class ExplainstoneNeoForge {

    public ExplainstoneNeoForge() {
        Explainstone.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ExplainstoneNeoForgeClient.init();
        }
    }
}
