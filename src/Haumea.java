import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.RadialGradientPaint;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

/**
 * 하우메아: 너무 빨리 자전해서 럭비공처럼 길쭉해진 왜소행성 (하루가 4시간이 안 된다).
 * 길쭉한 몸의 무게를 질량 세 개(가운데 하나, 양 끝 둘)로 나눠서 계산하고, 그 세 점이 몸과 함께 돌아간다.
 * 그래서 끌어당기는 방향이 시간에 따라 바뀐다. 가는 고리도 있다.
 */
class Haumea implements CelestialBody {
    static final double A = 56, B = 28;                   // 긴 반지름, 짧은 반지름
    private static final double MASS = 2200 * A * B * 1.1, END = 0.55;   // 양 끝 질량은 중심에서 긴 반지름의 0.55배 자리
    private final double x, y, phase, spin;

    Haumea(double x, double y, double phase, double spin) {
        this.x = x;
        this.y = y;
        this.phase = phase;
        this.spin = spin;
    }

    static double space() { return A * 1.45 + 4; }        // 고리까지

    private double angle(double t) { return phase + spin * t; }

    @Override
    public boolean pull(double px, double py, double t, double[] acc) {
        double a = angle(t), c = JsMath.cos(a), s = JsMath.sin(a);
        // 몸 안으로 들어왔나: 몸과 같이 돌린 좌표에서 타원 방정식
        double dx = px - x, dy = py - y, u = dx * c + dy * s, v = -dx * s + dy * c;
        if ((u / A) * (u / A) + (v / B) * (v / B) < 1) return true;
        // 질량 세 개의 중력 (가운데 40%, 양 끝 30%씩)
        double[][] parts = {{0, 0.4}, {END * A, 0.3}, {-END * A, 0.3}};
        for (double[] p : parts) {
            double bx = x + c * p[0], by = y + s * p[0];
            double ex = bx - px, ey = by - py, d2 = ex * ex + ey * ey;
            double k = MASS * p[1] / (d2 * Math.sqrt(d2));
            acc[0] += ex * k;
            acc[1] += ey * k;
        }
        return false;
    }

    @Override
    public void draw(Graphics2D g, double anim, double flightTime) {
        Paints.glow(g, x, y, A * 1.8, new Color(220, 235, 255, 36));
        AffineTransform old = g.getTransform();
        g.translate(x, y);
        g.rotate(angle(flightTime));
        // 가는 고리
        g.setColor(new Color(220, 230, 255, 70));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Ellipse2D.Double(-A * 1.45, -A * 0.5, A * 2.9, A * 1.0));
        // 길쭉한 몸 (하얀 얼음, 붉은 점)
        g.setPaint(new RadialGradientPaint(new Point2D.Double(0, 0), (float) A, new Point2D.Double(-A * 0.35, -B * 0.4),
                new float[]{0f, 0.65f, 1f}, new Color[]{new Color(244, 248, 255), new Color(160, 172, 196), new Color(52, 56, 76)}, CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Double(-A, -B, A * 2, B * 2));
        g.setColor(new Color(170, 60, 70, 190));
        g.fill(new Ellipse2D.Double(A * 0.18, -B * 0.35, B * 0.6, B * 0.45));
        g.setTransform(old);
    }
}
