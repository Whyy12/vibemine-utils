package dev.whyy.vibemine_utils.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GuiHelper {

    private GuiHelper() {}

    public static void drawRoundedBox(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int radius, int color) {
        for (int offset = 0; offset < bottom - top; offset++) {
            int distanceFromEdge = Math.min(offset, bottom - top - offset - 1);
            int inset = distanceFromEdge < radius
                    ? radius - (int) Math.sqrt(radius * radius - (radius - distanceFromEdge - 1) * (radius - distanceFromEdge - 1))
                    : 0;
            graphics.fill(left + inset, top + offset, right - inset, top + offset + 1, color);
        }
    }
}
