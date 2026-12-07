package game;

// Реализует Comparable<Item>: сравнение по значению. equals и compareTo согласованы
public class Item implements Comparable<Item> {

    public enum Type { WEAPON, ARMOR, CONSUMABLE, TREASURE }

    public enum Rarity {
        COMMON(1), UNCOMMON(2), RARE(3), EPIC(4), LEGENDARY(5);

        private final int value;
        Rarity(int v) { this.value = v; }
        public int getValue() { return value; }
    }

    private final String name;
    private final Type type;
    private final Rarity rarity;
    private final Gold price;

    public Item(String name, Type type, Rarity rarity, Gold price) {
        // Проверки идут до присваивания: объект либо создан корректно, либо исключение
        if (name == null || name.isEmpty()
                || !name.chars().allMatch(ch -> Character.isLetter(ch) || ch == ' ')) {
            throw new IllegalArgumentException("некорректное название предмета");
        }
        if (type == null) {
            throw new IllegalArgumentException("тип предмета не задан");
        }
        if (rarity == null) {
            throw new IllegalArgumentException("редкость предмета не задана");
        }
        if (rarity.getValue() < 1 || rarity.getValue() > 5) {
            throw new IllegalArgumentException("редкость предмета должна быть от 1 до 5");
        }
        if (price == null) {
            throw new IllegalArgumentException("цена предмета не задана");
        }
        if (price.compareTo(Gold.ZERO) < 0) {
            throw new IllegalArgumentException("цена предмета не может быть отрицательной");
        }

        this.name = name;
        this.type = type;
        this.rarity = rarity;
        this.price = price;

        System.out.println("[Предмет] Создан: " + name);
    }

    public String getName()   { return name; }
    public Type   getType()   { return type; }
    public Rarity getRarity() { return rarity; }
    public Gold   getPrice()  { return price; }

    // Предметы равны, если совпали все поля (а не если это один и тот же объект)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Item other)) return false;
        return name.equals(other.name) && type == other.type
                && rarity == other.rarity && price.equals(other.price);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(name, type, rarity, price);
    }

    // Порядок: редкость, затем цена, затем название, затем тип.
    // Ноль только если совпали все поля, поэтому compareTo не противоречит equals
    @Override
    public int compareTo(Item other) {
        int result = rarity.compareTo(other.rarity);
        if (result != 0) return result;
        result = price.compareTo(other.price);
        if (result != 0) return result;
        result = name.compareTo(other.name);
        if (result != 0) return result;
        return type.compareTo(other.type);
    }

    @Override
    public String toString() {
        return name + " (" + price + ")";
    }
}
