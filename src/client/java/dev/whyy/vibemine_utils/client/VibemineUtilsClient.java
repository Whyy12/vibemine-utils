package dev.whyy.vibemine_utils.client;

import dev.whyy.client.translation.TranslationKeyGenerator;
import dev.whyy.vibemine_utils.VibemineUtils;
import dev.whyy.vibemine_utils.client.events.VibemineUtilsEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;

public class VibemineUtilsClient implements ClientModInitializer {
    TranslationKeyGenerator keyGenerator = new TranslationKeyGenerator(VibemineUtils.MOD_ID);

    public Integer oreTier = 0;

    public InventoryTracker inventoryTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
            !stack.has(DataComponents.TOOL) &&
            stack.getDisplayName().getString().startsWith("[[Tier " + oreTier.toString())
    );

    public InventoryTracker pickaxeTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
                        (stack.getItem() == Items.STONE_PICKAXE || stack.getItem() == Items.IRON_PICKAXE || stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE || stack.getItem() == Items.GOLDEN_PICKAXE) &&
                        stack.getDisplayName().getString().startsWith("[[Tier ")
    );

    public final Map<Component, Integer> inventoryOreAmounts = new HashMap<>();
    public final Map<Component, Map<Component, Integer>> vaultOreAmounts = new HashMap<>();

    public Map<Component, Integer> upgradeRequirements = new HashMap<>();

    private boolean isTargetOre(ItemStack stack) {
        return stack.getDisplayName().getString().startsWith("[[Tier " + oreTier) && !stack.has(DataComponents.TOOL);
    }

    private Component getOreKey(ItemStack stack) {
        return stack.getCustomName() != null ? stack.getCustomName() : stack.getDisplayName();
    }

    private Map<Component, Integer> countOres(List<ItemStack> items) {
        Map<Component, Integer> oreAmounts = new HashMap<>();
        for (ItemStack stack : items) {
            if (stack.isEmpty()) continue;
            if (!isTargetOre(stack)) continue;

            oreAmounts.merge(getOreKey(stack), stack.getCount(), Integer::sum);
        }
        return oreAmounts;
    }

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

        return result.withStyle(source.getStyle());
    }


    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            inventoryTracker.scanInventory(client);
            pickaxeTracker.scanInventory(client);

            inventoryOreAmounts.clear();
            inventoryOreAmounts.putAll(countOres(inventoryTracker.getTrackedItems()));
        });

        VibemineUtilsEvents.CLIENT_SIDE_CLOSE_CONTAINER.register((title, items) -> {
            if (title.getString().startsWith("Vault ")) {
                Map<Component, Integer> scannedVault = countOres(items);
                vaultOreAmounts.put(title, scannedVault);
            } else if (title.getString().startsWith("Pickaxe Upgrades ")) {
                ItemStack upgradeButton = items.get(40);

                if (upgradeButton.get(DataComponents.LORE) == null) return;

                upgradeRequirements.clear();

                for (Component line : upgradeButton.get(DataComponents.LORE).lines()) {
                    if (Character.isDigit(line.getString().charAt(0)) && !line.getString().endsWith("Mix")) {
                        StringBuilder numberToBeParsed = new StringBuilder();

                        for (Character c : line.getString().toCharArray()) {
                            if (Character.isDigit(c)) {
                                numberToBeParsed.append(c);
                            } else {
                                break;
                            }
                        }

                        oreTier = Character.getNumericValue(line.getString().toCharArray()[numberToBeParsed.length() + 8]);
                        upgradeRequirements.put(substring(line, numberToBeParsed.length() + 2, line.getString().length()), Integer.parseInt(numberToBeParsed.toString()));
                    }
                }
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, VibemineUtils.id("before_chat"), (graphics, deltaTracker) -> {
            ItemStack pickaxe = !pickaxeTracker.getTrackedItems().isEmpty() ? pickaxeTracker.getTrackedItems().getFirst() : ItemStack.EMPTY;

            List<Component> lines = new ArrayList<>();
            lines.add(pickaxe.getCustomName() != null ? pickaxe.getCustomName() : pickaxe.getDisplayName());

            Map<Component, Integer> combinedOreAmounts = new HashMap<>(inventoryOreAmounts);
            for (Map<Component, Integer> vaultCounts : vaultOreAmounts.values()) {
                vaultCounts.forEach((key, count) -> combinedOreAmounts.merge(key, count, Integer::sum));
            }

            lines.addAll(upgradeRequirements.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                    .map(entry -> {
                        int amount = combinedOreAmounts.entrySet().stream()
                                .filter(count -> count.getKey().getString().equals(entry.getKey().getString()))
                                .map(Map.Entry::getValue)
                                .findFirst()
                                .orElse(0);

                        return entry.getKey().copy().append(Component.literal(
                                        ": " + amount + " / " + entry.getValue())
                                .withColor(amount >= entry.getValue() ? 0x0000FF00 : 0xFFFFFF00));
                    })
                    .toList());

            int y = 10;
            int lineHeight = Minecraft.getInstance().font.lineHeight + 2;

            graphics.fill(8, 8, 300, y + lineHeight * lines.size() + 2, 0x55000000);

            for (Component line : lines) {
                graphics.text(Minecraft.getInstance().font, line, 10, y, 0xFFFFFFFF, true);
                y += lineHeight;
            }
        });
    }
}