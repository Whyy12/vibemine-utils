package dev.whyy.vibemine_utils.client;

import dev.whyy.client.translation.TranslationKeyGenerator;
import dev.whyy.vibemine_utils.VibemineUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class VibemineUtilsClient implements ClientModInitializer {
    TranslationKeyGenerator keyGenerator = new TranslationKeyGenerator(VibemineUtils.MOD_ID);

    public InventoryTracker inventoryTracker = new InventoryTracker();
    public InventoryTracker pickaxeTracker = new InventoryTracker();

    @Override
    public void onInitializeClient() {
        pickaxeTracker.addFilter(stack -> !stack.isEmpty() &&
                        (stack.getItem() == Items.STONE_PICKAXE || stack.getItem() == Items.IRON_PICKAXE || stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE || stack.getItem() == Items.GOLDEN_PICKAXE) &&
                        stack.getDisplayName().getString().startsWith("[[Tier "));

        ClientTickEvents.END_CLIENT_TICK.register(inventoryTracker::scanInventory);
        ClientTickEvents.END_CLIENT_TICK.register(pickaxeTracker::scanInventory);

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, VibemineUtils.id("before_chat"), (graphics, deltaTracker) -> {
            ItemStack pickaxe = !pickaxeTracker.getTrackedItems().isEmpty() ? pickaxeTracker.getTrackedItems().getFirst() : ItemStack.EMPTY;

            if (pickaxe != null && pickaxe != ItemStack.EMPTY) {
                graphics.text(Minecraft.getInstance().font, pickaxe.getCustomName() != null ? pickaxe.getCustomName() : pickaxe.getDisplayName(), 10, 10, 0xFFFFFFFF, true);
            } else {
                graphics.text(Minecraft.getInstance().font, "No pickaxe found", 10, 10, 0xFFFFFFFF, true);
            }
        });
    }
}