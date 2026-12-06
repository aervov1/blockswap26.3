package com.example.blockswap;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Settings: inventory options + GUI colours. Opened with ' or from Mod Menu. */
public class SettingsScreen extends Screen {
    private static final int PANEL_W = 320, PANEL_H = 210, SW = 14, GAP = 4;
    private static final int[] ACCENTS = {0xE8508F, 0xA855F7, 0x3B82F6, 0x22C55E, 0xF59E0B, 0xEF4444, 0x14B8A6, 0xE5E7EB};
    private static final int[] PANELS  = {0x140F1C, 0x0F1218, 0x111111, 0x1B1423, 0x10201A, 0x2A1414, 0x1E1E24, 0x261C10};
    private static final int[] DIMS = {0, 90, 176, 230};
    private static final String[] DIM_NAMES = {"Off", "Light", "Medium", "Dark"};

    private final Screen parent;
    private int left, top;
    private TextFieldWidget accentField, panelField;
    private final boolean worldAtOpen;
    private final boolean enabledAtOpen;

    public SettingsScreen(Screen parent) {
        super(Text.literal("Block Swap Settings"));
        this.parent = parent;
        this.worldAtOpen = BlockSwapConfig.data.settings.swapWorldBlocks;
        this.enabledAtOpen = BlockSwapConfig.data.settings.enabled;
    }

