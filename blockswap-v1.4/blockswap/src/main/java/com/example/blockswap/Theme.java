package com.example.blockswap;

import net.minecraft.client.gui.DrawContext;

/** Colours used by all Block Swap screens, read live from the settings. */
public final class Theme {
    private Theme() {}

    private static BlockSwapConfig.Settings s() { return BlockSwapConfig.data.settings; }

    public static int accent()    { return 0xFF000000 | (s().accentColor & 0xFFFFFF); }
    public static int panel()     { return 0xF2000000 | (s().panelColor & 0xFFFFFF); }
    public static int dim()       { return Math.max(0, Math.min(255, s().dimAlpha)) << 24; }
    public static int cell()      { return 0xFF000000 | mix(s().panelColor, 0xFFFFFF, 0.10f); }
    public static int cellHover() { return 0xFF000000 | mix(s().panelColor, s().accentColor, 0.55f); }
    public static int subtext()   { return 0xFF000000 | mix(s().panelColor, 0xFFFFFF, 0.65f); }

    /** Linear mix of two 0xRRGGBB colours; t=0 gives a, t=1 gives b. */
    public static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }

    public static void drawPanel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, panel());
        int ac = accent();
        ctx.fill(x, y, x + w, y + 1, ac);
        ctx.fill(x, y + h - 1, x + w, y + h, ac);
        ctx.fill(x, y, x + 1, y + h, ac);
        ctx.fill(x + w - 1, y, x + w, y + h, ac);
    }
}
