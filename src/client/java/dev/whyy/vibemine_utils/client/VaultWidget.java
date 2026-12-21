package dev.whyy.vibemine_utils.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.IntStream;

public class VaultWidget extends AbstractWidget {
    private static final Identifier CONTAINER_BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    protected final Minecraft minecraft;
    protected final Component name;
    protected final List<ItemStack> items;

    public VaultWidget(Component name, List<ItemStack> items, int x, int y, int width, int height, Component message, Minecraft minecraft) {
        super(x, y, width, height, message);
        this.minecraft = minecraft;
        this.name = name;
        this.items = items;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                CONTAINER_BACKGROUND,
                getX(), getY(),
                0.0F, 0.0F,
                176, 125,
                256, 256
        );

        // This is for drawing the bottom part of the container.
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                CONTAINER_BACKGROUND,
                getX(), getY() + 125,
                0.0F, 215.0F,
                176, 7,
                256, 256
        );

        graphics.text(
                minecraft.font,
                name,
                getX() + 8, getY() + 6,
                0xFF404040,
                false
        );

        IntStream.range(0, items.size()).forEach(slot -> {
            ItemStack stack = items.get(slot);
            if (stack.isEmpty()) return;

            int col = slot % 9;
            int row = slot / 9;
            int slotX = getX() + 8 + col * 18;
            int slotY = getY() + 18 + row * 18;

            graphics.item(stack, slotX, slotY);
            graphics.itemDecorations(minecraft.font, stack, slotX, slotY);
        });
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }

        if (minecraft.getConnection() != null) {
            minecraft.gui.setScreen(null);
            minecraft.getConnection().sendCommand("pv " + name.getString().toCharArray()[7]);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, name);
    }
}
