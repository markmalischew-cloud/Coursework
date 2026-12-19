package game;

public final class Thief extends Hero {
    public Thief(String name) {
        super(name, 115, 70, 10);
        start(new Weapon("Кривые кинжалы", 20, 11, WeaponSpeed.FAST, 15, HeroClass.THIEF),
              new Armor("Кожаная куртка", 20, 3, 3));
    }
    @Override public HeroClass heroClass() { return HeroClass.THIEF; }
    @Override public String className() { return "Вор"; }
    @Override public String abilityName() { return "Удар из тени"; }
    @Override public String abilityText() { return "верный крит, крадёт золото, следующую атаку не получит"; }
    @Override public int baseDodge() { return 14; }
    @Override public int healthPerLevel() { return 12; }
    @Override public int manaPerLevel() { return 7; }
}
