package dev.whyy.vibemine_utils.client;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.whyy.vibemine_utils.VibemineUtils;
import dev.whyy.vibemine_utils.client.events.VibemineUtilsEvents;
import dev.whyy.whyylib.client.ComponentHelper;
import dev.whyy.whyylib.client.data.FileStore;
import dev.whyy.whyylib.client.data.adapters.JsonAdapter;
import dev.whyy.whyylib.client.translation.TranslationKeyGenerator;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

public class VibemineUtilsClient implements ClientModInitializer {
    public final static TranslationKeyGenerator keyGenerator = new TranslationKeyGenerator(VibemineUtils.MOD_ID);
    public final static Path configPath = FabricLoader.getInstance().getConfigDir().resolve(VibemineUtils.MOD_ID);

    // This codec is to make sure Component objects parse as a string rather than an object.
    private final static Codec<Component> COMPONENT_KEY_CODEC = Codec.STRING.xmap(
            jsonStr -> ComponentSerialization.CODEC
                    .parse(JsonOps.INSTANCE, JsonParser.parseString(jsonStr))
                    .getOrThrow(),
            component -> ComponentSerialization.CODEC
                    .encodeStart(JsonOps.INSTANCE, component)
                    .getOrThrow()
                    .toString()
    );

    public static final Codec<Map<Component, Integer>> COMPONENT_INT_CODEC = Codec.unboundedMap(
            COMPONENT_KEY_CODEC,
            Codec.INT
    ).xmap(HashMap::new, Function.identity());

    public static final Codec<Map<Component, Map<Component, Integer>>> VAULTS_CODEC = Codec.unboundedMap(
            COMPONENT_KEY_CODEC,
            COMPONENT_INT_CODEC
    ).xmap(HashMap::new, Function.identity());

    public final FileStore<Map<Component, Map<Component, Integer>>> vaultFileStore = new FileStore<>(configPath.resolve("vaults.json"), VAULTS_CODEC, new JsonAdapter());
    public final FileStore<Map<Component, Integer>> requirementsFileStore = new FileStore<>(configPath.resolve("requirements.json"), COMPONENT_INT_CODEC, new JsonAdapter());

    public Integer oreTier = 0;

    public final InventoryTracker inventoryTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
            !stack.has(DataComponents.TOOL) &&
            stack.getDisplayName().getString().startsWith("[[Tier " + oreTier.toString())
    );

    public final InventoryTracker pickaxeTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
                        (stack.getItem() == Items.STONE_PICKAXE || stack.getItem() == Items.IRON_PICKAXE || stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE || stack.getItem() == Items.GOLDEN_PICKAXE) &&
                        stack.getDisplayName().getString().startsWith("[[Tier ")
    );

    public Map<Component, Integer> inventoryOreAmounts = new HashMap<>();
    public Map<Component, Map<Component, Integer>> vaultOreAmounts;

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

    @Override
    public void onInitializeClient() {
        try {
            vaultOreAmounts = vaultFileStore.load();
        } catch (IOException e) {
            VibemineUtils.LOGGER.error("Failed to load Vault Ore Amount Map!", e);
            vaultOreAmounts = new HashMap<>();
        }

        try {
            upgradeRequirements = requirementsFileStore.load();
        } catch (IOException e) {
            VibemineUtils.LOGGER.error("Failed to load Requirements Map!", e);
            upgradeRequirements = new HashMap<>();
        }

        ClientLifecycleEvents.CLIENT_STOPPING.register((client) -> {
            try {
                vaultFileStore.save(vaultOreAmounts);
                VibemineUtils.LOGGER.info("Vault Ore Amount Map saved!");
            } catch (IOException e) {
                VibemineUtils.LOGGER.error("Failed to save Vault Ore Amount Map!", e);
            }

            try {
                requirementsFileStore.save(upgradeRequirements);
                VibemineUtils.LOGGER.info("Vault Ore Amount Map has been saved!");
            } catch (IOException e) {
                VibemineUtils.LOGGER.error("Failed to save Requirements Map!", e);
            }
        });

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
                        upgradeRequirements.put(ComponentHelper.substring(line, numberToBeParsed.length() + 2, line.getString().length()), Integer.parseInt(numberToBeParsed.toString()));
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