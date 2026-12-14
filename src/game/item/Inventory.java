//
// ФАЙЛ Inventory.java
//
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.IntStream;

public class Inventory {

    public static final int CAPACITY = 20;

    // Порядок важен (номер слота), доступ по номеру и добавление в конец быстрые: ArrayList
    private final List<Item> items = new ArrayList<>();

    public Inventory() {
        System.out.println("[Инвентарь] Создан");
    }

    /** Бросает исключение, если предмет добавить нельзя; инвентарь при этом не меняется. */
    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("предмет не задан");
        }
        // Сравнение по ссылке: у Item есть equals по значению, а повтором считается тот же самый объект
        if (items.stream().anyMatch(existing -> existing == item)) {
            throw new IllegalArgumentException("этот предмет уже лежит в инвентаре");
        }
        if (items.size() >= CAPACITY) {
            throw new InventoryFullException(CAPACITY);
        }
        items.add(item);
    }

    public Item removeItem(int index) {
        if (index < 0 || index >= items.size()) {
            throw new IndexOutOfBoundsException("неверный индекс слота: " + index);
        }
        return items.remove(index);
    }

    public Item getItem(int index) {
        if (index < 0 || index >= items.size()) {
            throw new IndexOutOfBoundsException("в слоте " + index + " нет предмета");
        }
        return items.get(index);
    }

    // Перегрузка: три версии одного действия, версию выбирает компилятор по типу аргумента.
    // Каждая возвращает слот первого подходящего предмета
    public Optional<Integer> findItem(String part) {
        return findSlot(item -> item.getName().contains(part));
    }

    public Optional<Integer> findItem(Item.Rarity rarity) {
        return findSlot(item -> item.getRarity() == rarity);
    }

    public Optional<Integer> findItem(Item.Type type) {
        return findSlot(item -> item.getType() == type);
    }

    private Optional<Integer> findSlot(Predicate<Item> condition) {
        return IntStream.range(0, items.size())
                .filter(slot -> condition.test(items.get(slot)))
                .boxed()
                .findFirst();
    }

    public Gold getTotalValue() {
        return items.stream().map(Item::getPrice).reduce(Gold.ZERO, Gold::plus);
    }

    public void printItems() {
        System.out.println("--- Инвентарь (" + items.size() + "/" + CAPACITY + ") ---");
        for (int slot = 0; slot < items.size(); ++slot) { // номер слота нужен в выводе
            System.out.println(" Слот " + slot + ": " + items.get(slot).getName()
                    + ", цена " + items.get(slot).getPrice());
        }
    }

    public int size() { return items.size(); }

    // ---- Лабораторная 7 ----

    /**
     * Окно на предметы только для чтения: без копирования, менять состав через него нельзя.
     * Это ближайший аналог std::span; вырезать часть можно через subList().
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** Самый дорогой и самый дешёвый предмет; пустой Optional, если инвентарь пуст. */
    public Optional<Item> getMostValuable() {
        return items.stream().max(Comparator.comparing(Item::getPrice));
    }

    public Optional<Item> getCheapest() {
        return items.stream().min(Comparator.comparing(Item::getPrice));
    }

    /** Порядок: от дорогих к дешёвым, при равной цене по названию. */
    public void sortByPrice() {
        items.sort(Comparator.comparing(Item::getPrice, Comparator.reverseOrder())
                .thenComparing(Item::getName));
    }

    public List<Item> getAll() {
        return new ArrayList<>(items); // копия списка; сами предметы общие
    }

    public List<Item> getItemsOfType(Item.Type type) {
        return items.stream().filter(item -> item.getType() == type).toList();
    }

    public List<String> getNames() {
        return items.stream().map(Item::getName).toList();
    }

    public boolean hasItemOfType(Item.Type type) {
        return items.stream().anyMatch(item -> item.getType() == type);
    }

    public int countAtLeast(Item.Rarity minimum) {
        return (int) items.stream().filter(item -> item.getRarity().compareTo(minimum) >= 0).count();
    }

    /** Возвращает, сколько предметов убрано. */
    public int removeCheaperThan(Gold limit) {
        int before = items.size();
        items.removeIf(item -> item.getPrice().compareTo(limit) < 0);
        return before - items.size();
    }

    /** Убирает именно этот объект (по ссылке), а не любой равный ему по значению. */
    public int discard(Item target) {
        int before = items.size();
        items.removeIf(item -> item == target);
        return before - items.size();
    }
}
