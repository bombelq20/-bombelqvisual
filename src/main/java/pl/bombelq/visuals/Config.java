package pl.bombelq.visuals;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Config {
    public static Config I = new Config();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bombelqvisuals.json");

    public Map<String, Boolean> on = new HashMap<>();
    public Map<String, float[]> pos = new HashMap<>();

    public static boolean is(String id) { return I.on.getOrDefault(id, false); }

    public static void toggle(String id) { I.on.put(id, !is(id)); save(); }

    public static void load() {
        try {
            if (Files.exists(FILE)) I = new Gson().fromJson(Files.readString(FILE), Config.class);
        } catch (Exception ignored) { I = new Config(); }
        for (String id : new String[]{"kill_lightning", "coords", "fps", "ping", "server", "target", "spotify"})
            I.on.putIfAbsent(id, true);
    }

    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(I)); } catch (Exception ignored) { }
    }
}
