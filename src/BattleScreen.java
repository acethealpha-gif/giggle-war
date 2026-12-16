import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The fight: HUD, store (5-second countdown), skill buttons and all the attack animations. */
public class BattleScreen implements Screen {
    static final int W = 1280, H = 720;
    static final int GY = 525;                          // ground line (feet), tweak to match your stage.png
    static final double[] BASE_X = {330, 950};

    enum Phase { INTRO, STORE, ACTION, ANIM, TURN_END, KO }
    enum Pose { IDLE, ATTACK, HURT, KO, LEVITATE }

    interface FxDraw { void draw(Graphics2D g, double p, double t); }
    interface ProjDraw { void draw(Graphics2D g, double x, double y, double p, double ang); }

    static class Actor {
        Pose pose = Pose.IDLE; double poseT;
        double ox, oy, shake, flash, dispHp, dispSh, alpha = 1;
    }
    static class Tween {
        Actor a; double fx, fy, tx, ty, t, dur, delay; boolean started;
        Tween(Actor a, double tx, double ty, double dur, double delay) { this.a = a; this.tx = tx; this.ty = ty; this.dur = Math.max(0.01, dur); this.delay = delay; }
    }
    static class Fx {
        double t, dur; FxDraw d; boolean under;
        Fx(double dur, FxDraw d, boolean under) { this.dur = dur; this.d = d; this.under = under; }
    }
    static class Particle { double x, y, vx, vy, life, max, size; Color c; boolean grav; }
    static class Floater { double x, y, t; String s; Color c; int size; }
    static class Toast { String s; double t, dur; Color c; boolean big; }
    static class Step { double at; Runnable r; boolean fired; }
    static class Seq {
        double t, dur; List<Step> steps = new ArrayList<>();
        Seq(double dur) { this.dur = dur; }
        void at(double when, Runnable r) { Step s = new Step(); s.at = when; s.r = r; steps.add(s); }
    }

    final GamePanel app;
    final Engine eng;
    final Random rnd = new Random();
    final Actor[] act = {new Actor(), new Actor()};
    final List<Tween> tweens = new ArrayList<>();
    final List<Fx> fxs = new ArrayList<>();
    final List<Particle> parts = new ArrayList<>();
    final List<Floater> floats = new ArrayList<>();
    final List<Toast> toasts = new ArrayList<>();

    Phase phase = Phase.INTRO;
    double phaseT, storeT, time, screenShake, whiteFlash, koT;
    Seq cur; Runnable curDone;
    int mx, my;
    String msg = ""; double msgT;

    public BattleScreen(GamePanel app, Defs.Hero h1, Defs.Hero h2) {
        this.app = app;
        this.eng = new Engine(h1, h2, new Random());
        for (int i = 0; i < 2; i++) { act[i].dispHp = eng.f[i].hp; act[i].dispSh = 0; }
        toast("PLAYER " + (eng.current + 1) + " GOES FIRST!", new Color(255, 230, 120), false, 1.8);
    }

    // =============================================================== helpers
    int dir(int i) { return i == 0 ? 1 : -1; }
    double px(int i) { return BASE_X[i] + act[i].ox * dir(i); }
    double py(int i) { return GY + act[i].oy; }
    double chestY(int i) { return py(i) - 170; }

    void toast(String s, Color c, boolean big, double dur) {
        Toast t = new Toast(); t.s = s; t.c = c; t.big = big; t.dur = dur; toasts.add(t);
    }

    void say(String s) { msg = s; msgT = 2.2; }

    void burst(double x, double y, int n, Color c, double spd, double size) {
        for (int i = 0; i < n; i++) {
            Particle p = new Particle();
            double a = rnd.nextDouble() * Math.PI * 2, v = spd * (0.3 + rnd.nextDouble());
            p.x = x; p.y = y; p.vx = Math.cos(a) * v; p.vy = Math.sin(a) * v - spd * 0.2;
            p.life = p.max = 0.4 + rnd.nextDouble() * 0.5; p.size = size * (0.5 + rnd.nextDouble());
            p.c = c; p.grav = true; parts.add(p);
        }
    }

    void trail(double x, double y, Color c, double size) {
        Particle p = new Particle();
        p.x = x + (rnd.nextDouble() - 0.5) * 8; p.y = y + (rnd.nextDouble() - 0.5) * 8;
        p.vx = (rnd.nextDouble() - 0.5) * 20; p.vy = (rnd.nextDouble() - 0.5) * 20;
        p.life = p.max = 0.35; p.size = size; p.c = c; parts.add(p);
    }

