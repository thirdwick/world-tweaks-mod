package com.thirdwick.worldtweaks.hud;

import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import com.thirdwick.worldtweaks.WorldTweaksMod;
import com.thirdwick.worldtweaks.feature.BlockTarget;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.Locale;

public class BlockDistanceHud extends WorldTextHud {
    @Switch(name = "Show distance", category = "Distance")
    public boolean showDistance = true;

    @Switch(name = "Only show while hold key is pressed", description = "Hides this HUD until the configured hold key is pressed.", category = "Distance")
    public boolean onlyShowWhileKeyHeld = false;

    @Switch(name = "Show direction", category = "Distance")
    public boolean showDirection = true;

    @Switch(name = "Show target coordinates", category = "Distance")
    public boolean showTargetCoordinates = false;

    @Switch(name = "Show a message when no block is targeted", category = "Distance")
    public boolean showNoTargetMessage = true;

    @Dropdown(name = "Distance precision", options = { "Whole blocks", "1 decimal",
            "2 decimals" }, category = "Distance")
    public int distancePrecision = 1;

    @Dropdown(name = "Distance units", options = { "Blocks", "Meters" }, category = "Distance")
    public int distanceUnits = 0;

    public BlockDistanceHud() {
        super(8f, 64f);
        hudTitle = "Distance";
    }

    @Override
    protected void getLines(List<String> lines, boolean example) {
        if (example) {
            appendTargetLines(lines, 18.4D, "west", "128, 64, -42");
            return;
        }

        if (onlyShowWhileKeyHeld && !isHoldKeyPressed())
            return;

        float range = WorldTweaksMod.config == null ? 64f : WorldTweaksMod.config.targetRange;
        BlockTarget target = BlockTarget.find(Minecraft.getMinecraft(), range);
        if (target == null) {
            if (showNoTargetMessage)
                lines.add("No block in range");
            return;
        }
        appendTargetLines(lines, target.getDistance(), target.getDirection(),
                target.getBlockPos().getX() + ", " + target.getBlockPos().getY() + ", " + target.getBlockPos().getZ());
    }

    private boolean isHoldKeyPressed() {
        Minecraft minecraft = Minecraft.getMinecraft();
        return WorldTweaksMod.config != null && minecraft.currentScreen == null && minecraft.inGameHasFocus
                && WorldTweaksMod.config.showDistanceKey.isActive();
    }

    private void appendTargetLines(List<String> lines, double distance, String direction, String coordinates) {
        if (showDistance) {
            int precision = Math.max(0, Math.min(2, distancePrecision));
            String unit = distanceUnits == 1 ? "m" : "blocks";
            lines.add(String.format(Locale.ROOT, "%." + precision + "f %s", distance, unit));
        }
        if (showDirection)
            lines.add("Direction: " + direction);
        if (showTargetCoordinates)
            lines.add("Block: " + coordinates);
    }
}
