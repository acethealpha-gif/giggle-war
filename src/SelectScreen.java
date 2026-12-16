import java.awt.*;

public class SelectScreen implements Screen {
    private final GamePanel app;
    private final Button back;
    private int mx, my;
    private double time;
    private int picks = 0;
    private Defs.Hero p1;
    private double startT = -1;      // >=0 once both heroes are picked
    private Defs.Hero p2;

    private static final int CW = 220, CH = 400, GAP = 24, CY = 100;

    public SelectScreen(GamePanel app) {
        this.app = app;
        back = new Button(20, 14, 120, 44, "< BACK", () -> app.setScreen(new TitleScreen(app)));
    }

    private int cardX(int i) { return 42 + i * (CW + GAP); }

    private int hoverIndex() {
        for (int i = 0; i < Defs.HEROES.length; i++)
            if (new Rectangle(cardX(i), CY, CW, CH).contains(mx, my)) return i;
        return -1;
    }

    public void update(double dt) {
        time += dt;
        if (startT >= 0) {
            startT += dt;
            if (startT > 1.6) app.setScreen(new BattleScreen(app, p1, p2));
        }
    }

    public void paint(Graphics2D g) {
        Stage.draw(g, time);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, 1280, 720);
        String title = picks == 0 ? "PLAYER 1 - CHOOSE YOUR HERO" : picks == 1 ? "PLAYER 2 - CHOOSE YOUR HERO" : "GET READY!";
        Gfx.outlined(g, title, 640, 62, Gfx.font(40), picks == 1 ? new Color(255, 130, 130) : new Color(130, 200, 255), new Color(10, 10, 30));
        int hov = hoverIndex();
        for (int i = 0; i < Defs.HEROES.length; i++) {
            Defs.Hero h = Defs.HEROES[i];
            int x = cardX(i);
            boolean hv = i == hov && picks < 2;
            Gfx.box(g, x, CY, CW, CH, 22, new Color(15, 14, 36, hv ? 245 : 215), hv ? Gfx.GOLD : Gfx.alpha(h.color, 160), hv ? 4f : 2f);
            Gfx.glow(g, x + CW / 2.0, CY + 250, 120, Gfx.alpha(h.color, hv ? 110 : 60));
            Sprites.draw(g, h, "select", x + CW / 2.0, CY + 290 + Math.sin(time * 2.4 + i) * (hv ? 5 : 2), hv ? 280 : 262, false, 1, 0, 1);
            Gfx.textC(g, h.name, x + CW / 2.0, CY + 325, Gfx.font(26), Color.WHITE);
            Gfx.textC(g, h.title, x + CW / 2.0, CY + 349, Gfx.plain(13), new Color(230, 230, 255));
            Gfx.textC(g, h.role, x + CW / 2.0, CY + 372, Gfx.font(14), h.color);
            if (h == p1) tag(g, x, "P1", new Color(70, 140, 255));
            if (h == p2) tag(g, x + (h == p1 ? 56 : 0), "P2", new Color(255, 80, 90));
        }
        // skill info for hovered hero
        Gfx.box(g, 42, 520, 1196, 180, 20, Gfx.PANEL, new Color(255, 255, 255, 80), 1.5f);
        if (hov >= 0 && picks < 2) {
            Defs.Hero h = Defs.HEROES[hov];
            String[] tags = {"BASIC", "1ST SKILL (Lv 2)", "ULTIMATE (Lv 4)"};
            Gfx.text(g, h.name + "  -  " + h.title + "   |   " + Defs.BASE_HP + " HP", 64, 550, Gfx.font(20), h.color);
            for (int s = 0; s < 3; s++) {
                int x = 64 + s * 390;
                Defs.Skill sk = h.skills[s];
                Gfx.text(g, tags[s], x, 580, Gfx.font(12), new Color(255, 255, 255, 150));
                Gfx.text(g, sk.name + "  -  " + dmgText(h, s), x, 602, Gfx.font(17), Gfx.GOLD);
                Gfx.paragraph(g, sk.desc, x, 626, 360, Gfx.plain(14), Color.WHITE, 19);
            }
        } else {
            Gfx.textC(g, picks < 2 ? "Hover a hero to see their skills - click to pick" : "Both heroes locked in!", 640, 615, Gfx.plain(22), new Color(255, 255, 255, 190));
        }
        back.draw(g, mx, my);
        if (startT >= 0) {
            double a = Math.min(1, startT / 0.5);
            g.setColor(new Color(0, 0, 0, (int) (170 * a)));
            g.fillRect(0, 0, 1280, 720);
            Sprites.draw(g, p1, "select", 320, 560, 360, false, a, 0, 1);
            Sprites.draw(g, p2, "select", 960, 560, 360, p2.facesRight, a, 0, 1);
            Gfx.outlined(g, "VS", 640, 400, Gfx.font((int) (150 * Math.min(1, 0.4 + startT))), Gfx.GOLD, new Color(80, 10, 40));
            Gfx.outlined(g, p1.name, 320, 620, Gfx.font(44), new Color(130, 200, 255), new Color(10, 10, 30));
            Gfx.outlined(g, p2.name, 960, 620, Gfx.font(44), new Color(255, 130, 130), new Color(10, 10, 30));
        }
    }

    private String dmgText(Defs.Hero h, int s) {
        if (h.id.equals("tomacat") && s == 0) return "35 / 50 / 100 dmg";
        Defs.Skill sk = h.skills[s];
        return sk.damage + " dmg" + (sk.dot > 0 ? " (+" + sk.dot + " x" + sk.dotTicks + " burn)" : "") + (sk.hits > 1 ? " (" + sk.hits + " hits)" : "");
    }

    private void tag(Graphics2D g, int x, String s, Color c) {
        Gfx.box(g, x + 8, CY + 8, 48, 28, 10, c, Color.WHITE, 2f);
        Gfx.textC(g, s, x + 32, CY + 28, Gfx.font(16), Color.WHITE);
    }

    public void mousePressed(int x, int y) {
        if (startT >= 0) return;
        if (back.hit(x, y)) { back.action.run(); return; }
        int i = hoverIndex();
        if (i < 0) return;
        if (picks == 0) { p1 = Defs.HEROES[i]; picks = 1; }
        else if (picks == 1) { p2 = Defs.HEROES[i]; picks = 2; startT = 0; }
    }

    public void mouseMoved(int x, int y) { mx = x; my = y; }
}
