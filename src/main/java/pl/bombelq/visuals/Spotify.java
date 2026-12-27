package pl.bombelq.visuals;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Czyta tytul okna aplikacji Spotify (tylko Windows). */
public class Spotify {
    public static volatile String track = "";

    public static void start() {
        if (!System.getProperty("os.name").toLowerCase().contains("win")) return;
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    if (Config.is("spotify")) track = read();
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    return;
                } catch (Exception e) {
                    track = "";
                }
            }
        }, "bv-spotify");
        t.setDaemon(true);
        t.start();
    }

    private static String read() throws Exception {
        Process p = new ProcessBuilder("powershell", "-NoProfile", "-Command",
                "[Console]::OutputEncoding=[Text.Encoding]::UTF8; Get-Process Spotify -ErrorAction SilentlyContinue | Where-Object {$_.MainWindowTitle} | ForEach-Object {$_.MainWindowTitle}")
                .redirectErrorStream(true).start();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            String line = r.readLine();
            if (line == null || line.startsWith("Spotify")) return "";
            return line;
        }
    }
}
