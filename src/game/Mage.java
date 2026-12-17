package game;

public final class Mage extends Hero {
    public Mage(String name) {
        super(name, 105, 140, 5);
        start(new MagicStaff("Посох ученика", 20, 11, 10, 0), new Armor("Мантия ученика", 15, 2, 2));
    }
    @Override public HeroClass heroClass() { return HeroClass.MAGE; }
    @Override public String className() { return "Маг"; }
    @Override public String abilityName() { return "Резонанс"; }
    @Override public String abilityText() { return "чистая сила сквозь любую защиту, +35% маны"; }
    @Override public int spellBonus() { return 25; }
    @Override public int healthPerLevel() { return 11; }
    @Override public int manaPerLevel() { return 14; }
}
