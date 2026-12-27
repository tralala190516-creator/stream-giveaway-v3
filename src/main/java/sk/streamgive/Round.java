package sk.streamgive;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stav giveawayu. Bezi dalej aj ked zavries obrazovku. */
public final class Round {
    /** Vsetky hry. */
    public static final String[] GAMES = {
            "Red Light Green Light", "Escape the Police", "Spin the Wheel",
            "Floor is Lava", "Sumo"
    };

    /** Platformy, na ktore sa da pripojit. */
    public static final String[] PLATFORMS = {"Twitch", "YouTube", "TikTok"};

    public static volatile int gameIndex;
    public static volatile int duration = 240;
    public static volatile String prize = "Elytra";
    public static volatile String joinCommand = "!join <username>";
    public static volatile int platform;
    public static volatile String channel = "";
    public static volatile String status = "Not connected";
    public static volatile boolean hud = true;

    public static volatile boolean live;
    public static volatile boolean finished;
    public static volatile long start;
    public static volatile String winner = "";

    /** Kto sa prihlasil a kedy, aby sme vedeli ukazat "now" a "11s". */
    private static final Map<String, Long> PLAYERS = new LinkedHashMap<>();

    private Round() { }

    public static long now() { return System.currentTimeMillis(); }

    public static String game() { return GAMES[Math.max(0, Math.min(gameIndex, GAMES.length - 1))]; }

    public static String platformName() { return PLATFORMS[Math.max(0, Math.min(platform, PLATFORMS.length - 1))]; }

    public static long seed() { return start * 31L + gameIndex * 7L; }

    public static synchronized List<String> playerNames() { return new ArrayList<>(PLAYERS.keySet()); }

    public static synchronized Map<String, Long> players() { return new LinkedHashMap<>(PLAYERS); }

    public static synchronized int entries() { return PLAYERS.size(); }

    /** Ako dlho je hrac prihlaseny v sekundach. */
    public static synchronized long ageOf(String name) {
        Long when = PLAYERS.get(name);
        return when == null ? 0 : Math.max(0, (now() - when) / 1000);
    }

    /** Text veku: "now" alebo "11s". */
    public static String ageText(String name) {
        long s = ageOf(name);
        return s < 3 ? "now" : s + "s";
    }

    public static float progress() {
        if (!live) return 1;
        float p = (now() - start) / (duration * 1000f);
        return Math.max(0, Math.min(1, p));
    }

    /** Odpocet v tvare 3:55. */
    public static String countdown() {
        long left = Math.max(0, (start + duration * 1000L - now() + 999) / 1000);
        return (left / 60) + ":" + String.format("%02d", left % 60);
    }

    public static void begin() {
        synchronized (Round.class) {
            PLAYERS.clear();
        }
        winner = "";
        Fx.stop();
        start = now();
        live = true;
        finished = false;
    }

    public static void finish() {
        List<String> names = playerNames();
        winner = names.isEmpty() ? "" : names.get(pick(names.size(), seed() * 17L));
        live = false;
        finished = true;
        Fx.start();
    }

    public static void reset() {
        synchronized (Round.class) {
            PLAYERS.clear();
        }
        live = false;
        finished = false;
        winner = "";
        Fx.stop();
    }

    public static void tick() {
        Fx.tick();
        if (live && now() - start >= duration * 1000L) finish();
    }

    /** Hrac sa prihlasil do giveawayu. */
    public static synchronized void join(String user) {
        if (live && user != null && !user.isBlank()) {
            PLAYERS.putIfAbsent(user, now());
        }
    }

    public static int pick(int n, long seed) {
        long x = seed * 6364136223846793005L + 1442695040888963407L;
        x ^= x >>> 33;
        x *= 0xff51afd7ed558ccdL;
        x ^= x >>> 33;
        return (int) Math.floorMod(x, Math.max(1, n));
    }
}
