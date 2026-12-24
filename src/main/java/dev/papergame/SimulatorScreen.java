package dev.papergame;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.concurrent.ThreadLocalRandom;

public class SimulatorScreen extends Screen {
    private static int a, b, wins, losses, ties;

    public SimulatorScreen() {
        super(Text.literal("PaperGame Simulator"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        addDrawableChild(ButtonWidget.builder(Text.literal("Roll (simulated)"), button -> roll())
                .dimensions(x, height - 76, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Settings..."),
                button -> client.setScreen(new SettingsScreen(this)))
                .dimensions(x, height - 52, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset counters"),
                button -> a = b = wins = losses = ties = 0)
                .dimensions(x + 102, height - 52, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(x, height - 28, 200, 20).build());
    }

    // Win rate = chance that Side B rolls higher. Of the remaining rounds, 1 in 5 is a tie.
    private void roll() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextInt(100) < Config.data.winRate) {
            b = random.nextInt(2, 10);
            a = random.nextInt(1, b);
            wins++;
        } else if (random.nextInt(5) == 0) {
            a = b = random.nextInt(1, 10);
            ties++;
        } else {
            a = random.nextInt(2, 10);
            b = random.nextInt(1, a);
            losses++;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int center = width / 2;
        center(context, "SIMULATION - NOT REAL RESULTS", center, 8, 0xFFFF5555);
        center(context, "PaperGame Simulator", center, 22, 0xFFFFFFFF);
        side(context, "Side A", Config.data.sideA, a, center - 80);
        side(context, "Side B", Config.data.sideB, b, center + 80);

        String result = a == 0 ? "Press Roll" : a == b ? "SIMULATED TIE"
                : b > a ? "SIMULATED: SIDE B WINS" : "SIMULATED: SIDE A WINS";
        center(context, result, center, 122, 0xFFFFFF55);
        center(context, "Side B  Wins: " + wins + "  Losses: " + losses + "  Ties: " + ties,
                center, 138, 0xFFFFFFFF);
        center(context, "Set win rate: " + Config.data.winRate + "% (rigged by design)",
                center, 152, 0xFFAAAAAA);
    }

    private void side(DrawContext context, String name, String id, int number, int x) {
        ItemStack stack = Config.stack(id);
        center(context, name, x, 40, 0xFFFFFFFF);
        context.drawItem(stack, x - 8, 54);
        center(context, stack.getName().getString(), x, 74, 0xFFAAAAAA);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(x, 88);
        context.getMatrices().scale(3, 3);
        center(context, number == 0 ? "?" : String.valueOf(number), 0, 0, 0xFFFFFFFF);
        context.getMatrices().popMatrix();
        center(context, "SIM", x, 112, 0xFFFF5555);
    }

    private void center(DrawContext context, String text, int x, int y, int color) {
        context.drawCenteredTextWithShadow(textRenderer, text, x, y, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
