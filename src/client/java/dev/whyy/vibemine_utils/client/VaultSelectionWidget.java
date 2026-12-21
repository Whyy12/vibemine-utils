package dev.whyy.vibemine_utils.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class VaultSelectionWidget extends AbstractContainerWidget {
    protected final Map<Component, List<ItemStack>> vaults;
    protected final Minecraft minecraft;
    protected final GridLayout layout = new GridLayout();

    protected final List<VaultWidget> children = new ArrayList<>();

    public VaultSelectionWidget(Map<Component, List<ItemStack>> vaults, int x, int y, int width, int height, Component message, ScrollbarSettings scrollbarSettings, Minecraft minecraft) {
        super(x, y, width, height, message, scrollbarSettings);
        this.vaults = vaults;
        this.minecraft = minecraft;

        layout.setX((minecraft.getWindow().getGuiScaledWidth() / 2) - (width / 2));
        layout.setY((minecraft.getWindow().getGuiScaledHeight() / 2) - (height / 2));

        List<Map.Entry<Component, List<ItemStack>>> sortedVaults = vaults.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(OreHelper::getVaultNumber)))
                .toList();

        IntStream.range(0, vaults.size()).forEach(index -> {
            Map.Entry<Component, List<ItemStack>> entry = sortedVaults.get(index);

            VaultWidget vaultWidget = new VaultWidget(
                    entry.getKey(), entry.getValue(),
                    0, 0,
                    176, 132,
                    Component.literal("Vault " + OreHelper.getVaultNumber(entry.getKey())),
                    minecraft
            );

            layout.addChild(vaultWidget, index / 3, index % 3);
            children.add(vaultWidget);
        });

        layout.arrangeElements();
    }

    @Override
    protected int contentHeight() {
        return layout.getHeight();
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        layout.setPosition(getX(), getY() - (int) scrollAmount());
        layout.arrangeElements();

        graphics.enableScissor(getX(), getY(), getX() + getWidth(), getY() + getHeight());

        layout.visitChildren(layoutElement -> layoutElement.visitWidgets(widget -> widget.extractRenderState(graphics, mouseX, mouseY, a)));

        graphics.disableScissor();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    @Override
    public List<? extends GuiEventListener> children() {
        return children;
    }
}
