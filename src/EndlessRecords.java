import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * 무한 배달 랭킹 (이 컴퓨터에만 저장).
 *
 * 무한 배달 한 판 = 목숨 3개. 세 번 실패하면 판이 끝나고, 그때까지 연속으로 배달한 구역 수가 점수다.
 * 점수가 같으면 별을 더 많이 모은 판이 위, 그것도 같으면 먼저 세운 기록이 위.
 * 상위 10개만 남긴다. 저장 형식: "점수,별,시각;점수,별,시각;..."
 */
final class EndlessRecords {
    private EndlessRecords() { }

    static final int KEEP = 10;
    private static final String KEY = "endlessTop";

    /** 기록 하나 */
    static final class Entry {
        final int score, stars;
        final long time;          // 기록을 세운 시각 (1970년부터 잰 밀리초)

        Entry(int score, int stars, long time) {
            this.score = score;
            this.stars = stars;
            this.time = time;
        }

        /** 이 기록이 other 보다 위인가 */
        boolean beats(Entry other) {
            if (score != other.score) return score > other.score;
            if (stars != other.stars) return stars > other.stars;
            return time < other.time;
        }
    }

    private static Preferences prefs() {
        return Preferences.userRoot().node("stardrop");
    }

    /** 상위 기록들 (1위부터) */
    static List<Entry> top() {
        List<Entry> out = new ArrayList<>();
        try {
            for (String part : prefs().get(KEY, "").split(";")) {
                String[] p = part.split(",");
                if (p.length == 3) out.add(new Entry(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Long.parseLong(p[2])));
            }
        } catch (Exception e) {
            // 저장된 글이 망가졌으면 읽은 데까지만
        }
        return out;
    }

    /** 최고 점수 (기록이 없으면 0) */
    static int best() {
        List<Entry> list = top();
        return list.isEmpty() ? 0 : list.get(0).score;
    }

    /**
     * 판이 끝났을 때 기록을 넣는다.
     * @return 이번 기록의 순위 (1 = 1위). 10위 밖이거나 배달을 하나도 못 했으면 0
     */
    static int add(int score, int stars) {
        if (score <= 0) return 0;
        List<Entry> list = top();
        Entry mine = new Entry(score, stars, System.currentTimeMillis());
        int at = list.size();
        for (int i = 0; i < list.size(); i++) {
            if (mine.beats(list.get(i))) {
                at = i;
                break;
            }
        }
        if (at >= KEEP) return 0;
        list.add(at, mine);
        while (list.size() > KEEP) list.remove(list.size() - 1);
        StringBuilder sb = new StringBuilder();
        for (Entry e : list) {
            if (sb.length() > 0) sb.append(';');
            sb.append(e.score).append(',').append(e.stars).append(',').append(e.time);
        }
        try {
            prefs().put(KEY, sb.toString());
        } catch (Exception e) {
            // 저장 못 해도 게임은 계속
        }
        return at + 1;
    }

    /** 랭킹 표에 쓸 날짜 글자 (예: 2026-12-02) */
    static String date(long time) {
        return new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(time));
    }
}
