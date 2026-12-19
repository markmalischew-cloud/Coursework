package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Inventory {
    public static final int CAPACITY = 20;
    private final List<Item> items = new ArrayList<>();

    public boolean add(Item item) {
        if (item == null || isFull()) return false;
        return items.add(item);
    }
    public Item remove(int slot) { return items.remove(slot); }
    public List<Item> items() { return Collections.unmodifiableList(items); }
    public boolean isFull() { return items.size() >= CAPACITY; }
    public int count(PotionKind kind) {
        return (int) items.stream().filter(i -> i instanceof Potion p && p.kind() == kind).count();
    }
    public boolean consume(PotionKind kind) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) instanceof Potion p && p.kind() == kind) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }
}
