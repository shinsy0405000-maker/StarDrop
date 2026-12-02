import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.prefs.Preferences;

/**
 * 업적 기록 저장과 확인.
 *
 * 게임이 일어난 일을 알려 주면(배달 성공, 실패) 기록(stats)을 더하고,
 * 새로 달성한 업적을 돌려준다 → 게임이 알림을 띄운다.
 * 진행 상황(Progress)과 같은 곳(Preferences 의 "stardrop")에 저장한다.
 */
final class AchievementStore {
    private AchievementStore() { }

    private static final String STATS = "stats", DONE = "achievements";

    /** 숫자 기록들: "deliveries=12;fails=3" 처럼 저장한다 */
    static final class Stats {
        private final Map<String, Integer> values = new LinkedHashMap<>();

        int get(String key) {
            return values.getOrDefault(key, 0);
        }

        void add(String key) {
            values.merge(key, 1, Integer::sum);
        }

        String save() {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Integer> e : values.entrySet()) {
                if (sb.length() > 0) sb.append(';');
                sb.append(e.getKey()).append('=').append(e.getValue());
            }
            return sb.toString();
        }

        static Stats load(String text) {
            Stats s = new Stats();
            for (String part : text.split(";")) {
                int eq = part.indexOf('=');
                if (eq <= 0) continue;
                try {
                    s.values.put(part.substring(0, eq), Integer.parseInt(part.substring(eq + 1)));
                } catch (NumberFormatException e) {
                    // 망가진 칸은 건너뛴다
                }
            }
            return s;
        }
    }

    /** 배달 한 번에 대해 게임이 알려 주는 것 */
    static final class Delivery {
        boolean endless;        // 무한 배달이었나
        boolean firstTry;       // 첫 발사에 성공했나
        boolean warped;         // 웜홀을 지났나
        boolean noThrust;       // 추진을 한 번도 안 썼나
        int stars;              // 얻은 별 (0~3)
        boolean closeCall;      // 블랙홀을 스칠 듯 지났나
    }

    private static Stats stats;
    private static Set<Achievement> done;

    private static Preferences prefs() {
        return Preferences.userRoot().node("stardrop");
    }

    private static void load() {
        if (stats != null) return;
        done = EnumSet.noneOf(Achievement.class);
        try {
            stats = Stats.load(prefs().get(STATS, ""));
            for (String id : prefs().get(DONE, "").split(";")) {
                Achievement a = Achievement.byId(id);
                if (a != null) done.add(a);
            }
        } catch (Exception e) {
            stats = new Stats();
        }
    }

    private static void save() {
        try {
            prefs().put(STATS, stats.save());
            StringBuilder sb = new StringBuilder();
            for (Achievement a : done) {
                if (sb.length() > 0) sb.append(';');
                sb.append(a.id);
            }
            prefs().put(DONE, sb.toString());
        } catch (Exception e) {
            // 저장 못 해도 이번 판에는 남아 있다
        }
    }

    static boolean done(Achievement a) {
        load();
        return done.contains(a);
    }

    static int doneCount() {
        load();
        return done.size();
    }

    static int current(Achievement a, int[] progress) {
        load();
        return Math.min(a.goal, a.current(stats, progress));
    }

    /** 배달에 성공했을 때. 새로 달성한 업적을 돌려준다 */
    static List<Achievement> delivered(Delivery d, int[] progress) {
        load();
        stats.add("deliveries");
        if (d.firstTry && !d.endless) stats.add("one_shot");
        if (d.warped) stats.add("warp_wins");
        if (d.noThrust && d.stars == 3) stats.add("no_thrust");
        if (d.closeCall) stats.add("close_call");
        if (d.endless) stats.add("endless");
        return check(progress);
    }

    /** 실패했을 때 (부딪힘, 블랙홀, 우주 미아). 새로 달성한 업적을 돌려준다 */
    static List<Achievement> failed(boolean swallowed, int[] progress) {
        load();
        stats.add("fails");
        if (swallowed) stats.add("swallowed");
        return check(progress);
    }

    /** 진행도가 목표에 닿은 업적을 달성으로 표시하고 저장한다 */
    static List<Achievement> check(int[] progress) {
        load();
        List<Achievement> fresh = new ArrayList<>();
        for (Achievement a : Achievement.values()) {
            if (!done.contains(a) && a.current(stats, progress) >= a.goal) {
                done.add(a);
                fresh.add(a);
            }
        }
        save();
        return fresh;
    }
}
