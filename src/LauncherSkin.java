import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/**
 * 발사대 스킨: 소포가 출발하는 자리의 모양.
 * 새 스킨: 아래 목록에 한 줄 + draw() 의 switch 에 그리는 법 + LangTable 에 이름 번역.
 */
enum LauncherSkin implements Cosmetic {
    //       id          이름              얻는 방법
    CLASSIC ("classic",  "기본 발사대",    Unlock.free()),
    ORBIT   ("orbit",    "궤도 정거장",    Unlock.achievement(Achievement.FIRST)),
    RADAR   ("radar",    "레이더 발사대",  Unlock.stars(60)),
    HEX     ("hex",      "육각 발사대",    Unlock.stars(150)),
    PORTAL  ("portal",   "차원의 문",      Unlock.achievement(Achievement.WARP)),
    INFINITY("infinity", "무한 고리",      Unlock.achievement(Achievement.ENDLESS)),
    SUN     ("sun",      "태양 발사대",    Unlock.achievement(Achievement.SOLAR_TOUR)),
    STAMP   ("stamp",    "출석 도장",      Unlock.achievement(Achievement.DAILY));

    final String id, name;
    final Unlock unlock;

    LauncherSkin(String id, String name, Unlock unlock) {
        this.id = id;
        this.name = name;
        this.unlock = unlock;
    }

    @Override public String id() { return id; }
    @Override public String title() { return name; }
    @Override public Unlock unlock() { return unlock; }

    static LauncherSkin byId(String id) {
        for (LauncherSkin s : values()) if (s.id.equals(id)) return s;
        return null;
    }

