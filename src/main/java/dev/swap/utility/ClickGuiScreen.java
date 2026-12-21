package dev.swap.utility;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClickGuiScreen extends Screen {
    public ClickGuiScreen() {
        super(Component.literal("SwapUtility"));
    }

    @Override
    protected void init() {
        int w = 220;
        int x = (this.width - w) / 2;
        int y = 40;

        addRenderableWidget(Button.builder(label("KillAura", SwapUtilityClient.killAuraEnabled), btn -> {
            SwapUtilityClient.killAuraEnabled = !SwapUtilityClient.killAuraEnabled;
            btn.setMessage(label("KillAura", SwapUtilityClient.killAuraEnabled));
        }).bounds(x, y, w, 20).build());

        addRenderableWidget(Button.builder(label("FullBright", SwapUtilityClient.fullBrightEnabled), btn -> {
            SwapUtilityClient.fullBrightEnabled = !SwapUtilityClient.fullBrightEnabled;
            btn.setMessage(label("FullBright", SwapUtilityClient.fullBrightEnabled));
        }).bounds(x, y + 26, w, 20).build());

        addRenderableWidget(Button.builder(label("X-Ray", SwapUtilityClient.xrayEnabled), btn -> {
            SwapUtilityClient.xrayEnabled = !SwapUtilityClient.xrayEnabled;
            if (this.minecraft != null && this.minecraft.levelRenderer != null) {
                this.minecraft.levelRenderer.allChanged();
            }
            btn.setMessage(label("X-Ray", SwapUtilityClient.xrayEnabled));
        }).bounds(x, y + 52, w, 20).build());

        addRenderableWidget(Button.builder(label("SpeedHack", SwapUtilityClient.speedHackEnabled), btn -> {
            SwapUtilityClient.speedHackEnabled = !SwapUtilityClient.speedHackEnabled;
            btn.setMessage(label("SpeedHack", SwapUtilityClient.speedHackEnabled));
        }).bounds(x, y + 78, w, 20).build());

        addRenderableWidget(Button.builder(
            Component.literal("SpeedMode: " + SwapUtilityClient.speedMode.label),
            btn -> {
                SwapUtilityClient.speedMode = SwapUtilityClient.speedMode.next();
                btn.setMessage(Component.literal("SpeedMode: " + SwapUtilityClient.speedMode.label));
            }
        ).bounds(x, y + 104, w, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x88000000);
        graphics.drawCenteredString(this.font, "SwapUtility [Right Shift]", this.width / 2, 20, 0xFF55FFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static Component label(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }
}
