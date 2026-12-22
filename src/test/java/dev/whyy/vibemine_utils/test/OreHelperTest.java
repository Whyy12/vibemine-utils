package dev.whyy.vibemine_utils.test;

import dev.whyy.vibemine_utils.client.OreHelper;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OreHelperTest {
    @Test
    void returnsMinusOneForTooShortTierNames() {
        assertEquals(-1, OreHelper.getTier(Component.literal("[Tier")));
    }

    @Test
    void extractsTierFromExpectedOreName() {
        assertEquals(3, OreHelper.getTier(Component.literal("[Tier 3] Ruby Ore")));
    }

    @Test
    void extractsVaultNumberFromExpectedTitleFormat() {
        assertEquals(3, OreHelper.getVaultNumber(Component.literal("Vault #3")));
    }

    @Test
    void extractsVaultNumberFromExpectedTitleFormatWithMultiDigitNumber() {
        assertEquals(12, OreHelper.getVaultNumber(Component.literal("Vault #12")));
    }

    @Test
    void returnsMinusOneForInvalidVaultTitles() {
        assertEquals(-1, OreHelper.getVaultNumber(Component.literal("Vault")));
    }
}
