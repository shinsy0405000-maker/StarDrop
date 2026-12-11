import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * 도착지(배달지) 스킨: 소포가 들어가야 하는 자리의 모양. 크기(Rules.TARGET_R)는 스킨과 상관없이 같다.
 * 새 스킨: 아래 목록에 한 줄 + draw() 의 switch 에 그리는 법 + LangTable 에 이름 번역.
 */
enum GoalSkin implements Cosmetic {
    //       id          이름            얻는 방법
    CLASSIC ("classic",  "기본 배달지",  Unlock.free()),
    MAILBOX ("mailbox",  "빨간 우체통",  Unlock.stars(120)),
    STARGATE("stargate", "별의 문",      Unlock.stars(240)),
    PLANET  ("planet",   "작은 행성",    Unlock.achievement(Achievement.EARTH)),
    BULLSEYE("bullseye", "과녁",         Unlock.achievement(Achievement.ONE_SHOT)),
    VORTEX  ("vortex",   "작은 블랙홀",  Unlock.achievement(Achievement.SWALLOWED)),
    CROWN   ("crown",    "왕관",         Unlock.achievement(Achievement.PERFECT)),
    HEART   ("heart",    "명왕성의 하트", Unlock.achievement(Achievement.OUTER_TOUR));

    final String id, name;
    final Unlock unlock;

    GoalSkin(String id, String name, Unlock unlock) {
        this.id = id;
        this.name = name;
        this.unlock = unlock;
    }

    @Override public String id() { return id; }
    @Override public String title() { return name; }
    @Override public Unlock unlock() { return unlock; }

    static GoalSkin byId(String id) {
        for (GoalSkin s : values()) if (s.id.equals(id)) return s;
        return null;
    }

