import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TitleScreen implements Screen {
    // Story text: kept EXACTLY as written.
    static final String STORY = "a long time ago, in the land of twilight, there is a deity that encompasses the nature of yin and yang, he is \"kyou\" the yin-yang geomancer and the guardian of theia (earth). He has two disciples, who masters one of each his nature to be a balancer. the \"master of yin\" porca and the \"master of yang\" domiia. they are living in harmony once, but one incident change everything. It leads for domiia to side the darkness and move to south to dominates and reign while the remaining part of north and the northern seas was still reigning by the light \"porca\"";

    static final String[] HOW = {
        "A PvP game for two players on ONE computer. Each player picks a hero and they take turns attacking.",
        "Every turn starts with a 5-SECOND STORE: buy and sell items (max 3 slots). Selling returns 70% of the price. Be fast!",
        "Then you get 2 ACTIONS: use your Basic, 1st Skill or Ultimate (each skill only once per turn) - make combos!",
        "Each hero gets 10 diamonds after every turn. A hero levels up every 2 turns (+10 HP). 1st Skill unlocks at Lv 2, Ultimate at Lv 4.",
        "At Lv 3 and every level after (except ult levels) you can upgrade your Basic or 1st Skill (+10 damage, max 5 each). Ultimate upgrades at Lv 8 and 12 (+30).",
        "Defense is subtracted from EVERY hit. A shield works like a mini HP: your HP is untouched until the shield is gone.",
        "Skills: 1st Skill cooldown 2 turns, Ultimate cooldown 4 turns. The first player is chosen randomly. Reduce the enemy's HP to 0 to win!"
    };

    private final GamePanel app;
    private final List<Button> buttons = new ArrayList<>();
    private final List<Button> overlayButtons = new ArrayList<>();
    private int mx, my;
    private double time;
    private int overlay = 0; // 0 none, 1 story, 2 how to play

    public TitleScreen(GamePanel app) {
        this.app = app;
        int bx = 490, bw = 300, bh = 56;
        buttons.add(new Button(bx, 430, bw, bh, "START", () -> app.setScreen(new SelectScreen(app))));
        buttons.add(new Button(bx, 500, bw, bh, "STORY", () -> overlay = 1));
        buttons.add(new Button(bx, 570, bw, bh, "HOW TO PLAY", () -> overlay = 2));
        buttons.add(new Button(bx, 640, bw, bh, "EXIT", () -> System.exit(0)));
        buttons.get(0).color = new Color(140, 40, 70);
        overlayButtons.add(new Button(540, 628, 200, 50, "BACK", () -> overlay = 0));
    }

    public void update(double dt) { time += dt; }

    public void paint(Graphics2D g) {
        Stage.draw(g, time);
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(0, 0, 1280, 720);
        Gfx.yinYang(g, 640, 180, 90 + Math.sin(time * 2) * 3, time * 0.6, new Color(245, 245, 250), new Color(25, 20, 40));
        Gfx.outlined(g, "GIGGLE WAR", 640, 345, Gfx.font(96), Gfx.GOLD, new Color(60, 10, 70));
        Gfx.textC(g, "kyou  ·  porca  ·  Domiia  ·  toMaCat  ·  Khunoo", 640, 392, Gfx.font(20), new Color(255, 255, 255, 210));
        for (Button b : buttons) b.draw(g, mx, my);
        Gfx.textC(g, "2 players · 1 computer", 640, 706, Gfx.plain(14), new Color(255, 255, 255, 150));

        if (overlay != 0) {
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRect(0, 0, 1280, 720);
            Gfx.box(g, 170, 70, 940, 640, 28, new Color(14, 12, 30, 245), Gfx.GOLD, 3f);
            if (overlay == 1) {
                Gfx.textC(g, "THE STORY", 640, 140, Gfx.font(44), Gfx.GOLD);
                Gfx.paragraph(g, STORY, 230, 210, 820, Gfx.plain(26), new Color(240, 235, 255), 40);
            } else {
                Gfx.textC(g, "HOW TO PLAY", 640, 135, Gfx.font(40), Gfx.GOLD);
                int y = 185;
                for (String s : HOW) {
                    y = Gfx.paragraph(g, "•  " + s, 220, y, 840, Gfx.plain(19), new Color(240, 235, 255), 27) + 12;
                }
            }
            for (Button b : overlayButtons) b.draw(g, mx, my);
        }
    }

    public void mousePressed(int x, int y) {
        if (overlay != 0) {
            for (Button b : overlayButtons) if (b.hit(x, y)) { b.action.run(); return; }
            return;
        }
        for (Button b : buttons) if (b.hit(x, y)) { b.action.run(); return; }
    }

    public void mouseMoved(int x, int y) { mx = x; my = y; }
}
