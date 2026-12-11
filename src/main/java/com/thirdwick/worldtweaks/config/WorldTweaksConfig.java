package com.thirdwick.worldtweaks.config;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.annotations.KeyBind;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneKeyBind;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import com.thirdwick.worldtweaks.WorldTweaksMod;
import com.thirdwick.worldtweaks.hud.BiomeHud;
import com.thirdwick.worldtweaks.hud.BlockDistanceHud;
import com.thirdwick.worldtweaks.hud.ClockHud;
import com.thirdwick.worldtweaks.hud.CompassHud;
import com.thirdwick.worldtweaks.hud.FacingHud;

public class WorldTweaksConfig extends Config {
    @HUD(name = "Block Distance", category = "Distance")
    public BlockDistanceHud blockDistanceHud = new BlockDistanceHud();

    @KeyBind(name = "Send distance and direction to chat", description = "Reports the block currently targeted by your crosshair.", category = "Distance")
    public OneKeyBind reportDistanceKey = new OneKeyBind();

    @KeyBind(name = "Hold to show distance HUD", description = "Hold this key to display the Block Distance HUD when hold-to-show is enabled.", category = "Distance")
    public OneKeyBind showDistanceKey = new OneKeyBind();

    @Slider(name = "Target range", min = 1f, max = 256f, step = 1, description = "Maximum ray-trace distance used to find the block you are looking at.", category = "Distance")
    public float targetRange = 64f;

    @Dropdown(name = "Chat message format", options = { "26 blocks west", "west 26 blocks",
            "26 west" }, category = "Distance")
    public int chatMessageFormat = 0;

    @Switch(name = "Include target coordinates in chat", category = "Distance")
    public boolean includeTargetCoordinatesInChat = false;

    @HUD(name = "Compass and Coordinates", category = "Compass")
    public CompassHud compassHud = new CompassHud();

    @HUD(name = "Direction Facing", category = "Facing")
    public FacingHud facingHud = new FacingHud();

    @HUD(name = "World and Real Time", category = "Clocks")
    public ClockHud clockHud = new ClockHud();

    @Dropdown(name = "Real-time format", options = { "24-hour", "12-hour" }, category = "Clocks")
    public int realTimeFormat = 0;

    @Dropdown(name = "Minecraft clock format", options = { "24-hour", "12-hour" }, category = "Clocks")
    public int worldTimeFormat = 0;

    @HUD(name = "Biome", category = "Biome")
    public BiomeHud biomeHud = new BiomeHud();

    @Switch(name = "Override world time", description = "Changes only the client world's displayed time; it does not send time changes to the server.", category = "Time & Weather")
    public boolean overrideWorldTime = false;

    @Switch(name = "Freeze selected time", description = "Keeps the selected time in place instead of letting it advance locally.", category = "Time & Weather")
    public boolean freezeWorldTime = true;

    @Slider(name = "Time of day (ticks)", min = 0f, max = 23999f, step = 1, description = "Used when Time preset is Custom. 0 is 06:00, 6000 is noon, 12000 is 18:00, and 18000 is midnight.", category = "Time & Weather")
    public float worldTime = 6000f;

    @Dropdown(name = "Time preset", options = { "Custom", "Dawn", "Morning", "Noon", "Sunset", "Night",
            "Midnight" }, category = "Time & Weather")
    public int timePreset = 3;

    @Switch(name = "Override weather", description = "Changes only the client world's weather; it does not send weather changes to the server.", category = "Time & Weather")
    public boolean overrideWeather = false;

    @Dropdown(name = "Weather", options = { "Clear", "Rain", "Thunderstorm" }, category = "Time & Weather")
    public int weather = 0;

    @Slider(name = "Rain strength", min = 0f, max = 1f, step = 0, description = "Adjusts how strong locally rendered rain appears.", category = "Time & Weather")
    public float rainStrength = 1f;

    @Slider(name = "Thunder strength", min = 0f, max = 1f, step = 0, description = "Adjusts thunderstorm intensity in the client world.", category = "Time & Weather")
    public float thunderStrength = 1f;

    public WorldTweaksConfig() {
        super(new Mod(WorldTweaksMod.NAME, ModType.UTIL_QOL), "worldtweaks.json");
        initialize();
        blockDistanceHud.setConfig(this);
        compassHud.setConfig(this);
        facingHud.setConfig(this);
        clockHud.setConfig(this);
        biomeHud.setConfig(this);
    }

    @Override
    public void load() {
        super.load();
        targetRange = clamp(targetRange, 1f, 256f);
        worldTime = clamp(worldTime, 0f, 23999f);
        rainStrength = clamp(rainStrength, 0f, 1f);
        thunderStrength = clamp(thunderStrength, 0f, 1f);
        if (realTimeFormat < 0 || realTimeFormat > 1)
            realTimeFormat = 0;
        if (worldTimeFormat < 0 || worldTimeFormat > 1)
            worldTimeFormat = 0;
        if (chatMessageFormat < 0 || chatMessageFormat > 2)
            chatMessageFormat = 0;
        if (timePreset < 0 || timePreset > 6)
            timePreset = 0;
        if (weather < 0 || weather > 2)
            weather = 0;
    }

    public long getEffectiveWorldTime() {
        switch (timePreset) {
        case 1:
            return 0L;
        case 2:
            return 3000L;
        case 3:
            return 6000L;
        case 4:
            return 12000L;
        case 5:
            return 15000L;
        case 6:
            return 18000L;
        default:
            return (long) clamp(worldTime, 0f, 23999f);
        }
    }

    private static float clamp(float value, float min, float max) {
        if (Float.isNaN(value) || Float.isInfinite(value))
            return min;
        return Math.max(min, Math.min(max, value));
    }
}
