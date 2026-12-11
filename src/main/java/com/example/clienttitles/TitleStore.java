package com.example.clienttitles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Stores titles on disk (config/clienttitles.json). Keys are lowercase usernames. */
public final class TitleStore {
    public static final class Entry {
        public String title;
        public int color; // 0xRRGGBB
        public Entry() {}
        public Entry(String title, int color) { this.title = title; this.color = color; }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Entry> TITLES = new ConcurrentHashMap<>();
    private static Path file;

    private TitleStore() {}

    public static void load() {
        file = FabricLoader.getInstance().getConfigDir().resolve("clienttitles.json");
        TITLES.clear();
        if (!Files.exists(file)) return;
        try (Reader r = Files.newBufferedReader(file)) {
            Map<String, Entry> loaded = GSON.fromJson(r, new TypeToken<Map<String, Entry>>() {}.getType());
            if (loaded != null) TITLES.putAll(loaded);
        } catch (Exception e) {
            ClientTitles.LOGGER.error("Could not read clienttitles.json", e);
        }
    }

    private static void save() {
        if (file == null) return;
        try (Writer w = Files.newBufferedWriter(file)) {
            GSON.toJson(new LinkedHashMap<>(TITLES), w);
        } catch (Exception e) {
            ClientTitles.LOGGER.error("Could not write clienttitles.json", e);
        }
    }

    public static Entry get(String username) {
        return TITLES.get(username.toLowerCase(Locale.ROOT));
    }

    public static void set(String username, String title, int color) {
        TITLES.put(username.toLowerCase(Locale.ROOT), new Entry(title, color));
        save();
    }

    public static boolean remove(String username) {
        boolean removed = TITLES.remove(username.toLowerCase(Locale.ROOT)) != null;
        if (removed) save();
        return removed;
    }

    public static Map<String, Entry> all() {
        return Collections.unmodifiableMap(TITLES);
    }
}
