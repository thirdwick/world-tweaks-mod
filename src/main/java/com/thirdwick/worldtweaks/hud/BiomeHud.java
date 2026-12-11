package com.thirdwick.worldtweaks.hud;

import cc.polyfrost.oneconfig.config.annotations.Switch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.BlockPos;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.List;
import java.util.Locale;

public class BiomeHud extends WorldTextHud {
    @Switch(name = "Show biome label", category = "Biome")
    public boolean showLabel = true;

    @Switch(name = "Show biome ID", category = "Biome")
    public boolean showBiomeId = false;

    @Switch(name = "Show player coordinates", category = "Biome")
    public boolean showCoordinates = false;

    @Switch(name = "Show temperature", category = "Biome")
    public boolean showTemperature = false;

    @Switch(name = "Show rainfall", category = "Biome")
    public boolean showRainfall = false;

    public BiomeHud() {
        super(8f, 52f);
        hudTitle = "Biome";
    }

    @Override
    protected void getLines(List<String> lines, boolean example) {
        if (example) {
            appendBiomeLines(lines, "Plains", 1, 0.8f, 0.4f, 128, -42);
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayerSP player = minecraft.thePlayer;
        if (player == null || minecraft.theWorld == null) {
            lines.add("Biome: no world");
            return;
        }
        BlockPos position = new BlockPos(player.posX, player.posY, player.posZ);
        BiomeGenBase biome = minecraft.theWorld.getBiomeGenForCoords(position);
        appendBiomeLines(lines, biome.biomeName, biome.biomeID, biome.getFloatTemperature(position),
                biome.getFloatRainfall(), position.getX(), position.getZ());
    }

    private void appendBiomeLines(List<String> lines, String biomeName, int biomeId, float temperature, float rainfall,
            int x, int z) {
        lines.add(showLabel ? "Biome: " + biomeName : biomeName);
        if (showBiomeId)
            lines.add("ID: " + biomeId);
        if (showCoordinates)
            lines.add("X: " + x + "  Z: " + z);
        if (showTemperature)
            lines.add(String.format(Locale.ROOT, "Temperature: %.2f", temperature));
        if (showRainfall)
            lines.add(String.format(Locale.ROOT, "Rainfall: %.2f", rainfall));
    }
}
