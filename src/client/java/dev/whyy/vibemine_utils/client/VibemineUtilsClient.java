package dev.whyy.vibemine_utils.client;

import dev.whyy.client.translation.TranslationKeyGenerator;
import dev.whyy.vibemine_utils.VibemineUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class VibemineUtilsClient implements ClientModInitializer {
    TranslationKeyGenerator keyGenerator = new TranslationKeyGenerator(VibemineUtils.MOD_ID);

    public static ItemStack pickaxe;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }

            for (ItemStack stack : client.player.getInventory()) {
                if (stack.isEmpty()) {
                    continue;
                }

                if (!(stack.getItem() == Items.STONE_PICKAXE || stack.getItem() == Items.IRON_PICKAXE || stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE || stack.getItem() == Items.GOLDEN_PICKAXE)) {
                    continue;
                }

                if (!stack.getDisplayName().getString().startsWith("[[Tier ")) {
                    continue;
                }

                pickaxe = stack;
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, VibemineUtils.id("before_chat"), (graphics, deltaTracker) -> {
            if (pickaxe != null && pickaxe.getItem() != Items.AIR) {
                graphics.text(Minecraft.getInstance().font, pickaxe.getCustomName(), 10, 10, 0xFFFFFFFF, true);
            } else {
                graphics.text(Minecraft.getInstance().font, "No pickaxe found", 10, 10, 0xFFFFFFFF, true);
            }
        });
    }
}