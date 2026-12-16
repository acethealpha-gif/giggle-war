import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WinScreen implements Screen {
    private final GamePanel app;
    private final Defs.Hero h1, h2;
    private final int winner;
    private final List<Button> buttons = new ArrayList<>();
    private final Random rnd = new Random();
    private int mx, my;
    private double time;
    private final double[][] sparks = new double[60][4];

    public WinScreen(GamePanel app, Defs.Hero h1, Defs.Hero h2, int winner) {
        this.app = app; this.h1 = h1; this.h2 = h2; this.winner = winner;
        int bw = 260, bh = 56, y = 625, gap = 30, x0 = (1280 - (3 * bw + 2 * gap)) / 2;
        buttons.add(new Button(x0, y, bw, bh, "REMATCH", () -> app.setScreen(new BattleScreen(app, h1, h2))));
        buttons.add(new Button(x0 + bw + gap, y, bw, bh, "CHOOSE HEROES", () -> app.setScreen(new SelectScreen(app))));
        buttons.add(new Button(x0 + 2 * (bw + gap), y, bw, bh, "MAIN MENU", () -> app.setScreen(new TitleScreen(app))));
        buttons.get(0).color = new Color(140, 40, 70);
        for (double[] s : sparks) { s[0] = rnd.nextDouble() * 1280; s[1] = rnd.nextDouble() * 720; s[2] = 20 + rnd.nextDouble() * 50; s[3] = 3 + rnd.nextDouble() * 6; }
    }

    public void update(double dt) {
        time += dt;
        for (double[] s : sparks) { s[1] -= s[2] * dt; if (s[1] < -10) { s[1] = 730; s[0] = rnd.nextDouble() * 1280; } }
    }

    public void paint(Graphics2D g) {
        Stage.draw(g, time);
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(0, 0, 1280, 720);
        Defs.Hero w = winner == 0 ? h1 : h2;
        Color pc = winner == 0 ? new Color(130, 200, 255) : new Color(255, 130, 130);
        g.setColor(Gfx.alpha(Gfx.GOLD, 150));
        for (double[] s : sparks) g.fill(new java.awt.geom.Ellipse2D.Double(s[0], s[1], s[3], s[3]));
        Gfx.glow(g, 640, 360, 300, Gfx.alpha(w.color, 110));
        Sprites.draw(g, w, "idle", 640, 590 + Math.sin(time * 2.4) * 4, 430, w.facesRight != (winner == 0), 1, 0, 1);
        Gfx.outlined(g, "PLAYER " + (winner + 1) + " WINS!", 640, 110, Gfx.font(76), pc, new Color(10, 10, 30));
        Gfx.outlined(g, w.name + " - " + w.title, 640, 165, Gfx.font(30), Gfx.GOLD, new Color(10, 10, 30));
        for (Button b : buttons) b.draw(g, mx, my);
    }

    public void mousePressed(int x, int y) {
        for (Button b : buttons) if (b.hit(x, y)) { b.action.run(); return; }
    }

    public void mouseMoved(int x, int y) { mx = x; my = y; }
}
