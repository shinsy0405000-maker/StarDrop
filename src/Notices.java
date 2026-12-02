import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 알림: 화면 오른쪽 위에 잠깐 떴다가 사라지는 작은 카드 (업적 달성, 새 스킨, 새 버전).
 *
 * add() 로 넣으면 차례대로 최대 3개까지 보인다. 오른쪽에서 미끄러져 들어오고, 시간이 다 되면 옅어지며 사라진다.
 * 알림 카드는 버튼(Widget)이라서 누르면 연결된 동작(업적 창 열기 등)을 하고 사라진다.
 * 다른 스레드(새 버전 확인)에서도 넣을 수 있게 synchronized 로 막아 둔다.
 */
final class Notices {
    private static final int MAX_SHOWN = 3;
    private static final double WIDTH = 330, SLIDE = 0.35, FADE = 0.45;

    /** 알림 하나 */
    private static final class Entry {
        final String title, body;
        final Color accent;
        final double life;              // 보이는 시간(초)
        final Runnable action;          // 누르면 할 일 (없으면 그냥 닫기)
        double born = Double.NaN;       // 화면에 나타난 시각 (아직 줄을 서 있으면 NaN)
        boolean closed;

        Entry(String title, String body, Color accent, double life, Runnable action) {
            this.title = title;
            this.body = body;
            this.accent = accent;
            this.life = life;
            this.action = action;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    synchronized void add(String title, String body, Color accent, double life, Runnable action) {
        entries.add(new Entry(title, body, accent, life, action));
    }

    /**
     * 이번 프레임에 보일 알림 카드들을 만든다 (그리기는 화면이 버튼처럼 해 준다).
     * @param now 게임 시간(anim), top 첫 카드의 위쪽 y
     */
    synchronized List<Widget> layout(Graphics2D g, int w, double top, double now) {
        entries.removeIf(e -> e.closed || (!Double.isNaN(e.born) && now - e.born > e.life));
        List<Widget> out = new ArrayList<>();
        double y = top;
        int shown = 0;
        for (Entry e : entries) {
            if (shown++ >= MAX_SHOWN) break;
            if (Double.isNaN(e.born)) e.born = now;
            double age = now - e.born;
            double in = Math.min(1, age / SLIDE), ease = 1 - (1 - in) * (1 - in) * (1 - in);
            double alpha = Math.min(ease, Math.min(1, (e.life - age) / FADE));
            double h = height(g, e);
            double x = w - 16 - WIDTH + (1 - ease) * (WIDTH + 24);
            out.add(new Card(new Rectangle2D.Double(x, y, WIDTH, h), e, Math.max(0, alpha)));
            y += h + 8;
        }
        return out;
    }

    private static Font titleFont() { return Ui.font(15, Font.BOLD, false, 0); }
    private static Font bodyFont() { return Ui.font(13, Font.PLAIN, false, 0); }

    /** 카드 높이: 제목 줄 수 + 설명 줄 수만큼 (영어처럼 길면 여러 줄로 접힌다) */
    private static double height(Graphics2D g, Entry e) {
        double h = 12 + TextWrap.lines(g, e.title, titleFont(), WIDTH - 36).size() * Ui.lineHeight(g, titleFont()) + 12;
        if (e.body != null && !e.body.isEmpty()) {
            h += TextWrap.lines(g, e.body, bodyFont(), WIDTH - 36).size() * Ui.lineHeight(g, bodyFont()) + 4;
        }
        return h;
    }

    /** 알림 카드 한 장 (누를 수 있는 버튼) */
    private static final class Card extends Widget {
        private final Entry entry;
        private final double alpha;

        Card(Rectangle2D rect, Entry entry, double alpha) {
            super(rect, () -> {
                entry.closed = true;
                if (entry.action != null) entry.action.run();
            });
            this.entry = entry;
            this.alpha = alpha;
        }

        @Override
        String key() { return "Notice@" + System.identityHashCode(entry); }

        @Override
        public void draw(Graphics2D g, double anim, double flightTime) {
            java.awt.Composite old = g.getComposite();
            g.setComposite(java.awt.AlphaComposite.SrcOver.derive((float) alpha));
            double x = rect.getX(), y = rect.getY(), w = rect.getWidth(), h = rect.getHeight();
            RoundRectangle2D box = new RoundRectangle2D.Double(x, y, w, h, 10, 10);
            g.setColor(Ui.mix(new Color(14, 15, 38), new Color(28, 30, 66), glow));
            g.fill(box);
            g.setColor(Ui.mix(Ui.LINE, entry.accent, 0.35 + 0.65 * glow));
            g.setStroke(new BasicStroke(1f));
            g.draw(box);
            g.setColor(entry.accent);
            g.fill(new RoundRectangle2D.Double(x + 1, y + 1, 4, h - 2, 4, 4));       // 왼쪽 색 띠
            double tx = x + 18, ty = y + 12;
            Font tf = titleFont(), bf = bodyFont();
            double th = Ui.lineHeight(g, tf);
            for (String line : TextWrap.lines(g, entry.title, tf, w - 36)) {
                Ui.text(g, line, tx, Ui.baseline(g, tf, ty, th), tf, entry.accent);
                ty += th;
            }
            if (entry.body != null && !entry.body.isEmpty()) {
                double by = ty + 4, bh = Ui.lineHeight(g, bf);
                for (String line : TextWrap.lines(g, entry.body, bf, w - 36)) {
                    Ui.text(g, line, tx, Ui.baseline(g, bf, by, bh), bf, Ui.SOFT_INK);
                    by += bh;
                }
            }
            g.setComposite(old);
        }
    }

}
