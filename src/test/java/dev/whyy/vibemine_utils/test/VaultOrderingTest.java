package dev.whyy.vibemine_utils.test;

import dev.whyy.vibemine_utils.client.OreHelper;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VaultOrderingTest {
    @Test
    void ordersVaultTitlesByParsedVaultNumber() {
        List<Component> sorted = Stream.<Component>of(
                        Component.literal("Vault #11"),
                        Component.literal("Vault #3"),
                        Component.literal("Vault #2"),
                        Component.literal("Vault #1")
                )
                .sorted(Comparator.comparing(OreHelper::getVaultNumber))
                .toList();

        assertEquals(List.of(
                Component.literal("Vault #1"),
                Component.literal("Vault #2"),
                Component.literal("Vault #3"),
                Component.literal("Vault #11")
        ), sorted);
    }
}