    // sequence builders
    void pose(Seq s, double at, int i, Pose p, double dur) { s.at(at, () -> { act[i].pose = p; act[i].poseT = dur; }); }
    void move(Seq s, double at, int i, double ox, double oy, double dur) { s.at(at, () -> tweens.add(new Tween(act[i], ox, oy, dur, 0))); }
    void fx(Seq s, double at, double dur, FxDraw d) { s.at(at, () -> fxs.add(new Fx(dur, d, false))); }
    void fxUnder(Seq s, double at, double dur, FxDraw d) { s.at(at, () -> fxs.add(new Fx(dur, d, true))); }
    void banner(Seq s, double at, String text, Color c) { s.at(at, () -> toast(text, c, true, 1.5)); }
    void shake(Seq s, double at, double amt) { s.at(at, () -> screenShake = Math.max(screenShake, amt)); }
    void flashScreen(Seq s, double at, double amt) { s.at(at, () -> whiteFlash = Math.max(whiteFlash, amt)); }
    void burstAt(Seq s, double at, int i, int n, Color c, double spd, double size) { s.at(at, () -> burst(px(i), chestY(i), n, c, spd, size)); }
    void s_run(Seq s, double at, Runnable r) { s.at(at, r); }
    void s_dot(Seq s, double at, int a, int d) {
        s.at(at, () -> {
            if (eng.winner == null && eng.f[a].hero.skills[1].dot > 0) {
                eng.applyDot(eng.f[a], eng.f[d]);
                toast("BURNING!", new Color(255, 200, 110), false, 1.0);
            }
        });
    }
    void hit(Seq s, double at, int a, int d, int[] hits, int idx) { s.at(at, () -> doHit(a, d, hits[idx])); }

    void proj(Seq s, double at, double dur, int a, int d, double sy, double ey, double arc, ProjDraw pd) {
        s.at(at, () -> fxs.add(new Fx(dur, (g, p, t) -> {
            double x0 = px(a) + dir(a) * 70, x1 = px(d), y1 = ey;
            double x = x0 + (x1 - x0) * p, y = sy + (y1 - sy) * p - Math.sin(p * Math.PI) * arc;
            double dy = (y1 - sy) - Math.cos(p * Math.PI) * Math.PI * arc;
            pd.draw(g, x, y, p, Math.atan2(dy, x1 - x0));
        }, false)));
    }

    void doHit(int a, int d, int raw) {
        Engine.HitResult r = eng.applyHit(eng.f[a], eng.f[d], raw);
        if (r == null) return;
        Actor ad = act[d];
        double x = px(d), y = chestY(d);
        Floater fl = new Floater();
        fl.x = x + (rnd.nextDouble() - 0.5) * 40; fl.y = y - 90;
        if (r.dealt == 0) { fl.s = "BLOCKED"; fl.c = new Color(180, 205, 255); fl.size = 34; }
        else {
            fl.s = "-" + r.dealt;
            fl.c = r.absorbed >= r.dealt ? new Color(110, 230, 255) : new Color(255, 110, 80);
            fl.size = 34 + Math.min(34, r.dealt / 12);
        }
        floats.add(fl);
        if (r.dealt > 0) {
            ad.pose = Pose.HURT; ad.poseT = 0.5; ad.shake = 0.35; ad.flash = 0.18;
            tweens.add(new Tween(ad, -26, ad.oy, 0.07, 0));
            tweens.add(new Tween(ad, 0, ad.oy, 0.25, 0.09));
            screenShake = Math.max(screenShake, Math.min(1, 0.15 + r.dealt / 500.0));
            burst(x, y, 12 + Math.min(20, r.dealt / 20), Color.WHITE, 260, 6);
            burst(x, y, 8, eng.f[a].hero.color, 220, 7);
        } else burst(x, y, 6, new Color(180, 205, 255), 160, 5);
        if (r.absorbed > 0) fxs.add(new Fx(0.4, (g, p, t) -> {
            g.setColor(Gfx.alpha(new Color(110, 230, 255), (int) (200 * (1 - p))));
            g.setStroke(new BasicStroke(5f));
            g.draw(new Ellipse2D.Double(px(d) - 120 - p * 30, chestY(d) - 150 - p * 20, 240 + p * 60, 300 + p * 40));
            g.setStroke(new BasicStroke(1f));
        }, false));
        if (r.revived) {
            toast("DIVINE LIGHT!  REVIVED", new Color(255, 240, 150), true, 1.6);
            burst(x, y, 40, new Color(255, 240, 150), 320, 9);
            whiteFlash = Math.max(whiteFlash, 0.6);
        }
    }

    // =============================================================== flow
    void startTurn() {
        eng.beginTurn();
        Fighter m = eng.me();
        phase = Phase.STORE; storeT = Defs.STORE_SECONDS; phaseT = 0;
        toast("PLAYER " + (eng.current + 1) + " - " + m.hero.name, Gfx.alpha(m.hero.color.brighter(), 255), false, 1.1);
        if (m.has(Defs.Item.BOOK) && m.bookCd == Defs.BOOK_CD) {
            floats.add(floatAt(px(m.side), chestY(m.side) - 40, "+30 SHIELD", new Color(150, 130, 255), 30));
        }
    }

    Floater floatAt(double x, double y, String s, Color c, int size) {
        Floater f = new Floater(); f.x = x; f.y = y; f.s = s; f.c = c; f.size = size; return f;
    }

    void endStore() {
        phase = Phase.ACTION;
        Fighter me = eng.me();
        if (me.burnTicks > 0) {
            int ticks = me.burnTicks;
            Seq s = new Seq(0.5 + ticks * 0.9);
            int foe = 1 - eng.current, meIdx = eng.current;
            for (int k = 0; k < ticks; k++) {
                s.at(0.4 + k * 0.9, () -> {
                    Engine.HitResult r = eng.burnTick(eng.f[foe], eng.f[meIdx]);
                    if (r != null) {
                        doBurnVisual(meIdx, r);
                    }
                });
            }
            toast("BURNING!", new Color(255, 200, 110), false, 1.0);
            runSeq(s, this::afterAction);
        }
    }

