package com.ginka.explainstone.fabric;

import com.ginka.explainstone.Explainstone;

import net.fabricmc.api.ModInitializer;

public final class ExplainstoneFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Explainstone.init();
    }
}
