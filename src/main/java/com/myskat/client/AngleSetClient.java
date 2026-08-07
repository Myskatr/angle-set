package com.myskat.client;

import com.myskat.AngleStorage;
import com.myskat.CameraController;
import com.myskat.AngleSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;

public class AngleSetClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.tryParse("angleset:category"));

    @Override
    public void onInitializeClient() {
        AngleStorage.load();
        
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.angleset.openmenu",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_K,
            CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.gui.screen() == null) {
                    mc.gui.setScreen(new AngleMenuScreen());
                }
            }
            CameraController.tick();
        });

        AngleSet.LOGGER.info("AngleSet client initialized!");
    }
}
