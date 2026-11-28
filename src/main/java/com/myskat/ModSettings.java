package com.myskat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Глобальные настройки мода (одни на весь мод, хранятся в config/angle-set-settings.json).
 */
public class ModSettings {

    public enum HotkeyModifier {
        NONE("Без модификатора"),
        ALT("Alt"),
        CTRL("Ctrl"),
        SHIFT("Shift");

        private final String label;

        HotkeyModifier(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public HotkeyModifier next() {
            HotkeyModifier[] v = values();
            return v[(ordinal() + 1) % v.length];
        }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("angle-set-settings.json");

    private static ModSettings instance = new ModSettings();

    // --- Длительность и поведение наводки ---
    /** Длительность плавного доворота по умолчанию, мс. */
    public int aimDurationMs = 1000;
    /** Пауза после доворота перед принудительным взглядом вверх, мс. */
    public int delayMs = 3000;
    /** Плавное наведение. Если выключено — доворот происходит мгновенно. */
    public boolean smoothAiming = true;
    /** Принудительно смотреть вверх после паузы. */
    public boolean lookUpEnabled = true;
    /** Значение pitch для взгляда вверх (отрицательное = вверх). */
    public float lookUpPitch = -90.0f;

    // --- Индикатор ---
    /** Показывать отсчёт под прицелом. */
    public boolean showCountdown = true;
    /** Смещение индикатора от центра экрана. */
    public int countdownOffsetX = 0;
    public int countdownOffsetY = 18;

    // --- Хоткеи ---
    /** Хоткеи 1–9 для наводки без открытия меню. */
    public boolean hotkeysEnabled = true;
    /** Модификатор для хоткеев, чтобы не конфликтовать с хотбаром. */
    public HotkeyModifier hotkeyModifier = HotkeyModifier.ALT;
    /** Отмена наводки, если игрок сам двинул мышью. */
    public boolean cancelOnMouseMove = true;

    public static ModSettings get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_FILE)) {
                ModSettings loaded = GSON.fromJson(Files.readString(CONFIG_FILE), ModSettings.class);
                if (loaded != null) {
                    instance = loaded;
                }
            }
        } catch (IOException | RuntimeException e) {
            AngleSet.LOGGER.error("Не удалось загрузить настройки, использую значения по умолчанию", e);
            instance = new ModSettings();
        }
        instance.sanitize();
    }

    public static void save() {
        try {
            instance.sanitize();
            Files.createDirectories(CONFIG_FILE.getParent());
            Files.writeString(CONFIG_FILE, GSON.toJson(instance));
        } catch (IOException e) {
            AngleSet.LOGGER.error("Не удалось сохранить настройки", e);
        }
    }

    /** Приводит значения в разумные границы. */
    private void sanitize() {
        aimDurationMs = clamp(aimDurationMs, 0, 20000);
        delayMs = clamp(delayMs, 0, 60000);
        lookUpPitch = Math.max(-90.0f, Math.min(90.0f, lookUpPitch));
        countdownOffsetX = clamp(countdownOffsetX, -500, 500);
        countdownOffsetY = clamp(countdownOffsetY, -500, 500);
        if (hotkeyModifier == null) {
            hotkeyModifier = HotkeyModifier.ALT;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
