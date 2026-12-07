package game;

import java.util.ArrayList;
import java.util.List;

// Заготовка торговца: продаёт предметы героям за золото
public class Merchant {

    private final String name;
    private Gold cash;
    private final int markupPercent;
    private final List<Item> stock = new ArrayList<>();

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
        System.out.println("[Торговец] Создан: " + name + " (наценка " + markupPercent
                + "%, касса " + cash + ")");
    }

    public void addToStock(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("товар не задан");
        }
        stock.add(item);
    }

    // Цена для героя: базовая цена предмета плюс наценка торговца
    public Gold getSellPrice(Item item) {
        // Обобщённый метод считает наценку по числу золотых
        return new Gold((int) GameMath.applyPercent(item.getPrice().amount(), markupPercent));
    }

    // Общая стоимость товара на прилавке по базовым ценам
    public Gold getStockValue() {
        Gold total = Gold.ZERO;
        for (Item item : stock) {
            total = total.plus(item.getPrice());
        }
        return total;
    }

    // Продаёт предмет из слота прилавка.
    // Бросает исключение, если золота или места в инвентаре не хватает;
    // при этом ни герой, ни торговец не меняются
    public void sell(BaseHero hero, int stockIndex) {
        if (stockIndex < 0 || stockIndex >= stock.size()) {
            throw new IndexOutOfBoundsException("на прилавке нет товара в слоте " + stockIndex);
        }

        Item item = stock.get(stockIndex);
        Gold price = getSellPrice(item);

        System.out.println("[Торговец] " + name + " продаёт \"" + item.getName()
                + "\" герою " + hero.getName() + " за " + price);

        // Все проверки идут до изменений: гарантия "всё или ничего"
        if (hero.getGold().compareTo(price) < 0) {
            throw new NotEnoughGoldException(price.amount(), hero.getGold().amount());
        }

        hero.pickUpItem(item);   // может бросить исключение: тогда золото ещё не тронуто
        hero.spendGold(price);   // золота хватает: проверено выше
        cash = cash.plus(price);

        stock.remove(stockIndex);
        System.out.println("[Торговец] Сделка завершена, касса: " + cash);
    }

    public void printStock() {
        System.out.println("--- Прилавок: " + name + " ---");
        for (int i = 0; i < stock.size(); ++i) {
            System.out.println(" Слот " + i + ": " + stock.get(i).getName()
                    + ", цена " + getSellPrice(stock.get(i)));
        }
    }

    public String getName()    { return name; }
    public Gold getCash()      { return cash; }
    public int getStockSize()  { return stock.size(); }
}
