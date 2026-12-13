package dev.whyy.vibemine_utils.client.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class VibemineUtilsEvents {
    private VibemineUtilsEvents() {}

    public static final Event<ClientSideCloseContainer> CLIENT_SIDE_CLOSE_CONTAINER = EventFactory.createArrayBacked(ClientSideCloseContainer.class, callbacks -> (containerId, items) -> {
        for (ClientSideCloseContainer callback : callbacks) {
            callback.clientSideCloseContainer(containerId, items);
        }
    });

    @FunctionalInterface
    public interface ClientSideCloseContainer {
        void clientSideCloseContainer(int containerId, List<ItemStack> items);
    }
}