    void doBurnVisual(int i, Engine.HitResult r) {
        Floater fl = floatAt(px(i), chestY(i) - 80, r.dealt == 0 ? "BLOCKED" : "-" + r.dealt, new Color(255, 210, 120), 30);
        floats.add(fl);
        burst(px(i), chestY(i), 10, new Color(255, 230, 150), 150, 6);
        if (r.dealt > 0) { act[i].flash = 0.12; act[i].shake = 0.15; }
    }

    void runSeq(Seq s, Runnable done) { cur = s; curDone = done; phase = Phase.ANIM; }

    void afterAction() {
        if (eng.winner != null) { startKO(); return; }
        if (eng.actionsLeft <= 0) endTurn(); else phase = Phase.ACTION;
    }

    void endTurn() {
        Fighter m = eng.me();
        int before = m.level;
        eng.endTurn();
        if (eng.lastLeveled) {
            toast("LEVEL UP!  Lv " + m.level + "   (+10 HP)", new Color(130, 255, 160), true, 1.6);
            if (m.level == Defs.SKILL1_UNLOCK_LEVEL) toast("1st Skill unlocked!", Gfx.GOLD, false, 1.6);
            if (m.level == Defs.ULT_UNLOCK_LEVEL) toast("ULTIMATE unlocked!", Gfx.GOLD, false, 1.6);
            if (m.upgradePoints > 0) toast("You can upgrade a skill (+" + Defs.UPGRADE_DAMAGE + ")", new Color(255, 230, 120), false, 1.6);
            if (m.level == 8 || m.level == 12) toast("Ultimate upgraded! (+" + Defs.ULT_UPGRADE_DAMAGE + ")", Gfx.GOLD, false, 1.6);
            burst(px(m.side), chestY(m.side), 30, new Color(130, 255, 160), 260, 7);
        }
        phase = Phase.TURN_END; phaseT = 0;
    }

    void startKO() {
        phase = Phase.KO; koT = 0;
        int loser = eng.winner == eng.f[0] ? 1 : 0;
        act[loser].pose = Pose.KO; act[loser].poseT = -1;
        whiteFlash = 1; screenShake = 1;
        toast("K.O.!", new Color(255, 90, 80), true, 3.0);
    }

    // =============================================================== update
    public void update(double dt) {
        time += dt; phaseT += dt;
        if (msgT > 0) msgT -= dt;
        screenShake = Math.max(0, screenShake - dt * 2.2);
        whiteFlash = Math.max(0, whiteFlash - dt * 2.0);

        for (int i = 0; i < 2; i++) {
            Actor a = act[i];
            if (a.poseT > 0) { a.poseT -= dt; if (a.poseT <= 0 && a.pose != Pose.KO) a.pose = Pose.IDLE; }
            a.shake = Math.max(0, a.shake - dt);
            a.flash = Math.max(0, a.flash - dt);
            Fighter f = eng.f[i];
            a.dispHp += (f.hp - a.dispHp) * Math.min(1, dt * 2.5);
            if (Math.abs(a.dispHp - f.hp) < 0.5) a.dispHp = f.hp;
            a.dispSh += (f.shield - a.dispSh) * Math.min(1, dt * 8);
        }

        for (int k = tweens.size() - 1; k >= 0; k--) {
            Tween tw = tweens.get(k);
            if (tw.delay > 0) { tw.delay -= dt; continue; }
            if (!tw.started) { tw.started = true; tw.fx = tw.a.ox; tw.fy = tw.a.oy; }
            tw.t += dt;
            double p = Math.min(1, tw.t / tw.dur);
            double e = p * p * (3 - 2 * p);
            tw.a.ox = tw.fx + (tw.tx - tw.fx) * e;
            tw.a.oy = tw.fy + (tw.ty - tw.fy) * e;
            if (p >= 1) tweens.remove(k);
        }
        for (int k = fxs.size() - 1; k >= 0; k--) { Fx f = fxs.get(k); f.t += dt; if (f.t > f.dur) fxs.remove(k); }
        for (int k = parts.size() - 1; k >= 0; k--) {
            Particle p = parts.get(k);
            p.life -= dt;
            if (p.life <= 0) { parts.remove(k); continue; }
            p.x += p.vx * dt; p.y += p.vy * dt;
            if (p.grav) p.vy += 520 * dt;
        }
        for (int k = floats.size() - 1; k >= 0; k--) { Floater f = floats.get(k); f.t += dt; f.y -= 40 * dt; if (f.t > 1.3) floats.remove(k); }
        for (int k = toasts.size() - 1; k >= 0; k--) { Toast t = toasts.get(k); t.t += dt; if (t.t > t.dur) toasts.remove(k); }

        switch (phase) {
            case INTRO:
                if (phaseT > 1.9) startTurn();
                break;
            case STORE:
                storeT -= dt;
                if (storeT <= 0) endStore();
                break;
            case ANIM:
                if (cur != null) {
                    cur.t += dt;
                    for (Step st : cur.steps) if (!st.fired && cur.t >= st.at) { st.fired = true; st.r.run(); }
                    if (cur.t >= cur.dur) {
                        Runnable d = curDone; cur = null; curDone = null;
                        if (d != null) d.run();
                    }
                }
                break;
            case TURN_END:
                if (phaseT > 1.1) startTurn();
                break;
            case KO:
                koT += dt;
                if (koT > 3.2) app.setScreen(new WinScreen(app, eng.f[0].hero, eng.f[1].hero, eng.winner.side));
                break;
            default:
        }
    }

