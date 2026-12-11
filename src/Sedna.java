import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;

/**
 * 세드나: 태양을 한 바퀴 도는 데 1만 년이 넘게 걸리는, 아주 길쭉한 궤도의 붉은 천체.
 * 게임에서는 길쭉한 타원 궤도를 따라 화면을 가로질러 움직인다. 소포가 날아가는 동안 자리가 계속 바뀐다.
 */
class Sedna implements CelestialBody {
    static final double RADIUS = 24, LONG = 300, SHORT = 80;   // 몸 반지름, 궤도의 긴·짧은 반지름
    static final double SPEED = 0.11;                          // 궤도 위에서 움직이는 빠르기 (라디안/초)
    private static final double MASS = 2200 * RADIUS * RADIUS;
    private final double cx, cy, tilt, start, dir;             // 궤도 중심, 궤도 기울기, 처음 위치(각도), 방향(+1/-1)

    Sedna(double cx, double cy, double tilt, double start, double dir) {
        this.cx = cx;
        this.cy = cy;
        this.tilt = tilt;
        this.start = start;
        this.dir = dir;
    }

    /** 궤도 위 각도 a 의 위치 */
    static double[] onOrbit(double cx, double cy, double tilt, double a) {
        double ox = JsMath.cos(a) * LONG, oy = JsMath.sin(a) * SHORT;
        double c = JsMath.cos(tilt), s = JsMath.sin(tilt);
        return new double[]{cx + ox * c - oy * s, cy + ox * s + oy * c};
    }

    double[] at(double t) { return onOrbit(cx, cy, tilt, start + dir * SPEED * t); }

    @Override
    public boolean pull(double px, double py, double t, double[] acc) {
        double[] p = at(t);
        double dx = p[0] - px, dy = p[1] - py, dist2 = dx * dx + dy * dy;
        if (dist2 < RADIUS * RADIUS) return true;
        double k = MASS / (dist2 * Math.sqrt(dist2));
        acc[0] += dx * k;
        acc[1] += dy * k;
        return false;
    }

    @Override
    public void draw(Graphics2D g, double anim, double flightTime) {
        // 지금 자리부터 앞으로 16초 동안 지나갈 길을 붉은 점선으로 (가까운 쪽은 진하게, 먼 쪽은 흐리게)
        double now = start + dir * SPEED * flightTime;
        double span = dir * SPEED * Rules.MAX_STEPS * Rules.DT;
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 1; i <= 48; i++) {
            if (i % 2 == 0) continue;                                // 한 칸씩 건너뛰어 점선처럼
            double[] a = onOrbit(cx, cy, tilt, now + span * (i - 1) / 48);
            double[] b = onOrbit(cx, cy, tilt, now + span * i / 48);
            int alpha = (int) (190 * (1 - i / 52.0));
            g.setColor(new Color(255, 130, 100, alpha));
            g.draw(new Line2D.Double(a[0], a[1], b[0], b[1]));
        }

        double[] p = at(flightTime);
        double x = p[0], y = p[1], r = RADIUS;
        Paints.glow(g, x, y, r * 2.4, new Color(255, 120, 90, 55));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new Point2D.Double(x - r * 0.4, y - r * 0.4),
                new float[]{0f, 0.6f, 1f}, new Color[]{new Color(236, 150, 120), new Color(168, 70, 52), new Color(54, 24, 26)}, CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }
}
