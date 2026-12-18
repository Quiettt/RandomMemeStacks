package io.github.randommemestacks.neoforge;

import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.mc12111.MemeCommands;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(RandomMemeStacksNeoForge.MOD_ID)
public class RandomMemeStacksNeoForge {
    public static final String MOD_ID = "random_meme_stacks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public RandomMemeStacksNeoForge(IEventBus modBus) {
        ConfigManager.setLogger(LOGGER::info);
        ConfigManager.init(FMLPaths.CONFIGDIR.get());
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        LOGGER.info("Random Meme Stacks (NeoForge 1.21.11) initialized!");
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        MemeCommands.register(event.getDispatcher());
    }
}
