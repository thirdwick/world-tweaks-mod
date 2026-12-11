package com.thirdwick.worldtweaks.hud;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Color;
import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.annotations.Text;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.TextRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

abstract class WorldTextHud extends BasicHud {
    @Text(name = "HUD title", placeholder = "Custom title", description = "Shown above this HUD's information.", category = "Display", subcategory = "Text style")
    public String hudTitle = "";

    @Switch(name = "Show title", category = "Display", subcategory = "Text style")
    public boolean showTitle = true;

    @Color(name = "Text color", category = "Display", subcategory = "Text style")
    public OneColor color = new OneColor(255, 255, 255);

    @Color(name = "Title color", category = "Display", subcategory = "Text style")
    public OneColor titleColor = new OneColor(255, 210, 105);

    @Dropdown(name = "Text shadow", options = { "None", "Shadow",
            "Full shadow" }, category = "Display", subcategory = "Text style")
    public int textType = 1;

    @Dropdown(name = "Text alignment", options = { "Left", "Center",
            "Right" }, category = "Display", subcategory = "Text style")
    public int textAlignment = 0;

    @Slider(name = "Font size", min = 8f, max = 32f, step = 1, category = "Display", subcategory = "Text style")
    public float fontSize = 12f;

    @Slider(name = "Line spacing", min = 0f, max = 16f, step = 1, category = "Display", subcategory = "Text style")
    public float lineSpacing = 2f;

    private transient boolean runtimeReady;
    private transient List<String> cachedLines = Collections.emptyList();

    WorldTextHud(float x, float y) {
        super(true, x, y, 1f, false, false, 0f, 0f, 0f, new OneColor(0, 0, 0, 120), false, 1f,
                new OneColor(255, 255, 255));
        runtimeReady = true;
    }

    protected abstract void getLines(List<String> lines, boolean example);

    @Override
    public void setConfig(Config config) {
        super.setConfig(config);
        cachedLines = makeLines(true);
        position.setSize(getWidth(scale, true) + paddingX * scale * 2f, getHeight(scale, true) + paddingY * scale * 2f);
    }

    @Override
    protected void preRender(boolean example) {
        cachedLines = makeLines(example);
    }

    @Override
    protected void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        List<String> lines = cachedLines;
        if (lines == null || lines.isEmpty())
            return;
        float textScale = scale * getFontSize() / 12f;
        float maximumWidth = getWidth(scale, example);
        float lineHeight = lineHeight();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            float lineWidth = measure(line, textScale);
            float lineX = x;
            if (textAlignment == 1) {
                lineX += Math.max(0f, (maximumWidth - lineWidth) / 2f);
            } else if (textAlignment == 2) {
                lineX += Math.max(0f, maximumWidth - lineWidth);
            }

            boolean isTitle = showTitle && hudTitle != null && !hudTitle.trim().isEmpty() && i == 0;
            OneColor color = isTitle ? safeColor(titleColor, 0xFFFFD269) : safeColor(this.color, 0xFFFFFFFF);
            TextRenderer.drawScaledString(line, lineX, y + i * lineHeight * scale, color.getRGB(),
                    TextRenderer.TextType.toType(getTextShadow()), textScale);
        }
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        float width = 0f;
        if (cachedLines == null)
            return width;
        float textScale = scale * getFontSize() / 12f;
        for (String line : cachedLines) {
            width = Math.max(width, measure(line, textScale));
        }
        return width;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        if (cachedLines == null)
            return 0f;
        int lineCount = cachedLines.size();
        if (lineCount == 0)
            return 0f;
        return (lineCount * lineHeight() - getLineSpacing()) * scale;
    }

    private List<String> makeLines(boolean example) {
        List<String> lines = new ArrayList<>();
        if (!runtimeReady)
            return lines;
        if (showTitle && hudTitle != null && !hudTitle.trim().isEmpty()) {
            lines.add(hudTitle.trim());
        }
        getLines(lines, example);
        return lines;
    }

    private float measure(String text, float scale) {
        FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
        float width = font == null ? text.length() * 6f : font.getStringWidth(text);
        return width * scale;
    }

    private float getFontSize() {
        return !Float.isNaN(fontSize) && !Float.isInfinite(fontSize) ? Math.max(8f, Math.min(32f, fontSize)) : 12f;
    }

    private float getLineSpacing() {
        return !Float.isNaN(lineSpacing) && !Float.isInfinite(lineSpacing) ? Math.max(0f, Math.min(16f, lineSpacing))
                : 2f;
    }

    private float lineHeight() {
        return getFontSize() + getLineSpacing();
    }

    private int getTextShadow() {
        return Math.max(0, Math.min(2, textType));
    }

    private static OneColor safeColor(OneColor color, int fallback) {
        return color == null ? new OneColor(fallback) : color;
    }
}
