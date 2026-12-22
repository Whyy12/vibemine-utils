package dev.whyy.vibemine_utils.test;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.whyy.vibemine_utils.client.VibemineUtilsCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VibemineUtilsCodecTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void roundTripsComponentIntegerMap() {
        Map<Component, Integer> source = Map.of(
                Component.literal("[Tier 1] Ruby Ore"), 64,
                Component.literal("[Tier 2] Sapphire Ore"), 12
        );

        var encoded = VibemineUtilsCodecs.COMPONENT_INT_CODEC
                .encodeStart(JsonOps.INSTANCE, source)
                .getOrThrow();
        Map<Component, Integer> decoded = VibemineUtilsCodecs.COMPONENT_INT_CODEC
                .parse(JsonOps.INSTANCE, encoded)
                .getOrThrow();

        assertEquals(source, decoded);
    }

    @Test
    void rejectsMalformedComponentIntegerData() {
        var result = VibemineUtilsCodecs.COMPONENT_INT_CODEC.parse(
                JsonOps.INSTANCE,
                JsonParser.parseString("{\"not-json-component\": \"not-an-integer\"}")
        );

        assertTrue(result.error().isPresent());
    }
}
