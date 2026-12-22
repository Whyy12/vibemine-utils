package dev.whyy.vibemine_utils.client;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class VibemineUtilsCodecs {
    private VibemineUtilsCodecs() {}

    private static final Codec<Component> COMPONENT_KEY_CODEC = Codec.STRING.xmap(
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
}
