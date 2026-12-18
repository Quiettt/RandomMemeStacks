package io.github.randommemestacks.forge;

import io.github.randommemestacks.core.ConfigManager;
import io.github.randommemestacks.mc1201.MemeCommands;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(RandomMemeStacksForge.MOD_ID)
public class RandomMemeStacksForge {
    public static final String MOD_ID = "random_meme_stacks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public RandomMemeStacksForge() {
        ConfigManager.setLogger(LOGGER::info);
        ConfigManager.init(FMLPaths.CONFIGDIR.get());
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        LOGGER.info("Random Meme Stacks (Forge 1.20.1) initialized!");
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        MemeCommands.register(event.getDispatcher());
    }
}