    // =============================================================== input / layout rects
    Rectangle skillRect(int s) { return new Rectangle(20 + 195 * s, 578, 185, 98); }
    Rectangle upgRect(int s) { return new Rectangle(20 + 195 * s, 682, 185, 28); }
    Rectangle endRect() { return new Rectangle(606, 578, 112, 98); }
    Rectangle cardRect(int i) { return new Rectangle(728 + i * 89, 578, 84, 70); }
    Rectangle invRect(int i) { return new Rectangle(728 + i * 179, 654, 171, 56); }
    Defs.Item[] stock() { return Defs.Item.values(); }

    public void mouseMoved(int x, int y) { mx = x; my = y; }

    public void mousePressed(int x, int y) {
        if (phase != Phase.STORE && phase != Phase.ACTION) return;
        Fighter me = eng.me();
        // upgrades (store or action phase)
        for (int s = 0; s < 2; s++) {
            if (upgRect(s).contains(x, y)) {
                if (eng.upgrade(me, s)) {
                    toast((s == 0 ? me.hero.skills[0].name : me.hero.skills[1].name) + " upgraded! +" + Defs.UPGRADE_DAMAGE, new Color(255, 230, 120), false, 1.2);
                    burst(skillRect(s).x + 90, skillRect(s).y + 40, 18, Gfx.GOLD, 200, 6);
                } else if (me.upgradePoints > 0 && me.upg[s] >= Defs.MAX_UPGRADES) say("Already at max upgrades (" + Defs.MAX_UPGRADES + ")");
                else say("No upgrade points yet - you get one every level from Lv 3");
                return;
            }
        }
        if (endRect().contains(x, y)) {
            if (phase == Phase.STORE) endStore(); else endTurn();
            return;
        }
        if (phase == Phase.STORE) {
            Defs.Item[] st = stock();
            for (int i = 0; i < st.length; i++)
                if (cardRect(i).contains(x, y)) {
                    String err = eng.buy(me, st[i]);
                    if (err != null) say(err);
                    else {
                        say("Bought " + st[i].label);
                        floats.add(floatAt(px(me.side), chestY(me.side) - 40, st[i].label, st[i].color, 26));
                        if (st[i] == Defs.Item.ELIXIR) floats.add(floatAt(px(me.side), chestY(me.side) - 80, "+20 HP", new Color(120, 255, 160), 30));
                        if (st[i] == Defs.Item.BOOK && me.shield > 0) floats.add(floatAt(px(me.side), chestY(me.side) - 80, "+30 SHIELD", new Color(150, 130, 255), 30));
                    }
                    return;
                }
            for (int i = 0; i < Defs.ITEM_SLOTS; i++)
                if (invRect(i).contains(x, y) && i < me.items.size()) {
                    Defs.Item it = me.items.get(i);
                    eng.sell(me, i);
                    say("Sold " + it.label + " for " + it.sellPrice());
                    return;
                }
        }
        if (phase == Phase.ACTION) {
            for (int s = 0; s < 3; s++)
                if (skillRect(s).contains(x, y)) {
                    String why = eng.lockReason(me, s);
                    if (why != null) { say(why); toast(why, new Color(255, 150, 120), false, 1.1); } else useSkill(s);
                    return;
                }
        } else {
            for (int s = 0; s < 3; s++) if (skillRect(s).contains(x, y)) say("Wait for the store countdown to finish (or press READY)");
        }
    }

    void useSkill(int slot) {
        int a = eng.current, d = 1 - a;
        Fighter fa = eng.f[a];
        int[] hits = eng.hits(fa, slot);
        eng.useSkill(fa, slot);
        Seq s = SkillFx.build(this, a, d, slot, hits);
        runSeq(s, this::afterAction);
    }

    // =============================================================== painting
    public void paint(Graphics2D g) {
        AffineTransform base = g.getTransform();
        if (screenShake > 0) g.translate((rnd.nextDouble() - 0.5) * 24 * screenShake, (rnd.nextDouble() - 0.5) * 18 * screenShake);
        Stage.draw(g, time);
        for (Fx f : fxs) if (f.under) f.d.draw(g, f.t / f.dur, f.t);
        // draw the fighter that is further back first
        int first = eng.current == 0 ? 1 : 0;
        drawActor(g, first);
        drawActor(g, 1 - first);
        for (Fx f : fxs) if (!f.under) f.d.draw(g, f.t / f.dur, f.t);
        for (Particle p : parts) {
            double k = Math.max(0, p.life / p.max);
            g.setColor(Gfx.alpha(p.c, (int) (255 * k)));
            double sz = p.size * (0.4 + 0.6 * k);
            g.fill(new Ellipse2D.Double(p.x - sz / 2, p.y - sz / 2, sz, sz));
        }
        for (Floater f : floats) {
            double k = Math.max(0, 1 - Math.max(0, f.t - 0.7) / 0.6);
            Gfx.outlined(g, f.s, f.x, f.y, Gfx.font(f.size), Gfx.alpha(f.c, (int) (255 * k)), new Color(0, 0, 0, (int) (200 * k)));
        }
        g.setTransform(base);
        if (whiteFlash > 0) { g.setColor(new Color(255, 255, 255, (int) (Math.min(1, whiteFlash) * 200))); g.fillRect(0, 0, W, H); }
        drawHud(g);
        drawBottom(g);
        drawToasts(g);
    }

