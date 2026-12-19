package game;

public abstract class Hero extends Combatant {
    public static final int MAX_LEVEL = 10;
    public static final int MAX_CHARGE = 3;
    private static final int[] XP_FOR_LEVEL = { 0, 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200 };

    private int mana;
    private int maxMana;
    private int luck;
    private int charge = 1;
    private int experience;
    private int gold = 60;
    private final Inventory bag = new Inventory();
    private Weapon weapon;
    private Armor armor;

    protected Hero(String name, int health, int mana, int luck) {
        super(name, 1, health);
        this.mana = mana;
        this.maxMana = mana;
        this.luck = luck;
        bag.add(new Potion(PotionKind.HEALTH));
        bag.add(new Potion(PotionKind.HEALTH));
        bag.add(new Potion(PotionKind.MANA));
    }
    protected void start(Weapon w, Armor a) {
        bag.add(w);
        bag.add(a);
        weapon = w;
        armor = a;
    }

    public abstract HeroClass heroClass();
    public abstract String className();
    public abstract String abilityName();
    public abstract String abilityText();
    public abstract int healthPerLevel();
    public abstract int manaPerLevel();
    public int weaponBonus(Weapon w) { return 0; }
    public int spellBonus() { return 0; }
    public int baseDodge() { return 5; }

    public int mana() { return mana; }
    public int maxMana() { return maxMana; }
    public int luck() { return luck; }
    public int charge() { return charge; }
    public int experience() { return experience; }
    public int gold() { return gold; }
    public Weapon weapon() { return weapon; }
    public Armor armor() { return armor; }
    public Inventory bag() { return bag; }
    public int defense() { return armor == null ? 0 : armor.defense(); }
    public int dodge() { return baseDodge() + luck / 2 + (armor == null ? 0 : armor.dodge()); }
    public int spellCost(SpellElement e) { return Spell.ALL[e.ordinal()].manaCost() * (100 - weapon.manaDiscount()) / 100; }

    public void spendMana(int v) { mana = Math.max(0, mana - v); }
    public void restoreMana(int v) { mana = Math.min(maxMana, mana + v); }
    public void addCharge(int v) { charge = Math.max(0, Math.min(MAX_CHARGE, charge + v)); }
    public void spendCharge() { charge = 0; }
    public void earn(int v) { gold += v; }
    public boolean spend(int v) {
        if (gold < v) return false;
        gold -= v;
        return true;
    }
    public void addLuck(int v) { luck += v; }
    public void addMaxHealth(int v) { maxHealth += v; health += v; }
    public void addMaxMana(int v) { maxMana += v; mana += v; }
    public boolean isEquipped(Item item) { return item == weapon || item == armor; }

    public int gainExperience(int xp) {
        experience += xp;
        int gained = 0;
        while (level < MAX_LEVEL && experience >= XP_FOR_LEVEL[level]) {
            level++;
            gained++;
            addMaxHealth(healthPerLevel());
            addMaxMana(manaPerLevel());
            heal(maxHealth / 4);
            restoreMana(maxMana / 4);
        }
        return gained;
    }

    public void equip(Item item) {
        if (item instanceof MagicStaff && heroClass() != HeroClass.MAGE) {
            Ui.say("Посох не отзывается: он подчиняется только магу.", Ui.RED);
            return;
        }
        if (item instanceof Weapon w) weapon = w;
        else if (item instanceof Armor a) armor = a;
        else return;
        Ui.say("Экипировано: " + item.name(), Ui.GREEN);
    }

    public void give(Item item) {
        if (bag.add(item)) Ui.say("  + " + item.name() + " (" + item.describe() + ")", Ui.GREEN);
        else Ui.say("Сумка полна: «" + item.name() + "» остаётся в темноте.", Ui.RED);
    }
}
