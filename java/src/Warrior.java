package game;

public final class Warrior extends Hero {
    public Warrior(String name) {
        super(name, 155, 60, 4);
        start(new Weapon("Старый меч", 20, 18, WeaponSpeed.MEDIUM, 8, HeroClass.WARRIOR),
              new Armor("Ржавая кольчуга", 20, 3, -2));
    }
    @Override public HeroClass heroClass() { return HeroClass.WARRIOR; }
    @Override public String className() { return "Воин"; }
    @Override public String abilityName() { return "Сокрушение"; }
    @Override public String abilityText() { return "верный удар x2.2 сквозь броню, оглушает"; }
    @Override public int weaponBonus(Weapon w) { return w.forClass() == HeroClass.WARRIOR ? 15 : 0; }
    @Override public int healthPerLevel() { return 14; }
    @Override public int manaPerLevel() { return 5; }
}
