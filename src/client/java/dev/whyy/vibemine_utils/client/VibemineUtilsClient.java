package dev.whyy.vibemine_utils.client;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.whyy.vibemine_utils.VibemineUtils;
import dev.whyy.vibemine_utils.client.events.VibemineUtilsEvents;
import dev.whyy.whyylib.client.ComponentHelper;
import dev.whyy.whyylib.client.data.FileStore;
import dev.whyy.whyylib.client.data.adapters.JsonAdapter;
import dev.whyy.whyylib.client.translation.TranslationKeyGenerator;
import dev.whyy.whyylib.client.translation.TranslationKeyType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;

public class VibemineUtilsClient implements ClientModInitializer {
    private record RequirementDisplay(Component name, int amount, int required) {}

    public static final TranslationKeyGenerator KEY_GENERATOR = new TranslationKeyGenerator(VibemineUtils.MOD_ID);

    public static final KeyMapping.Category VIBEMINE_UTILS = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(VibemineUtils.MOD_ID, "vibemine_utils"));

    public static final KeyMapping OPEN_PV_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            KEY_GENERATOR.generateKey("open_pv_menu", TranslationKeyType.KEY),
            InputConstants.KEY_BACKSLASH,
            VIBEMINE_UTILS
    ));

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

    public static final Codec<Map<Component, List<ItemStack>>> VAULTS_CODEC = Codec.unboundedMap(
            COMPONENT_KEY_CODEC,
            ItemStack.OPTIONAL_CODEC.listOf()
    ).xmap(HashMap::new, Function.identity());

    public final FileStore<Map<Component, List<ItemStack>>> vaultFileStore = new FileStore<>(configPath.resolve("vaults.json"), VAULTS_CODEC, new JsonAdapter());
    public final FileStore<Map<Component, Integer>> requirementsFileStore = new FileStore<>(configPath.resolve("requirements.json"), COMPONENT_INT_CODEC, new JsonAdapter());

    private boolean loadSuccessful = false;

    public Integer oreTier = 0;

    public final InventoryTracker inventoryTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
            !stack.has(DataComponents.TOOL) &&
            OreHelper.isOre(stack)
    );

    public final InventoryTracker pickaxeTracker = new InventoryTracker(stack -> !stack.isEmpty() &&
                        (stack.getItem() == Items.STONE_PICKAXE || stack.getItem() == Items.IRON_PICKAXE || stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE || stack.getItem() == Items.GOLDEN_PICKAXE) &&
                        stack.getDisplayName().getString().startsWith("[[Tier ")
    );

    public Map<Component, Integer> inventoryOreAmounts = new HashMap<>();

    public Map<Component, Integer> upgradeRequirements = new HashMap<>();

    public Map<Component, List<ItemStack>> vaultItems = new LinkedHashMap<>();

    private static void drawRoundedBox(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int radius, int color) {
        for (int offset = 0; offset < bottom - top; offset++) {
            int distanceFromEdge = Math.min(offset, bottom - top - offset - 1);
            int inset = distanceFromEdge < radius
                    ? radius - (int) Math.sqrt(radius * radius - (radius - distanceFromEdge - 1) * (radius - distanceFromEdge - 1))
                    : 0;
            graphics.fill(left + inset, top + offset, right - inset, top + offset + 1, color);
        }
    }

    private static String formatStackAmount(int amount) {
        return (amount / 64) + " stacks + " + (amount % 64) + " blocks";
    }

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            try {
                vaultItems = vaultFileStore.load();
                loadSuccessful = true;
            } catch (IOException e) {
                VibemineUtils.LOGGER.error("Failed to load Vault Ore Amount Map!", e);
            } catch (IllegalStateException e) {
                VibemineUtils.LOGGER.error("Failed to load Vault Ore Amount Map due to corrupted data!", e);
            }

            try {
                upgradeRequirements = requirementsFileStore.load();
                loadSuccessful = true;
            } catch (IOException e) {
                VibemineUtils.LOGGER.error("Failed to load Requirements Map!", e);
            } catch (IllegalStateException e) {
                VibemineUtils.LOGGER.error("Failed to load Requirements Map due to corrupted data!", e);
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register((_) -> {
            if (!loadSuccessful) return;

            try {
                vaultFileStore.save(vaultItems);
                VibemineUtils.LOGGER.info("Vault Items Map saved!");
            } catch (IOException e) {
                VibemineUtils.LOGGER.error("Failed to save Vault Items Map!", e);
            } catch (IllegalStateException e) {
                VibemineUtils.LOGGER.error("Vault Items Map failed to save due to corrupted data!", e);
            }

            try {
                requirementsFileStore.save(upgradeRequirements);
                VibemineUtils.LOGGER.info("Requirements Map has been saved!");
            } catch (IOException e) {
                VibemineUtils.LOGGER.error("Failed to save Requirements Map!", e);
            } catch (IllegalStateException e) {
                VibemineUtils.LOGGER.error("Requirements Map failed to save due to corrupted data!", e);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_PV_KEY.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new VaultsScreen(Component.empty(), vaultItems));
                }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            inventoryTracker.scanInventory(client);
            pickaxeTracker.scanInventory(client);

            inventoryOreAmounts.clear();
            inventoryOreAmounts.putAll(OreHelper.countOres(inventoryTracker.getTrackedItems()));
        });

        VibemineUtilsEvents.CLIENT_SIDE_CLOSE_CONTAINER.register((title, items) -> {
            if (title.getString().startsWith("Vault ")) {
                if (items.size() != 54) return;
                vaultItems.put(title, items);
            } else if (title.getString().startsWith("Pickaxe Upgrades ")) {
                if (items.size() <= 40) return;

                ItemStack upgradeButton = items.get(40);

                upgradeRequirements.clear();

                ItemLore itemLore = upgradeButton.get(DataComponents.LORE);
                if (itemLore == null) return;
                for (Component line : itemLore.lines()) {
                    String lineText = line.getString();
                    if (!lineText.isEmpty() && Character.isDigit(lineText.charAt(0)) && !lineText.endsWith("Mix")) {
                        StringBuilder numberToBeParsed = new StringBuilder();

                        for (Character c : lineText.toCharArray()) {
                            if (Character.isDigit(c)) {
                                numberToBeParsed.append(c);
                            } else {
                                break;
                            }
                        }

                        if (numberToBeParsed.isEmpty() || lineText.length() <= numberToBeParsed.length() + 8) continue;

                        oreTier = Character.getNumericValue(lineText.charAt(numberToBeParsed.length() + 8));
                        upgradeRequirements.put(ComponentHelper.substring(line, numberToBeParsed.length() + 2, lineText.length()), Integer.parseInt(numberToBeParsed.toString()));
                    }
                }
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, VibemineUtils.id("before_chat"), (graphics, _) -> {
            ItemStack pickaxe = !pickaxeTracker.getTrackedItems().isEmpty() ? pickaxeTracker.getTrackedItems().getFirst() : ItemStack.EMPTY;

            Component pickaxeName = pickaxe.getCustomName() != null ? pickaxe.getCustomName() : pickaxe.getDisplayName();

            Map<Component, Integer> combinedOreAmounts = new HashMap<>(inventoryOreAmounts);

            Map<Component, Map<Component, Integer>> vaultOreAmounts = new HashMap<>();

            for (Map.Entry<Component, List<ItemStack>> entry : vaultItems.entrySet()) {
                vaultOreAmounts.put(entry.getKey(), OreHelper.countOres(entry.getValue()));
            }

            for (Map<Component, Integer> vaultOreAmount : vaultOreAmounts.values()) {
                vaultOreAmount.forEach((key, count) -> combinedOreAmounts.merge(key, count, Integer::sum));
            }

            List<RequirementDisplay> requirements = upgradeRequirements.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                    .map(entry -> {
                        int amount = combinedOreAmounts.entrySet().stream()
                                .filter(count -> count.getKey().getString().equals(entry.getKey().getString()))
                                .map(Map.Entry::getValue)
                                .findFirst()
                                .orElse(0);

                        return new RequirementDisplay(entry.getKey(), amount, entry.getValue());
                    })
                    .toList();

            graphics.pose().pushMatrix();
            graphics.pose().scale(0.75F);

            Minecraft minecraft = Minecraft.getInstance();
            int lineHeight = minecraft.font.lineHeight + 1;
            int padding = 4;
            int textX = 8 + padding;
            int barWidth = 70;
            int barHeight = 3;
            int barGap = 6;
            int amountGap = 3;
            int stackGap = 4;
            int rowHeight = lineHeight + barGap + barHeight + 5;
            int requirementsWidth = requirements.stream()
                    .mapToInt(requirement -> barWidth
                            + amountGap
                            + minecraft.font.width(requirement.amount() + " / " + requirement.required())
                            + stackGap
                            + minecraft.font.width(formatStackAmount(requirement.amount())))
                    .max()
                    .orElse(0);
            int panelWidth = Math.max(minecraft.font.width(pickaxeName), requirementsWidth) + padding * 2;
            int panelRight = Math.min(8 + Math.max(120, panelWidth), minecraft.getWindow().getGuiScaledWidth() - 8);
            int panelBottom = 8 + padding + lineHeight + requirements.size() * rowHeight + padding - 2;

            drawRoundedBox(graphics, 8, 8, panelRight, panelBottom, 5, 0xAA000000);

            int textY = 8 + padding;
            graphics.text(minecraft.font, pickaxeName, textX, textY, 0xFFFFFFFF, true);
            textY += lineHeight;

            int barRight = textX + barWidth;
            for (RequirementDisplay requirement : requirements) {
                int color = requirement.amount >= requirement.required() ? 0xFF00CC66 : 0xFFFFCC33;

                graphics.text(minecraft.font, requirement.name(), textX, textY, 0xFFFFFFFF, true);
                int barTop = textY + lineHeight + barGap - 2;
                graphics.fill(textX, barTop, barRight, barTop + barHeight, 0xFF333333);

                float progress = requirement.required() > 0
                        ? Math.min(1.0F, (float) requirement.amount() / requirement.required())
                        : 1.0F;
                int progressRight = textX + Math.round((barRight - textX) * progress);
                if (progressRight > textX) {
                    graphics.fill(textX, barTop, progressRight, barTop + barHeight, color);
                }

                MutableComponent amountText = Component.literal(requirement.amount() + " / " + requirement.required()).withColor(color)
                        .append(Component.literal(" (" + Math.floorDiv(requirement.required(), 64) + " stacks + " + (requirement.required() % 64) + ")").withColor(0xFF999999));

                graphics.text(minecraft.font, amountText
                                .withColor(color),
                        panelWidth - minecraft.font.width(amountText), barTop - 2, 0xFFFFFFFF, false);

                textY += rowHeight;
            }

            graphics.pose().popMatrix();
        });
    }
}