package dev.whyy.vibemine_utils.client;

import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;

public class VaultsScreen extends Screen {
    private final Map<Component, List<ItemStack>> vaults;

    protected VaultsScreen(Component title, Map<Component, List<ItemStack>> vaults) {
        super(title);
        this.vaults = vaults;
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(new VaultSelectionWidget(
                vaults,
                (width / 2) - (176 * 3) / 2, (height / 2) - (132 * 2) / 2,
                176 * 3, 132 * 2,
                Component.literal("Select a Vault"),
                AbstractScrollArea.defaultSettings(10),
                minecraft
        ));
    }
}