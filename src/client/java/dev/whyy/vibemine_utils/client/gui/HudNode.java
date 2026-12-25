package dev.whyy.vibemine_utils.client.gui;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public class HudNode implements HudElement {
    private final NodeRenderer renderer;
    private int x;
    private int y;
    public int width;
    public int height;
    public float scale;
    private List<HudNode> children = new ArrayList<>();

    public HudNode(NodeRenderer renderer, int x, int y, int width, int height, float scale) {
        this.renderer = renderer;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.scale = scale;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void addChild(HudNode child) {
        children.add(child);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        if (scale != 1.0f) {
            graphics.pose().scale(scale, scale);
        }

        renderer.render(this, graphics, delta);

        for (HudNode child : children) {
            child.extractRenderState(graphics, delta);
        }

        graphics.pose().popMatrix();
    }

    @FunctionalInterface
    public interface NodeRenderer {
        void render(HudNode node, GuiGraphicsExtractor graphics, DeltaTracker delta);
    }
}