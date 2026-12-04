package com.example.blockswap;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/** Small "type a name" dialog (used for new / rename profile). */
public class TextPromptScreen extends Screen {
    private final Screen parent;
    private final String initial;
    private final Consumer<String> onOk;
    private TextFieldWidget field;

    public TextPromptScreen(Screen parent, String title, String initial, Consumer<String> onOk) {
        super(Text.literal(title));
        this.parent = parent;
        this.initial = initial;
        this.onOk = onOk;
    }

    @Override
    protected void init() {
        field = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2 - 10, 200, 20, Text.literal("Name"));
        field.setMaxLength(20);
        field.setText(initial);
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("OK"), b -> {
            String t = field.getText().trim();
            if (!t.isEmpty()) onOk.accept(t);
            client.setScreen(parent);
        }).dimensions(width / 2 - 102, height / 2 + 16, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), b -> close())
                .dimensions(width / 2 + 2, height / 2 + 16, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, Theme.dim());
        Theme.drawPanel(ctx, width / 2 - 116, height / 2 - 44, 232, 94);
        ctx.drawText(textRenderer, title, width / 2 - 100, height / 2 - 34, 0xFFFFFFFF, true);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
