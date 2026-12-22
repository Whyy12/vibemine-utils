package dev.whyy.vibemine_utils.client;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OreHelper {
    public static Map<Component, Integer> countOres(List<ItemStack> items) {
        Map<Component, Integer> result = new HashMap<>();
        for (ItemStack stack : items) {
            if (stack.isEmpty()) continue;
            if (!isOre(stack)) continue;

            result.merge(stack.getHoverName(), stack.getCount(), Integer::sum);
        }

        return result;
    }

    public static boolean isOre(ItemStack stack) {
        return stack.getHoverName().getString().startsWith("[Tier ");
    }

    public static int getTier(Component name) {
        try {
            return Character.getNumericValue(name.getString().toCharArray()[6]);
        } catch (Exception e) {
            return -1;
        }
    }

    public static Component getOreKey(ItemStack stack) {
        return stack.getCustomName() != null ? stack.getCustomName() : stack.getDisplayName();
    }

    public static int getVaultNumber(Component name) {
        try {
            return Integer.parseInt(name.getString().substring(name.getString().indexOf('#') + 1));
        } catch (Exception e) {
            return -1;
        }
    }
}