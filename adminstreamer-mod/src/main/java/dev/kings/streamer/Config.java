package dev.kings.streamer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Settings stored in config/adminstreamer.json. Plain Java so it can be tested without Minecraft. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Is streamer mode on. */
    public boolean enabled = false;
    /** BLACKLIST = hide only messages matching a pattern. PLAYER_CHAT_ONLY = hide every server message. */
    public String mode = "BLACKLIST";
    /** Java regex, matched against the plain text of a message. */
    public List<String> patterns = new ArrayList<>(List.of(
            "^\\[[^\\]]{1,40}: .*\\]$",
            "(?i)^\\[(optracker|antimeteor|staff|admin|alert|anticheat|ac)\\]",
            "(?i)\\b(issued server command|ran command|used command)\\b",
            "(?i)^(op|deop)ped\\b",
            "(?i)^made .* (a server operator|no longer a server operator)"));

    private transient Path file;
    private transient List<Pattern> compiled = new ArrayList<>();
    public transient List<String> badPatterns = new ArrayList<>();
    public transient int hidden;

    public static Config load(Path file) {
        Config c = new Config();
        try {
            if (Files.exists(file)) {
                Config read = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Config.class);
                if (read != null) c = read;
            }
        } catch (Exception e) {
            // unreadable file: start from the defaults and overwrite it
        }
        if (c.patterns == null) c.patterns = new ArrayList<>();
        if (c.mode == null) c.mode = "BLACKLIST";
        c.file = file;
        c.compile();
        c.save();
        return c;
    }

    public void compile() {
        compiled = new ArrayList<>();
        badPatterns = new ArrayList<>();
        for (String p : patterns) {
            try { compiled.add(Pattern.compile(p)); } catch (Exception e) { badPatterns.add(p); }
        }
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException ignored) { }
    }

    public boolean playerChatOnly() { return "PLAYER_CHAT_ONLY".equalsIgnoreCase(mode); }

    /** True if a server message with this plain text should be hidden. */
    public boolean blocks(String text) {
        if (text == null) return false;
        if (playerChatOnly()) return true;
        for (Pattern p : compiled) if (p.matcher(text).find()) return true;
        return false;
    }
}
