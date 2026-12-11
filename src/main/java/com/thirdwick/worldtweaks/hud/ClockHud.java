package com.thirdwick.worldtweaks.hud;

import cc.polyfrost.oneconfig.config.annotations.Text;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import com.thirdwick.worldtweaks.WorldTweaksMod;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.Locale;

public class ClockHud extends WorldTextHud {
    @Switch(name = "Show Minecraft time", category = "Clocks")
    public boolean showWorldTime = true;

    @Switch(name = "Show real-world time", category = "Clocks")
    public boolean showRealTime = true;

    @Switch(name = "Show seconds", category = "Clocks")
    public boolean showSeconds = false;

    @Switch(name = "Show in-game day number", category = "Clocks")
    public boolean showDayNumber = false;

    @Text(name = "Minecraft clock label", placeholder = "Minecraft", category = "Clocks")
    public String worldTimeLabel = "Minecraft";

    @Text(name = "Real-time clock label", placeholder = "Local", category = "Clocks")
    public String realTimeLabel = "Local";

    @Text(name = "Day label", placeholder = "Day", category = "Clocks")
    public String dayLabel = "Day";

    public ClockHud() {
        super(8f, 24f);
        hudTitle = "Clock";
    }

    @Override
    protected void getLines(List<String> lines, boolean example) {
        if (example) {
            if (showWorldTime) {
                appendLabeled(lines, worldTimeLabel, formatWorldTime(6000L, use12HourWorldFormat()));
                if (showDayNumber)
                    appendLabeled(lines, dayLabel, "1");
            }
            if (showRealTime) {
                appendLabeled(lines, realTimeLabel, formatClock(16, 30, 0, use12HourRealFormat()));
            }
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (showWorldTime && minecraft.theWorld != null) {
            long worldTime = minecraft.theWorld.getWorldTime();
            appendLabeled(lines, worldTimeLabel, formatWorldTime(worldTime, use12HourWorldFormat()));
            if (showDayNumber) {
                appendLabeled(lines, dayLabel, String.valueOf(Math.floorDiv(worldTime, 24000L) + 1L));
            }
        }
        if (showRealTime) {
            java.time.LocalTime now = java.time.LocalTime.now();
            appendLabeled(lines, realTimeLabel,
                    formatClock(now.getHour(), now.getMinute(), now.getSecond(), use12HourRealFormat()));
        }
    }

    private boolean use12HourRealFormat() {
        return WorldTweaksMod.config != null && WorldTweaksMod.config.realTimeFormat == 1;
    }

    private boolean use12HourWorldFormat() {
        return WorldTweaksMod.config != null && WorldTweaksMod.config.worldTimeFormat == 1;
    }

    private String formatWorldTime(long worldTime, boolean twelveHour) {
        long ticks = Math.floorMod(worldTime, 24000L);
        int minutesOfDay = (int) (((ticks + 6000L) % 24000L) * 60L / 1000L);
        int seconds = showSeconds ? (int) (ticks % 1000L * 60L / 1000L) : 0;
        return formatClock(minutesOfDay / 60, minutesOfDay % 60, seconds, twelveHour);
    }

    private String formatClock(int hour, int minute, int second, boolean twelveHour) {
        if (!twelveHour) {
            return showSeconds ? String.format(Locale.ROOT, "%02d:%02d:%02d", hour, minute, second)
                    : String.format(Locale.ROOT, "%02d:%02d", hour, minute);
        }

        String suffix = hour < 12 ? "AM" : "PM";
        int hour12 = hour % 12;
        if (hour12 == 0)
            hour12 = 12;
        return showSeconds ? String.format(Locale.ROOT, "%d:%02d:%02d %s", hour12, minute, second, suffix)
                : String.format(Locale.ROOT, "%d:%02d %s", hour12, minute, suffix);
    }

    private static void appendLabeled(List<String> lines, String label, String value) {
        String cleanLabel = label == null ? "" : label.trim();
        lines.add(cleanLabel.isEmpty() ? value : cleanLabel + ": " + value);
    }
}