    void drawActor(Graphics2D g, int i) {
        Fighter f = eng.f[i]; Actor a = act[i]; Defs.Hero h = f.hero;
        double x = px(i), y = py(i);
        double lift = Math.max(0, GY - y);
        boolean ko = a.pose == Pose.KO;
        // shadow
        g.setColor(new Color(0, 0, 0, (int) (110 * Math.max(0.25, 1 - lift / 320.0))));
        g.fill(new Ellipse2D.Double(x - 95 + lift * 0.1, GY - 11, 190 - lift * 0.2, 26));
        double bob = (a.pose == Pose.IDLE || a.pose == Pose.LEVITATE) ? Math.sin(time * 2.6 + i * 1.7) * 4 : 0;
        double shk = a.shake > 0 ? (rnd.nextDouble() - 0.5) * a.shake * 40 : 0;
        // shield glow
        if (f.shield > 0 && !ko) {
            double pulse = 0.75 + 0.25 * Math.sin(time * 5);
            Gfx.glow(g, x, y - 170, 190, new Color(110, 220, 255, (int) (90 * pulse)));
            g.setColor(new Color(130, 230, 255, (int) (150 * pulse)));
            g.setStroke(new BasicStroke(3f));
            g.draw(new Ellipse2D.Double(x - 125, y - 345, 250, 350));
            g.setStroke(new BasicStroke(1f));
        }
        String pn;
        switch (a.pose) {
            case ATTACK: pn = "attack"; break;
            case HURT: pn = "hurt"; break;
            case KO: pn = "ko"; break;
            case LEVITATE: pn = "levitate"; break;
            default: pn = "idle";
        }
        boolean flip = h.facesRight != (i == 0);
        int fall = i == 0 ? -1 : 1;
        Sprites.draw(g, h, pn, x + shk, y + bob, h.spriteH, flip, a.alpha, a.flash > 0 ? Math.min(0.85, a.flash / 0.12) : 0, fall);
    }

    void drawHud(Graphics2D g) {
        for (int i = 0; i < 2; i++) drawPanel(g, i);
        double cx = W / 2.0;
        if (phase == Phase.STORE) {
            Gfx.textC(g, "STORE", cx, 26, Gfx.font(16), Gfx.GOLD);
            int sec = (int) Math.ceil(Math.max(0, storeT));
            Color c = storeT < 2 ? new Color(255, 100, 90) : Color.WHITE;
            Gfx.box(g, cx - 40, 34, 80, 62, 18, new Color(10, 12, 28, 220), c, 3f);
            Gfx.textC(g, "" + sec, cx, 84, Gfx.font(52), c);
        } else {
            Fighter m = eng.me();
            String t = phase == Phase.INTRO ? "READY?" : "PLAYER " + (eng.current + 1);
            Gfx.textC(g, t, cx, 38, Gfx.font(20), eng.current == 0 ? new Color(130, 200, 255) : new Color(255, 130, 130));
            if (phase == Phase.ACTION || phase == Phase.ANIM) {
                Gfx.textC(g, "ACTIONS", cx, 60, Gfx.font(12), new Color(255, 255, 255, 170));
                for (int k = 0; k < Defs.ACTIONS_PER_TURN; k++) {
                    boolean on = k < eng.actionsLeft;
                    g.setColor(on ? Gfx.GOLD : new Color(90, 90, 100));
                    g.fill(new Ellipse2D.Double(cx - 28 + k * 34, 70, 22, 22));
                }
            } else Gfx.textC(g, "Turn " + (eng.turnCount + 1), cx, 66, Gfx.plain(15), new Color(255, 255, 255, 170));
        }
    }

