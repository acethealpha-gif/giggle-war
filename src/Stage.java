import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** The battlefield background. Uses assets/stage.png, or a drawn placeholder (sun/sea left, lava right). */
public final class Stage {
    private Stage() {}

    public static void draw(Graphics2D g, double time) {
        BufferedImage img = Assets.stage();
        if (img != null) {
            double k = Math.max(1280.0 / img.getWidth(), 720.0 / img.getHeight());
            double w = img.getWidth() * k, h = img.getHeight() * k;
            g.drawImage(img, (int) ((1280 - w) / 2), (int) ((720 - h) / 2), (int) w, (int) h, null);
            return;
        }
        // left: sunny sky + dark blue sea
        g.setPaint(new GradientPaint(0, 0, new Color(120, 190, 250), 0, 420, new Color(210, 235, 255)));
        g.fillRect(0, 0, 640, 720);
        Gfx.glow(g, 170, 110, 150, new Color(255, 245, 190, 230));
        g.setColor(new Color(255, 250, 220));
        g.fill(new Ellipse2D.Double(140, 80, 60, 60));
        g.setPaint(new GradientPaint(0, 400, new Color(20, 70, 150), 0, 720, new Color(8, 25, 70)));
        g.fillRect(0, 400, 640, 320);
        g.setColor(new Color(255, 255, 255, 40));
        for (int i = 0; i < 9; i++) {
            double wy = 420 + i * 34, off = Math.sin(time * 1.2 + i) * 14;
            g.fill(new RoundRectangle2D.Double(30 + (i * 83) % 500 + off, wy, 90, 5, 5, 5));
        }
        // right: black / violet / red lava
        g.setPaint(new GradientPaint(640, 0, new Color(8, 4, 16), 640, 420, new Color(70, 10, 60)));
        g.fillRect(640, 0, 640, 720);
        g.setPaint(new GradientPaint(0, 420, new Color(110, 10, 40), 0, 720, new Color(255, 80, 30)));
        g.setClip(640, 420, 640, 300);
        g.fillRect(640, 420, 640, 300);
        g.setClip(0, 0, 1280, 720);
        for (int i = 0; i < 7; i++) {
            double lx = 700 + i * 90 + Math.sin(time + i) * 10;
            Gfx.glow(g, lx, 470 + (i % 3) * 60, 55, new Color(255, 120, 40, 120));
        }
        Path2D.Double rocks = new Path2D.Double();
        rocks.moveTo(640, 420);
        for (int i = 0; i <= 8; i++) rocks.lineTo(640 + i * 80, 420 - ((i * 53) % 90) - 30);
        rocks.lineTo(1280, 420); rocks.closePath();
        g.setColor(new Color(25, 8, 30));
        g.fill(rocks);
        // seam in the middle
        g.setPaint(new GradientPaint(560, 0, new Color(0, 0, 0, 0), 640, 0, new Color(40, 10, 60, 120)));
        g.fillRect(560, 0, 80, 720);
        // yin-yang platform
        AffineTransform old = g.getTransform();
        g.translate(640, 548);
        g.scale(1, 0.2);
        Gfx.yinYang(g, 0, 0, 300, time * 0.15, new Color(245, 245, 250), new Color(25, 20, 40));
        g.setTransform(old);
    }
}
