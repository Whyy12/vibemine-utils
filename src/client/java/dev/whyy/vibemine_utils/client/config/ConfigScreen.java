package dev.whyy.vibemine_utils.client.config;

import dev.whyy.vibemine_utils.client.VibemineUtilsClient;
import dev.whyy.vibemine_utils.client.gui.GuiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {

    public ConfigScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        super.init();

        ToggleWidget toggleWidget = new ToggleWidget(
                new ConfigOption<>(() -> VibemineUtilsClient.config.oreDisplayEnabled, value -> VibemineUtilsClient.config.oreDisplayEnabled = value),
                Component.literal("Ore Requirement Display"), Component.literal("Toggle the display of ore requirements in the HUD."),
                60, 60,
                150, 35,
                font
        );

        addRenderableWidget(toggleWidget);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        GuiHelper.drawRoundedBox(graphics, 40, 10, width - 40, height - 10, 10, 0xFF1C1D24);

        super.extractRenderState(graphics, mouseX, mouseY, a);
    }
}
