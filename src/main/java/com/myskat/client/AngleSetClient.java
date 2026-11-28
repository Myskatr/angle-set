package com.myskat.client;

import com.myskat.AngleRecord;
import com.myskat.AngleSet;
import com.myskat.AngleStorage;
import com.myskat.CameraController;
import com.myskat.ModSettings;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class AngleSetClient implements ClientModInitializer {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(AngleSet.id("category"));

    /** Клавиши 1–9 для быстрой наводки без открытия меню. */
    private static final int[] DIGIT_KEYS = {
            InputConstants.KEY_1, InputConstants.KEY_2, InputConstants.KEY_3,
            InputConstants.KEY_4, InputConstants.KEY_5, InputConstants.KEY_6,
            InputConstants.KEY_7, InputConstants.KEY_8, InputConstants.KEY_9
    };

    private static final boolean[] HOTKEY_DOWN = new boolean[DIGIT_KEYS.length];

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        AngleStorage.load();
        ModSettings.load();

        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.angleset.openmenu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_K,
                CATEGORY
        ));

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                AngleSet.id("aim_indicator"),
                new AimIndicator());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new AngleMenuScreen());
                }
            }
            handleHotkeys(client);
            CameraController.tick();
        });

        AngleSet.LOGGER.info("AngleSet готов: меню на клавише K");
    }

    private static void handleHotkeys(Minecraft mc) {
        ModSettings settings = ModSettings.get();

        if (!settings.hotkeysEnabled) {
            resetHotkeyState();
            return;
        }

        boolean inGame = mc.gui.screen() == null && mc.player != null;
        Window window = mc.getWindow();
        boolean modifierDown = isModifierDown(window, settings.hotkeyModifier);

        for (int i = 0; i < DIGIT_KEYS.length; i++) {
            boolean down = inGame && modifierDown && InputConstants.isKeyDown(window, DIGIT_KEYS[i]);
            if (down && !HOTKEY_DOWN[i]) {
                AngleRecord record = AngleStorage.get(i);
                if (record != null) {
                    CameraController.startAiming(record);
                }
            }
            HOTKEY_DOWN[i] = down;
        }
    }

    private static void resetHotkeyState() {
        for (int i = 0; i < HOTKEY_DOWN.length; i++) {
            HOTKEY_DOWN[i] = false;
        }
    }

    private static boolean isModifierDown(Window window, ModSettings.HotkeyModifier modifier) {
        return switch (modifier) {
            case NONE -> true;
            case ALT -> InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_ALT)
                    || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_ALT);
            case CTRL -> InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                    || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_CONTROL);
            case SHIFT -> InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                    || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
        };
    }
}
