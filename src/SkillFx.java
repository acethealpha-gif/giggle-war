import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

/** The attack animations of every hero. Each skill is a small timeline of steps (move, pose, projectile, hit). */
public final class SkillFx {
    private SkillFx() {}

    static final Color LBLUE = new Color(130, 210, 255), VIOLET = new Color(185, 120, 255);

    static BattleScreen.Seq build(BattleScreen b, int a, int d, int slot, int[] hits) {
        switch (b.eng.f[a].hero.id) {
            case "kyou": return kyou(b, a, d, slot, hits);
            case "porca": return porca(b, a, d, slot, hits);
            case "domiia": return domiia(b, a, d, slot, hits);
            case "tomacat": return tomafox(b, a, d, slot, hits);
            default: return khunoo(b, a, d, slot, hits);
        }
    }

    // ------------------------------------------------------------------ KYOU
    static BattleScreen.Seq kyou(BattleScreen b, int a, int d, int slot, int[] hits) {
        BattleScreen.Seq s;
        if (slot == 0) {
             // Magic Mystic: three light balls
            s = new BattleScreen.Seq(2.0);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 1.6);
            for (int k = 0; k < 3; k++) {
                final int kk = k;
                double t = 0.3 + k * 0.38;
                Color c = k % 2 == 0 ? LBLUE : VIOLET;
                b.proj(s, t, 0.5, a, d, BattleScreen.GY - 250 + k * 25, BattleScreen.GY - 170, 40, (g, x, y, p, ang) -> ball(g, x, y, 22, c));
                b.hit(s, t + 0.5, a, d, hits, kk);
            }
        } else if (slot == 1) {                            // Sword of Order
            s = new BattleScreen.Seq(2.0);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 1.5);
            b.fx(s, 0.0, 0.7, (g, p, t) -> sword(g, b.px(a) + b.dir(a) * 40, BattleScreen.GY - 330 - 20 * p, -Math.PI / 2 + t * 6, 150 * Math.min(1, p * 2), "kyou_sword", new Color(255, 235, 170)));
            b.proj(s, 0.7, 0.45, a, d, BattleScreen.GY - 330, BattleScreen.GY - 170, 0, (g, x, y, p, ang) -> sword(g, x, y, ang, 150, "kyou_sword", new Color(255, 235, 170)));
            b.hit(s, 1.15, a, d, hits, 0);
            b.shake(s, 1.15, 0.5);
            b.fx(s, 1.15, 0.7, (g, p, t) -> {
                double x = b.px(d), y = BattleScreen.GY - 170;
                sword(g, x, y, b.dir(a) * 0.2 + 0.5, 150, "kyou_sword", Gfx.alpha(new Color(255, 235, 170), (int) (255 * (1 - p))));
                ring(g, x, y, 30 + 120 * p, Gfx.alpha(Color.WHITE, (int) (230 * (1 - p))));
            });
        } else {                                           // The Power of Yin-Yang (ult)
            s = new BattleScreen.Seq(4.0);
            b.banner(s, 0, "THE POWER OF YIN-YANG", new Color(220, 190, 255));
            b.pose(s, 0, a, BattleScreen.Pose.LEVITATE, 3.6);
            b.move(s, 0.1, a, 0, -80, 0.9);
            b.fx(s, 0.8, 1.4, (g, p, t) -> {
                double cx = b.px(a) + b.dir(a) * 150, cy = BattleScreen.GY - 330;
                double r = 20 + 90 * p;
                Gfx.glow(g, cx, cy, r * 2.2, new Color(190, 150, 255, 150));
                Gfx.yinYang(g, cx, cy, r, t * 5, new Color(240, 245, 255), new Color(40, 25, 70));
                for (int i = 0; i < 3; i++) {
                    double ang = t * 4 + i * 2.1;
                    b.trail(cx + Math.cos(ang) * (r + 40), cy + Math.sin(ang) * (r + 40), i % 2 == 0 ? LBLUE : VIOLET, 9);
                }
            });
            b.proj(s, 2.2, 0.55, a, d, BattleScreen.GY - 330, BattleScreen.GY - 170, 0, (g, x, y, p, ang) -> {
                Gfx.glow(g, x, y, 150, new Color(190, 150, 255, 140));
                Gfx.yinYang(g, x, y, 90 + 30 * p, p * 14, new Color(240, 245, 255), new Color(40, 25, 70));
            });
            b.hit(s, 2.75, a, d, hits, 0);
            b.flashScreen(s, 2.75, 0.9);
            b.shake(s, 2.75, 1.0);
            b.fx(s, 2.75, 0.9, (g, p, t) -> {
                double x = b.px(d), y = BattleScreen.GY - 170;
                ring(g, x, y, 40 + 360 * p, Gfx.alpha(LBLUE, (int) (230 * (1 - p))));
                ring(g, x, y, 20 + 260 * p, Gfx.alpha(VIOLET, (int) (230 * (1 - p))));
            });
            b.burstAt(s, 2.75, d, 50, VIOLET, 420, 10);
            b.burstAt(s, 2.75, d, 50, LBLUE, 420, 10);
            b.move(s, 3.2, a, 0, 0, 0.6);
        }
        return s;
    }

    // ------------------------------------------------------------------ PORCA
    static BattleScreen.Seq porca(BattleScreen b, int a, int d, int slot, int[] hits) {
        BattleScreen.Seq s;
        if (slot == 0) {
             // Holy Gunshot
            s = new BattleScreen.Seq(1.3);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 0.8);
            b.fx(s, 0.25, 0.2, (g, p, t) -> Gfx.glow(g, b.px(a) + b.dir(a) * 80, BattleScreen.GY - 200, 70 * (1 - p), new Color(255, 245, 170, 230)));
            b.proj(s, 0.3, 0.28, a, d, BattleScreen.GY - 200, BattleScreen.GY - 175, 0, (g, x, y, p, ang) -> {
                Gfx.glow(g, x, y, 34, new Color(255, 240, 150, 220));
                g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(x - 7, y - 7, 14, 14));
            });
            b.hit(s, 0.58, a, d, hits, 0);
        } else if (slot == 1) {                            // Beam of Light
            s = new BattleScreen.Seq(2.0);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 1.5);
            b.fx(s, 0.0, 0.6, (g, p, t) -> Gfx.glow(g, b.px(a) + b.dir(a) * 80, BattleScreen.GY - 200, 20 + 70 * p, new Color(255, 250, 200, 220)));
            b.fx(s, 0.6, 1.1, (g, p, t) -> {
                double x0 = b.px(a) + b.dir(a) * 80, y0 = BattleScreen.GY - 200, x1 = b.px(d), y1 = BattleScreen.GY - 175;
                double w = 38 * Math.sin(Math.min(1, p * 1.5) * Math.PI / 2) * (1 - Math.pow(p, 4)) * (0.85 + 0.15 * Math.sin(t * 40));
                g.setStroke(new BasicStroke((float) (w * 2.2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255, 230, 120, 110)); g.draw(new Line2D.Double(x0, y0, x1, y1));
                g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255, 250, 200, 230)); g.draw(new Line2D.Double(x0, y0, x1, y1));
                g.setStroke(new BasicStroke((float) (w * 0.4), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Color.WHITE); g.draw(new Line2D.Double(x0, y0, x1, y1));
                g.setStroke(new BasicStroke(1f));
                Gfx.glow(g, x1, y1, 90, new Color(255, 240, 150, 160));
            });
            b.hit(s, 0.7, a, d, hits, 0);
            b.s_dot(s, 0.75, a, d);
            b.shake(s, 0.7, 0.4);
        } else {                                           // Shark Hoard (ult): three whales
            s = new BattleScreen.Seq(4.0);
            b.banner(s, 0, "SHARK HOARD", new Color(140, 215, 255));
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 3.0);
            for (int k = 0; k < 3; k++) {
                final int kk = k;
                double t0 = 0.9 + k * 0.6;
                b.fx(s, t0, 0.8, (g, p, t) -> {
                    double x0 = b.px(a) - b.dir(a) * 60, x1 = b.px(d);
                    double x = x0 + (x1 - x0) * p, y = BattleScreen.GY - 560 + (BattleScreen.GY - 150 + 560) * p * p - Math.sin(p * Math.PI) * 160;
                    double ang = Math.atan2(2.2 * p * 400 - Math.cos(p * Math.PI) * Math.PI * 160, x1 - x0);
                    whale(g, x, y, ang + (b.dir(a) < 0 ? 0 : 0), kk);
                });
                b.hit(s, t0 + 0.8, a, d, hits, kk);
                b.shake(s, t0 + 0.8, 0.6);
                final double hx = t0 + 0.8;
                b.fxUnder(s, hx, 0.7, (g, p, t) -> {
                    g.setColor(Gfx.alpha(new Color(150, 220, 255), (int) (180 * (1 - p))));
                    g.setStroke(new BasicStroke(6f));
                    g.draw(new Ellipse2D.Double(b.px(d) - 40 - 160 * p, BattleScreen.GY - 10 - 20 * p, 80 + 320 * p, 20 + 40 * p));
                    g.setStroke(new BasicStroke(1f));
                });
                b.burstAt(s, hx, d, 30, new Color(170, 225, 255), 380, 9);
            }
        }
        return s;
    }

    // ------------------------------------------------------------------ DOMIIA
    static BattleScreen.Seq domiia(BattleScreen b, int a, int d, int slot, int[] hits) {
        BattleScreen.Seq s;
        if (slot == 0) {
             // Rock Sonata: three notes
            s = new BattleScreen.Seq(2.2);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 1.8);
            for (int k = 0; k < 3; k++) {
                final int kk = k;
                double t = 0.3 + k * 0.45;
                b.proj(s, t, 0.6, a, d, BattleScreen.GY - 200, BattleScreen.GY - 170, 0, (g, x, y, p, ang) -> note(g, x, y + Math.sin(p * 18) * 14, new Color(255, 80, 110)));
                b.hit(s, t + 0.6, a, d, hits, kk);
            }
            b.fx(s, 0.0, 1.8, (g, p, t) -> {
                Gfx.glow(g, b.px(a) + b.dir(a) * 70, BattleScreen.GY - 190, 40 + 12 * Math.sin(t * 20), new Color(255, 80, 110, 120));
            });
        } else if (slot == 1) {                            // Rock Blast: smash the guitar
            s = new BattleScreen.Seq(1.9);
            double gap = Math.abs(BattleScreen.BASE_X[1] - BattleScreen.BASE_X[0]) - 190;
            b.move(s, 0.15, a, gap, 0, 0.35);
            b.pose(s, 0.45, a, BattleScreen.Pose.ATTACK, 0.7);
            b.hit(s, 0.6, a, d, hits, 0);
            b.shake(s, 0.6, 0.8);
            b.fx(s, 0.6, 0.6, (g, p, t) -> {
                ring(g, b.px(d), BattleScreen.GY - 170, 20 + 230 * p, Gfx.alpha(new Color(255, 90, 90), (int) (230 * (1 - p))));
                lightning(g, b.px(d), BattleScreen.GY - 170, 160 * p, 1);
            });
            b.fxUnder(s, 0.6, 0.6, (g, p, t) -> {
                g.setColor(Gfx.alpha(new Color(255, 120, 80), (int) (200 * (1 - p))));
                g.setStroke(new BasicStroke(7f));
                g.draw(new Ellipse2D.Double(b.px(d) - 30 - 260 * p, BattleScreen.GY - 12 - 20 * p, 60 + 520 * p, 24 + 40 * p));
                g.setStroke(new BasicStroke(1f));
            });
            b.burstAt(s, 0.6, d, 24, new Color(255, 120, 90), 360, 8);
            b.move(s, 1.2, a, 0, 0, 0.5);
        } else {                                           // Darkness Devours (ult): pentagram
            s = new BattleScreen.Seq(4.2);
            b.banner(s, 0, "DARKNESS DEVOURS", new Color(255, 90, 120));
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 3.5);
            b.fx(s, 0.2, 3.6, (g, p, t) -> {                     // darkening of the whole scene
                double k = Math.min(1, t / 0.6) * Math.min(1, (3.6 - t) / 0.6);
                g.setColor(new Color(20, 0, 25, (int) (170 * Math.max(0, k))));
                g.fillRect(0, 0, 1280, 548);
            });
            b.fxUnder(s, 0.5, 3.2, (g, p, t) -> {
                double k = Math.min(1, t / 1.0) * Math.min(1, (3.2 - t) / 0.6);
                double r = 210 * k;
                AffineTransform old = g.getTransform();
                g.translate(b.px(d), BattleScreen.GY + 6);
                g.scale(1, 0.27);
                Gfx.glow(g, 0, 0, r * 1.2, new Color(200, 20, 60, (int) (170 * k)));
                Gfx.pentagram(g, 0, 0, r, t * 0.8, new Color(255, 60, 90, (int) (255 * k)), 7f);
                g.setTransform(old);
            });
            b.fx(s, 1.6, 2.0, (g, p, t) -> {                     // pillars of darkness
                double k = Math.min(1, t / 0.5) * Math.min(1, (2.0 - t) / 0.5);
                for (int i = -2; i <= 2; i++) {
                    double x = b.px(d) + i * 46, h = (260 + 90 * Math.sin(t * 6 + i)) * k;
                    g.setPaint(new GradientPaint((float) x, (float) (BattleScreen.GY - h), new Color(120, 0, 160, 0), (float) x, (float) BattleScreen.GY, new Color(220, 30, 80, (int) (190 * k))));
                    g.fill(new RoundRectangle2D.Double(x - 14, BattleScreen.GY - h, 28, h, 20, 20));
                }
            });
            b.hit(s, 2.1, a, d, hits, 0);
            b.shake(s, 2.1, 1.0);
            b.flashScreen(s, 2.1, 0.5);
            b.burstAt(s, 2.1, d, 60, new Color(220, 40, 90), 440, 10);
            b.burstAt(s, 2.1, d, 40, new Color(150, 60, 220), 400, 9);
        }
        return s;
    }

    // ------------------------------------------------------------------ TOMAFOX
    static BattleScreen.Seq tomafox(BattleScreen b, int a, int d, int slot, int[] hits) {
        BattleScreen.Seq s;
        if (slot == 0) {                                   // Tomato?
            s = new BattleScreen.Seq(1.6);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 0.9);
            b.proj(s, 0.3, 0.6, a, d, BattleScreen.GY - 200, BattleScreen.GY - 170, 120, (g, x, y, p, ang) -> tomato(g, x, y, 26, p * 12));
            b.hit(s, 0.9, a, d, hits, 0);
            b.burstAt(s, 0.9, d, 24, new Color(220, 40, 40), 300, 9);
            b.fx(s, 0.9, 0.7, (g, p, t) -> splat(g, b.px(d), BattleScreen.GY - 170, 70 * Math.min(1, p * 3), 1 - p));
        } else if (slot == 1) {                            // The Big One
            s = new BattleScreen.Seq(2.4);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 1.0);
            b.banner(s, 0, "THE BIG ONE", new Color(255, 120, 100));
            b.fx(s, 0.3, 0.8, (g, p, t) -> {
                double y = -120 + (BattleScreen.GY - 190 + 120) * p * p;
                Gfx.glow(g, b.px(d), BattleScreen.GY, 150 * p, new Color(0, 0, 0, (int) (120 * p)));
                tomato(g, b.px(d), y, 95, t * 3);
            });
            b.hit(s, 1.1, a, d, hits, 0);
            b.shake(s, 1.1, 1.0);
            b.burstAt(s, 1.1, d, 50, new Color(220, 40, 40), 450, 12);
            b.fx(s, 1.1, 1.0, (g, p, t) -> splat(g, b.px(d), BattleScreen.GY - 150, 170 * Math.min(1, p * 3), 1 - p));
        } else {                                           // Bazooka (ult): a volley of tomatoes
            s = new BattleScreen.Seq(3.6);
            b.banner(s, 0, "BAZOOKA!", new Color(255, 190, 90));
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 3.0);
            b.fx(s, 0.4, 0.8, (g, p, t) -> Gfx.glow(g, b.px(a) + b.dir(a) * 90, BattleScreen.GY - 210, 30 + 40 * p, new Color(255, 200, 90, 160)));
            for (int k = 0; k < 5; k++) {
                final int kk = k;
                final double t0 = 1.0 + k * 0.3;
                b.move(s, t0, a, -22, 0, 0.06);
                b.move(s, t0 + 0.08, a, 0, 0, 0.2);
                b.s_run(s, t0, () -> b.burst(b.px(a) + b.dir(a) * 90, BattleScreen.GY - 210, 8, new Color(255, 200, 90), 200, 6));
                b.proj(s, t0, 0.5, a, d, BattleScreen.GY - 215 + (k - 2) * 14, BattleScreen.GY - 170 + (k - 2) * 18, 30 + k * 12, (g, x, y, p, ang) -> {
                    b.trail(x, y, new Color(255, 190, 90), 12);
                    tomato(g, x, y, 22, p * 14 + kk);
                });
                b.hit(s, t0 + 0.5, a, d, hits, kk);
                b.burstAt(s, t0 + 0.5, d, 14, new Color(220, 40, 40), 300, 8);
                b.shake(s, t0 + 0.5, 0.5);
                b.fx(s, t0 + 0.5, 0.45, (g, p, t) -> splat(g, b.px(d) + (kk - 2) * 14, BattleScreen.GY - 170 + (kk - 2) * 18, 55 * Math.min(1, p * 3), 1 - p));
            }
            b.flashScreen(s, 2.7, 0.5);
        }
        return s;
    }

    // ------------------------------------------------------------------ KHUNOO
    static BattleScreen.Seq khunoo(BattleScreen b, int a, int d, int slot, int[] hits) {
        BattleScreen.Seq s;
        Color gold = new Color(255, 225, 120);
        if (slot == 0) {                                   // Sparring Spear: teleport, hit twice, return
            s = new BattleScreen.Seq(2.2);
            double gap = Math.abs(BattleScreen.BASE_X[1] - BattleScreen.BASE_X[0]) - 200;
            b.s_run(s, 0.1, () -> { b.burst(b.px(a), b.chestY(a), 20, gold, 240, 8); b.act[a].alpha = 0; });
            b.s_run(s, 0.4, () -> { b.act[a].ox = gap; b.act[a].alpha = 1; b.burst(b.px(a), b.chestY(a), 20, gold, 240, 8); });
            b.pose(s, 0.45, a, BattleScreen.Pose.ATTACK, 0.35);
            b.hit(s, 0.6, a, d, hits, 0);
            b.fx(s, 0.6, 0.25, (g, p, t) -> slash(g, b.px(d), BattleScreen.GY - 170, 1, p, gold));
            b.pose(s, 0.95, a, BattleScreen.Pose.ATTACK, 0.35);
            b.hit(s, 1.1, a, d, hits, 1);
            b.fx(s, 1.1, 0.25, (g, p, t) -> slash(g, b.px(d), BattleScreen.GY - 170, -1, p, gold));
            b.s_run(s, 1.5, () -> { b.burst(b.px(a), b.chestY(a), 20, gold, 240, 8); b.act[a].alpha = 0; });
            b.s_run(s, 1.8, () -> { b.act[a].ox = 0; b.act[a].alpha = 1; b.burst(b.px(a), b.chestY(a), 20, gold, 240, 8); });
        } else if (slot == 1) {                            // Lancer Blast
            s = new BattleScreen.Seq(2.0);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 1.5);
            b.fx(s, 0.0, 0.6, (g, p, t) -> Gfx.glow(g, b.px(a) + b.dir(a) * 120, BattleScreen.GY - 210, 20 + 70 * p, new Color(255, 230, 130, 200)));
            b.proj(s, 0.6, 0.4, a, d, BattleScreen.GY - 210, BattleScreen.GY - 170, 0, (g, x, y, p, ang) -> {
                BufferedImage im = Assets.fx("spear");
                if (im != null) { drawImg(g, im, x, y, 40, ang); return; }
                Gfx.glow(g, x, y, 70, new Color(255, 230, 130, 150));
                AffineTransform o = g.getTransform();
                g.translate(x, y); g.rotate(ang);
                g.setColor(new Color(255, 250, 210)); g.fill(new Polygon(new int[]{-70, 40, 70, 40}, new int[]{0, -9, 0, 9}, 4));
                g.setTransform(o);
            });
            b.hit(s, 1.0, a, d, hits, 0);
            b.shake(s, 1.0, 0.7);
            b.fx(s, 1.0, 0.6, (g, p, t) -> ring(g, b.px(d), BattleScreen.GY - 170, 20 + 200 * p, Gfx.alpha(gold, (int) (230 * (1 - p)))));
            b.burstAt(s, 1.0, d, 24, gold, 380, 9);
        } else {                                           // Behold the Holy Knight (ult)
            s = new BattleScreen.Seq(4.0);
            b.banner(s, 0, "BEHOLD THE HOLY KNIGHT", gold);
            b.pose(s, 0, a, BattleScreen.Pose.ATTACK, 3.4);
            b.fx(s, 0.4, 2.6, (g, p, t) -> {
                double k = Math.min(1, t / 0.5) * Math.min(1, (2.6 - t) / 0.5);
                g.setPaint(new GradientPaint(0, 0, new Color(255, 245, 190, (int) (200 * k)), 0, (float) BattleScreen.GY, new Color(255, 245, 190, 0)));
                g.fill(new Rectangle2D.Double(b.px(d) - 90 * k, 0, 180 * k, BattleScreen.GY));
                Gfx.glow(g, b.px(d), 40, 220 * k, new Color(255, 240, 170, (int) (200 * k)));
            });
            b.fx(s, 1.5, 0.5, (g, p, t) -> {
                double y = -200 + (BattleScreen.GY - 200 + 200) * p * p;
                sword(g, b.px(d), y, Math.PI / 2, 300, "holy_sword", new Color(255, 245, 200));
            });
            b.hit(s, 2.0, a, d, hits, 0);
            b.shake(s, 2.0, 1.0);
            b.flashScreen(s, 2.0, 0.9);
            b.fx(s, 2.0, 1.2, (g, p, t) -> {
                sword(g, b.px(d), BattleScreen.GY - 200, Math.PI / 2, 300, "holy_sword", Gfx.alpha(new Color(255, 245, 200), (int) (255 * (1 - p))));
                ring(g, b.px(d), BattleScreen.GY - 100, 30 + 380 * p, Gfx.alpha(gold, (int) (230 * (1 - p))));
            });
            b.burstAt(s, 2.0, d, 60, gold, 480, 11);
        }
        return s;
    }

    // ------------------------------------------------------------------ drawing helpers
    static void ball(Graphics2D g, double x, double y, double r, Color c) {
        Gfx.glow(g, x, y, r * 2.4, Gfx.alpha(c, 150));
        g.setColor(Gfx.alpha(c, 255)); g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(x - r * 0.5, y - r * 0.5, r, r));
    }

    static void ring(Graphics2D g, double x, double y, double r, Color c) {
        g.setColor(c); g.setStroke(new BasicStroke(6f));
        g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        g.setStroke(new BasicStroke(1f));
    }

    static void drawImg(Graphics2D g, BufferedImage im, double x, double y, double h, double ang) {
        double w = im.getWidth() * h / im.getHeight();
        AffineTransform o = g.getTransform();
        g.translate(x, y); g.rotate(ang);
        g.drawImage(im, (int) (-w / 2), (int) (-h / 2), (int) w, (int) h, null);
        g.setTransform(o);
    }

    /** ang = direction the blade POINTS. If assets/fx/<imgName>.png exists it is used instead. */
    static void sword(Graphics2D g, double x, double y, double ang, double len, String imgName, Color c) {
        BufferedImage im = Assets.fx(imgName);
        if (im != null) {
            AffineTransform o = g.getTransform();
            double h = len, w = im.getWidth() * h / im.getHeight();
            g.translate(x, y); g.rotate(ang + Math.PI / 2);          // image is assumed to point UP
            g.drawImage(im, (int) (-w / 2), (int) (-h / 2), (int) w, (int) h, null);
            g.setTransform(o);
            return;
        }
        AffineTransform o = g.getTransform();
        g.translate(x, y); g.rotate(ang);
        Gfx.glow(g, 0, 0, len * 0.6, Gfx.alpha(c, Math.min(120, c.getAlpha())));
        g.setColor(c);
        g.fill(new Polygon(new int[]{(int) (-len * 0.1), (int) (len * 0.5), (int) (-len * 0.1)}, new int[]{-9, 0, 9}, 3));
        g.setColor(Gfx.alpha(new Color(200, 160, 60), c.getAlpha()));
        g.fill(new Rectangle2D.Double(-len * 0.14, -20, 12, 40));
        g.fill(new Rectangle2D.Double(-len * 0.5, -5, len * 0.36, 10));
        g.setTransform(o);
    }

    static void whale(Graphics2D g, double x, double y, double ang, int variant) {
        BufferedImage im = Assets.fx("whale");
        if (im != null) { drawImg(g, im, x, y, 130, ang); return; }
        AffineTransform o = g.getTransform();
        g.translate(x, y); g.rotate(ang);
        Gfx.glow(g, 0, 0, 120, new Color(120, 200, 255, 90));
        g.setColor(new Color(40, 110, 200));
        g.fill(new Ellipse2D.Double(-85, -34, 170, 68));
        g.setColor(new Color(225, 240, 255));
        g.fill(new Arc2D.Double(-85, -34, 170, 68, 180, 180, Arc2D.CHORD));
        g.setColor(new Color(40, 110, 200));
        Path2D.Double tail = new Path2D.Double();
        tail.moveTo(-70, 0); tail.lineTo(-125, -34 + variant * 4); tail.lineTo(-108, 0); tail.lineTo(-125, 34 - variant * 4); tail.closePath();
        g.fill(tail);
        g.setColor(Color.WHITE); g.fill(new Ellipse2D.Double(40, -14, 14, 14));
        g.setColor(Color.BLACK); g.fill(new Ellipse2D.Double(45, -11, 7, 7));
        g.setTransform(o);
    }

    static void note(Graphics2D g, double x, double y, Color c) {
        Gfx.glow(g, x, y, 40, Gfx.alpha(c, 110));
        g.setColor(c);
        g.fill(new Ellipse2D.Double(x - 12, y - 6, 24, 17));
        g.setStroke(new BasicStroke(5f));
        g.draw(new Line2D.Double(x + 10, y, x + 10, y - 38));
        g.draw(new Line2D.Double(x + 10, y - 38, x + 28, y - 24));
        g.setStroke(new BasicStroke(1f));
    }

    static void tomato(Graphics2D g, double x, double y, double r, double rot) {
        BufferedImage im = Assets.fx("tomato");
        if (im != null) { drawImg(g, im, x, y, r * 2, rot); return; }
        g.setColor(new Color(210, 35, 40)); g.fill(new Ellipse2D.Double(x - r, y - r * 0.9, r * 2, r * 1.8));
        g.setColor(new Color(255, 255, 255, 110)); g.fill(new Ellipse2D.Double(x - r * 0.6, y - r * 0.6, r * 0.5, r * 0.35));
        g.setColor(new Color(60, 160, 60));
        g.fill(new Ellipse2D.Double(x - r * 0.45, y - r * 1.05, r * 0.9, r * 0.35));
    }

    static void splat(Graphics2D g, double x, double y, double r, double alpha) {
        g.setColor(new Color(215, 35, 40, (int) (230 * Math.max(0, alpha))));
        for (int i = 0; i < 9; i++) {
            double ang = i * Math.PI * 2 / 9, rr = r * (0.7 + 0.5 * ((i * 37) % 10) / 10.0);
            g.fill(new Ellipse2D.Double(x + Math.cos(ang) * rr * 0.6 - rr * 0.25, y + Math.sin(ang) * rr * 0.6 - rr * 0.25, rr * 0.5, rr * 0.5));
        }
        g.fill(new Ellipse2D.Double(x - r * 0.5, y - r * 0.5, r, r));
    }

    static void slash(Graphics2D g, double x, double y, int sgn, double p, Color c) {
        g.setColor(Gfx.alpha(c, (int) (255 * (1 - p))));
        g.setStroke(new BasicStroke((float) (10 * (1 - p) + 2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x - sgn * 90 * p, y - 100 + 40 * p, x + sgn * 90, y + 100 - 40 * p));
        g.setStroke(new BasicStroke(1f));
    }

    static void lightning(Graphics2D g, double x, double y, double len, int seed) {
        g.setColor(new Color(255, 230, 150, 220)); g.setStroke(new BasicStroke(3f));
        for (int i = 0; i < 6; i++) {
            double ang = i * Math.PI / 3 + seed;
            Path2D.Double p = new Path2D.Double();
            p.moveTo(x, y);
            double cx = x, cy = y;
            for (int k = 1; k <= 4; k++) {
                cx = x + Math.cos(ang) * len * k / 4 + Math.sin(k * 7 + i) * 14;
                cy = y + Math.sin(ang) * len * k / 4 + Math.cos(k * 5 + i) * 14;
                p.lineTo(cx, cy);
            }
            g.draw(p);
        }
        g.setStroke(new BasicStroke(1f));
    }
}
