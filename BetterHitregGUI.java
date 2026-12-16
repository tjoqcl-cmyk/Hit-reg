package net.vansen.betterhitreggui;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.vansen.betterhitreggui.command.HitregGuiCommand;
import net.vansen.betterhitreggui.event.HitregHandler;
import org.lwjgl.input.Keyboard;

import java.io.File;

@Mod(modid = BetterHitregGUI.MODID, version = BetterHitregGUI.VERSION, clientSideOnly = true)
public class BetterHitregGUI {
    public static final String MODID = "betterhitreggui";
    public static final String VERSION = "1.0.0";

    private static Configuration config;
    private static final HitregHandler HANDLER = new HitregHandler();
    public static KeyBinding openMenuKey;
    public static KeyBinding toggleModKey;

    public static HitregHandler getHandler() {
        return HANDLER;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configFile = new File(event.getModConfigurationDirectory(), "betterhitreggui.cfg");
        config = new Configuration(configFile);
        loadConfig();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        openMenuKey = new KeyBinding("Open Hitreg Menu", Keyboard.KEY_P, "BetterHitreg GUI");
        toggleModKey = new KeyBinding("Toggle Hitreg On/Off", Keyboard.KEY_H, "BetterHitreg GUI");
        ClientRegistry.registerKeyBinding(openMenuKey);
        ClientRegistry.registerKeyBinding(toggleModKey);

        MinecraftForge.EVENT_BUS.register(HANDLER);
        ClientCommandHandler.instance.registerCommand(new HitregGuiCommand());
    }

    public static void loadConfig() {
        if (config == null) return;
        config.load();
        HANDLER.setMasterEnabled(config.getBoolean("masterEnabled", "general", true, "Enable or disable BetterHitreg"));
        HANDLER.setZeroMissDelay(config.getBoolean("zeroMissDelay", "general", true, "Remove 10-tick miss click delay"));
        HANDLER.setInstantRaytrace(config.getBoolean("instantRaytrace", "general", true, "Refresh crosshair raytrace immediately on click"));
        HANDLER.setShowHud(config.getBoolean("showHud", "general", true, "Show status indicator on screen"));
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static void saveConfig() {
        if (config == null) return;
        config.get("general", "masterEnabled", true).set(HANDLER.isMasterEnabled());
        config.get("general", "zeroMissDelay", true).set(HANDLER.isZeroMissDelay());
        config.get("general", "instantRaytrace", true).set(HANDLER.isInstantRaytrace());
        config.get("general", "showHud", true).set(HANDLER.isShowHud());
        config.save();
    }
}
