package dev.whyy.vibemine_utils.client;

import dev.whyy.client.translation.TranslationKeyGenerator;
import dev.whyy.vibemine_utils.VibemineUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

public class VibemineUtilsClient implements ClientModInitializer {
    TranslationKeyGenerator keyGenerator = new TranslationKeyGenerator(VibemineUtils.MOD_ID);

    public InventoryTracker inventoryTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
            !stack.has(DataComponents.TOOL) &&
            stack.getDisplayName().getString().startsWith("[[Tier ")
    );

    public InventoryTracker pickaxeTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
                        (stack.getItem() == Items.STONE_PICKAXE || stack.getItem() == Items.IRON_PICKAXE || stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE || stack.getItem() == Items.GOLDEN_PICKAXE) &&
                        stack.getDisplayName().getString().startsWith("[[Tier ")
    );

    public static MutableComponent substring(Component source, int start, int end) {
        MutableComponent result = Component.empty();
        int[] index = {0};

        source.visit((style, text) -> {
            int len = text.length();
            int segStart = index[0];
            int segEnd = segStart + len;
            index[0] = segEnd;

            int overlapStart = Math.max(start, segStart);
            int overlapEnd = Math.min(end, segEnd);

            if (overlapStart < overlapEnd) {
                String slice = text.substring(overlapStart - segStart, overlapEnd - segStart);
                result.append(Component.literal(slice).withStyle(style));
            }
            return Optional.empty();
        }, Style.EMPTY);

        return result;
    }


    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(inventoryTracker::scanInventory);
        ClientTickEvents.END_CLIENT_TICK.register(pickaxeTracker::scanInventory);

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, VibemineUtils.id("before_chat"), (graphics, deltaTracker) -> {
            ItemStack pickaxe = !pickaxeTracker.getTrackedItems().isEmpty() ? pickaxeTracker.getTrackedItems().getFirst() : ItemStack.EMPTY;
            List<ItemStack> inventoryItems = inventoryTracker.getTrackedItems();

            List<Component> lines = new ArrayList<>();
            lines.add(pickaxe.getCustomName() != null ? pickaxe.getCustomName() : pickaxe.getDisplayName());

            HashMap<Component, Integer> oreAmounts = new HashMap<>();

            for (ItemStack stack : inventoryItems) {
                Component key = stack.getCustomName() != null ? stack.getCustomName() : stack.getDisplayName();
                oreAmounts.merge(key, stack.getCount(), Integer::sum);
            }

            lines.addAll(oreAmounts.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                    .map(entry -> entry.getKey().copy().append(Component.literal(
                            " : " + Math.floorDiv(entry.getValue(), 64) + " Stacks : " + (entry.getValue() % 64) + " Blocks : " + entry.getValue() + " Total")
                            .withColor(0x00FFFF00)))
                    .toList());

            int y = 10;
            int lineHeight = Minecraft.getInstance().font.lineHeight + 2;
            for (Component line : lines) {
                graphics.text(Minecraft.getInstance().font, line, 10, y, 0xFFFFFFFF, true);
                y += lineHeight;
            }
        });
    }
}