    void drawPanel(Graphics2D g, int i) {
        Fighter f = eng.f[i]; Actor a = act[i];
        int w = 470, h = 98, x = i == 0 ? 16 : W - 16 - w, y = 8;
        boolean active = eng.current == i && eng.winner == null && phase != Phase.INTRO;
        Color side = i == 0 ? new Color(90, 160, 255) : new Color(255, 100, 110);
        Gfx.box(g, x, y, w, h, 14, new Color(10, 12, 28, 205), active ? Gfx.GOLD : Gfx.alpha(side, 130), active ? 3.5f : 1.8f);
        int pxp = i == 0 ? x + 8 : x + w - 88;
        // portrait
        Shape oldClip = g.getClip();
        g.setClip(new RoundRectangle2D.Double(pxp, y + 9, 80, 80, 14, 14));
        g.setColor(Gfx.alpha(f.hero.color.darker().darker(), 255));
        g.fillRect(pxp, y + 9, 80, 80);
        BufferedImage im = Assets.hero(f.hero.id, "idle");
        if (im != null) {
            double sc = 80.0 / im.getWidth();
            double hh = im.getHeight() * sc;
            boolean flip = f.hero.facesRight != (i == 0);
            AffineTransform t = g.getTransform();
            g.translate(pxp + 40, y + 9);
            if (flip) g.scale(-1, 1);
            g.drawImage(im, -40, 0, 80, (int) hh, null);
            g.setTransform(t);
        } else {
            Gfx.textC(g, f.hero.name.substring(0, 1).toUpperCase(), pxp + 40, y + 66, Gfx.font(46), f.hero.color);
        }
        g.setClip(oldClip);
        Gfx.box(g, pxp, y + 9, 80, 80, 14, null, Gfx.alpha(side, 220), 2.5f);

        int cx0 = i == 0 ? x + 98 : x + 12, cw = w - 110;
        Gfx.text(g, "P" + (i + 1) + "  " + f.hero.name, cx0, y + 26, Gfx.font(19), Color.WHITE);
        Gfx.textR(g, "Lv " + f.level, cx0 + cw, y + 26, Gfx.font(17), Gfx.GOLD);
        // HP bar
        int by = y + 33, bh = 22;
        Gfx.box(g, cx0, by, cw, bh, 8, new Color(30, 30, 40), new Color(255, 255, 255, 120), 1.5f);
        double pctHp = Math.max(0, f.hp) / (double) f.maxHp, pctTrail = Math.max(0, a.dispHp) / f.maxHp;
        Color hpc = pctHp > 0.5 ? new Color(80, 220, 110) : pctHp > 0.25 ? new Color(240, 200, 60) : new Color(240, 70, 60);
        bar(g, i, cx0 + 2, by + 2, cw - 4, bh - 4, pctTrail, new Color(255, 245, 200));
        bar(g, i, cx0 + 2, by + 2, cw - 4, bh - 4, pctHp, hpc);
        Gfx.textC(g, f.hp + " / " + f.maxHp, cx0 + cw / 2.0, by + 16, Gfx.font(14), Color.WHITE);
        // shield bar
        int sy = y + 58;
        Gfx.box(g, cx0, sy, cw, 10, 6, new Color(30, 30, 40, 200), new Color(255, 255, 255, 70), 1f);
        if (a.dispSh > 0.5) {
            bar(g, i, cx0 + 1, sy + 1, cw - 2, 8, Math.min(1, a.dispSh / 150.0), new Color(110, 220, 255));
            Gfx.text(g, "SHIELD " + f.shield, i == 0 ? cx0 + 6 : cx0 + cw - 70, sy + 9, Gfx.font(9), new Color(10, 30, 60));
        }
        // diamonds + items
        Gfx.diamond(g, cx0 + 8, y + 82, 8, new Color(90, 220, 255));
        Gfx.text(g, "" + f.diamonds, cx0 + 20, y + 87, Gfx.font(16), new Color(150, 235, 255));
        for (int k = 0; k < Defs.ITEM_SLOTS; k++) {
            int ix = cx0 + 84 + k * 44;
            if (k < f.items.size()) {
                Defs.Item it = f.items.get(k);
                Gfx.box(g, ix, y + 72, 38, 20, 7, Gfx.alpha(it.color, 230), Color.WHITE, 1.2f);
                Gfx.textC(g, it.tag, ix + 19, y + 87, Gfx.font(12), new Color(20, 20, 40));
            } else Gfx.box(g, ix, y + 72, 38, 20, 7, new Color(255, 255, 255, 20), new Color(255, 255, 255, 70), 1f);
        }
        if (f.burnTicks > 0) Gfx.textR(g, "BURNING x" + f.burnTicks, cx0 + cw, y + 87, Gfx.font(13), new Color(255, 190, 90));
        else if (f.defense() > 0) Gfx.textR(g, "DEF +" + f.defense(), cx0 + cw, y + 87, Gfx.font(13), new Color(170, 205, 255));
    }

    void bar(Graphics2D g, int side, int x, int y, int w, int h, double pct, Color c) {
        pct = Math.max(0, Math.min(1, pct));
        int fw = (int) Math.round(w * pct);
        g.setColor(c);
        if (side == 0) g.fillRoundRect(x, y, fw, h, 6, 6); else g.fillRoundRect(x + w - fw, y, fw, h, 6, 6);
    }

