package dev.whyy.vibemine_utils.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

public class InventoryTracker {
    public InventoryTracker() {}

    @SafeVarargs
    public InventoryTracker(Predicate<ItemStack>... filters) {
        Arrays.stream(filters).forEach(this::addFilter);
    }

    public InventoryTracker(Collection<Predicate<ItemStack>> filters) {
        filters.forEach(this::addFilter);
    }

    public InventoryTracker(Predicate<ItemStack> filter) {
        addFilter(filter);
    }

    private final List<ItemStack> trackedItems = new ArrayList<>();
    private final List<Predicate<ItemStack>> filters = new ArrayList<>();

    public void scanInventory(Minecraft client) {
        if (client.player == null) return;

        trackedItems.clear();
        for (ItemStack stack : client.player.getInventory()) {
            Predicate<ItemStack> filter = filters.isEmpty()
                    ? _ -> false
                    : filters.stream().reduce(_ -> false, Predicate::or);
            if (filter.test(stack)) trackedItems.add(stack);
        }
    }

    public List<ItemStack> getTrackedItems() {
        return new ArrayList<>(trackedItems);
    }

    public void addFilter(Predicate<ItemStack> predicate) {
        filters.add(predicate);
    }

    public void addFilter(Item item) {
        this.addFilter(stack -> stack.getItem() == item);
    }

    public void addFilters(Item... items) {
        Arrays.stream(items).forEach(this::addFilter);
    }

    public void addFilters(Collection<Item> items) {
        items.forEach(this::addFilter);
    }
}