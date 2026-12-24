package dev.papergame;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private String status = "";

    public SettingsScreen(Screen parent) {
        super(Text.literal("PaperGame – Visual Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        addDrawableChild(new SliderWidget(x, 40, 200, 20, Text.empty(), Config.data.winRate / 100.0) {
            { updateMessage(); }

            @Override
            protected void updateMessage() {
                setMessage(Text.literal("Simulated win rate: " + Math.round(value * 100) + "%"));
            }

            @Override
            protected void applyValue() {
                Config.data.winRate = (int) Math.round(value * 100);
            }
        });
        itemRow(x, 76, Config.data.sideA, id -> Config.data.sideA = id);
        itemRow(x, 112, Config.data.sideB, id -> Config.data.sideB = id);
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset to defaults"), button -> {
            Config.data = new Config();
            status = "Defaults restored";
            clearAndInit();
        }).dimensions(x, 156, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(x, 180, 200, 20).build());
    }

    private void itemRow(int x, int y, String current, Consumer<String> setter) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, 128, 20, Text.literal("Item ID"));
        field.setMaxLength(128);
        field.setText(current);
        field.setChangedListener(text -> {
            boolean valid = Config.isValid(text);
            if (valid) setter.accept(text);
            status = valid ? "" : "Unknown item ID (previous item kept)";
        });
        addDrawableChild(field);
        addDrawableChild(ButtonWidget.builder(Text.literal("From hand"), button -> {
            ItemStack held = client.player == null ? ItemStack.EMPTY : client.player.getMainHandStack();
            if (held.isEmpty()) status = "Your main hand is empty";
            else field.setText(Registries.ITEM.getId(held.getItem()).toString());
        }).dimensions(x + 132, y, 68, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = width / 2;
        context.drawCenteredTextWithShadow(textRenderer, title, center, 10, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "SIMULATION ONLY", center, 24, 0xFFFF5555);
        context.drawTextWithShadow(textRenderer, "Side A item", center - 100, 65, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Side B item", center - 100, 101, 0xFFFFFFFF);
        context.drawItem(Config.stack(Config.data.sideA), center - 120, 78);
        context.drawItem(Config.stack(Config.data.sideB), center - 120, 114);
        context.drawCenteredTextWithShadow(textRenderer, status, center, 142, 0xFFFFFF55);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
