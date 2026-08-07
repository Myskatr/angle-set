package com.myskat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class CameraController {
    private static boolean isAiming = false;
    private static long aimStartTime = 0;
    private static float targetPitch = 0;
    private static float targetYaw = 0;
    private static float startPitch = 0;
    private static float startYaw = 0;
    private static boolean hasDelayedAction = false;
    private static long delayedActionTime = 0;

    private static final long AIM_DURATION = 1000;
    private static final long DELAY_DURATION = 4000;

    public static void startAiming(float pitch, float yaw) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        isAiming = true;
        aimStartTime = System.currentTimeMillis();
        targetPitch = pitch;   // вертикаль
        targetYaw = yaw;       // горизонталь
        startPitch = player.getXRot();
        startYaw = player.getYRot();
        hasDelayedAction = true;
        delayedActionTime = aimStartTime + AIM_DURATION + DELAY_DURATION;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            isAiming = false;
            hasDelayedAction = false;
            return;
        }

        long currentTime = System.currentTimeMillis();

        if (isAiming) {
            float progress = (float)(currentTime - aimStartTime) / AIM_DURATION;
            if (progress >= 1.0f) {
                progress = 1.0f;
                isAiming = false;
            }

            float currentPitch = lerp(startPitch, targetPitch, progress);
            float currentYaw = lerp(startYaw, targetYaw, progress);

            player.setXRot(currentPitch);
            player.setYRot(currentYaw);
        }

        if (hasDelayedAction && currentTime >= delayedActionTime) {
            // Строго вверх (в Minecraft отрицательный pitch = вверх)
            player.setXRot(-90);
            // Можно также зафиксировать yaw, чтобы не сбивался
            // player.setYRot(player.getYRot()); // оставляем текущий
            hasDelayedAction = false;
        }
    }

    private static float lerp(float start, float end, float t) {
        return start + (end - start) * t;
    }

    public static boolean isAiming() {
        return isAiming || hasDelayedAction;
    }
}