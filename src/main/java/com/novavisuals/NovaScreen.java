package com.novavisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class NovaScreen extends Screen {
    private String category = "Visuals";
    private static final String[] CATEGORIES = {"Visuals", "HUD", "Camera", "Misc"};

    public NovaScreen() { super(Text.literal("Nova Visuals")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        int left = Math.max(18, (width - 760) / 2);
        int top = Math.max(18, (height - 430) / 2);
        int panelW = Math.min(760, width - 36);
        int panelH = Math.min(430, height - 36);

        ctx.fill(left, top, left + panelW, top + panelH, 0xF20B0D12);
        ctx.fill(left, top, left + 190, top + panelH, 0xF20A0B0F);
        ctx.fill(left + 190, top, left + panelW, top + 52, 0xFF10131A);
        ctx.drawText(textRenderer, Text.literal("N"), left + 25, top + 20, 0xFF779BFF, false);
        ctx.drawText(textRenderer, Text.literal("NOVA VISUALS"), left + 58, top + 22, 0xFFE8ECF5, false);
        ctx.drawText(textRenderer, Text.literal("Right Shift  •  Close"), left + panelW - 150, top + 22, 0xFF777F91, false);

        ctx.drawText(textRenderer, Text.literal("FEATURES"), left + 18, top + 76, 0xFF70798A, false);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int yy = top + 98 + i * 42;
            boolean selected = category.equals(CATEGORIES[i]);
            if (selected) {
                ctx.fill(left + 10, yy - 7, left + 178, yy + 22, 0xFF202A42);
                ctx.fill(left + 10, yy - 7, left + 13, yy + 22, 0xFF78A0FF);
            }
            ctx.drawText(textRenderer, Text.literal(CATEGORIES[i]), left + 27, yy, selected ? 0xFF9AB7FF : 0xFFB7BBC5, false);
        }

        int contentX = left + 215;
        int contentY = top + 78;
        ctx.drawText(textRenderer, Text.literal(category), contentX, contentY, 0xFF8EAEFF, false);
        ctx.drawText(textRenderer, Text.literal("Client-side visual settings"), contentX, contentY + 18, 0xFF777F91, false);

        int rowY = contentY + 55;
        if (category.equals("Visuals")) {
            row(ctx, contentX, rowY, "Fullbright", "Maximum brightness", NovaVisuals.fullbright); rowY += 48;
        } else if (category.equals("HUD")) {
            row(ctx, contentX, rowY, "Coordinates", "Show XYZ position", NovaVisuals.showCoordinates); rowY += 48;
            row(ctx, contentX, rowY, "FPS Counter", "Show frames per second", NovaVisuals.showFps); rowY += 48;
            row(ctx, contentX, rowY, "Speedometer", "Show horizontal movement speed", NovaVisuals.showSpeed); rowY += 48;
        } else if (category.equals("Camera")) {
            row(ctx, contentX, rowY, "Camera options", "Coming in a future update", false);
        } else {
            row(ctx, contentX, rowY, "Preset manager", "Coming in a future update", false);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void row(DrawContext ctx, int x, int y, String name, String description, boolean enabled) {
        int right = Math.min(width - 22, x + 510);
        ctx.fill(x - 10, y - 10, right, y + 29, 0xFF141820);
        ctx.drawText(textRenderer, Text.literal(name), x, y - 2, 0xFFE1E5EE, false);
        ctx.drawText(textRenderer, Text.literal(description), x, y + 12, 0xFF7F8796, false);
        int sx = right - 42;
        ctx.fill(sx, y - 1, sx + 32, y + 17, enabled ? 0xFF648FEA : 0xFF3A3E47);
        ctx.fill(enabled ? sx + 17 : sx + 2, y + 1, enabled ? sx + 30 : sx + 15, y + 15, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int left = Math.max(18, (width - 760) / 2);
        int top = Math.max(18, (height - 430) / 2);
        if (button == 0) {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int yy = top + 98 + i * 42;
                if (mouseX >= left + 10 && mouseX <= left + 178 && mouseY >= yy - 7 && mouseY <= yy + 22) {
                    category = CATEGORIES[i]; return true;
                }
            }
            int x = left + 215;
            int y = top + 78 + 55;
            if (category.equals("Visuals") && hitToggle(mouseX, mouseY, x, y)) NovaVisuals.fullbright = !NovaVisuals.fullbright;
            if (category.equals("HUD")) {
                if (hitToggle(mouseX, mouseY, x, y)) NovaVisuals.showCoordinates = !NovaVisuals.showCoordinates;
                else if (hitToggle(mouseX, mouseY, x, y + 48)) NovaVisuals.showFps = !NovaVisuals.showFps;
                else if (hitToggle(mouseX, mouseY, x, y + 96)) NovaVisuals.showSpeed = !NovaVisuals.showSpeed;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean hitToggle(double mx, double my, int x, int y) {
        int right = Math.min(width - 22, x + 510);
        return mx >= right - 52 && mx <= right && my >= y - 10 && my <= y + 29;
    }

    @Override
    public boolean shouldPause() { return false; }
}
