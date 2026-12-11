import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

/**
 * 명왕성과 카론: 서로의 무게중심을 함께 도는 쌍둥이 천체.
 * 카론이 명왕성에 비해 아주 커서, 둘이 가운데의 빈 점(무게중심)을 돈다. 두 중력이 계속 자리를 바꾼다.
 */
class PlutoCharon implements CelestialBody {
    static final double PLUTO_R = 30, CHARON_R = 17, GAP = 105;
    private static final double PLUTO_M = 2200 * PLUTO_R * PLUTO_R, CHARON_M = PLUTO_M * 0.45;
    private final double cx, cy, phase, speed;   // 무게중심, 처음 각도, 도는 속도
    private final double plutoArm, charonArm;    // 무게중심에서 각자까지의 거리

    PlutoCharon(double cx, double cy, double phase, double speed) {
        this.cx = cx;
        this.cy = cy;
        this.phase = phase;
        this.speed = speed;
        plutoArm = GAP * CHARON_M / (PLUTO_M + CHARON_M);
        charonArm = GAP * PLUTO_M / (PLUTO_M + CHARON_M);
    }

    /** 차지하는 반지름 (카론이 도는 원까지) */
    static double space() { return GAP * PLUTO_M / (PLUTO_M + CHARON_M) + CHARON_R; }

    private double angle(double t) { return phase + speed * t; }
    double plutoX(double t) { return cx + JsMath.cos(angle(t)) * plutoArm; }
    double plutoY(double t) { return cy + JsMath.sin(angle(t)) * plutoArm; }
    double charonX(double t) { return cx - JsMath.cos(angle(t)) * charonArm; }
    double charonY(double t) { return cy - JsMath.sin(angle(t)) * charonArm; }

    /** 질량 하나의 만유인력을 더한다. 부딪혔으면 true */
    private static boolean pullOne(double bx, double by, double r, double m, double px, double py, double[] acc) {
        double dx = bx - px, dy = by - py, dist2 = dx * dx + dy * dy;
        if (dist2 < r * r) return true;
        double k = m / (dist2 * Math.sqrt(dist2));
        acc[0] += dx * k;
        acc[1] += dy * k;
        return false;
    }

    @Override
    public boolean pull(double px, double py, double t, double[] acc) {
        return pullOne(plutoX(t), plutoY(t), PLUTO_R, PLUTO_M, px, py, acc)
                || pullOne(charonX(t), charonY(t), CHARON_R, CHARON_M, px, py, acc);
    }

    @Override
    public void draw(Graphics2D g, double anim, double flightTime) {
        // 둘이 도는 궤도와 무게중심
        g.setColor(new Color(220, 225, 255, 30));
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{2f, 7f}, 0f));
        g.draw(new Ellipse2D.Double(cx - charonArm, cy - charonArm, charonArm * 2, charonArm * 2));
        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new Ellipse2D.Double(cx - 2, cy - 2, 4, 4));

        double px = plutoX(flightTime), py = plutoY(flightTime), r = PLUTO_R;
        Paints.glow(g, px, py, r * 2.1, new Color(240, 210, 180, 40));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(px, py), (float) r, new Point2D.Double(px - r * 0.4, py - r * 0.4),
                new float[]{0f, 0.6f, 1f}, new Color[]{new Color(236, 214, 190), new Color(176, 132, 100), new Color(60, 40, 36)}, CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Double(px - r, py - r, r * 2, r * 2));
        // 톰보 영역: 명왕성의 하얀 하트
        Path2D heart = new Path2D.Double();
        double hx = px + r * 0.12, hy = py + r * 0.05, s = r * 0.42;
        heart.moveTo(hx, hy + s);
        heart.curveTo(hx - s * 1.4, hy + s * 0.1, hx - s * 0.9, hy - s * 1.0, hx, hy - s * 0.35);
        heart.curveTo(hx + s * 0.9, hy - s * 1.0, hx + s * 1.4, hy + s * 0.1, hx, hy + s);
        g.setColor(new Color(255, 246, 236, 220));
        g.fill(heart);

        double qx = charonX(flightTime), qy = charonY(flightTime), q = CHARON_R;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(qx, qy), (float) q, new Point2D.Double(qx - q * 0.4, qy - q * 0.4),
                new float[]{0f, 0.6f, 1f}, new Color[]{new Color(214, 210, 206), new Color(130, 126, 124), new Color(46, 44, 50)}, CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Double(qx - q, qy - q, q * 2, q * 2));
        g.setColor(new Color(150, 70, 60, 170));                        // 카론의 붉은 극 (모르도르 마쿨라)
        g.fill(new Ellipse2D.Double(qx - q * 0.45, qy - q * 0.95, q * 0.9, q * 0.5));
    }
}
