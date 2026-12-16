import java.util.Random;

/** Headless rule checks + random full-game playthroughs. Run: java -cp out EngineTest */
public class EngineTest {
    static int checks = 0;
    static void check(boolean ok, String msg) {
        checks++;
        if (!ok) { System.out.println("FAIL: " + msg); System.exit(1); }
    }

    public static void main(String[] a) {
        Defs.Hero kyou = Defs.byId("kyou"), porca = Defs.byId("porca"), tomafox = Defs.byId("tomacat"), domiia = Defs.byId("domiia");

        // --- sell prices ---
        check(Defs.Item.ELIXIR.sellPrice() == 21 && Defs.Item.BOOK.sellPrice() == 21, "sell 30 -> 21");
        check(Defs.Item.STAFF.sellPrice() == 35 && Defs.Item.HOLY.sellPrice() == 35 && Defs.Item.DIVINE.sellPrice() == 35, "sell 50 -> 35");
        check(Defs.Item.STIFF.sellPrice() == 49, "sell 70 -> 49");

        // --- turn flow, diamonds, levels ---
        Engine e = new Engine(kyou, porca, new Random(1));
        Fighter p = e.me();
        e.beginTurn();
        check(e.actionsLeft == 2, "2 actions");
        check(e.lockReason(p, 1) != null, "skill locked at lv1");
        e.endTurn();
        check(p.diamonds == 10 && p.level == 1, "10 diamonds after turn");
        e.beginTurn(); e.endTurn();                    // other player's turn
        e.beginTurn(); e.endTurn();                    // p's 2nd turn
        check(p.turns == 2 && p.level == 2 && p.maxHp == 1510 && p.hp == 1510, "lv2 after 2 turns, +10 HP");
        check(p.diamonds == 20, "20 diamonds");
        check(p.upgradePoints == 0, "no upgrade at lv2");
        for (int i = 0; i < 4; i++) { e.beginTurn(); e.endTurn(); }
        check(p.level == 3 && p.upgradePoints == 1, "lv3 gives upgrade point");
        check(e.upgrade(p, 0) && p.upg[0] == 1 && !e.upgrade(p, 1), "upgrade basic");
        for (int i = 0; i < 12; i++) { e.beginTurn(); e.endTurn(); }
        check(p.level == 6, "lv6 reached, got " + p.level);

        // --- ultimate unlock at 4, cooldowns ---
        e = new Engine(kyou, porca, new Random(2));
        p = e.me();
        p.level = 4; p.cd[1] = 0;
        e.beginTurn();
        check(e.lockReason(p, 2) == null, "ult usable at lv4");
        e.useSkill(p, 1); e.useSkill(p, 2);
        check(e.lockReason(p, 0) != null, "no actions left");
        check(p.cd[1] == 2 && p.cd[2] == 4, "cooldowns set");
        e.endTurn(); e.beginTurn(); e.endTurn();       // opponent turn
        e.beginTurn();                                  // p turn +1  -> skill cd 1
        check(e.lockReason(p, 1) != null, "skill still on cd next turn");
        e.endTurn(); e.beginTurn(); e.endTurn();
        e.beginTurn();                                  // skill cd 0, ult cd 2
        check(e.lockReason(p, 1) == null, "skill ready every 2 turns");
        check(e.lockReason(p, 2) != null, "ult not ready yet");

        // --- shield, defense, divine light ---
        e = new Engine(kyou, porca, new Random(3));
        Fighter x = e.f[0], y = e.f[1];
        y.shield = 30;
        Engine.HitResult r = e.applyHit(x, y, 50);
        check(y.shield == 0 && y.hp == 1500 - 20 && r.absorbed == 30, "shield absorbs first, overflow to HP");
        y.items.add(Defs.Item.HOLY);
        r = e.applyHit(x, y, 40);
        check(r.dealt == 0 && y.hp == 1480, "defense clamps at 0");
        r = e.applyHit(x, y, 150);
        check(y.hp == 1480 - 100, "defense -50 per hit");
        y.items.add(Defs.Item.DIVINE);
        y.hp = 10;
        r = e.applyHit(x, y, 300);
        check(r.revived && y.hp == 30 && !y.has(Defs.Item.DIVINE) && e.winner == null, "divine light revives");
        r = e.applyHit(x, y, 300);
        check(r.killed && e.winner == x && y.hp == 0, "dies without divine light");
        check(e.applyHit(x, y, 10) == null, "no hits after game over");

        // --- store ---
        e = new Engine(kyou, porca, new Random(4));
        x = e.f[0]; x.diamonds = 100;
        check(e.buy(x, Defs.Item.ELIXIR) == null && x.maxHp == 1510 && x.hp == 1500 + 10 && x.diamonds == 70, "elixir effect");
        check(e.sell(x, 0) == null && x.diamonds == 91, "sell 70%");
        check(e.buy(x, Defs.Item.ELIXIR) == null && x.maxHp == 1520, "rebuy elixir works again");
        e.buy(x, Defs.Item.BOOK);
        check(x.shield == 30 && x.bookCd == 5, "book gives 30 shield + cd");
        e.sell(x, 1); x.shield = 0; e.buy(x, Defs.Item.BOOK);
        check(x.shield == 0, "rebuy book does not reset cooldown");
        x.diamonds = 500;
        check(e.buy(x, Defs.Item.STAFF) == null, "3rd item");
        check(e.buy(x, Defs.Item.STIFF) != null, "inventory full");
        check(e.totalDamage(x, 0) == 70 + 30, "staff +30 on kyou basic");
        int[] h = e.hits(x, 0);
        check(h.length == 3 && h[0] + h[1] + h[2] == 100, "hits sum to total");

        // --- toMaFox tomato scaling ---
        e = new Engine(tomafox, domiia, new Random(5));
        x = e.f[0];
        check(e.totalDamage(x, 0) == 35, "tomato 35");
        x.level = 5; check(e.totalDamage(x, 0) == 50, "tomato 50 at lv5");
        x.items.add(Defs.Item.HOLY); x.items.add(Defs.Item.ELIXIR); x.items.add(Defs.Item.BOOK);
        check(e.totalDamage(x, 0) == 100, "tomato 100 with full items");

        // --- beam of light dot ---
        e = new Engine(porca, kyou, new Random(6));
        x = e.f[0]; y = e.f[1];
        e.applyDot(x, y);
        check(y.burnTicks == 2, "2 burn ticks");
        e.burnTick(x, y); e.burnTick(x, y);
        check(y.hp == 1480 && e.burnTick(x, y) == null, "burn 10 x 2");

        // --- random full games ---
        int games = 0, longest = 0;
        for (int seed = 0; seed < 400; seed++) {
            Random rng = new Random(seed);
            Engine g = new Engine(Defs.HEROES[rng.nextInt(5)], Defs.HEROES[rng.nextInt(5)], rng);
            int guard = 0;
            while (g.winner == null && guard++ < 400) {
                Fighter m = g.me();
                g.beginTurn();
                Defs.Item[] all = Defs.Item.values();
                for (int k = 0; k < 3; k++) {
                    int c = rng.nextInt(3);
                    if (c == 0) g.buy(m, all[rng.nextInt(all.length)]);
                    else if (c == 1 && !m.items.isEmpty()) g.sell(m, rng.nextInt(m.items.size()));
                }
                while (g.canUpgrade(m, 0) || g.canUpgrade(m, 1)) g.upgrade(m, g.canUpgrade(m, 0) && rng.nextBoolean() ? 0 : 1);
                for (int act = 0; act < 3; act++) {
                    int slot = rng.nextInt(3);
                    if (g.lockReason(m, slot) == null) {
                        int[] hh = g.hits(m, slot);
                        g.useSkill(m, slot);
                        for (int dmg : hh) g.applyHit(m, g.foe(), dmg);
                        if (slot == 1) g.applyDot(m, g.foe());
                    }
                }
                check(m.hp <= m.maxHp && g.foe().hp <= g.foe().maxHp, "hp <= max");
                check(m.shield >= 0 && m.diamonds >= 0 && m.items.size() <= 3, "sane values");
                if (g.winner != null) break;
                g.endTurn();
                Fighter nx = g.me();
                while (nx.burnTicks > 0) g.burnTick(g.foe(), nx);
            }
            check(g.winner != null || guard >= 400, "game ended");
            if (g.winner != null) games++;
            longest = Math.max(longest, g.turnCount);
        }
        System.out.println("ALL OK - " + checks + " checks, " + games + "/400 random games finished, longest " + longest + " turns");
    }
}