    void drawBottom(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 548, new Color(8, 8, 22, 235), 0, 720, new Color(20, 14, 40, 250)));
        g.fillRect(0, 548, W, 172);
        g.setColor(Gfx.GOLD); g.fillRect(0, 548, W, 2);
        Fighter me = eng.me();
        Defs.Hero hero = me.hero;
        boolean acting = phase == Phase.ACTION;
        boolean storeOn = phase == Phase.STORE;
        String[] tags = {"BASIC", "1ST SKILL", "ULTIMATE"};
        String tip = "";

        for (int s = 0; s < 3; s++) {
            Rectangle r = skillRect(s);
            String why = eng.lockReason(me, s);
            boolean usable = acting && why == null;
            boolean hov = r.contains(mx, my);
            Color c = hero.color;
            Gfx.box(g, r.x, r.y, r.width, r.height, 16, usable ? Gfx.alpha(c.darker(), hov ? 255 : 215) : new Color(35, 35, 48, 235),
                usable ? (hov ? Gfx.GOLD : c) : new Color(255, 255, 255, 60), hov && usable ? 3.5f : 2f);
            Color tc = usable ? Color.WHITE : new Color(150, 150, 165);
            Gfx.text(g, tags[s], r.x + 10, r.y + 18, Gfx.font(11), usable ? Gfx.alpha(Color.WHITE, 190) : tc);
            g.setFont(Gfx.font(15));
            int ny = r.y + 38;
            for (String line : Gfx.wrap(g.getFontMetrics(), hero.skills[s].name, r.width - 20)) { Gfx.text(g, line, r.x + 10, ny, Gfx.font(15), tc); ny += 17; }
            Gfx.text(g, "DMG " + eng.totalDamage(me, s) + (hero.skills[s].dot > 0 ? " +" + hero.skills[s].dot * hero.skills[s].dotTicks : ""),
                r.x + 10, r.y + r.height - 11, Gfx.font(17), usable ? Gfx.GOLD : tc);
            String st = why == null ? (s == 0 ? "" : "READY") : (s > 0 && me.cd[s] > 0 && !me.used[s] ? "CD " + me.cd[s] : me.used[s] ? "USED" : s == 1 && me.level < 2 ? "Lv 2" : s == 2 && me.level < 4 ? "Lv 4" : "");
            Gfx.textR(g, st, r.x + r.width - 10, r.y + r.height - 11, Gfx.font(13), usable ? new Color(140, 255, 170) : why == null ? new Color(150, 150, 165) : new Color(255, 150, 140));
            if (hov) tip = hero.skills[s].name + ": " + hero.skills[s].desc + (why != null ? "   [" + why + "]" : "");
        }
        // upgrade buttons
        for (int s = 0; s < 2; s++) {
            Rectangle r = upgRect(s);
            boolean can = (phase == Phase.STORE || phase == Phase.ACTION) && eng.canUpgrade(me, s);
            boolean hov = r.contains(mx, my);
            double pulse = can ? 0.6 + 0.4 * Math.sin(time * 6) : 0;
            Gfx.box(g, r.x, r.y, r.width, r.height, 10, can ? new Color(120, 90, 10, 230) : new Color(30, 30, 42, 220),
                can ? Gfx.alpha(Gfx.GOLD, (int) (140 + 115 * pulse)) : new Color(255, 255, 255, 50), can ? 2.5f : 1f);
            String t = can ? "UPGRADE +" + Defs.UPGRADE_DAMAGE + "  (" + me.upg[s] + "/" + Defs.MAX_UPGRADES + ")"
                : "Upgrades " + me.upg[s] + "/" + Defs.MAX_UPGRADES;
            Gfx.textC(g, t, r.x + r.width / 2.0, r.y + 19, Gfx.font(13), can ? Gfx.GOLD : new Color(150, 150, 165));
            if (hov) tip = me.upgradePoints > 0 ? "Click to upgrade (+" + Defs.UPGRADE_DAMAGE + " damage). Points: " + me.upgradePoints
                : "Upgrade points come from level 3 on (not on ultimate levels). Points: 0";
        }
        {
            Rectangle r = upgRect(2);
            Gfx.box(g, r.x, r.y, r.width, r.height, 10, new Color(30, 30, 42, 220), new Color(255, 255, 255, 50), 1f);
            Gfx.textC(g, "Ult upgrades +" + me.ultBonus * Defs.ULT_UPGRADE_DAMAGE + " (Lv 8 & 12)", r.x + r.width / 2.0, r.y + 19, Gfx.font(12), new Color(150, 150, 165));
            if (r.contains(mx, my)) tip = "Ultimate gets +" + Defs.ULT_UPGRADE_DAMAGE + " damage at Lv 8 and Lv 12 automatically.";
        }
        // END / READY
        {
            Rectangle r = endRect();
            boolean can = phase == Phase.STORE || phase == Phase.ACTION;
            boolean hov = can && r.contains(mx, my);
            Color c = phase == Phase.STORE ? new Color(40, 120, 70) : new Color(140, 50, 60);
            Gfx.box(g, r.x, r.y, r.width, r.height, 16, can ? Gfx.alpha(hov ? c.brighter() : c, 240) : new Color(35, 35, 48, 235),
                can ? (hov ? Gfx.GOLD : Color.WHITE) : new Color(255, 255, 255, 60), hov ? 3.5f : 2f);
            Gfx.textC(g, phase == Phase.STORE ? "READY" : "END", r.x + r.width / 2.0, r.y + 44, Gfx.font(24), can ? Color.WHITE : Color.GRAY);
            Gfx.textC(g, phase == Phase.STORE ? "skip store" : "TURN", r.x + r.width / 2.0, r.y + 68, Gfx.font(14), can ? new Color(255, 255, 255, 200) : Color.GRAY);
            if (hov) tip = phase == Phase.STORE ? "Skip the rest of the store countdown." : "End your turn now (you can skip unused actions).";
        }
        // store cards
        Defs.Item[] st = stock();
        for (int i = 0; i < st.length; i++) {
            Rectangle r = cardRect(i);
            Defs.Item it = st[i];
            boolean owned = me.has(it);
            boolean afford = me.diamonds >= it.price;
            boolean ok = storeOn && !owned && afford && me.items.size() < Defs.ITEM_SLOTS;
            boolean hov = r.contains(mx, my);
            Gfx.box(g, r.x, r.y, r.width, r.height, 12, ok ? Gfx.alpha(it.color.darker().darker(), hov ? 255 : 220) : new Color(30, 30, 42, 225),
                ok ? (hov ? Gfx.GOLD : it.color) : new Color(255, 255, 255, 55), hov && ok ? 3.5f : 1.8f);
            Color tc = ok ? Color.WHITE : new Color(140, 140, 155);
            g.setFont(Gfx.font(11));
            int ny = r.y + 17;
            for (String line : Gfx.wrap(g.getFontMetrics(), it.label, r.width - 8)) { Gfx.textC(g, line, r.x + r.width / 2.0, ny, Gfx.font(11), tc); ny += 13; }
            if (owned) Gfx.textC(g, "OWNED", r.x + r.width / 2.0, r.y + r.height - 9, Gfx.font(13), new Color(140, 255, 170));
            else {
                Gfx.diamond(g, r.x + 22, r.y + r.height - 14, 7, ok ? new Color(90, 220, 255) : new Color(90, 110, 125));
                Gfx.text(g, "" + it.price, r.x + 33, r.y + r.height - 9, Gfx.font(14), afford ? new Color(150, 235, 255) : new Color(255, 140, 130));
            }
            if (hov) tip = it.label + " (" + it.price + " diamonds): " + it.desc + (storeOn ? "" : "   [Store is only open during the countdown]");
        }
        // inventory
        for (int i = 0; i < Defs.ITEM_SLOTS; i++) {
            Rectangle r = invRect(i);
            boolean has = i < me.items.size();
            boolean hov = r.contains(mx, my);
            if (has) {
                Defs.Item it = me.items.get(i);
                Gfx.box(g, r.x, r.y, r.width, r.height, 12, Gfx.alpha(it.color.darker().darker(), 230), hov && storeOn ? Gfx.GOLD : it.color, hov && storeOn ? 3f : 1.8f);
                Gfx.text(g, it.label, r.x + 10, r.y + 22, Gfx.font(13), Color.WHITE);
                Gfx.text(g, storeOn ? "click to SELL  +" + it.sellPrice() : "owned", r.x + 10, r.y + 43, Gfx.font(12), storeOn ? new Color(255, 220, 120) : new Color(200, 200, 215));
                if (hov) tip = it.label + ": " + it.desc + "  Sell price: " + it.sellPrice();
            } else {
                Gfx.box(g, r.x, r.y, r.width, r.height, 12, new Color(255, 255, 255, 14), new Color(255, 255, 255, 60), 1.2f);
                Gfx.textC(g, "empty slot " + (i + 1), r.x + r.width / 2.0, r.y + 33, Gfx.plain(13), new Color(255, 255, 255, 100));
            }
        }
        Gfx.text(g, "STORE (" + (storeOn ? "OPEN" : "closed") + ")   ·   ◆ " + me.diamonds, 728, 568, Gfx.font(12), storeOn ? Gfx.GOLD : new Color(160, 160, 175));
        if (msgT > 0) Gfx.text(g, msg, 20, 568, Gfx.font(15), new Color(255, 170, 120));
        else if (!tip.isEmpty()) {
            g.setFont(Gfx.plain(13));
            String t = tip;
            while (g.getFontMetrics().stringWidth(t) > 690 && t.length() > 10) t = t.substring(0, t.length() - 2);
            if (!t.equals(tip)) t += "…";
            Gfx.text(g, t, 20, 568, Gfx.plain(13), new Color(230, 230, 250));
        } else Gfx.text(g, hero.name + " - " + hero.title + "   (P" + (me.side + 1) + ")", 20, 568, Gfx.font(14), Gfx.alpha(hero.color, 230));
    }

    void drawToasts(Graphics2D g) {
        int yBig = 290, ySmall = 215;
        for (Toast t : toasts) {
            double k = t.t < 0.2 ? t.t / 0.2 : t.t > t.dur - 0.3 ? Math.max(0, (t.dur - t.t) / 0.3) : 1;
            if (t.big) {
                g.setColor(new Color(0, 0, 0, (int) (150 * k)));
                g.fillRect(0, yBig - 62, W, 84);
                Gfx.outlined(g, t.s, W / 2.0, yBig, Gfx.font((int) (56 * (0.9 + 0.1 * k))), Gfx.alpha(t.c, (int) (255 * k)), new Color(0, 0, 0, (int) (220 * k)));
                yBig += 90;
            } else {
                Gfx.outlined(g, t.s, W / 2.0, ySmall, Gfx.font(34), Gfx.alpha(t.c, (int) (255 * k)), new Color(0, 0, 0, (int) (200 * k)));
                ySmall += 46;
            }
        }
    }
}