    /** 도착지를 (x, y) 에 그린다. anim 은 흐르는 시간(초) */
    void draw(Graphics2D g, double x, double y, double anim) {
        double pulse = (anim * 0.7) % 1;
        switch (this) {
            case CLASSIC -> {          // 민트색 도는 호 세 개 (웹 버전과 같음)
                Paints.glow(g, x, y, 70, new Color(111, 242, 196, 66));
                g.setColor(new Color(111, 242, 196, (int) ((1 - pulse) * 153)));
                g.setStroke(new BasicStroke(1.5f));
                Paints.ring(g, x, y, Rules.TARGET_R + pulse * 34);
                g.setColor(Ui.MINT);
                g.setStroke(new BasicStroke(4f));
                double r = Rules.TARGET_R - 5;
                for (int i = 0; i < 3; i++) {
                    g.draw(new Arc2D.Double(x - r, y - r, r * 2, r * 2, -Math.toDegrees(anim * 0.9) - i * 120, -89, Arc2D.OPEN));
                }
                g.setStroke(new BasicStroke(1.5f));
                g.setColor(new Color(111, 242, 196, 140));
                g.draw(new Arc2D.Double(x - 13, y - 13, 26, 26, Math.toDegrees(anim * 1.4), -252, Arc2D.OPEN));
                g.setColor(new Color(234, 255, 247));
                Paints.circle(g, x, y, 3.5);
            }
            case MAILBOX -> {          // 빨간 우체통. 깃발이 살랑살랑
                halo(g, x, y, pulse, new Color(255, 110, 100));
                double bx = x - 11, by = y - 14;
                g.setColor(new Color(225, 65, 60));
                g.fill(new RoundRectangle2D.Double(bx, by, 22, 24, 12, 12));
                g.setColor(new Color(120, 20, 25));
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(x - 6, y - 4, x + 6, y - 4));                    // 넣는 구멍
                g.setColor(new Color(190, 190, 205));
                g.draw(new Line2D.Double(x, y + 10, x, y + 18));                           // 기둥
                double flag = -0.6 + Math.sin(anim * 3) * 0.25;
                g.setColor(new Color(255, 205, 90));
                g.draw(new Line2D.Double(x + 11, y - 2, x + 11 + Math.cos(flag) * 9, y - 2 + Math.sin(flag) * 9));
            }
            case STARGATE -> {         // 금빛 별 테두리가 천천히 돈다
                halo(g, x, y, pulse, new Color(255, 205, 90));
                g.setColor(new Color(255, 215, 110));
                g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(star(x, y, Rules.TARGET_R - 3, (Rules.TARGET_R - 3) * 0.45, anim * 0.5));
                g.setColor(new Color(255, 245, 215));
                Paints.circle(g, x, y, 3.5);
            }
            case PLANET -> {           // 고리 달린 작은 파란 행성
                halo(g, x, y, pulse, new Color(110, 170, 255));
                g.setColor(new Color(150, 200, 255, 120));
                g.setStroke(new BasicStroke(1.6f));
                g.draw(new Ellipse2D.Double(x - 25, y - 7, 50, 14));                       // 고리 뒤쪽
                g.setColor(new Color(70, 130, 230));
                Paints.circle(g, x, y, 12);
                g.setColor(new Color(130, 200, 140));
                Paints.circle(g, x - 4, y - 3, 4.5);                                        // 대륙
                g.setColor(new Color(200, 225, 255));
                g.draw(new Arc2D.Double(x - 25, y - 7, 50, 14, 180, 180, Arc2D.OPEN));     // 고리 앞쪽
                double a = anim * 1.2;
                Paints.circle(g, x + Math.cos(a) * 25, y + Math.sin(a) * 7, 1.8);         // 고리 위를 도는 빛
            }
            case BULLSEYE -> {         // 빨강·흰색 과녁
                halo(g, x, y, pulse, new Color(255, 120, 110));
                Color red = new Color(230, 70, 65), white = new Color(245, 240, 240);
                double[] rs = {Rules.TARGET_R - 4, 19, 12, 5};
                for (int i = 0; i < rs.length; i++) {
                    g.setColor(i % 2 == 0 ? red : white);
                    Paints.circle(g, x, y, rs[i]);
                }
            }
            case VORTEX -> {           // 작은 블랙홀: 검은 가운데와 도는 빛띠
                Paints.glow(g, x, y, 60, new Color(160, 100, 255, 70));
                g.setColor(new Color(170, 120, 255, (int) ((1 - pulse) * 140)));
                g.setStroke(new BasicStroke(1.5f));
                Paints.ring(g, x, y, Rules.TARGET_R + pulse * 30);
                g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 4; i++) {
                    double r = 13 + i * 4;
                    g.setColor(new Color(200, 160, 255, 210 - i * 40));
                    g.draw(new Arc2D.Double(x - r, y - r, r * 2, r * 2, Math.toDegrees(anim * (2.2 - i * 0.35)) + i * 90, 150, Arc2D.OPEN));
                }
                g.setColor(new Color(6, 4, 14));
                Paints.circle(g, x, y, 10);
                g.setColor(new Color(200, 160, 255, 160));
                g.setStroke(new BasicStroke(1f));
                Paints.ring(g, x, y, 10.5);
            }
            case CROWN -> {            // 금빛 왕관과 반짝임
                halo(g, x, y, pulse, new Color(255, 205, 90));
                Path2D c = new Path2D.Double();
                c.moveTo(x - 16, y + 9);
                c.lineTo(x - 18, y - 9);
                c.lineTo(x - 8, y - 1);
                c.lineTo(x, y - 14);
                c.lineTo(x + 8, y - 1);
                c.lineTo(x + 18, y - 9);
                c.lineTo(x + 16, y + 9);
                c.closePath();
                g.setColor(new Color(255, 205, 80));
                g.fill(c);
                g.setColor(new Color(255, 245, 200));
                for (int i = 0; i < 3; i++) Paints.circle(g, x - 10 + i * 10, y + 4, 2);
                double tw = 0.5 + 0.5 * Math.sin(anim * 5);
                g.setColor(new Color(255, 255, 255, (int) (230 * tw)));
                g.setStroke(new BasicStroke(1.2f));
                g.draw(new Line2D.Double(x + 20, y - 16 - 3 * tw, x + 20, y - 16 + 3 * tw));
                g.draw(new Line2D.Double(x + 20 - 3 * tw, y - 16, x + 20 + 3 * tw, y - 16));
            }
            case HEART -> {            // 명왕성의 하얀 하트 (톰보 영역)가 두근거린다
                halo(g, x, y, pulse, new Color(255, 190, 200));
                double beat = 1 + 0.08 * Math.max(0, Math.sin(anim * 6)) , s = 13 * beat;
                Path2D h = new Path2D.Double();
                h.moveTo(x, y + s);
                h.curveTo(x - s * 1.5, y + s * 0.1, x - s, y - s * 1.1, x, y - s * 0.35);
                h.curveTo(x + s, y - s * 1.1, x + s * 1.5, y + s * 0.1, x, y + s);
                Paints.glow(g, x, y, 34, new Color(255, 200, 210, 80));
                g.setColor(new Color(255, 244, 236));
                g.fill(h);
                g.setColor(new Color(220, 150, 130));
                g.setStroke(new BasicStroke(1.4f));
                g.draw(h);
            }
        }
    }

    /** 은은한 빛 + 퍼져 나가는 고리 (도착지 자리를 알아보게) */
    private static void halo(Graphics2D g, double x, double y, double pulse, Color c) {
        Paints.glow(g, x, y, 66, new Color(c.getRed(), c.getGreen(), c.getBlue(), 60));
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) ((1 - pulse) * 150)));
        g.setStroke(new BasicStroke(1.5f));
        Paints.ring(g, x, y, Rules.TARGET_R + pulse * 34);
    }

    private static Path2D star(double x, double y, double outer, double inner, double angle) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double a = angle - Math.PI / 2 + i * Math.PI / 5, r = i % 2 == 0 ? outer : inner;
            if (i == 0) p.moveTo(x + Math.cos(a) * r, y + Math.sin(a) * r);
            else p.lineTo(x + Math.cos(a) * r, y + Math.sin(a) * r);
        }
        p.closePath();
        return p;
    }

    /** 카드 미리보기: 크기를 줄여서 가운데에 */
    @Override
    public BufferedImage preview(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Ui.VOID);
        g.fillRect(0, 0, w, h);
        g.clip(new java.awt.Rectangle(0, 0, w, h));
        g.translate(w / 2.0, h / 2.0);
        g.scale(0.8, 0.8);
        draw(g, 0, 0, 0.35);
        g.dispose();
        return img;
    }
}
