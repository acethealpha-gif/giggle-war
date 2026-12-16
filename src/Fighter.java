import java.util.ArrayList;
import java.util.List;

/** The live state of one player's hero during a match. */
public class Fighter {
    public final int side;            // 0 = Player 1, 1 = Player 2
    public final Defs.Hero hero;

    public int hp = Defs.BASE_HP, maxHp = Defs.BASE_HP, shield = 0;
    public int level = 1, turns = 0, diamonds = 0;
    public final int[] upg = new int[2];     // upgrades on basic [0] and 1st skill [1]
    public int ultBonus = 0;                 // number of ult upgrades (+30 each)
    public int upgradePoints = 0;            // unspent upgrade points
    public final int[] cd = new int[3];      // cooldown turns left per slot
    public final boolean[] used = new boolean[3];
    public int bookCd = 0;                   // Book of Valdemort cooldown (kept even if sold)
    public int burnTicks = 0;                // Beam of Light damage-over-time ticks left
    public final List<Defs.Item> items = new ArrayList<>();

    public Fighter(int side, Defs.Hero hero) { this.side = side; this.hero = hero; }

    public boolean has(Defs.Item it) { return items.contains(it); }

    public int defense() {
        int d = 0;
        for (Defs.Item it : items) d += it.defense();
        return d;
    }

    public int damageBonus() {
        int d = 0;
        for (Defs.Item it : items) d += it.damageBonus();
        return d;
    }
}
