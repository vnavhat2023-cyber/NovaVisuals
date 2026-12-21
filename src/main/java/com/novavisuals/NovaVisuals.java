package com.novavisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class NovaVisuals implements ClientModInitializer {
    public static boolean fullbright = false;
    public static boolean showCoordinates = true;
    public static boolean showFps = true;
    public static boolean showSpeed = false;
    private static double previousGamma = 1.0;
    private static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.novavisuals.open", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.novavisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new NovaScreen());
            }
            if (client.player != null && client.options != null) {
                double current = client.options.getGamma().getValue();
                if (fullbright && current < 15.0) {
                    previousGamma = current;
                    client.options.getGamma().setValue(16.0);
                } else if (!fullbright && current >= 15.0) {
                    client.options.getGamma().setValue(previousGamma);
                }
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.of("novavisuals", "custom_hud"), NovaVisuals::renderHud);
    }
    private static void renderHud(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        int x = 8;
        int y = 8;
        if (showFps) {
            drawContext.drawText(client.textRenderer, Text.literal("FPS: " + client.getCurrentFps()), x, y, 0xFF66A3FF, true);
            y += 11;
        }
        if (showCoordinates) {
            var pos = client.player.getBlockPos();
            drawContext.drawText(client.textRenderer,
                    Text.literal("XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ()),
                    x, y, 0xFFFFFFFF, true);
            y += 11;
        }
        if (showSpeed) {
            double speed = Math.sqrt(client.player.getVelocity().horizontalLengthSquared()) * 20.0;
            drawContext.drawText(client.textRenderer,
                    Text.literal(String.format(java.util.Locale.ROOT, "Speed: %.2f m/s", speed)),
                    x, y, 0xFFFFFFFF, true);
        }
    }

}
