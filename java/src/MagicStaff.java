package game;

public final class MagicStaff extends Weapon {
    private final int discount;
    private final int effectBonus;

    public MagicStaff(String name, int price, int damage, int discount, int effectBonus) {
        super(name, price, damage, WeaponSpeed.MEDIUM, 5, HeroClass.MAGE);
        this.discount = discount;
        this.effectBonus = effectBonus;
    }
    @Override public int manaDiscount() { return discount; }
    @Override public int effectBonus() { return effectBonus; }
    @Override public String describe() {
        return "урон " + damage() + ", мана -" + discount + "%, шанс эффекта +" + effectBonus + "%, для мага";
    }
}
