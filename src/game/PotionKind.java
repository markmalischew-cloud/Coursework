package game;

public enum PotionKind {
    HEALTH("Зелье исцеления", 30, "+45% здоровья"),
    MANA("Зелье маны", 25, "+50% маны"),
    ANTIDOTE("Противоядие", 15, "снимает яд и кровотечение"),
    BOMB("Огненная склянка", 35, "взрыв и горение, не промахивается"),
    SMOKE("Дымовая шашка", 30, "верный побег (не от боссов)");

    public final String title;
    public final int price;
    public final String text;

    PotionKind(String title, int price, String text) {
        this.title = title;
        this.price = price;
        this.text = text;
    }
}
