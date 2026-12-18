package io.github.randommemestacks.fabric;

import net.fabricmc.api.ClientModInitializer;

public class RandomMemeStacksFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // HUD count scaling & tooltips are driven via shared Mixins.
    }
}
