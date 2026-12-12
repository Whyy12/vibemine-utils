package dev.whyy.vibemine_utils.client;

import dev.whyy.client.translation.TranslationKeyGenerator;
import dev.whyy.vibemine_utils.VibemineUtils;
import net.fabricmc.api.ClientModInitializer;

public class VibemineUtilsClient implements ClientModInitializer {
    TranslationKeyGenerator keyGenerator = new TranslationKeyGenerator(VibemineUtils.MOD_ID);

    @Override
    public void onInitializeClient() {}
}