package dev.cavernbound;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class CavernboundScreen extends Screen {
    public CavernboundScreen() {
        super(Text.literal("Cavernbound Ultimate"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 40;
        addDrawableChild(ButtonWidget.builder(Text.literal("Trigger random event"),
            button -> sendCommand("event")).dimensions(cx - 100, y, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Toggle random events"),
            button -> sendCommand("toggle")).dimensions(cx - 100, y + 26, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Help / Commands"),
            button -> sendCommand("help")).dimensions(cx - 100, y + 52, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"),
            button -> close()).dimensions(cx - 100, y + 78, 200, 20).build());
    }

    private void sendCommand(String subcommand) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.networkHandler.sendChatCommand("cavernbound " + subcommand);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 68, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
            Text.literal("Press K to open this menu. Events are server-side."),
            width / 2, height / 2 + 108, 0xB8D7FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