    /** 발사대를 (x, y) 에 그린다. anim 은 흐르는 시간(초) */
    void draw(Graphics2D g, double x, double y, double anim) {
        switch (this) {
            case CLASSIC -> {          // 주황 고리와 눈금 12개 (웹 버전과 같음)
                g.setColor(new Color(255, 198, 92, 140));
                g.setStroke(new BasicStroke(1.5f));
                Paints.ring(g, x, y, 20);
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI / 6 + anim * 0.2;
                    g.draw(new Line2D.Double(x + Math.cos(a) * 24, y + Math.sin(a) * 24, x + Math.cos(a) * 28, y + Math.sin(a) * 28));
                }
            }
            case ORBIT -> {            // 고리 둘레를 도는 작은 위성 둘
                g.setColor(new Color(180, 210, 255, 150));
                g.setStroke(new BasicStroke(1.5f));
                Paints.ring(g, x, y, 18);
                g.setColor(new Color(180, 210, 255, 70));
                Paints.ring(g, x, y, 26);
                g.setColor(new Color(220, 235, 255));
                for (int i = 0; i < 2; i++) {
                    double a = anim * 1.3 + i * Math.PI;
                    Paints.circle(g, x + Math.cos(a) * 26, y + Math.sin(a) * 26, 2.6);
                }
            }
            case RADAR -> {            // 초록 레이더가 빙글빙글 훑는다
                g.setColor(new Color(111, 242, 196, 120));
                g.setStroke(new BasicStroke(1.5f));
                Paints.ring(g, x, y, 20);
                g.setColor(new Color(111, 242, 196, 60));
                Paints.ring(g, x, y, 28);
                double start = -Math.toDegrees(anim * 2.2);
                for (int i = 0; i < 6; i++) {        // 뒤로 갈수록 옅어지는 부채꼴
                    g.setColor(new Color(111, 242, 196, 70 - i * 11));
                    g.fill(new Arc2D.Double(x - 28, y - 28, 56, 56, start + i * 8, 8, Arc2D.PIE));
                }
            }
            case HEX -> {              // 서로 반대로 도는 육각형 둘
                g.setStroke(new BasicStroke(1.6f));
                g.setColor(new Color(120, 200, 255, 150));
                g.draw(polygon(x, y, 24, 6, anim * 0.4));
                g.setColor(new Color(120, 200, 255, 90));
                g.draw(polygon(x, y, 13, 6, -anim * 0.7));
                g.setColor(new Color(200, 235, 255));
                for (int i = 0; i < 6; i++) {
                    double a = anim * 0.4 + i * Math.PI / 3;
                    Paints.circle(g, x + Math.cos(a) * 24, y + Math.sin(a) * 24, 1.8);
                }
            }
            case PORTAL -> {           // 보라색 소용돌이
                Paints.glow(g, x, y, 34, new Color(170, 120, 255, 70));
                g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 3; i++) {
                    double r = 10 + i * 7;
                    g.setColor(new Color(190, 150, 255, 200 - i * 50));
                    g.draw(new Arc2D.Double(x - r, y - r, r * 2, r * 2, Math.toDegrees(anim * (1.6 - i * 0.4)) + i * 120, 200, Arc2D.OPEN));
                }
            }
            case INFINITY -> {         // ∞ 모양 길을 따라 빛이 돈다
                Path2D p = new Path2D.Double();
                for (int i = 0; i <= 64; i++) {
                    double t = i * Math.PI * 2 / 64, d = 1 + Math.sin(t) * Math.sin(t);
                    double px = x + 30 * Math.cos(t) / d, py = y + 30 * Math.sin(t) * Math.cos(t) / d;
                    if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
                }
                g.setColor(new Color(255, 198, 92, 130));
                g.setStroke(new BasicStroke(1.6f));
                g.draw(p);
                double t = anim * 1.5, d = 1 + Math.sin(t) * Math.sin(t);
                double px = x + 30 * Math.cos(t) / d, py = y + 30 * Math.sin(t) * Math.cos(t) / d;
                Paints.glow(g, px, py, 9, new Color(111, 242, 196, 200));
                g.setColor(new Color(230, 255, 245));
                Paints.circle(g, px, py, 2.2);
            }
            case SUN -> {              // 금빛 햇살
                Paints.glow(g, x, y, 38, new Color(255, 190, 70, 70));
                g.setColor(new Color(255, 205, 90, 170));
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Paints.ring(g, x, y, 17);
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8 + anim * 0.3, len = i % 2 == 0 ? 11 : 6;
                    g.draw(new Line2D.Double(x + Math.cos(a) * 21, y + Math.sin(a) * 21, x + Math.cos(a) * (21 + len), y + Math.sin(a) * (21 + len)));
                }
            }
            case STAMP -> {            // 빨간 출석 도장: 두 겹 원과 7개의 점(일주일)
                g.setColor(new Color(235, 90, 80, 210));
                g.setStroke(new BasicStroke(2.2f));
                Paints.ring(g, x, y, 21);
                g.setStroke(new BasicStroke(1.2f));
                Paints.ring(g, x, y, 16);
                for (int i = 0; i < 7; i++) {
                    double a = -Math.PI / 2 + i * Math.PI * 2 / 7 + anim * 0.15;
                    boolean lit = i <= (int) (anim * 1.5) % 8;
                    g.setColor(lit ? new Color(255, 120, 100) : new Color(120, 60, 60, 150));
                    Paints.circle(g, x + Math.cos(a) * 26, y + Math.sin(a) * 26, 2.4);
                }
            }
        }
    }

    /** 카드 미리보기: 어두운 우주 가운데에 발사대 */
    @Override
    public BufferedImage preview(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Ui.VOID);
        g.fillRect(0, 0, w, h);
        draw(g, w / 2.0, h / 2.0, 0.6);
        Skin.CLASSIC.drawHead(g, w / 2.0, h / 2.0, 16, 5.5, 2.6, 179, 0, 0);     // 발사대 위의 소포
        g.dispose();
        return img;
    }

    /** 가운데 (x, y), 반지름 r 인 정다각형 */
    static Path2D polygon(double x, double y, double r, int corners, double angle) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < corners; i++) {
            double a = angle + i * Math.PI * 2 / corners;
            if (i == 0) p.moveTo(x + Math.cos(a) * r, y + Math.sin(a) * r);
            else p.lineTo(x + Math.cos(a) * r, y + Math.sin(a) * r);
        }
        p.closePath();
        return p;
    }
}
