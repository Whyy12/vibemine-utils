package dev.whyy.vibemine_utils.client.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class VibemineUtilsEvents {
    private VibemineUtilsEvents() {}

    public static final Event<ClientSideCloseContainer> CLIENT_SIDE_CLOSE_CONTAINER = EventFactory.createArrayBacked(ClientSideCloseContainer.class, callbacks -> (title, items) -> {
        for (ClientSideCloseContainer callback : callbacks) {
            callback.clientSideCloseContainer(title, items);
        }
    });

    @FunctionalInterface
    public interface ClientSideCloseContainer {
        void clientSideCloseContainer(Component title, List<ItemStack> items);
    }
}
