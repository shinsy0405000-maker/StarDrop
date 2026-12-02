import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 새 버전 확인: 게임을 켤 때 GitHub 의 최신 배포(releases/latest)를 한 번 보고,
 * 지금 버전(Rules.VERSION)보다 새것이면 알려 준다. 인터넷이 안 되면 아무 일도 없다.
 */
final class UpdateCheck {
    private UpdateCheck() { }

    static final String LATEST_API = "https://api.github.com/repos/shinsy0405000-maker/StarDrop/releases/latest";
    static final String RELEASES = "https://github.com/shinsy0405000-maker/StarDrop/releases/";

    /**
     * 따로 도는 스레드에서 확인한다 (게임이 멈추지 않게).
     * @param onNewer 새 버전이 있으면 (버전 글자, 배포 페이지 주소) 로 불린다. 확인하는 스레드에서 불리니 화면 일은 조심
     */
    static void start(BiConsumer<String, String> onNewer) {
        Thread t = new Thread(() -> {
            try {
                HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
                HttpRequest req = HttpRequest.newBuilder(URI.create(LATEST_API))
                        .timeout(Duration.ofSeconds(8))
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "StarDrop/" + Rules.VERSION)
                        .build();
                HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
                if (r.statusCode() != 200) return;
                String tag = field(r.body(), "tag_name");
                if (tag != null && newer(tag, Rules.VERSION)) onNewer.accept(tag.replaceFirst("^v", ""), RELEASES + "tag/" + tag);
            } catch (Exception e) {
                // 인터넷이 안 되거나 GitHub 가 바쁘면 조용히 넘어간다
            }
        }, "update-check");
        t.setDaemon(true);
        t.start();
    }

    private static String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    /** "v1.3.1" 이 "1.3.0" 보다 새것인가 (자리마다 숫자로 비교) */
    static boolean newer(String latest, String current) {
        int[] a = parts(latest), b = parts(current);
        for (int i = 0; i < 3; i++) {
            if (a[i] != b[i]) return a[i] > b[i];
        }
        return false;
    }

    private static int[] parts(String version) {
        int[] out = new int[3];
        String[] p = version.replaceFirst("^v", "").split("\\.");
        for (int i = 0; i < 3 && i < p.length; i++) {
            try {
                out[i] = Integer.parseInt(p[i].replaceAll("[^0-9].*$", ""));
            } catch (NumberFormatException e) {
                out[i] = 0;
            }
        }
        return out;
    }
}
