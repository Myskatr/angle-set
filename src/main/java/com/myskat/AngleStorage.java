package com.myskat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AngleStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("angle-set-records.json");
    
    private static List<AngleRecord> records = new ArrayList<>();

    public static List<AngleRecord> getRecords() {
        return records;
    }

    public static void addRecord(AngleRecord record) {
        records.add(record);
        save();
    }

    public static void removeRecord(int index) {
        if (index >= 0 && index < records.size()) {
            records.remove(index);
            save();
        }
    }

    public static void updateRecord(int index, AngleRecord record) {
        if (index >= 0 && index < records.size()) {
            records.set(index, record);
            save();
        }
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_FILE)) {
                String content = Files.readString(CONFIG_FILE);
                records = GSON.fromJson(content, new TypeToken<List<AngleRecord>>(){}.getType());
                if (records == null) {
                    records = new ArrayList<>();
                }
            } else {
                records = new ArrayList<>();
            }
        } catch (IOException e) {
            AngleSet.LOGGER.error("Failed to load angle records", e);
            records = new ArrayList<>();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            String json = GSON.toJson(records);
            Files.writeString(CONFIG_FILE, json);
        } catch (IOException e) {
            AngleSet.LOGGER.error("Failed to save angle records", e);
        }
    }
}
