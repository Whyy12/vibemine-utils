package dev.whyy.vibemine_utils.client.config;

import dev.whyy.vibemine_utils.client.gui.GuiHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ToggleWidget extends AbstractWidget {
    private static final Identifier TOGGLE_ON_TEXTURE = Identifier.fromNamespaceAndPath("vibemine_utils", "widget/toggle_on");
    private static final Identifier TOGGLE_OFF_TEXTURE = Identifier.fromNamespaceAndPath("vibemine_utils", "widget/toggle_off");

    private final ConfigOption<Boolean> configOption;
    private final Component name;
    private final Component description;
    private final Font font;

    public ToggleWidget(ConfigOption<Boolean> configOption, Component name, Component description, int x, int y, int width, int height, Font font) {
        super(x, y, width, height, name);
        this.configOption = configOption;
        this.name = name;
        this.description = description;
        this.font = font;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int padding = 5;

        GuiHelper.drawRoundedBox(graphics, getX(), getY(), getRight(), getBottom(), 8, 0xFF23242C);

        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                configOption.get() ? TOGGLE_ON_TEXTURE : TOGGLE_OFF_TEXTURE,
                getRight() - 25 - padding, getY() + padding,
                25, 10
        );

        graphics.pose().pushMatrix();
        graphics.pose().scaleAround(0.90f, 0.90f, getX() + padding, getY() + padding);

        graphics.textWithWordWrap(
                font,
                name,
                getX() + padding, getY() + padding,
                getWidth() - 25,
                0xFFFFFFFF
        );

        graphics.pose().pushMatrix();
        graphics.pose().scaleAround(0.65f, 0.65f, getX(), getY() + font.lineHeight + 2);

        graphics.textWithWordWrap(
                font,
                description,
                getX() + padding, getY() + font.lineHeight + 2 + padding,
                getWidth() - 25,
                0xFF9CA3AF
        );

        graphics.pose().popMatrix();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1) {
            configOption.set(!configOption.get());
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, name);
        output.add(NarratedElementType.USAGE, description);
    }
}
