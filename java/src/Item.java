package game;

public abstract class Item {
    private final String name;
    private final int price;

    protected Item(String name, int price) {
        this.name = name;
        this.price = price;
    }
    public String name() { return name; }
    public int price() { return price; }
    public abstract String describe();
}
