package com.example.blockswap;

import net.minecraft.block.Block;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.List;

/** Main screen: profile bar + list of [x] real -> fake [X] rows. */
public class SwapScreen extends Screen {
    private static final int PANEL_W = 360, ROW_H = 26, ROWS = 5;
    private final Screen parent;
    private int scroll = 0;
    private int left, top, panelH;
    private boolean confirmDelete = false;

    public SwapScreen(Screen parent) {
        super(Text.literal("Block Swap"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        panelH = 58 + ROWS * ROW_H + 34;
        left = (width - PANEL_W) / 2;
        top = Math.max(6, (height - panelH) / 2);

        List<BlockSwapConfig.Entry> list = BlockSwapConfig.activeProfile().entries;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, list.size() - ROWS)));

        // header buttons
        addDrawableChild(ButtonWidget.builder(Text.literal("Settings"), b ->
                client.setScreen(new SettingsScreen(this))).dimensions(left + PANEL_W - 134, top + 5, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(left + PANEL_W - 66, top + 5, 58, 20).build());

        // profile bar
        int py = top + 32;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            BlockSwapConfig.cycleProfile(-1); confirmDelete = false; scroll = 0; init();
        }).dimensions(left + 8, py, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            BlockSwapConfig.cycleProfile(1); confirmDelete = false; scroll = 0; init();
        }).dimensions(left + 152, py, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("New"), b -> {
            confirmDelete = false;
            client.setScreen(new TextPromptScreen(this, "New profile name", "", BlockSwapConfig::newProfile));
        }).dimensions(left + 178, py, 40, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Rename"), b -> {
            confirmDelete = false;
            client.setScreen(new TextPromptScreen(this, "Rename profile",
                    BlockSwapConfig.activeProfile().name, BlockSwapConfig::renameActiveProfile));
        }).dimensions(left + 220, py, 52, 20).build());
        ButtonWidget del = ButtonWidget.builder(Text.literal(confirmDelete ? "Sure?" : "Delete"), b -> {
            if (!confirmDelete) { confirmDelete = true; }
            else { BlockSwapConfig.deleteActiveProfile(); confirmDelete = false; scroll = 0; }
            init();
        }).dimensions(left + 274, py, 52, 20).build();
        del.active = BlockSwapConfig.data.profiles.size() > 1;
        addDrawableChild(del);

        // rows
        for (int r = 0; r < ROWS; r++) {
            int idx = scroll + r;
            if (idx >= list.size()) break;
            BlockSwapConfig.Entry e = list.get(idx);
            int y = top + 58 + r * ROW_H;

            addDrawableChild(ButtonWidget.builder(Text.literal(e.enabled ? "\u2714" : " "), b -> {
                e.enabled = !e.enabled;
                init();
            }).dimensions(left + 8, y, 20, 20).build());

            addDrawableChild(ButtonWidget.builder(label(e.real), b ->
                    client.setScreen(new BlockPickerScreen(this, blk -> e.real = BlockSwapConfig.idOf(blk))))
                    .dimensions(left + 34, y, 120, 20).build());

            addDrawableChild(ButtonWidget.builder(label(e.fake), b ->
                    client.setScreen(new BlockPickerScreen(this, blk -> e.fake = BlockSwapConfig.idOf(blk))))
                    .dimensions(left + 176, y, 120, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("x"), b -> {
                list.remove(e);
                init();
            }).dimensions(left + 304, y, 20, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("+ Add replacement"), b -> {
            list.add(new BlockSwapConfig.Entry());
            scroll = Math.max(0, list.size() - ROWS);
            init();
        }).dimensions(left + 8, top + 58 + ROWS * ROW_H + 4, 110, 20).build());
    }

    private Text label(String id) {
        Block b = BlockSwapConfig.resolve(id);
        // leading spaces leave room for the icon drawn in render()
        return Text.literal("     ").append(b == null ? Text.literal(id) : b.getName());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, Theme.dim());
        Theme.drawPanel(ctx, left, top, PANEL_W, panelH);
        ctx.drawText(textRenderer, Text.literal("Block Swap"), left + 8, top + 11, 0xFFFFFFFF, true);
        ctx.fill(left + 1, top + 29, left + PANEL_W - 1, top + 30, Theme.accent());

        // profile name box (between the < and > buttons)
        int py = top + 32;
        ctx.fill(left + 30, py, left + 150, py + 20, Theme.cell());
        String name = textRenderer.trimToWidth(BlockSwapConfig.activeProfile().name, 112);
        ctx.drawText(textRenderer, Text.literal(name), left + 90 - textRenderer.getWidth(name) / 2, py + 6, 0xFFFFFFFF, true);

        super.render(ctx, mouseX, mouseY, delta);

        List<BlockSwapConfig.Entry> list = BlockSwapConfig.activeProfile().entries;
        for (int r = 0; r < ROWS; r++) {
            int idx = scroll + r;
            if (idx >= list.size()) break;
            BlockSwapConfig.Entry e = list.get(idx);
            int y = top + 58 + r * ROW_H;
            Block real = BlockSwapConfig.resolve(e.real), fake = BlockSwapConfig.resolve(e.fake);
            if (real != null) ctx.drawItem(new ItemStack(real.asItem()), left + 38, y + 2);
            if (fake != null) ctx.drawItem(new ItemStack(fake.asItem()), left + 180, y + 2);
            ctx.drawText(textRenderer, Text.literal("\u2192"), left + 160, y + 6, Theme.subtext(), false);
        }
        if (list.isEmpty()) {
            ctx.drawText(textRenderer, Text.literal("No replacements in this profile yet."),
                    left + 8, top + 64, Theme.subtext(), false);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll -= (int) Math.signum(v);
        init();
        return true;
    }

    @Override
    public void close() {
        BlockSwapConfig.apply();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
