package game;

public final class Armor extends Item {
    private final int defense;
    private final int dodge;

    public Armor(String name, int price, int defense, int dodge) {
        super(name, price);
        this.defense = defense;
        this.dodge = dodge;
    }
    public int defense() { return defense; }
    public int dodge() { return dodge; }
    @Override public String describe() {
        return "защита " + defense + ", уклонение " + (dodge >= 0 ? "+" : "") + dodge + "%";
    }
}
