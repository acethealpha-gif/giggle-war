import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

/** Headless: plays whole games through the real screens with fake mouse clicks and saves screenshots. */
public class DevShot {
    static GamePanel panel;

    static void shot(String name) throws Exception {
        BufferedImage img = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        panel.paintTo(g);
        g.dispose();
        ImageIO.write(img, "png", new File(name));
    }

    static void run(Screen s, double sec) {
        for (double t = 0; t < sec; t += 0.016) s.update(0.016);
    }

    public static void main(String[] args) throws Exception {
        String out = args.length > 0 ? args[0] : "shots";
        new File(out).mkdirs();
        panel = new GamePanel();
        shot(out + "/01_title.png");
        SelectScreen sel = new SelectScreen(panel);
        panel.setScreen(sel);
        sel.mouseMoved(400, 300);
        shot(out + "/02_select.png");

        // scripted shots: every hero's skills
        for (Defs.Hero h : Defs.HEROES) {
            Defs.Hero foe = Defs.byId(h.id.equals("khunoo") ? "domiia" : "khunoo");
            for (int slot = 0; slot < 3; slot++) {
                BattleScreen b = new BattleScreen(panel, h, foe);
                panel.setScreen(b);
                b.eng.current = 0;
                b.eng.f[0].level = 4;
                run(b, 2.0);                                  // intro -> store
                if (b.phase != BattleScreen.Phase.STORE) throw new RuntimeException("expected STORE got " + b.phase);
                if (slot == 0 && h.id.equals("kyou")) { b.eng.f[0].diamonds = 200; b.mousePressed(740, 600); b.mousePressed(830, 600); b.mousePressed(1000, 600); shot(out + "/03_store.png"); }
                b.mousePressed(660, 620);                      // READY
                if (b.phase != BattleScreen.Phase.ACTION) throw new RuntimeException("expected ACTION got " + b.phase);
                b.mousePressed(20 + 195 * slot + 50, 620);     // skill button
                if (b.phase != BattleScreen.Phase.ANIM) throw new RuntimeException("skill did not start: " + h.id + " " + slot + " " + b.phase);
                double[] marks = {0.5, 1.0, 1.6, 2.3};
                double t = 0;
                int k = 0;
                while (b.phase == BattleScreen.Phase.ANIM && t < 8) {
                    b.update(0.016); t += 0.016;
                    if (k < marks.length && t >= marks[k]) { shot(out + "/s_" + h.id + "_" + slot + "_" + k + ".png"); k++; }
                }
                if (b.phase == BattleScreen.Phase.ANIM) throw new RuntimeException("anim never ended " + h.id + " " + slot);
                if (b.eng.f[1].hp >= b.eng.f[1].maxHp) throw new RuntimeException("no damage dealt by " + h.id + " slot " + slot);
            }
        }

        // random full games with fake clicks
        Random rnd = new Random(7);
        int finished = 0;
        for (int game = 0; game < 30; game++) {
            Defs.Hero h1 = Defs.HEROES[rnd.nextInt(5)], h2 = Defs.HEROES[rnd.nextInt(5)];
            BattleScreen b = new BattleScreen(panel, h1, h2);
            panel.setScreen(b);
            double total = 0;
            while (panel.screen() == b && total < 3000) {
                double dt = 0.016; total += dt;
                b.update(dt);
                if (b.phase == BattleScreen.Phase.STORE && rnd.nextInt(30) == 0) {
                    b.mousePressed(728 + rnd.nextInt(6) * 89 + 10, 600);
                    if (rnd.nextInt(4) == 0) b.mousePressed(728 + rnd.nextInt(3) * 179 + 10, 680);
                    if (rnd.nextInt(5) == 0) b.mousePressed(20 + 195 * rnd.nextInt(2) + 10, 695);
                    if (rnd.nextInt(8) == 0) b.mousePressed(660, 620);
                }
                if (b.phase == BattleScreen.Phase.ACTION && rnd.nextInt(10) == 0) {
                    int r = rnd.nextInt(10);
                    if (r < 7) b.mousePressed(20 + 195 * rnd.nextInt(3) + 10, 620);
                    else b.mousePressed(660, 620);
                }
                if (game == 0 && total > 60 && total < 60.02) shot(out + "/04_midgame.png");
            }
            if (panel.screen() instanceof WinScreen) {
                finished++;
                if (game == 0) shot(out + "/05_win.png");
            }
        }
        System.out.println("games finished through UI: " + finished + "/30");
    }
}
