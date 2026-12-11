import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;
import java.util.prefs.Preferences;

/**
 * 오늘의 배달: 날짜로 구역을 만든다. 같은 날이면 누구의 컴퓨터에서든 똑같은 구역이 나온다.
 *
 * 그래서 서버가 없어도 친구와 같은 구역으로 기록을 겨룰 수 있다 ("결과 복사"로 글을 보내면 된다).
 * 날짜마다 가장 좋은 기록(발사 횟수 → 별 → 비행 시간 순으로 비교)과, 며칠 연속으로 배달했는지를 저장한다.
 * 저장 형식: "20261211=1,3,6.42;20261212=2,2,8.10;..." (날짜=발사 횟수,별,비행 시간)
 */
final class DailyRecords {
    private DailyRecords() { }

    private static final String KEY = "daily";
    private static final int KEEP_DAYS = 300;      // 최근 300일치만 남긴다 (Preferences 한 칸에는 8192자까지만 들어간다)

    /** 기록 하나 */
    static final class Result {
        final int tries, stars;
        final double time;

        Result(int tries, int stars, double time) {
            this.tries = tries;
            this.stars = stars;
            this.time = time;
        }

        /** 이 기록이 other 보다 좋은가: 발사가 적을수록 → 별이 많을수록 → 빠를수록 */
        boolean beats(Result other) {
            if (other == null) return true;
            if (tries != other.tries) return tries < other.tries;
            if (stars != other.stars) return stars > other.stars;
            return time < other.time - 1e-9;
        }
    }

    /** 오늘 날짜를 20261211 같은 숫자로 (이 컴퓨터의 날짜 기준) */
    static int today() {
        return toNumber(LocalDate.now());
    }

    static int toNumber(LocalDate d) { return d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth(); }

    static LocalDate toDate(int n) { return LocalDate.of(n / 10000, n / 100 % 100, n % 100); }

    /** "2026-12-11" */
    static String label(int n) { return String.format("%d-%02d-%02d", n / 10000, n / 100 % 100, n % 100); }

    /** 그날 구역의 씨앗 */
    static long seed(int date) { return 900_000_000L + date; }

    /**
     * 그날 구역의 구성. 무한 배달처럼 씨앗으로 정하되, 외딴 행성(왜소행성)이 하나 나올 수도 있다.
     * 너무 오래 걸리지 않게 행성은 2~3개로 한다.
     */
    static LevelConfig config(int date) {
        Mulberry32 r = new Mulberry32(date ^ 0x2545F491);
        int planets = 2 + (int) (r.next() * 2);
        double minTurn = 1.1 + r.next() * 0.5;
        int preview = 170 + (int) (r.next() * 50);
        int moons = r.next() < 0.5 ? 1 : 0;
        int holes = r.next() < 0.35 ? 1 : 0;
        int reps = r.next() < 0.35 ? 1 : 0;
        int worms = r.next() < 0.3 ? 1 : 0;
        int[] dwarfs = new int[5];
        if (r.next() < 0.6) dwarfs[(int) (r.next() * 5)] = 1;          // 60% 확률로 왜소행성 하나
        return new LevelConfig("오늘의 배달", planets, moons, holes, reps, worms, minTurn, preview, dwarfs);
    }

    // ------------------------------------------------------------ 저장
    private static Preferences prefs() {
        return Preferences.userRoot().node("stardrop");
    }

    /** 저장된 모든 기록 (날짜 순) */
    static TreeMap<Integer, Result> all() {
        TreeMap<Integer, Result> map = new TreeMap<>();
        try {
            for (String part : prefs().get(KEY, "").split(";")) {
                String[] kv = part.split("=");
                if (kv.length != 2) continue;
                String[] v = kv[1].split(",");
                map.put(Integer.parseInt(kv[0]), new Result(Integer.parseInt(v[0]), Integer.parseInt(v[1]), Double.parseDouble(v[2])));
            }
        } catch (Exception e) {
            // 망가진 기록은 읽은 데까지만
        }
        return map;
    }

    static Result get(int date) { return all().get(date); }

    /**
     * 배달했을 때 기록을 넣는다.
     * @return 그날의 최고 기록이 바뀌었으면 true
     */
    static boolean add(int date, int tries, int stars, double time) {
        TreeMap<Integer, Result> map = all();
        Result mine = new Result(tries, stars, time);
        if (!mine.beats(map.get(date))) return false;
        map.put(date, mine);
        while (map.size() > KEEP_DAYS) map.pollFirstEntry();
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Result> e : map.entrySet()) {
            if (sb.length() > 0) sb.append(';');
            Result r = e.getValue();
            sb.append(e.getKey()).append('=').append(r.tries).append(',').append(r.stars).append(',').append(String.format(java.util.Locale.ROOT, "%.2f", r.time));
        }
        try {
            prefs().put(KEY, sb.toString());
        } catch (Exception e) {
            // 저장 못 해도 게임은 계속
        }
        return true;
    }

    /** 지금 이어지고 있는 연속 배달 일수 (오늘 아직 안 했으면 어제까지 센다) */
    static int streak() {
        TreeMap<Integer, Result> map = all();
        LocalDate d = LocalDate.now();
        if (!map.containsKey(toNumber(d))) d = d.minusDays(1);
        int n = 0;
        while (map.containsKey(toNumber(d))) {
            n++;
            d = d.minusDays(1);
        }
        return n;
    }

    /** 지금까지 가장 길었던 연속 배달 일수 (업적용) */
    static int longestStreak() {
        int best = 0, run = 0;
        LocalDate prev = null;
        for (int n : all().keySet()) {
            LocalDate d = toDate(n);
            run = prev != null && prev.plusDays(1).equals(d) ? run + 1 : 1;
            best = Math.max(best, run);
            prev = d;
        }
        return best;
    }

    /** 친구에게 보낼 결과 글 (게임을 안 해 본 사람도 알아보게) */
    static String shareText(int date) {
        Result r = get(date);
        if (r == null) return "";
        String stars = "★".repeat(r.stars) + "☆".repeat(3 - r.stars);
        return Lang.f("별똥 택배 · 오늘의 배달 %s", label(date)) + "\n"
                + stars + " · " + Lang.f("발사 %d회", r.tries) + " · " + Lang.f("%.2f초", r.time) + "\n"
                + Lang.f("연속 %d일째", streak());
    }
}
