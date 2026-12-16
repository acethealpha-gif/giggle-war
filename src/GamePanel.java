import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/** The one big panel. Everything is drawn on a fixed 1280x720 canvas that scales to the window. */
public class GamePanel extends JPanel {
    public static final int W = 1280, H = 720;

    private Screen screen;
    private double scale = 1, offX = 0, offY = 0;
    private long last = System.nanoTime();
    private Timer timer;

    public GamePanel() {
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);
        setFocusable(true);
        MouseAdapter m = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (screen != null) screen.mousePressed(lx(e), ly(e));
            }
            @Override public void mouseMoved(MouseEvent e) {
                if (screen != null) screen.mouseMoved(lx(e), ly(e));
            }
            @Override public void mouseDragged(MouseEvent e) {
                if (screen != null) screen.mouseMoved(lx(e), ly(e));
            }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
        screen = new TitleScreen(this);
    }

    private int lx(MouseEvent e) { return (int) ((e.getX() - offX) / scale); }
    private int ly(MouseEvent e) { return (int) ((e.getY() - offY) / scale); }

    public void setScreen(Screen s) { this.screen = s; }

    public void start() {
        last = System.nanoTime();
        timer = new Timer(16, e -> {
            long now = System.nanoTime();
            double dt = Math.min(0.05, (now - last) / 1e9);
            last = now;
            if (screen != null) screen.update(dt);
            repaint();
        });
        timer.start();
    }

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        Gfx.setupHints(g);
        scale = Math.min(getWidth() / (double) W, getHeight() / (double) H);
        offX = (getWidth() - W * scale) / 2;
        offY = (getHeight() - H * scale) / 2;
        g.translate(offX, offY);
        g.scale(scale, scale);
        g.setClip(0, 0, W, H);
        if (screen != null) screen.paint(g);
        g.dispose();
    }

    /** Used by the headless test to render one frame into an image. */
    public void paintTo(Graphics2D g) {
        Gfx.setupHints(g);
        g.setClip(0, 0, W, H);
        if (screen != null) screen.paint(g);
    }

    public Screen screen() { return screen; }
}
