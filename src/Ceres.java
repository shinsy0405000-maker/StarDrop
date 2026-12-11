import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

/**
 * 세레스: 소행성대 한가운데 있는 왜소행성.
 * 둘레를 작은 바위(소행성) 띠가 천천히 돈다. 바위는 너무 작아서 중력은 없지만, 부딪히면 파손이다.
 */
class Ceres extends GravityBody {
    static final double RADIUS = 34;
    private final double[] rockAngle, rockDist, rockSize;   // 바위마다 처음 각도, 중심에서 거리, 크기
    private final double spin;                              // 바위 띠가 도는 속도 (라디안/초, 음수면 반대로)

    Ceres(double x, double y, double[] rockAngle, double[] rockDist, double[] rockSize, double spin) {
        super(x, y, 2200 * RADIUS * RADIUS, RADIUS, 0);
        this.rockAngle = rockAngle;
        this.rockDist = rockDist;
        this.rockSize = rockSize;
        this.spin = spin;
    }

    int rockCount() { return rockAngle.length; }
    double rockX(int i, double t) { return getX() + JsMath.cos(rockAngle[i] + spin * t) * rockDist[i]; }
    double rockY(int i, double t) { return getY() + JsMath.sin(rockAngle[i] + spin * t) * rockDist[i]; }

    @Override
    public boolean pull(double px, double py, double flightTime, double[] acc) {
        if (super.pull(px, py, flightTime, acc)) return true;          // 세레스 자체의 중력과 충돌
        for (int i = 0; i < rockAngle.length; i++) {                     // 바위에 부딪혔나
            double dx = rockX(i, flightTime) - px, dy = rockY(i, flightTime) - py, r = rockSize[i] + 2;
            if (dx * dx + dy * dy < r * r) return true;
        }
        return false;
    }

    @Override
    public void draw(Graphics2D g, double anim, double flightTime) {
        double x = getX(), y = getY(), r = RADIUS;
        Paints.glow(g, x, y, r * 2.2, new Color(200, 200, 215, 40));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new Point2D.Double(x - r * 0.4, y - r * 0.4),
                new float[]{0f, 0.6f, 1f}, new Color[]{new Color(196, 192, 186), new Color(118, 114, 110), new Color(44, 42, 48)}, CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        // 오카토르 충돌구의 밝은 점 (세레스의 유명한 하얀 반점)
        g.setColor(new Color(255, 255, 250, 230));
        g.fill(new Ellipse2D.Double(x + r * 0.15, y - r * 0.05, 5, 4));
        g.fill(new Ellipse2D.Double(x + r * 0.28, y + r * 0.02, 3, 3));
        // 소행성 띠
        for (int i = 0; i < rockAngle.length; i++) {
            double rx = rockX(i, flightTime), ry = rockY(i, flightTime), s = rockSize[i];
            g.setColor(new Color(150, 140, 128));
            g.fill(new Ellipse2D.Double(rx - s, ry - s * 0.8, s * 2, s * 1.6));
            g.setColor(new Color(210, 200, 185, 160));
            g.fill(new Ellipse2D.Double(rx - s * 0.6, ry - s * 0.6, s * 0.8, s * 0.6));
        }
    }
}
