package dev.swap.utility;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class SwapUtilityClient implements ClientModInitializer {
    public static boolean fullBrightEnabled = false;
    public static boolean xrayEnabled = false;
    public static boolean killAuraEnabled = false;
    public static boolean speedHackEnabled = false;
    public static SpeedMode speedMode = SpeedMode.NORMAL;

    private static final double KILL_AURA_RANGE = 4.2;
    private static int attackCooldownTicks = 0;

    private static KeyMapping openMenuKey;
    private static KeyMapping toggleKillAuraKey;
    private static KeyMapping toggleFullBrightKey;
    private static KeyMapping toggleXrayKey;
    private static KeyMapping toggleSpeedKey;
    private static KeyMapping cycleSpeedModeKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath("swaputility", "main")
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.swaputility.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RIGHT_SHIFT, category
        ));
        toggleKillAuraKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.swaputility.killaura", InputConstants.Type.KEYSYM, InputConstants.KEY_R, category
        ));
        toggleFullBrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.swaputility.fullbright", InputConstants.Type.KEYSYM, InputConstants.KEY_G, category
        ));
        toggleXrayKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.swaputility.xray", InputConstants.Type.KEYSYM, InputConstants.KEY_X, category
        ));
        toggleSpeedKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.swaputility.speed", InputConstants.Type.KEYSYM, InputConstants.KEY_V, category
        ));
        cycleSpeedModeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.swaputility.speed_mode", InputConstants.Type.KEYSYM, InputConstants.KEY_B, category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        HudRenderCallback.EVENT.register(this::onHudRender);
    }

    private void onClientTick(Minecraft client) {
        while (openMenuKey.consumeClick()) {
            client.setScreen(new ClickGuiScreen());
        }

        if (client.player == null || client.level == null) {
            attackCooldownTicks = 0;
            return;
        }

        while (toggleKillAuraKey.consumeClick()) {
            killAuraEnabled = !killAuraEnabled;
            notifyChat(client, "KillAura: " + stateLabel(killAuraEnabled));
        }
        while (toggleFullBrightKey.consumeClick()) {
            fullBrightEnabled = !fullBrightEnabled;
            notifyChat(client, "FullBright: " + stateLabel(fullBrightEnabled));
        }
        while (toggleXrayKey.consumeClick()) {
            xrayEnabled = !xrayEnabled;
            client.levelRenderer.allChanged();
            notifyChat(client, "X-Ray: " + stateLabel(xrayEnabled));
        }
        while (toggleSpeedKey.consumeClick()) {
            speedHackEnabled = !speedHackEnabled;
            notifyChat(client, "SpeedHack: " + stateLabel(speedHackEnabled) + " [" + speedMode.label + "]");
        }
        while (cycleSpeedModeKey.consumeClick()) {
            speedMode = speedMode.next();
            notifyChat(client, "SpeedMode: " + speedMode.label);
        }

        applySpeedHack(client.player);
        applyKillAura(client);
    }

    private void applySpeedHack(Player player) {
        if (!speedHackEnabled) {
            return;
        }
        Vec3 delta = player.getDeltaMovement();
        double factor = speedMode.multiplier;
        double nx = delta.x * factor;
        double nz = delta.z * factor;

        if (speedMode == SpeedMode.VERY_SLOW && (player.zza != 0.0f || player.xxa != 0.0f)) {
            nx = Math.max(-0.03, Math.min(0.03, nx));
            nz = Math.max(-0.03, Math.min(0.03, nz));
        }
        player.setDeltaMovement(nx, delta.y, nz);
    }

    private void applyKillAura(Minecraft client) {
        if (attackCooldownTicks > 0) {
            attackCooldownTicks--;
        }
        if (!killAuraEnabled || client.player == null || client.gameMode == null || client.level == null) {
            return;
        }
        if (attackCooldownTicks > 0 || client.player.getAttackStrengthScale(0.5f) < 0.95f) {
            return;
        }

        Player self = client.player;
        Mob target = null;
        double bestDistSq = KILL_AURA_RANGE * KILL_AURA_RANGE;

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof Mob mob) || entity == self || !mob.isAlive()) {
                continue;
            }
            double distSq = self.distanceToSqr(mob);
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                target = mob;
            }
        }

        if (target != null) {
            client.gameMode.attack(self, target);
            self.swing(InteractionHand.MAIN_HAND);
            attackCooldownTicks = 6;
        }
    }

    private void onHudRender(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) {
            return;
        }

        int x = 8;
        int y = 8;
        int line = 0;

        graphics.drawString(client.font, "SwapUtility [26.3]", x, y + (line++ * 11), 0xFF55FFFF, true);
        graphics.drawString(client.font, "KillAura (R): " + stateLabel(killAuraEnabled), x, y + (line++ * 11), color(killAuraEnabled), true);
        graphics.drawString(client.font, "FullBright (G): " + stateLabel(fullBrightEnabled), x, y + (line++ * 11), color(fullBrightEnabled), true);
        graphics.drawString(client.font, "X-Ray (X): " + stateLabel(xrayEnabled), x, y + (line++ * 11), color(xrayEnabled), true);
        graphics.drawString(
            client.font,
            "Speed (V/B): " + stateLabel(speedHackEnabled) + " -> " + speedMode.label,
            x,
            y + (line++ * 11),
            color(speedHackEnabled),
            true
        );
    }

    private static String stateLabel(boolean active) {
        return active ? "ON" : "OFF";
    }

    private static int color(boolean active) {
        return active ? 0xFF55FF55 : 0xFFAAAAAA;
    }

    private static void notifyChat(Minecraft client, String text) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("[Swap] " + text), true);
        }
    }
}
