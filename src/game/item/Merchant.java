//
// ФАЙЛ Merchant.java
//
package game;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;

/** Торговец продаёт предметы героям за золото. */
public class Merchant {

    private final String name;
    private Gold cash;
    private final int markupPercent;

    // Нужен быстрый поиск товара по названию и вывод по алфавиту: TreeMap (в C++ std::map)
    private final Map<String, Item> stock = new TreeMap<>();

    // Правило цены хранится в поле: по предмету возвращает цену. Задаётся лямбдой
    private Function<Item, Gold> pricePolicy;

    public Merchant(String name, Gold cash, int markupPercent) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("имя торговца не может быть пустым");
        }
        if (cash == null || cash.compareTo(Gold.ZERO) < 0) {
            throw new IllegalArgumentException("касса торговца не может быть отрицательной");
        }
        if (markupPercent < 0) {
            throw new IllegalArgumentException("наценка не может быть отрицательной");
        }
        this.name = name;
        this.cash = cash;
        this.markupPercent = markupPercent;

        // Правило по умолчанию: базовая цена плюс наценка.
        // Лямбда захватывает параметр markupPercent: он не меняется (эффективно финальный)
        this.pricePolicy = item -> new Gold((int) GameMath.applyPercent(item.getPrice().amount(), markupPercent));

        System.out.println("[Торговец] Создан: " + name + " (наценка " + markupPercent
                + "%, касса " + cash + ")");
    }

    /** Ключ на прилавке: название предмета. Два предмета с одним названием не кладутся. */
    public void addToStock(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("товар не задан");
        }
        if (stock.putIfAbsent(item.getName(), item) != null) {
            throw new IllegalArgumentException("товар \"" + item.getName() + "\" уже на прилавке");
        }
    }

    /** Поведение объекта меняется во время работы: новое правило цены заменяет прежнее. */
    public void setPricePolicy(Function<Item, Gold> policy) {
        if (policy == null) {
            throw new IllegalArgumentException("правило цены не задано");
        }
        this.pricePolicy = policy;
        System.out.println("[Торговец] " + name + " меняет правило цены");
    }

    public Gold getSellPrice(Item item) {
        return pricePolicy.apply(item);
    }

    /** Стоимость прилавка по базовым ценам. */
    public Gold getStockValue() {
        return stock.values().stream().map(Item::getPrice).reduce(Gold.ZERO, Gold::plus);
    }

    /** Стоимость прилавка по ценам торговца. this::getSellPrice захватывает сам объект торговца. */
    public Gold getStockValueAtSellPrice() {
        return stock.values().stream().map(this::getSellPrice).reduce(Gold.ZERO, Gold::plus);
    }

    /**
     * Продаёт предмет с прилавка по названию. Бросает исключение, если товара нет,
     * золота или места в инвентаре не хватает; при этом ни герой, ни торговец не меняются.
     */
    public void sell(BaseHero hero, String itemName) {
        Item item = stock.get(itemName);
        if (item == null) {
            throw new NoSuchElementException("на прилавке нет товара \"" + itemName + "\"");
        }
        Gold price = getSellPrice(item);
        System.out.println("[Торговец] " + name + " продаёт \"" + item.getName()
                + "\" герою " + hero.getName() + " за " + price);

        if (hero.getGold().compareTo(price) < 0) {
            throw new NotEnoughGoldException(price.amount(), hero.getGold().amount());
        }

        hero.pickUpItem(item);   // может бросить исключение: тогда золото ещё не тронуто
        hero.spendGold(price);   // золота хватает: проверено выше
        cash = cash.plus(price);
        stock.remove(itemName);

        System.out.println("[Торговец] Сделка завершена, касса: " + cash);
    }

    /** Названия товаров, которые по карману покупателю с таким бюджетом. */
    public List<String> getAffordableNames(Gold budget) {
        // Лямбда использует budget (параметр, не меняется) и метод самого торговца
        return stock.entrySet().stream()
                .filter(entry -> getSellPrice(entry.getValue()).compareTo(budget) <= 0)
                .map(Map.Entry::getKey)
                .toList();
    }

    public Optional<String> findCheapest() {
        return stock.entrySet().stream()
                .min((left, right) -> getSellPrice(left.getValue()).compareTo(getSellPrice(right.getValue())))
                .map(Map.Entry::getKey);
    }

    /** Убирает с прилавка все предметы такой редкости, возвращает их число. */
    public int removeStockOfRarity(Item.Rarity rarity) {
        int before = stock.size();
        stock.values().removeIf(item -> item.getRarity() == rarity);
        return before - stock.size();
    }

    public void printStock() {
        System.out.println("--- Прилавок: " + name + " ---");
        stock.forEach((itemName, item) ->
                System.out.println(" " + itemName + ", цена " + getSellPrice(item)));
    }

    public String getName()   { return name; }
    public Gold getCash()     { return cash; }
    public int getStockSize() { return stock.size(); }
}
