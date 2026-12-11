package com.thirdwick.worldtweaks;

import com.thirdwick.worldtweaks.config.WorldTweaksConfig;
import com.thirdwick.worldtweaks.feature.WorldTweaksController;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = WorldTweaksMod.MOD_ID, name = WorldTweaksMod.NAME, version = WorldTweaksMod.VERSION, clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class WorldTweaksMod {
    public static final String MOD_ID = "worldtweaks";
    public static final String NAME = "World Tweaks";
    public static final String VERSION = "1.0.0";

    public static WorldTweaksConfig config;

    @Mod.EventHandler
    public void onInitialize(FMLInitializationEvent event) {
        config = new WorldTweaksConfig();
        MinecraftForge.EVENT_BUS.register(new WorldTweaksController());
    }
}
