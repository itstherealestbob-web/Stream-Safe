import dev.kings.streamer.Config;
import java.nio.file.*;
public class T {
    static void check(boolean ok, String w) { System.out.println((ok ? "PASS " : "FAIL ") + w); if (!ok) System.exit(1); }
    public static void main(String[] a) throws Exception {
        Path f = Files.createTempDirectory("c").resolve("adminstreamer.json");
        Config c = Config.load(f);
        check(Files.exists(f) && !c.enabled, "writes defaults, off by default");
        check(c.blocks("[Steve: Gave 1 [Diamond] to Alex]"), "hides op command feedback");
        check(c.blocks("[OpTracker] Steve ran /gamemode creative"), "hides [OpTracker]");
        check(c.blocks("Alex issued server command: /op x"), "hides issued server command");
        check(c.blocks("Made Alex a server operator"), "hides op notice");
        check(!c.blocks("Welcome back!") && !c.blocks("<Steve> hi [Steve: nope]"), "normal messages stay");
        c.enabled = true; c.save();
        check(Config.load(f).enabled, "on/off survives restart");
        c.patterns.add("([bad"); c.patterns.add("^Shop:"); c.compile();
        check(c.badPatterns.equals(java.util.List.of("([bad")) && c.blocks("Shop: sale"), "custom pattern works, bad regex skipped");
        c.mode = "PLAYER_CHAT_ONLY";
        check(c.blocks("Anything"), "player-chat-only mode hides all server messages");
        System.out.println("DONE");
    }
}
