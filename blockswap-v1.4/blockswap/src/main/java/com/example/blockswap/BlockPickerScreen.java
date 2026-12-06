package com.example.blockswap;

import net.minecraft.block.Block;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.*;
import java.util.function.Consumer;

/** Grid of every block (tiny squares) + search bar + category tabs + favourites (right-click). */
public class BlockPickerScreen extends Screen {
    private static final int CELL = 18;
    private static final List<Block> ALL = new ArrayList<>();
    private static final Map<Block, BlockCategory> CATEGORY = new HashMap<>();
    private static BlockCategory lastTab = BlockCategory.ALL;

    private final Screen parent;
    private final Consumer<Block> onPick;
    private TextFieldWidget search;
    private String lastQuery = "";
    private List<Block> filtered = new ArrayList<>();
    private int scrollRows = 0, cols, visibleRows, gridX, gridY;

    private final List<BlockCategory> tabCats = new ArrayList<>();
    private final List<int[]> tabRects = new ArrayList<>();

    public BlockPickerScreen(Screen parent, Consumer<Block> onPick) {
        super(Text.literal("Pick a block"));
        this.parent = parent;
        this.onPick = onPick;
        if (ALL.isEmpty()) {
            for (Block b : Registries.BLOCK) {
                if (b.asItem() == Items.AIR) continue;   // needs an item to draw an icon
                ALL.add(b);
                CATEGORY.put(b, BlockCategory.classify(Registries.BLOCK.getId(b).getPath()));
            }
        }
    }

    @Override
    protected void init() {
        clearChildren();
        tabCats.clear();
        tabRects.clear();

        search = new TextFieldWidget(textRenderer, width / 2 - 100, 10, 200, 18, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search blocks..."));
        search.setText(lastQuery);
        search.setChangedListener(s -> { lastQuery = s; scrollRows = 0; refilter(); });
        addDrawableChild(search);
        setInitialFocus(search);

        // tabs (wrap onto extra rows when the window is narrow)
        int margin = 20, tx = margin, ty = 34;
        for (BlockCategory c : BlockCategory.values()) {
            int w = textRenderer.getWidth(c.label) + 12;
            if (tx + w > width - margin && tx > margin) { tx = margin; ty += 18; }
            addDrawableChild(ButtonWidget.builder(Text.literal(c.label), b -> {
                lastTab = c;
                scrollRows = 0;
                refilter();
            }).dimensions(tx, ty, w, 16).build());
            tabCats.add(c);
            tabRects.add(new int[]{tx, ty, w, 16});
            tx += w + 2;
        }

        cols = Math.max(1, (width - 40) / CELL);
        gridX = (width - cols * CELL) / 2;
        gridY = ty + 24;
        visibleRows = Math.max(1, (height - gridY - 20) / CELL);
        refilter();
    }

    private void refilter() {
        String q = lastQuery.toLowerCase(Locale.ROOT).trim();
        List<Block> favs = new ArrayList<>(), rest = new ArrayList<>();
        for (Block b : ALL) {
            boolean fav = BlockSwapConfig.isFavourite(b);
            if (lastTab == BlockCategory.FAVOURITES) { if (!fav) continue; }
            else if (lastTab != BlockCategory.ALL && CATEGORY.get(b) != lastTab) continue;

            if (!q.isEmpty()
                    && !BlockSwapConfig.idOf(b).contains(q)
                    && !b.getName().getString().toLowerCase(Locale.ROOT).contains(q)) continue;

            // pinned (favourite) blocks float to the top of the All tab
            if (lastTab == BlockCategory.ALL && fav) favs.add(b); else rest.add(b);
        }
        favs.addAll(rest);
        filtered = favs;
        int maxScroll = Math.max(0, (filtered.size() + cols - 1) / cols - visibleRows);
        scrollRows = Math.min(scrollRows, maxScroll);
    }

    private Block blockAt(double mx, double my) {
        int cx = (int) Math.floor((mx - gridX) / CELL), cy = (int) Math.floor((my - gridY) / CELL);
        if (mx < gridX || my < gridY || cx >= cols || cy >= visibleRows) return null;
        int idx = (scrollRows + cy) * cols + cx;
        return idx >= 0 && idx < filtered.size() ? filtered.get(idx) : null;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, Theme.dim());
        Theme.drawPanel(ctx, gridX - 4, gridY - 4, cols * CELL + 8, visibleRows * CELL + 8);
        super.render(ctx, mouseX, mouseY, delta);

        // highlight the active tab
        for (int i = 0; i < tabCats.size(); i++) {
            if (tabCats.get(i) == lastTab) {
                int[] r = tabRects.get(i);
                ctx.fill(r[0], r[1] + r[3], r[0] + r[2], r[1] + r[3] + 2, Theme.accent());
            }
        }

        Block hovered = blockAt(mouseX, mouseY);
        for (int r = 0; r < visibleRows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = (scrollRows + r) * cols + c;
                if (idx >= filtered.size()) break;
                Block b = filtered.get(idx);
                int x = gridX + c * CELL, y = gridY + r * CELL;
                ctx.fill(x, y, x + CELL - 1, y + CELL - 1, b == hovered ? Theme.cellHover() : Theme.cell());
                ctx.drawItem(new ItemStack(b.asItem()), x + 1, y + 1);
                if (BlockSwapConfig.isFavourite(b)) {
                    ctx.fill(x + CELL - 6, y + 1, x + CELL - 2, y + 5, 0xFFFFD84D);   // gold pin marker
                }
            }
        }

        String footer = filtered.size() + " blocks   |   Left-click: select   |   Right-click: pin / unpin favourite";
        ctx.drawText(textRenderer, Text.literal(footer), 8, height - 12, Theme.subtext(), false);
        if (hovered != null) {
            ctx.drawTooltip(textRenderer,
                    Text.literal(hovered.getName().getString() + "  (" + BlockSwapConfig.idOf(hovered) + ")"),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        Block b = blockAt(click.x(), click.y());
        if (b == null) return false;
        if (click.button() == 1) {                 // right-click: pin / unpin
            BlockSwapConfig.toggleFavourite(b);
            refilter();
            return true;
        }
        if (click.button() == 0) {                 // left-click: choose
            onPick.accept(b);
            client.setScreen(parent);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        int maxScroll = Math.max(0, (filtered.size() + cols - 1) / cols - visibleRows);
        scrollRows = Math.max(0, Math.min(maxScroll, scrollRows - (int) Math.signum(v)));
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }
}
