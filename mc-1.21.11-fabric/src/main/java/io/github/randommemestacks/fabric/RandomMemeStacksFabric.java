package io.github.randommemestacks.fabric;

import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.mc12111.MemeCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RandomMemeStacksFabric implements ModInitializer {
    public static final String MOD_ID = "random_meme_stacks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ConfigManager.setLogger(LOGGER::info);
        ConfigManager.init(FabricLoader.getInstance().getConfigDir());
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                MemeCommands.register(dispatcher)
        );
        LOGGER.info("Random Meme Stacks (Fabric 1.21.11) initialized!");
    }
}
