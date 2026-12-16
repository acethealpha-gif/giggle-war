import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** Draws a hero in a pose. Uses your PNG if it exists, otherwise a placeholder figure. */
public final class Sprites {
    private Sprites() {}

    /**
     * @param pose    "idle", "hurt", "ko", "attack", "levitate" or "select" (hero-select picture, falls back to idle)
     * @param x,y     bottom-center of the sprite (the feet)
     * @param flip    mirror horizontally
     * @param fallDir for KO: +1 falls to the right, -1 to the left
     */
    public static void draw(Graphics2D g, Defs.Hero h, String pose, double x, double y, double targetH,
                            boolean flip, double alpha, double flash, int fallDir) {
        BufferedImage idle = Assets.hero(h.id, "idle");
        BufferedImage img = Assets.hero(h.id, pose);
        boolean rotated = false;
        if (img == null && !pose.equals("idle")) {
            img = idle;
            if (pose.equals("ko")) rotated = true;
        }
        AffineTransform old = g.getTransform();
        Composite oldC = g.getComposite();
        g.translate(x, y);
        if (alpha < 1) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.max(0, alpha)));

        if (img == null) {
            placeholder(g, h, pose, targetH, flip, fallDir);
        } else {
            double sc;
            boolean realKo = pose.equals("ko") && !rotated;
            if (realKo) sc = Math.min(0.9 * targetH / img.getHeight(), 1.3 * targetH / img.getWidth());
            else if (pose.equals("select")) sc = Math.min(targetH / img.getHeight(), 205.0 / img.getWidth());  // fit inside the hero card
            else sc = targetH * (pose.equals("hurt") ? 0.97 : 1.0) / img.getHeight();
            double w = img.getWidth() * sc, hh = img.getHeight() * sc;
            if (rotated) {
                g.translate(0, -w / 2);
                g.rotate(fallDir * Math.PI / 2);
            }
            if (flip) g.scale(-1, 1);
            g.drawImage(img, (int) Math.round(-w / 2), (int) Math.round(-hh), (int) Math.round(w), (int) Math.round(hh), null);
            if (flash > 0) {
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.min(1, flash * Math.max(0, alpha))));
                g.drawImage(Assets.white(img), (int) Math.round(-w / 2), (int) Math.round(-hh), (int) Math.round(w), (int) Math.round(hh), null);
            }
        }
        g.setComposite(oldC);
        g.setTransform(old);
    }

    /** Simple stand-in figure until the real sprite PNG is added. */
    private static void placeholder(Graphics2D g, Defs.Hero h, String pose, double targetH, boolean flip, int fallDir) {
        Color c = h.color;
        if (pose.equals("hurt")) c = new Color(Math.min(255, c.getRed() + 60), c.getGreen() / 2, c.getBlue() / 2);
        double w = targetH * 0.42;
        boolean ko = pose.equals("ko");
        if (ko) {
            g.translate(0, -w / 2);
            g.rotate(fallDir * Math.PI / 2);
        }
        double lift = pose.equals("levitate") ? 0 : 0;
        g.setColor(Gfx.alpha(c.darker().darker(), 255));
        g.fill(new RoundRectangle2D.Double(-w / 2, -targetH * 0.58 + lift, w, targetH * 0.58, 40, 40));
        g.setColor(c);
        g.fill(new RoundRectangle2D.Double(-w / 2 + 6, -targetH * 0.56 + lift, w - 12, targetH * 0.54, 36, 36));
        double hr = targetH * 0.16;
        g.setColor(c.brighter());
        g.fill(new Ellipse2D.Double(-hr, -targetH * 0.58 - hr * 1.6, hr * 2, hr * 2));
        g.setColor(Color.WHITE);
        double ex = flip ? -1 : 1;
        g.fill(new Ellipse2D.Double(ex * hr * 0.25 - hr * 0.15, -targetH * 0.58 - hr * 1.05, hr * 0.3, hr * 0.3));
        g.fill(new Ellipse2D.Double(ex * hr * 0.7 - hr * 0.15, -targetH * 0.58 - hr * 1.05, hr * 0.3, hr * 0.3));
        if (pose.equals("attack")) {
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(6f));
            g.draw(new Line2D.Double(0, -targetH * 0.4, ex * w * 0.9, -targetH * 0.5));
            g.setStroke(new BasicStroke(1f));
        }
        g.setFont(Gfx.font(18));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Color.WHITE);
        g.drawString(h.name, -fm.stringWidth(h.name) / 2, (int) (-targetH * 0.3));
        g.setFont(Gfx.plain(11));
        fm = g.getFontMetrics();
        String s = h.id + "_" + pose + ".png";
        g.setColor(new Color(255, 255, 255, 170));
        g.drawString(s, -fm.stringWidth(s) / 2, (int) (-targetH * 0.22));
    }
}
