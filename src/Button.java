import java.awt.*;

/** A simple clickable button drawn by hand (works with the scaled 1280x720 canvas). */
public class Button {
    public final Rectangle r;
    public String text;
    public final Runnable action;
    public Color color = new Color(60, 40, 110);
    public boolean enabled = true;

    public Button(int x, int y, int w, int h, String text, Runnable action) {
        this.r = new Rectangle(x, y, w, h);
        this.text = text;
        this.action = action;
    }

    public boolean hit(int x, int y) { return enabled && r.contains(x, y); }

    public void draw(Graphics2D g, int mx, int my) {
        boolean hover = enabled && r.contains(mx, my);
        Color fill = enabled ? (hover ? color.brighter() : color) : new Color(50, 50, 60);
        Gfx.box(g, r.x, r.y, r.width, r.height, 16, Gfx.alpha(fill, 235),
            hover ? Gfx.GOLD : new Color(255, 255, 255, 120), hover ? 3f : 1.5f);
        Font f = Gfx.font(Math.min(26, r.height / 2));
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        Gfx.text(g, text, r.x + (r.width - fm.stringWidth(text)) / 2.0, r.y + r.height / 2.0 + fm.getAscent() / 2.0 - 3, f,
            enabled ? Color.WHITE : Color.GRAY);
    }
}
