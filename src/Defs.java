import java.awt.Color;

/** All the game data (heroes, skills, items, rules numbers) in ONE place. */
public final class Defs {
    private Defs() {}

    // ---------- RULE NUMBERS (change here if you want to rebalance) ----------
    public static final int BASE_HP = 1500;
    public static final int MAX_LEVEL = 12;
    public static final int MAX_UPGRADES = 5;          // per basic / 1st skill
    public static final int UPGRADE_DAMAGE = 10;       // basic / 1st skill upgrade
    public static final int ULT_UPGRADE_DAMAGE = 30;   // ult upgrade
    public static final int SKILL1_UNLOCK_LEVEL = 2;
    public static final int ULT_UNLOCK_LEVEL = 4;
    public static final int SKILL1_CD = 2;
    public static final int ULT_CD = 4;
    public static final int BOOK_CD = 5;
    public static final int DIAMONDS_PER_TURN = 10;
    public static final int ACTIONS_PER_TURN = 2;
    public static final int STORE_SECONDS = 5;
    public static final double SELL_RATE = 0.70;
    public static final int ITEM_SLOTS = 3;
    public static final int HP_PER_LEVEL = 10;
    public static final int TURNS_PER_LEVEL = 2;

    // ---------- SKILLS ----------
    public static final class Skill {
        public final String name, desc;
        public final int damage;    // total damage of the skill (before bonuses)
        public final int hits;      // how many hits the total is split into
        public final int dot;       // damage per tick over time (0 = none)
        public final int dotTicks;

        Skill(String name, String desc, int damage, int hits, int dot, int dotTicks) {
            this.name = name; this.desc = desc; this.damage = damage;
            this.hits = hits; this.dot = dot; this.dotTicks = dotTicks;
        }
    }

    // ---------- HEROES ----------
    public static final class Hero {
        public final String id, name, title, role;
        public final Color color;
        /** true if the sprite PNG is drawn facing RIGHT. Player 1 (left side) must face right. */
        public final boolean facesRight;
        /** drawn height of the sprite (pixels, in the 1280x720 layout) */
        public final int spriteH;
        public final Skill[] skills; // [0]=basic, [1]=1st skill, [2]=ultimate

        Hero(String id, String name, String title, String role, Color color,
             boolean facesRight, int spriteH, Skill[] skills) {
            this.id = id; this.name = name; this.title = title; this.role = role;
            this.color = color; this.facesRight = facesRight; this.spriteH = spriteH;
            this.skills = skills;
        }
    }

    public static final Hero[] HEROES = {
        new Hero("kyou", "kyou", "The Yin-Yang Geomancer", "Mage", new Color(170, 120, 255), true, 340, new Skill[]{
            new Skill("Magic Mystic", "Three light balls strike the enemy.", 70, 3, 0, 0),
            new Skill("Sword of Order", "Throws his sword at the enemy.", 150, 1, 0, 0),
            new Skill("The Power of Yin-Yang", "Levitates and unleashes the balance of yin and yang.", 700, 1, 0, 0)}),
        new Hero("porca", "porca", "Ruler of the Northern Seas", "Marksman / Mage", new Color(90, 190, 255), true, 330, new Skill[]{
            new Skill("Holy Gunshot", "A quick shot of holy light.", 40, 1, 0, 0),
            new Skill("Beam of Light", "A beam of light. Keeps burning during the enemy's turn (+10 x2).", 120, 1, 10, 2),
            new Skill("Shark Hoard", "Calls three whales to crash on the enemy.", 400, 3, 0, 0)}),
        new Hero("domiia", "Domiia", "Lord of Darkness", "Marksman / Fighter", new Color(200, 45, 70), false, 335, new Skill[]{
            new Skill("Rock Sonata", "Plays three notes (15 each).", 45, 3, 0, 0),
            new Skill("Rock Blast", "Smashes his guitar on the enemy.", 150, 1, 0, 0),
            new Skill("Darkness Devours", "A pentagram swallows the enemy in darkness.", 400, 1, 0, 0)}),
        new Hero("tomacat", "toMaCat", "The Mischievous Cat", "Marksman", new Color(255, 140, 40), true, 320, new Skill[]{
            new Skill("Tomato?", "Throws a tomato. 35 dmg (Lv 1-4), 50 (Lv 5+), 100 with full items.", 35, 1, 0, 0),
            new Skill("The Big One", "A really big one.", 200, 1, 0, 0),
            new Skill("Bazooka", "Fires a bazooka that launches a volley of tomatoes (5 hits).", 300, 5, 0, 0)}),
        new Hero("khunoo", "Khunoo", "Knight of the Holy Order", "Fighter", new Color(240, 200, 70), true, 335, new Skill[]{
            new Skill("Sparring Spear", "Teleports to the enemy, hits twice, then returns.", 60, 2, 0, 0),
            new Skill("Lancer Blast", "A blast of holy lance energy.", 150, 1, 0, 0),
            new Skill("Behold the Holy Knight", "A sword falls from heaven.", 500, 1, 0, 0)}),
    };

    public static Hero byId(String id) {
        for (Hero h : HEROES) if (h.id.equals(id)) return h;
        return HEROES[0];
    }

    // ---------- ITEMS ----------
    public enum Item {
        ELIXIR("Mystic Elixir", "ME", 30, new Color(120, 220, 160),
            "Heals 20 HP and adds +10 to your HP bar (once). Can be sold and re-bought."),
        BOOK("Book of Valdemort", "BV", 30, new Color(150, 130, 255),
            "Gives a 30 shield. Cooldown 5 turns (re-buying does not reset the cooldown)."),
        STAFF("Staff of Prudence", "SP", 50, new Color(255, 170, 70),
            "+30 damage."),
        DIVINE("Divine Light", "DL", 50, new Color(255, 240, 150),
            "Resurrects you after death and recovers 30 HP. Single use."),
        HOLY("Holy Breastplate", "HB", 50, new Color(160, 200, 255),
            "+50 defense (subtracted from every hit you receive)."),
        STIFF("Stiff Branch", "SB", 70, new Color(220, 110, 90),
            "+60 damage.");

        public final String label, tag, desc;
        public final int price;
        public final Color color;

        Item(String label, String tag, int price, Color color, String desc) {
            this.label = label; this.tag = tag; this.price = price; this.color = color; this.desc = desc;
        }

        public int sellPrice() { return (int) Math.round(price * SELL_RATE); }

        public int damageBonus() {
            switch (this) { case STAFF: return 30; case STIFF: return 60; default: return 0; }
        }

        public int defense() { return this == HOLY ? 50 : 0; }
    }
}
