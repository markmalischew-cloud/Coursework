//
// ФАЙЛ ChestEvent.java
//
package game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Сундук: герой забирает лучшую добычу; чем выше удача, тем больше предметов. */
public final class ChestEvent extends RoomEvent {

    private final List<Item> loot;

    public ChestEvent(List<Item> loot) {
        if (loot == null) {
            throw new IllegalArgumentException("добыча не задана");
        }
        this.loot = new ArrayList<>(loot); // своя копия: сундук сортирует добычу
    }

    @Override public String getKind() { return "сундук"; }

    @Override public String describe() { return "сундук (предметов: " + loot.size() + ")"; }

    @Override public int getDanger() { return 0; }

    @Override
    protected void doResolve(BaseHero hero) {
        // Сначала самое ценное
        loot.sort(Comparator.comparing(Item::getPrice, Comparator.reverseOrder()));

        int count = Math.min(loot.size(), 1 + hero.getLuck() / 10);
        System.out.println("[Сундук] удача " + hero.getLuck() + ": герой заберёт предметов: " + count);

        // Лямбда использует hero: параметр метода, он не меняется
        loot.stream().limit(count).forEach(item -> {
            try {
                hero.pickUpItem(item);
            } catch (RuntimeException error) {
                System.out.println("[Сундук] не удалось взять \"" + item.getName() + "\": " + error.getMessage());
            }
        });
    }
}
