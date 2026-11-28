package com.myskat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Список записей углов и работа с файлом config/angle-set-records.json.
 *
 * <p>Структурные изменения (добавление, удаление, перемещение) сохраняются сразу.
 * Правка полей меняет объект в памяти — сохранение вызывается отдельно методом {@link #save()},
 * чтобы не писать файл на каждое нажатие клавиши.
 */
public final class AngleStorage {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir().resolve("angle-set-records.json");

    private static final List<AngleRecord> RECORDS = new ArrayList<>();

    private AngleStorage() {
    }

    public static List<AngleRecord> getRecords() {
        return Collections.unmodifiableList(RECORDS);
    }

    public static int size() {
        return RECORDS.size();
    }

    public static AngleRecord get(int index) {
        return index >= 0 && index < RECORDS.size() ? RECORDS.get(index) : null;
    }

    public static void addRecord(AngleRecord record) {
        RECORDS.add(record);
        save();
    }

    public static void removeRecord(int index) {
        if (index >= 0 && index < RECORDS.size()) {
            RECORDS.remove(index);
            save();
        }
    }

    /** Перемещает запись (для перетаскивания в меню). */
    public static void moveRecord(int from, int to) {
        if (from < 0 || from >= RECORDS.size()) {
            return;
        }
        int target = Math.max(0, Math.min(RECORDS.size() - 1, to));
        if (from == target) {
            return;
        }
        AngleRecord record = RECORDS.remove(from);
        RECORDS.add(target, record);
        save();
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_FILE)) {
                List<AngleRecord> loaded = GSON.fromJson(
                        Files.readString(CONFIG_FILE),
                        new TypeToken<List<AngleRecord>>() {
                        }.getType());
                RECORDS.clear();
                if (loaded != null) {
                    RECORDS.addAll(loaded);
                }
            }
        } catch (IOException | RuntimeException e) {
            AngleSet.LOGGER.error("Не удалось загрузить записи углов", e);
            RECORDS.clear();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            Files.writeString(CONFIG_FILE, GSON.toJson(RECORDS));
        } catch (IOException e) {
            AngleSet.LOGGER.error("Не удалось сохранить записи углов", e);
        }
    }
}
