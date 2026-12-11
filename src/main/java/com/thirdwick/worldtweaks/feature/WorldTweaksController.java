package com.thirdwick.worldtweaks.feature;

import com.thirdwick.worldtweaks.WorldTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class WorldTweaksController {
    private transient boolean reportKeyWasDown;
    private transient WorldClient weatherWorld;
    private transient boolean originalRaining;
    private transient boolean originalThundering;
    private transient float originalRainStrength;
    private transient float originalThunderStrength;
    private transient boolean weatherOverrideActive;
    private transient WorldClient timeWorld;
    private transient long lastAppliedTime = Long.MIN_VALUE;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || WorldTweaksMod.config == null)
            return;

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null || minecraft.thePlayer == null) {
            reportKeyWasDown = false;
            restoreWeatherOverride();
            timeWorld = null;
            lastAppliedTime = Long.MIN_VALUE;
            return;
        }

        updateTime(minecraft.theWorld);
        updateWeather(minecraft);
        updateDistanceKey(minecraft);
    }

    private void updateTime(WorldClient world) {
        if (timeWorld != world) {
            timeWorld = world;
            lastAppliedTime = Long.MIN_VALUE;
        }

        if (!WorldTweaksMod.config.overrideWorldTime) {
            lastAppliedTime = Long.MIN_VALUE;
            return;
        }

        long configuredTime = WorldTweaksMod.config.getEffectiveWorldTime();
        boolean timeChanged = configuredTime != lastAppliedTime;
        if (timeChanged || WorldTweaksMod.config.freezeWorldTime) {
            world.getWorldInfo().setWorldTime(configuredTime);
            lastAppliedTime = configuredTime;
        }
    }

    private void updateWeather(Minecraft minecraft) {
        WorldClient world = minecraft.theWorld;
        if (!WorldTweaksMod.config.overrideWeather) {
            restoreWeatherOverride();
            return;
        }

        if (!weatherOverrideActive || weatherWorld != world) {
            restoreWeatherOverride();
            weatherWorld = world;
            originalRaining = world.getWorldInfo().isRaining();
            originalThundering = world.getWorldInfo().isThundering();
            originalRainStrength = world.getRainStrength(1f);
            originalThunderStrength = world.getThunderStrength(1f);
            weatherOverrideActive = true;
        }

        int weather = WorldTweaksMod.config.weather;
        boolean raining = weather != 0;
        boolean thundering = weather == 2;
        float rainStrength = Math.max(0f, Math.min(1f, WorldTweaksMod.config.rainStrength));
        float thunderStrength = Math.max(0f, Math.min(1f, WorldTweaksMod.config.thunderStrength));
        world.getWorldInfo().setRaining(raining);
        world.getWorldInfo().setThundering(thundering);
        world.setRainStrength(raining ? rainStrength : 0f);
        world.setThunderStrength(thundering ? thunderStrength : 0f);
    }

    private void restoreWeatherOverride() {
        if (!weatherOverrideActive || weatherWorld == null)
            return;

        weatherWorld.getWorldInfo().setRaining(originalRaining);
        weatherWorld.getWorldInfo().setThundering(originalThundering);
        weatherWorld.setRainStrength(originalRainStrength);
        weatherWorld.setThunderStrength(originalThunderStrength);
        weatherOverrideActive = false;
        weatherWorld = null;
    }

    private void updateDistanceKey(Minecraft minecraft) {
        boolean inGameplay = minecraft.currentScreen == null && minecraft.inGameHasFocus;
        boolean down = inGameplay && WorldTweaksMod.config.reportDistanceKey.isActive();
        if (down && !reportKeyWasDown) {
            BlockTarget target = BlockTarget.find(minecraft, WorldTweaksMod.config.targetRange);
            if (target == null) {
                minecraft.thePlayer.addChatMessage(new ChatComponentText("World Tweaks: no block targeted."));
            } else {
                minecraft.thePlayer.sendChatMessage(target.toChatMessage(WorldTweaksMod.config.chatMessageFormat,
                        WorldTweaksMod.config.includeTargetCoordinatesInChat));
            }
        }
        reportKeyWasDown = down;
    }
}
