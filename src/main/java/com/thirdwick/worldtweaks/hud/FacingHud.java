package com.thirdwick.worldtweaks.hud;

import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;

import java.util.List;
import java.util.Locale;

public class FacingHud extends WorldTextHud {
    @Switch(name = "Show facing direction", category = "Facing")
    public boolean showFacing = true;

    @Switch(name = "Show axis direction", category = "Facing")
    public boolean showAxis = true;

    @Switch(name = "Show yaw angle", category = "Facing")
    public boolean showYaw = false;

    @Switch(name = "Show pitch angle", category = "Facing")
    public boolean showPitch = false;

    @Switch(name = "Show look direction", category = "Facing")
    public boolean showLookDirection = false;

    @Dropdown(name = "Direction format", options = { "4 directions", "8 directions",
            "Full names" }, category = "Facing")
    public int directionFormat = 2;

    public FacingHud() {
        super(8f, 80f);
        hudTitle = "Facing";
    }

    @Override
    protected void getLines(List<String> lines, boolean example) {
        if (example) {
            appendFacingLines(lines, 135f, -12f);
            return;
        }

        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player == null)
            return;
        appendFacingLines(lines, player.rotationYaw, player.rotationPitch);
    }

    private void appendFacingLines(List<String> lines, float yaw, float pitch) {
        int format = Math.max(0, Math.min(2, directionFormat));
        String cardinal = CompassHud.direction(yaw);
        if (showFacing) {
            String facing = format == 1 ? CompassHud.direction8(yaw) : cardinal;
            if (format == 2)
                facing = fullName(facing);
            lines.add("Direction: " + facing);
        }
        if (showAxis)
            lines.add("Axis: " + CompassHud.axis(cardinal));
        if (showYaw)
            lines.add(String.format(Locale.ROOT, "Yaw: %.1f deg", normalizeYaw(yaw)));
        if (showPitch)
            lines.add(String.format(Locale.ROOT, "Pitch: %.1f deg", pitch));
        if (showLookDirection) {
            lines.add("Looking: " + (pitch < -5f ? "up" : pitch > 5f ? "down" : "level"));
        }
    }

    private static String fullName(String direction) {
        switch (direction) {
        case "N":
            return "North";
        case "NE":
            return "North-East";
        case "E":
            return "East";
        case "SE":
            return "South-East";
        case "S":
            return "South";
        case "SW":
            return "South-West";
        case "W":
            return "West";
        default:
            return "North-West";
        }
    }

    private static float normalizeYaw(float yaw) {
        float normalized = yaw % 360f;
        return normalized < 0f ? normalized + 360f : normalized;
    }
}
