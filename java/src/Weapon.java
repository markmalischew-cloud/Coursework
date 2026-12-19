package game;

public class Weapon extends Item {
    private int damage;
    private final WeaponSpeed speed;
    private final int crit;
    private final HeroClass forClass;

    public Weapon(String name, int price, int damage, WeaponSpeed speed, int crit, HeroClass forClass) {
        super(name, price);
        this.damage = damage;
        this.speed = speed;
        this.crit = crit;
        this.forClass = forClass;
    }
    public int damage() { return damage; }
    public WeaponSpeed speed() { return speed; }
    public int crit() { return crit; }
    public HeroClass forClass() { return forClass; }
    public int manaDiscount() { return 0; }
    public int effectBonus() { return 0; }
    public void sharpen(int bonus) { damage += bonus; }

    @Override
    public String describe() {
        String kind = switch (speed) {
            case FAST -> "быстрое: 2 удара";
            case SLOW -> "тяжёлое: пробивает броню, может оглушить, хуже попадает";
            case MEDIUM -> "среднее: может ударить дважды";
        };
        String who = switch (forClass) {
            case WARRIOR -> "воина";
            case MAGE -> "мага";
            case THIEF -> "вора";
            case ANY -> "любого";
        };
        return "урон " + damage + ", крит " + crit + "%, " + kind + ", для " + who;
    }
}