    private BlockSwapConfig.Settings s() { return BlockSwapConfig.data.settings; }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }
    private static String hex(int rgb) { return String.format("#%06X", rgb & 0xFFFFFF); }

    private static int parseHex(String t) {
        String h = t.trim();
        if (h.startsWith("#")) h = h.substring(1);
        if (h.length() != 6) return -1;
        try { return Integer.parseInt(h, 16); } catch (NumberFormatException e) { return -1; }
    }

    private int dimIndex() {
        int best = 0;
        for (int i = 0; i < DIMS.length; i++) {
            if (Math.abs(DIMS[i] - s().dimAlpha) < Math.abs(DIMS[best] - s().dimAlpha)) best = i;
        }
        return best;
    }

    @Override
    protected void init() {
        clearChildren();
        left = (width - PANEL_W) / 2;
        top = Math.max(6, (height - PANEL_H) / 2);

        // --- master on/off (top-right of the header) ---
        addDrawableChild(ButtonWidget.builder(Text.literal("Mod: " + onOff(s().enabled)), b -> {
            s().enabled = !s().enabled;
            BlockSwapConfig.saveAndRebuild();
            b.setMessage(Text.literal("Mod: " + onOff(s().enabled)));
        }).dimensions(left + PANEL_W - 82, top + 3, 74, 17).build());

        // --- toggles (two columns) ---
        addToggle(left + 10, top + 28, "Inventory texture",
                () -> s().showFakeTextureInInventory, v -> s().showFakeTextureInInventory = v);
        addToggle(left + 164, top + 28, "Inventory name",
                () -> s().showFakeNameInInventory, v -> s().showFakeNameInInventory = v);
        addToggle(left + 10, top + 52, "World blocks",
                () -> s().swapWorldBlocks, v -> s().swapWorldBlocks = v);
        addToggle(left + 164, top + 52, "Sounds",
                () -> s().swapSounds, v -> s().swapSounds = v);
        addToggle(left + 10, top + 76, "Particles",
                () -> s().swapParticles, v -> s().swapParticles = v);

        addToggle(left + 164, top + 76, "Donut prices",
                () -> s().donutPrices, v -> s().donutPrices = v);

        // --- accent colour hex ---
        accentField = new TextFieldWidget(textRenderer, left + 10 + ACCENTS.length * (SW + GAP) + 8, top + 118, 62, 16,
                Text.literal("Accent"));
        accentField.setMaxLength(7);
        accentField.setText(hex(s().accentColor));
        accentField.setChangedListener(t -> { int v = parseHex(t); if (v >= 0) { s().accentColor = v; BlockSwapConfig.save(); } });
        addDrawableChild(accentField);

        // --- panel colour hex ---
        panelField = new TextFieldWidget(textRenderer, left + 10 + PANELS.length * (SW + GAP) + 8, top + 152, 62, 16,
                Text.literal("Panel"));
        panelField.setMaxLength(7);
        panelField.setText(hex(s().panelColor));
        panelField.setChangedListener(t -> { int v = parseHex(t); if (v >= 0) { s().panelColor = v; BlockSwapConfig.save(); } });
        addDrawableChild(panelField);

        // --- bottom buttons ---
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset colours"), b -> {
            BlockSwapConfig.Settings d = new BlockSwapConfig.Settings();
            s().accentColor = d.accentColor;
            s().panelColor = d.panelColor;
            s().dimAlpha = d.dimAlpha;
            BlockSwapConfig.save();
            init();
        }).dimensions(left + 10, top + 178, 96, 20).build());

        ButtonWidget dim = ButtonWidget.builder(Text.literal(""), b -> {
            int next = (dimIndex() + 1) % DIMS.length;
            s().dimAlpha = DIMS[next];
            BlockSwapConfig.save();
            b.setMessage(Text.literal("Dim: " + DIM_NAMES[next]));
        }).dimensions(left + 112, top + 178, 96, 20).build();
        dim.setMessage(Text.literal("Dim: " + DIM_NAMES[dimIndex()]));
        addDrawableChild(dim);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(left + 214, top + 178, 96, 20).build());
    }

    private void addToggle(int x, int y, String name, java.util.function.BooleanSupplier get,
                           java.util.function.Consumer<Boolean> set) {
        ButtonWidget btn = ButtonWidget.builder(Text.literal(name + ": " + onOff(get.getAsBoolean())), b -> {
            set.accept(!get.getAsBoolean());
            BlockSwapConfig.saveAndRebuild();
            b.setMessage(Text.literal(name + ": " + onOff(get.getAsBoolean())));
        }).dimensions(x, y, 146, 20).build();
        addDrawableChild(btn);
    }

    private boolean inRect(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void drawSwatches(DrawContext ctx, int[] colors, int y, int selected) {
        for (int i = 0; i < colors.length; i++) {
            int x = left + 10 + i * (SW + GAP);
            if ((colors[i] & 0xFFFFFF) == (selected & 0xFFFFFF)) {
                ctx.fill(x - 2, y - 2, x + SW + 2, y + SW + 2, 0xFFFFFFFF);
            }
            ctx.fill(x, y, x + SW, y + SW, 0xFF000000 | colors[i]);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, Theme.dim());
        Theme.drawPanel(ctx, left, top, PANEL_W, PANEL_H);
        ctx.drawText(textRenderer, Text.literal("Block Swap Settings"), left + 10, top + 10, 0xFFFFFFFF, true);
        ctx.fill(left + 1, top + 22, left + PANEL_W - 1, top + 23, Theme.accent());

        ctx.drawText(textRenderer, Text.literal("Accent colour"), left + 10, top + 102, Theme.subtext(), false);
        drawSwatches(ctx, ACCENTS, top + 119, s().accentColor);

        ctx.drawText(textRenderer, Text.literal("Panel colour"), left + 10, top + 136, Theme.subtext(), false);
        drawSwatches(ctx, PANELS, top + 153, s().panelColor);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        for (int i = 0; i < ACCENTS.length; i++) {
            if (inRect(click.x(), click.y(), left + 10 + i * (SW + GAP), top + 119, SW, SW)) {
                s().accentColor = ACCENTS[i];
                accentField.setText(hex(ACCENTS[i]));
                BlockSwapConfig.save();
                return true;
            }
        }
        for (int i = 0; i < PANELS.length; i++) {
            if (inRect(click.x(), click.y(), left + 10 + i * (SW + GAP), top + 153, SW, SW)) {
                s().panelColor = PANELS[i];
                panelField.setText(hex(PANELS[i]));
                BlockSwapConfig.save();
                return true;
            }
        }
        return false;
    }

    @Override
    public void close() {
        if (worldAtOpen != s().swapWorldBlocks || enabledAtOpen != s().enabled) BlockSwapConfig.apply();   // re-mesh chunks
        else BlockSwapConfig.saveAndRebuild();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
