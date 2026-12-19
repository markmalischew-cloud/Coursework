package game;

import java.util.ArrayList;
import java.util.List;

public final class Merchant extends RoomEvent {
    private final List<Item> stock = new ArrayList<>();

    private int price(Context c, Item item) { return item.price() * (100 + 10 * (c.floor - 1)) / 100; }

    @Override
    public void resolve(Context c) {
        Hero h = c.hero;
        Ui.story("Фонарь в темноте. Горбатый торговец раскладывает товар прямо на гробовой крышке.", Ui.CYAN);
        Ui.story("«Живой покупатель! Какая редкость. Берите, пока дышите.»", Ui.YELLOW);
        for (var kind : new PotionKind[] { PotionKind.HEALTH, PotionKind.HEALTH, PotionKind.MANA,
                PotionKind.ANTIDOTE, PotionKind.BOMB, PotionKind.SMOKE }) {
            stock.add(new Potion(kind));
        }
        stock.add(Loot.weapon(c.floor, h.heroClass()));
        stock.add(Loot.armor(c.floor));
        while (true) {
            Ui.say("\nУ вас " + h.gold() + " зол. Сумка: " + h.bag().items().size() + "/20", Ui.YELLOW);
            Ui.say("Оружие: " + h.weapon().name() + " (" + h.weapon().describe() + ")", Ui.DIM);
            if (h.armor() != null) Ui.say("Броня: " + h.armor().name() + " (" + h.armor().describe() + ")", Ui.DIM);
            var options = new ArrayList<Option>();
            for (int i = 0; i < stock.size(); i++) {
                Item item = stock.get(i);
                String type = "potion";
                if (item instanceof Weapon w) {
                    type = w.forClass() == h.heroClass() && w.damage() > h.weapon().damage() ? "weapon+" : "weapon";
                } else if (item instanceof Armor a) {
                    type = h.armor() == null || a.defense() > h.armor().defense() ? "armor+" : "armor";
                } else if (item instanceof Potion p) {
                    type = p.kind().name().toLowerCase();
                }
                options.add(new Option(item.name() + " — " + price(c, item) + " зол. (" + item.describe() + ")",
                        "buy:" + i + ":" + type, h.gold() >= price(c, item) && !h.bag().isFull()));
            }
            options.add(new Option("Продать свои вещи", "sell"));
            options.add(new Option("Уйти", "leave"));
            String pick = c.ask("shop", options);
            if (pick.equals("leave")) break;
            if (pick.equals("sell")) sell(c);
            else buy(c, Integer.parseInt(pick.split(":")[1]));
        }
        Ui.story("«Возвращайтесь. Если сможете.»", Ui.YELLOW);
    }

    private void buy(Context c, int slot) {
        Item item = stock.get(slot);
        int cost = price(c, item);
        if (c.hero.gold() < cost || !c.hero.bag().add(item)) return;
        c.hero.spend(cost);
        stock.remove(slot);
        Ui.say("Куплено: " + item.name(), Ui.GREEN);
        if (!(item instanceof Potion) && c.ask("equipnow", List.of(new Option("Экипировать сразу", "yes"),
                new Option("Пока в сумку", "no"))).equals("yes")) {
            c.hero.equip(item);
        }
    }

    private void sell(Context c) {
        while (true) {
            var items = c.hero.bag().items();
            var options = new ArrayList<Option>();
            for (int i = 0; i < items.size(); i++) {
                boolean worn = c.hero.isEquipped(items.get(i));
                options.add(new Option(items.get(i).name() + " — " + items.get(i).price() / 2 + " зол."
                        + (worn ? " (надето)" : ""), String.valueOf(i), !worn));
            }
            options.add(new Option("Назад", "back"));
            String pick = c.ask("sell", options);
            if (pick.equals("back")) return;
            Item sold = c.hero.bag().remove(Integer.parseInt(pick));
            c.hero.earn(sold.price() / 2);
            Ui.say("Продано: " + sold.name(), Ui.YELLOW);
        }
    }
}
