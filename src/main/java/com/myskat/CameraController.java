package com.myskat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Управляет наведением камеры на сохранённый угол.
 *
 * <p>Последовательность: плавный (или мгновенный) доворот на заданный угол,
 * затем пауза, затем принудительный взгляд вверх для защиты от ложных срабатываний.
 *
 * <p>Время считается в тиках, а не в миллисекундах: пауза игры и лаги больше не сбивают
 * последовательность.
 */
public final class CameraController {

    private static final int MS_PER_TICK = 50;

    private static boolean active = false;
    private static boolean waiting = false;

    private static int elapsedTicks = 0;
    private static int aimTicks = 20;
    private static int delayTicks = 60;
    private static boolean smooth = true;
    private static boolean lookUpEnabled = true;
    private static float lookUpPitch = -90.0f;

    private static float startPitch;
    private static float startYaw;
    private static float targetPitch;
    private static float targetYaw;
    private static float deltaYaw;

    /** Углы, которые мод выставил сам — по расхождению с ними ловим ручное движение мышью. */
    private static float appliedPitch;
    private static float appliedYaw;

    private static final float CANCEL_THRESHOLD = 2.0f;

    private CameraController() {
    }

    /** Запускает наведение на указанный угол. */
    public static void startAiming(AngleRecord record) {
        if (record == null) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        ModSettings settings = ModSettings.get();

        startPitch = player.getXRot();
        startYaw = player.getYRot();
        targetPitch = record.getPitch();
        targetYaw = normalizeAngle(record.getYaw());
        // Кратчайший путь по горизонтали: без этого доворот может уйти «длинной» стороной.
        deltaYaw = shortestDelta(startYaw, targetYaw);

        smooth = settings.smoothAiming;
        lookUpEnabled = settings.lookUpEnabled;
        lookUpPitch = settings.lookUpPitch;

        aimTicks = Math.max(0, record.resolveAimDurationMs() / MS_PER_TICK);
        delayTicks = Math.max(0, settings.delayMs / MS_PER_TICK);

        appliedPitch = startPitch;
        appliedYaw = startYaw;

        elapsedTicks = 0;
        waiting = false;
        active = true;

        // Мгновенное наведение: сразу выставляем конечный угол.
        if (!smooth || aimTicks == 0) {
            applyAim(1.0f);
            elapsedTicks = aimTicks;
            waiting = true;
            if (aimTicks + delayTicks == 0) {
                finish();
            }
        }
    }

    /** Прерывает наведение, оставляя камеру на текущем угле. */
    public static void cancel() {
        active = false;
        waiting = false;
        elapsedTicks = 0;
    }

    /** Вызывается каждый клиентский тик. */
    public static void tick() {
        if (!active) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            cancel();
            return;
        }

        // Игрок сам крутанул мышью — считаем наводку отменённой.
        if (ModSettings.get().cancelOnMouseMove && hasUserMovedCamera(player)) {
            cancel();
            return;
        }

        elapsedTicks++;

        if (elapsedTicks <= aimTicks) {
            applyAim(aimTicks == 0 ? 1.0f : (float) elapsedTicks / aimTicks);
            return;
        }

        if (!waiting) {
            // Доворот завершён — фиксируем точное конечное значение.
            applyAim(1.0f);
            waiting = true;
        }

        if (elapsedTicks >= aimTicks + delayTicks) {
            finish();
        }
    }

    private static void applyAim(float progress) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        float t = Math.max(0.0f, Math.min(1.0f, progress));
        appliedPitch = lerp(startPitch, targetPitch, t);
        appliedYaw = startYaw + deltaYaw * t;
        player.setXRot(appliedPitch);
        player.setYRot(appliedYaw);
    }

    private static boolean hasUserMovedCamera(LocalPlayer player) {
        return Math.abs(shortestDelta(appliedYaw, player.getYRot())) > CANCEL_THRESHOLD
                || Math.abs(player.getXRot() - appliedPitch) > CANCEL_THRESHOLD;
    }

    private static void finish() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && lookUpEnabled) {
            appliedPitch = lookUpPitch;
            player.setXRot(lookUpPitch);
        }
        cancel();
    }

    public static boolean isActive() {
        return active;
    }

    /** Идёт пауза после доворота (камера уже на целевом угле). */
    public static boolean isWaiting() {
        return active && waiting;
    }

    /** Прогресс доворота, 0..1. */
    public static float getAimProgress() {
        if (!active || aimTicks == 0) {
            return active ? 1.0f : 0.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, (float) elapsedTicks / aimTicks));
    }

    /** Общий прогресс всей последовательности, 0..1. */
    public static float getTotalProgress() {
        if (!active) {
            return 0.0f;
        }
        int total = getTotalTicks();
        return total == 0 ? 1.0f : Math.max(0.0f, Math.min(1.0f, (float) elapsedTicks / total));
    }

    /** Сколько миллисекунд осталось до конца последовательности. */
    public static int getRemainingMs() {
        if (!active) {
            return 0;
        }
        return Math.max(0, (getTotalTicks() - elapsedTicks) * MS_PER_TICK);
    }

    private static int getTotalTicks() {
        return aimTicks + (lookUpEnabled ? delayTicks : 0);
    }

    /** Приводит угол к диапазону [-180, 180). */
    public static float normalizeAngle(float angle) {
        float result = angle % 360.0f;
        if (result < -180.0f) {
            result += 360.0f;
        } else if (result >= 180.0f) {
            result -= 360.0f;
        }
        return result;
    }

    /** Кратчайшая разница между углами по модулю 360. */
    public static float shortestDelta(float from, float to) {
        float delta = (to - from) % 360.0f;
        if (delta > 180.0f) {
            delta -= 360.0f;
        } else if (delta < -180.0f) {
            delta += 360.0f;
        }
        return delta;
    }

    private static float lerp(float start, float end, float t) {
        return start + (end - start) * t;
    }
}
