package dev.whyy.vibemine_utils.client.mixin;

import dev.whyy.vibemine_utils.client.events.VibemineUtilsEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Inject(method = "clientSideCloseContainer", at = @At("HEAD"))
    private void onClientSideCloseContainer(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        AbstractContainerMenu container = player.containerMenu;
        if (container.containerId == 0) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        List<ItemStack> snapshot = new ArrayList<>();

        for (Slot slot : container.slots) {
            if (slot.container == client.player.getInventory()) {
                continue;
            }
            snapshot.add(slot.getItem());
        }

        Component title = (client.gui.screen() instanceof AbstractContainerScreen<?> screen)
                && screen.getMenu().containerId == container.containerId
                ? screen.getTitle()
                : Component.empty();

        VibemineUtilsEvents.CLIENT_SIDE_CLOSE_CONTAINER.invoker().clientSideCloseContainer(title, List.copyOf(snapshot));
    }
}
