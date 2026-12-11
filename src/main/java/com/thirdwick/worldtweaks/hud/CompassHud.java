package com.thirdwick.worldtweaks.hud;

import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MathHelper;

import java.util.List;

public class CompassHud extends WorldTextHud {
    private static final transient String[] CARDINAL_POINTS = { "N", "E", "S", "W" };
    private static final transient String[] INTERCARDINAL_POINTS = { "N", "NE", "E", "SE", "S", "SW", "W", "NW" };

    @Switch(name = "Show compass rose", category = "Compass")
    public boolean showCompassRose = true;

    @Switch(name = "Mark current heading on the compass", category = "Compass")
    public boolean showHeadingMarker = true;

    @Dropdown(name = "Compass detail", options = { "4 directions", "8 directions" }, category = "Compass")
    public int compassDetail = 1;

    @Switch(name = "Show coordinates", category = "Compass")
    public boolean showCoordinates = true;

    @Switch(name = "Show axis", category = "Compass")
    public boolean showAxis = false;

    @Switch(name = "Show X coordinate", category = "Compass")
    public boolean showX = true;

    @Switch(name = "Show Y coordinate", category = "Compass")
    public boolean showY = true;

    @Switch(name = "Show Z coordinate", category = "Compass")
    public boolean showZ = true;

    @Dropdown(name = "Coordinate format", options = { "Labeled", "Compact", "Comma-separated" }, category = "Compass")
    public int coordinateFormat = 0;

    public CompassHud() {
        super(8f, 8f);
        hudTitle = "Compass";
    }

    @Override
    protected void getLines(List<String> lines, boolean example) {
        if (example) {
            appendCompassLines(lines, 180f, 128, 64, -42);
            return;
        }

        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return;
        }

        appendCompassLines(lines, player.rotationYaw, MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ));
    }

    private void appendCompassLines(List<String> lines, float yaw, int x, int y, int z) {
        int detail = Math.max(0, Math.min(1, compassDetail));
        if (showCompassRose) {
            String[] points = detail == 1 ? INTERCARDINAL_POINTS : CARDINAL_POINTS;
            int currentHeading = headingIndex(yaw, points.length);
            StringBuilder rose = new StringBuilder();
            for (int i = 0; i < points.length; i++) {
                if (i > 0)
                    rose.append("   ");
                if (showHeadingMarker && i == currentHeading) {
                    rose.append('[').append(points[i]).append(']');
                } else {
                    rose.append(points[i]);
                }
            }
            lines.add(rose.toString());
        }

        if (showAxis) {
            String cardinal = direction(yaw);
            lines.add("Axis: " + axis(cardinal));
        }

        if (showCoordinates) {
            String coordinates = formatCoordinates(x, y, z);
            if (!coordinates.isEmpty())
                lines.add(coordinates);
        }
    }

    private String formatCoordinates(int x, int y, int z) {
        StringBuilder coordinates = new StringBuilder();
        int format = Math.max(0, Math.min(2, coordinateFormat));
        appendCoordinate(coordinates, showX, "X", x, format);
        appendCoordinate(coordinates, showY, "Y", y, format);
        appendCoordinate(coordinates, showZ, "Z", z, format);
        return coordinates.toString();
    }

    private void appendCoordinate(StringBuilder coordinates, boolean visible, String axis, int value, int format) {
        if (!visible)
            return;
        if (coordinates.length() > 0)
            coordinates.append(format == 2 ? ", " : "  ");
        if (format == 0) {
            coordinates.append(axis).append(": ").append(value);
        } else if (format == 1) {
            coordinates.append(axis).append(value);
        } else {
            coordinates.append(value);
        }
    }

    public static String direction(float yaw) {
        return INTERCARDINAL_POINTS[headingIndex(yaw, 4) * 2];
    }

    public static String direction8(float yaw) {
        return INTERCARDINAL_POINTS[headingIndex(yaw, 8)];
    }

    public static String axis(String direction) {
        switch (direction) {
        case "N":
            return "Z-";
        case "E":
            return "X+";
        case "S":
            return "Z+";
        default:
            return "X-";
        }
    }

    private static int headingIndex(float yaw, int pointCount) {
        return MathHelper.floor_double(yaw / (360.0F / pointCount) + 0.5D + pointCount / 2.0D) & (pointCount - 1);
    }
}
