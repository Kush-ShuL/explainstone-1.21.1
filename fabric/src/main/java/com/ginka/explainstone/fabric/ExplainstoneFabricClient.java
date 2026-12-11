package com.ginka.explainstone.fabric;

import com.ginka.explainstone.Explainstone;
import com.ginka.explainstone.client.ClientSetup;

import net.fabricmc.api.ClientModInitializer;

public final class ExplainstoneFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientSetup.init(Explainstone.configDir);
    }
}
