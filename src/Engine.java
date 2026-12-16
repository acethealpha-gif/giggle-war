import java.util.Arrays;
import java.util.Random;

/** Pure game rules. No graphics in here, so it can be tested without a window. */
public class Engine {

    public static class HitResult {
        public int raw, dealt, absorbed, blocked;
        public boolean revived, killed;
    }

    public final Fighter[] f = new Fighter[2];
    public int current;          // whose turn (0 or 1)
    public int actionsLeft;
    public int turnCount = 0;    // total turns played so far
    public Fighter winner;
    public boolean lastLeveled;  // did the previous endTurn() give a level-up?

    public Engine(Defs.Hero a, Defs.Hero b, Random rng) {
        f[0] = new Fighter(0, a);
        f[1] = new Fighter(1, b);
        current = rng.nextInt(2);           // first player is random
    }

    public Fighter me()  { return f[current]; }
    public Fighter foe() { return f[1 - current]; }

    // ---------------- turn flow ----------------

    /** Called at the START of a player's turn (the store phase begins). */
    public void beginTurn() {
        Fighter m = me();
        for (int s = 1; s < 3; s++) if (m.cd[s] > 0) m.cd[s]--;
        if (m.bookCd > 0) m.bookCd--;
        Arrays.fill(m.used, false);
        actionsLeft = Defs.ACTIONS_PER_TURN;
        if (m.has(Defs.Item.BOOK) && m.bookCd == 0) grantBook(m);
    }

    /** Ends the current turn: +10 diamonds, level up every 2 turns, then switch player. */
    public void endTurn() {
        Fighter m = me();
        m.turns++;
        m.diamonds += Defs.DIAMONDS_PER_TURN;
        lastLeveled = false;
        if (m.turns % Defs.TURNS_PER_LEVEL == 0 && m.level < Defs.MAX_LEVEL) levelUp(m);
        current = 1 - current;
        turnCount++;
    }

    private void levelUp(Fighter m) {
        m.level++;
        m.maxHp += Defs.HP_PER_LEVEL;
        m.hp += Defs.HP_PER_LEVEL;
        lastLeveled = true;
        if (m.level == 8 || m.level == 12) m.ultBonus++;              // ult upgrades (+30 each)
        else if (m.level >= 3 && m.level != Defs.ULT_UNLOCK_LEVEL) m.upgradePoints++;
    }

    private void grantBook(Fighter m) {
        m.shield += 30;
        m.bookCd = Defs.BOOK_CD;
    }

    // ---------------- skills ----------------

    /** null = usable, otherwise the reason why it is locked. */
    public String lockReason(Fighter a, int slot) {
        if (winner != null) return "Game over";
        if (slot == 1 && a.level < Defs.SKILL1_UNLOCK_LEVEL) return "Unlocks at Lv " + Defs.SKILL1_UNLOCK_LEVEL;
        if (slot == 2 && a.level < Defs.ULT_UNLOCK_LEVEL) return "Unlocks at Lv " + Defs.ULT_UNLOCK_LEVEL;
        if (a.used[slot]) return "Already used this turn";
        if (slot > 0 && a.cd[slot] > 0) return "Cooldown: " + a.cd[slot] + " turn(s)";
        if (actionsLeft <= 0) return "No actions left";
        return null;
    }

    /** Total damage of a skill right now (base + upgrades + item bonuses). */
    public int totalDamage(Fighter a, int slot) {
        Defs.Skill sk = a.hero.skills[slot];
        int base = sk.damage;
        if (a.hero.id.equals("tomacat") && slot == 0) {
            if (a.items.size() >= Defs.ITEM_SLOTS) base = 100;      // full items = late game
            else if (a.level >= 5) base = 50;                       // mid game
            else base = 35;
        }
        int up = slot < 2 ? a.upg[slot] * Defs.UPGRADE_DAMAGE : a.ultBonus * Defs.ULT_UPGRADE_DAMAGE;
        return base + up + a.damageBonus();
    }

    /** Splits the total damage into the individual hits (defense is applied per hit). */
    public int[] hits(Fighter a, int slot) {
        int total = totalDamage(a, slot);
        int n = a.hero.skills[slot].hits;
        int[] h = new int[n];
        int per = total / n;
        for (int i = 0; i < n; i++) h[i] = per;
        h[n - 1] += total - per * n;
        return h;
    }

    public void useSkill(Fighter a, int slot) {
        a.used[slot] = true;
        if (slot == 1) a.cd[1] = Defs.SKILL1_CD;
        if (slot == 2) a.cd[2] = Defs.ULT_CD;
        actionsLeft--;
    }

    /** Applies one hit. Defense first, then the shield, then HP. Returns null if the game is already over. */
    public HitResult applyHit(Fighter attacker, Fighter target, int raw) {
        if (winner != null) return null;
        HitResult r = new HitResult();
        r.raw = raw;
        int def = target.defense();
        int dmg = Math.max(0, raw - def);
        r.blocked = raw - dmg;
        r.dealt = dmg;
        int sh = Math.min(target.shield, dmg);
        target.shield -= sh;
        r.absorbed = sh;
        target.hp -= (dmg - sh);
        if (target.hp <= 0) {
            if (target.has(Defs.Item.DIVINE)) {
                target.items.remove(Defs.Item.DIVINE);
                target.hp = Math.min(30, target.maxHp);
                r.revived = true;
            } else {
                target.hp = 0;
                winner = attacker;
                r.killed = true;
            }
        }
        return r;
    }

    /** Marks the target as burning (Beam of Light). */
    public void applyDot(Fighter attacker, Fighter target) {
        Defs.Skill sk = attacker.hero.skills[1];
        if (sk.dot > 0) target.burnTicks = Math.max(target.burnTicks, sk.dotTicks);
    }

    public HitResult burnTick(Fighter attacker, Fighter target) {
        if (target.burnTicks <= 0) return null;
        target.burnTicks--;
        return applyHit(attacker, target, attacker.hero.skills[1].dot);
    }

    // ---------------- upgrades ----------------

    public boolean canUpgrade(Fighter m, int which) {
        return m.upgradePoints > 0 && m.upg[which] < Defs.MAX_UPGRADES
            && (which == 0 || m.level >= Defs.SKILL1_UNLOCK_LEVEL);
    }

    public boolean upgrade(Fighter m, int which) {
        if (!canUpgrade(m, which)) return false;
        m.upg[which]++;
        m.upgradePoints--;
        return true;
    }

    // ---------------- store ----------------

    /** null = success, otherwise the error message. */
    public String buy(Fighter m, Defs.Item it) {
        if (m.has(it)) return "You already own " + it.label;
        if (m.items.size() >= Defs.ITEM_SLOTS) return "Inventory full (" + Defs.ITEM_SLOTS + " slots) - sell something first";
        if (m.diamonds < it.price) return "Not enough diamonds";
        m.diamonds -= it.price;
        m.items.add(it);
        if (it == Defs.Item.ELIXIR) {
            m.maxHp += 10;
            m.hp = Math.min(m.maxHp, m.hp + 20);
        } else if (it == Defs.Item.BOOK && m.bookCd == 0) {
            grantBook(m);
        }
        return null;
    }

    public String sell(Fighter m, int index) {
        if (index < 0 || index >= m.items.size()) return "Nothing to sell";
        Defs.Item it = m.items.remove(index);
        m.diamonds += it.sellPrice();
        return null;
    }
}
