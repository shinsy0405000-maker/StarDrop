import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

/**
 * 에리스: 명왕성보다 작지만 더 무거운 왜소행성 (명왕성을 행성에서 빼게 만든 천체).
 * 크기는 작은데 질량이 커서, 가까이 지나가면 블랙홀처럼 확 꺾인다. 위성 디스노미아는 Moon 으로 따로 돈다.
 */
class Eris extends GravityBody {
    static final double RADIUS = 19;

    Eris(double x, double y) {
        super(x, y, 5_500_000, RADIUS, 0);
    }

    @Override
    public void draw(Graphics2D g, double anim, double flightTime) {
        double x = getX(), y = getY(), r = RADIUS;
        // 무거운 천체라는 표시: 주위 공간이 휘어 보이는 얇은 고리들
        for (int i = 0; i < 3; i++) {
            double rr = r + 12 + i * 12 + Math.sin(anim * 1.6 + i) * 2;
            g.setColor(new Color(200, 225, 255, 46 - i * 12));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new Ellipse2D.Double(x - rr, y - rr, rr * 2, rr * 2));
        }
        Paints.glow(g, x, y, r * 3, new Color(230, 240, 255, 70));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new Point2D.Double(x - r * 0.4, y - r * 0.4),
                new float[]{0f, 0.6f, 1f}, new Color[]{new Color(255, 255, 255), new Color(196, 206, 222), new Color(70, 76, 96)}, CycleMethod.NO_CYCLE));
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
    }
}
