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
    private final List<ItemStack> trackedItems = new ArrayList<>();
    private Predicate<ItemStack> filter = _ -> true; // Default filter to prevent null pointer exceptions

    public InventoryTracker(Collection<Predicate<ItemStack>> filters) {
        filters.forEach(this::addFilter);
        this.filter = filters.stream().reduce(_ -> true, Predicate::and);
    }

    public InventoryTracker() {
        this(new ArrayList<>());
    }

    @SafeVarargs
    public InventoryTracker(Predicate<ItemStack>... filters) {
        this(Arrays.asList(filters));
    }


    public InventoryTracker(Predicate<ItemStack> filter) {
        this(List.of(filter));
    }

    public void scanInventory(Minecraft client) {
        if (client.player == null) return;

        trackedItems.clear();
        for (ItemStack stack : client.player.getInventory()) {
            if (filter.test(stack)) {
                trackedItems.add(stack);
            }
        }
    }

    public List<ItemStack> getTrackedItems() {
        return new ArrayList<>(trackedItems);
    }

    public void addFilter(Predicate<ItemStack> filter) {
        this.filter = this.filter.and(filter);
    }

    public void addFilters(Collection<Predicate<ItemStack>> items) {
        items.forEach(this::addFilter);
    }

    @SafeVarargs
    public final void addFilters(Predicate<ItemStack>... items) {
        addFilters(Arrays.asList(items));
    }
}