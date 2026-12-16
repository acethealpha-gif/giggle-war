import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

/** Small drawing helpers used by every screen. */
public final class Gfx {
    private Gfx() {}

    public static final Color GOLD = new Color(255, 214, 90);
    public static final Color PANEL = new Color(10, 12, 28, 215);

    public static Font font(int size) { return new Font("SansSerif", Font.BOLD, size); }
    public static Font plain(int size) { return new Font("SansSerif", Font.PLAIN, size); }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static void text(Graphics2D g, String s, double x, double y, Font f, Color c) {
        g.setFont(f); g.setColor(c); g.drawString(s, (float) x, (float) y);
    }

    public static void textC(Graphics2D g, String s, double cx, double y, Font f, Color c) {
        g.setFont(f);
        int w = g.getFontMetrics().stringWidth(s);
        g.setColor(c); g.drawString(s, (float) (cx - w / 2.0), (float) y);
    }

    public static void textR(Graphics2D g, String s, double rx, double y, Font f, Color c) {
        g.setFont(f);
        int w = g.getFontMetrics().stringWidth(s);
        g.setColor(c); g.drawString(s, (float) (rx - w), (float) y);
    }

    /** Centered text with a dark outline (for banners and damage numbers). */
    public static void outlined(Graphics2D g, String s, double cx, double y, Font f, Color fill, Color outline) {
        g.setFont(f);
        int w = g.getFontMetrics().stringWidth(s);
        float x = (float) (cx - w / 2.0);
        g.setColor(outline);
        for (int dx = -3; dx <= 3; dx += 3) for (int dy = -3; dy <= 3; dy += 3)
            if (dx != 0 || dy != 0) g.drawString(s, x + dx, (float) y + dy);
        g.setColor(fill);
        g.drawString(s, x, (float) y);
    }

    public static void box(Graphics2D g, double x, double y, double w, double h, double arc, Color fill, Color border, float bw) {
        RoundRectangle2D.Double r = new RoundRectangle2D.Double(x, y, w, h, arc, arc);
        if (fill != null) { g.setColor(fill); g.fill(r); }
        if (border != null) { g.setColor(border); g.setStroke(new BasicStroke(bw)); g.draw(r); g.setStroke(new BasicStroke(1f)); }
    }

    public static List<String> wrap(FontMetrics fm, String s, int maxW) {
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : s.split(" ")) {
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            } else cur = new StringBuilder(test);
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines;
    }

    /** Draws wrapped text, returns the y after the last line. */
    public static int paragraph(Graphics2D g, String s, int x, int y, int maxW, Font f, Color c, int lineH) {
        g.setFont(f); g.setColor(c);
        for (String line : wrap(g.getFontMetrics(), s, maxW)) {
            g.drawString(line, x, y);
            y += lineH;
        }
        return y;
    }

    public static void glow(Graphics2D g, double x, double y, double r, Color c) {
        if (r < 1) return;
        Paint old = g.getPaint();
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r,
            new float[]{0f, 1f}, new Color[]{c, alpha(c, 0)}));
        g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        g.setPaint(old);
    }

    public static void yinYang(Graphics2D g, double cx, double cy, double r, double rot, Color a, Color b) {
        AffineTransform old = g.getTransform();
        g.translate(cx, cy);
        g.rotate(rot);
        g.setColor(b);
        g.fill(new Ellipse2D.Double(-r, -r, 2 * r, 2 * r));
        g.setColor(a);
        g.fill(new Arc2D.Double(-r, -r, 2 * r, 2 * r, 90, 180, Arc2D.PIE));
        g.fill(new Ellipse2D.Double(-r / 2, -r, r, r));
        g.setColor(b);
        g.fill(new Ellipse2D.Double(-r / 2, 0, r, r));
        g.fill(new Ellipse2D.Double(-r / 8, -r / 2 - r / 8, r / 4, r / 4));
        g.setColor(a);
        g.fill(new Ellipse2D.Double(-r / 8, r / 2 - r / 8, r / 4, r / 4));
        g.setColor(new Color(30, 30, 40));
        g.setStroke(new BasicStroke((float) Math.max(1, r / 25)));
        g.draw(new Ellipse2D.Double(-r, -r, 2 * r, 2 * r));
        g.setStroke(new BasicStroke(1f));
        g.setTransform(old);
    }

    public static void pentagram(Graphics2D g, double cx, double cy, double r, double rot, Color c, float width) {
        AffineTransform old = g.getTransform();
        g.translate(cx, cy);
        g.rotate(rot);
        g.setColor(c);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(-r, -r, 2 * r, 2 * r));
        g.draw(new Ellipse2D.Double(-r * 0.92, -r * 0.92, 2 * r * 0.92, 2 * r * 0.92));
        Path2D.Double p = new Path2D.Double();
        int[] order = {0, 2, 4, 1, 3, 0};
        for (int i = 0; i < order.length; i++) {
            double ang = -Math.PI / 2 + order[i] * 2 * Math.PI / 5;
            double px = Math.cos(ang) * r * 0.92, py = Math.sin(ang) * r * 0.92;
            if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        g.draw(p);
        g.setStroke(new BasicStroke(1f));
        g.setTransform(old);
    }

    public static void diamond(Graphics2D g, double cx, double cy, double r, Color c) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(cx, cy - r); p.lineTo(cx + r * 0.75, cy); p.lineTo(cx, cy + r); p.lineTo(cx - r * 0.75, cy); p.closePath();
        g.setColor(c); g.fill(p);
        g.setColor(new Color(255, 255, 255, 160)); g.setStroke(new BasicStroke(1.2f)); g.draw(p);
        g.setStroke(new BasicStroke(1f));
    }

    public static void setupHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
}
