package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        demoOverloading();
        demoOperators();
        demoMerchant();
        demoOutput();
        demoGenericMethod();
        demoGenericClass();

        System.out.println("\n=== Программа успешно завершена ===");
    }

    private static void printSearchResult(String what, Optional<Integer> slot) {
        System.out.println("  " + what + ": "
                + (slot.isPresent() ? "слот " + slot.get() : "не найден"));
    }

    private static void demoOverloading() {
        System.out.println("\n=== 1. ПЕРЕГРУЗКА: findItem ===\n");

        Warrior conan = new Warrior("Конан", 100);
        conan.pickUpItem(new Item("Стальной меч", Item.Type.WEAPON, Item.Rarity.RARE, new Gold(80)));
        conan.pickUpItem(new Item("Дубовый щит", Item.Type.ARMOR, Item.Rarity.COMMON, new Gold(30)));
        conan.pickUpItem(new Item("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, new Gold(15)));
        conan.pickUpItem(new Item("Древняя корона", Item.Type.TREASURE, Item.Rarity.LEGENDARY, new Gold(500)));

        System.out.println("\n-- одно имя findItem, версию выбирает компилятор по типу аргумента:");
        printSearchResult("findItem(\"щит\")           [String]     ", conan.findItem("щит"));
        printSearchResult("findItem(LEGENDARY)       [Item.Rarity]", conan.findItem(Item.Rarity.LEGENDARY));
        printSearchResult("findItem(CONSUMABLE)      [Item.Type]  ", conan.findItem(Item.Type.CONSUMABLE));

        System.out.println("\n-- ничего не найдено:");
        printSearchResult("findItem(\"копьё\")         [String]     ", conan.findItem("копьё"));
        printSearchResult("findItem(EPIC)            [Item.Rarity]", conan.findItem(Item.Rarity.EPIC));

        System.out.println("\nобщая цена предметов в инвентаре: " + conan.getInventoryValue());

        System.out.println("\n-- конец функции");
    }

    private static void demoOperators() {
        System.out.println("\n=== 2. ВМЕСТО ПЕРЕГРУЗКИ ОПЕРАТОРОВ: методы Gold, equals, compareTo ===\n");

        Gold wage = new Gold(15);

        // В C++: wage * 4 + Gold{5}. В Java операторов нет, вызываем методы
        Gold total = wage.times(4).plus(new Gold(5));
        System.out.println("wage.times(4).plus(5 зол.) = " + total);

        total = total.plus(new Gold(10));   // вместо total += 10
        System.out.println("total = total.plus(10)     = " + total);

        total = total.times(2);             // вместо total *= 2
        System.out.println("total = total.times(2)     = " + total);

        total = total.minus(new Gold(50));  // вместо total -= 50
        System.out.println("total = total.minus(50)    = " + total);

        System.out.println("\n-- сравнение золота:");
        System.out.println("new Gold(10).equals(new Gold(10)):    " + new Gold(10).equals(new Gold(10)));
        System.out.println("new Gold(10) == new Gold(10):         " + (new Gold(10) == new Gold(10))
                + "   (== сравнивает ссылки)");
        System.out.println("new Gold(10).compareTo(new Gold(20)): " + new Gold(10).compareTo(new Gold(20))
                + "   (отрицательное: меньше)");

        System.out.println("\n-- сравнение предметов (по значению, а не по адресу):");
        Item swordA = new Item("Стальной меч", Item.Type.WEAPON, Item.Rarity.RARE, new Gold(80));
        Item swordB = new Item("Стальной меч", Item.Type.WEAPON, Item.Rarity.RARE, new Gold(80));
        Item shield = new Item("Дубовый щит", Item.Type.ARMOR, Item.Rarity.COMMON, new Gold(30));

        System.out.println("swordA.equals(swordB):        " + swordA.equals(swordB)
                + "   (разные объекты, но все поля равны)");
        System.out.println("swordA == swordB:             " + (swordA == swordB) + "   (ссылки разные)");
        System.out.println("swordA.equals(shield):        " + swordA.equals(shield));
        System.out.println("shield.compareTo(swordA) < 0: " + (shield.compareTo(swordA) < 0)
                + "   (меньше редкость)");
        System.out.println("swordA.compareTo(swordB):     " + swordA.compareTo(swordB)
                + "   (0: согласовано с equals)");

        System.out.println("\n-- конец функции");
    }

    private static void demoMerchant() {
        System.out.println("\n=== 3. ПОКУПКА У ТОРГОВЦА: золото вычитается методом minus ===\n");

        Warrior conan = new Warrior("Конан", 100);
        Merchant boris = new Merchant("Борис", new Gold(200), 25);

        boris.addToStock(new Item("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, new Gold(40)));
        boris.addToStock(new Item("Эльфийский лук", Item.Type.WEAPON, Item.Rarity.EPIC, new Gold(300)));

        System.out.println();
        boris.printStock();
        System.out.println("стоимость товара по базовым ценам: " + boris.getStockValue());
        System.out.println("золото героя: " + conan.getGold());

        System.out.println("\n-- покупка по карману:");
        boris.sell(conan, 0);   // 40 + 25% = 50 зол.
        System.out.println("золото героя: " + conan.getGold() + ", касса торговца: " + boris.getCash());

        System.out.println("\n-- покупка не по карману:");
        try {
            boris.sell(conan, 0);   // лук: 300 + 25% = 375 зол.
        } catch (NotEnoughGoldException e) {
            System.out.println("Покупка не удалась: " + e.getMessage());
        }
        System.out.println("золото героя: " + conan.getGold() + " (не изменилось), на прилавке: "
                + boris.getStockSize());

        System.out.println("\n-- конец функции");
    }

    private static void demoOutput() {
        System.out.println("\n=== 4. ВЫВОД И ДОСТУП В ПРЕДЕЛАХ ПАКЕТА (вместо friend) ===\n");

        System.out.println("-- Gold: toString() вместо operator<<:");
        System.out.println("  " + new Gold(250));

        System.out.println("\n-- Monster: toString() делегирует MonsterReport, а тот читает поля без геттеров:");
        Monster goblin = new Monster("Гоблин", 100, 12, new AggressiveTactic());
        Warrior conan = new Warrior("Конан", 100);
        Combat.attack(conan, goblin);
        System.out.println("  " + goblin);

        // Main лежит в том же пакете, поэтому тоже видит поля без модификатора.
        // В C++ friend такого не позволил бы: другом назначена одна функция.
        // Класс из другого пакета эту строку не скомпилировал бы
        System.out.println("  прямой доступ к полю из Main: goblin.health = " + goblin.health
                + "   (то есть доступ получил весь пакет)");

        System.out.println("\n-- иерархия героев: toString() виртуальный, печатается настоящий тип:");
        List<BaseHero> heroes = List.of(
                new Warrior("Рагнар", 50),
                new Mage("Мерлин", 40),
                new Thief("Алиса", 20));

        for (BaseHero hero : heroes) {
            System.out.println("  " + hero);   // ссылка типа BaseHero
        }

        System.out.println("\n-- конец функции");
    }

    private static void demoGenericMethod() {
        System.out.println("\n=== 5. ОБОБЩЁННЫЙ МЕТОД applyPercent<T extends Number> ===\n");

        double physical = GameMath.applyPercent(20, 15);      // T = Integer (int упакован)
        double critical = GameMath.applyPercent(12.5, 20);    // T = Double
        double bounty   = GameMath.applyPercent(1000L, 50);   // T = Long

        System.out.println("applyPercent(20, 15)     = " + physical);
        System.out.println("applyPercent(12.5, 20)   = " + critical);
        System.out.println("applyPercent(1000L, 50)  = " + bounty);

        // Недопустимые типы не проходят ограничение T extends Number и не компилируются:
        // GameMath.applyPercent("20", 15);
        // GameMath.applyPercent(new Gold(100), 15);

        System.out.println("\n-- тот же метод внутри заклинания мага (бонус +20%):");
        Mage merlin = new Mage("Мерлин", 40);
        int damage = merlin.castSpell(SpellElement.FIRE);   // 40 -> 48
        System.out.println("урон заклинания: " + damage);

        System.out.println("\n-- конец функции");
    }

    private static void demoGenericClass() {
        System.out.println("\n=== 6. ОБОБЩЁННЫЙ КЛАСС Squad<T extends Combatant> ===\n");

        System.out.println("-- Squad<BaseHero>: отряд героев разных классов");
        Squad<BaseHero> party = new Squad<>("Отряд героев");
        party.add(new Warrior("Конан", 0));
        party.add(new Mage("Мерлин", 0));

        System.out.println("\n-- Squad<Warrior>: стража, только воины");
        Squad<Warrior> guards = new Squad<>("Стража");
        guards.add(new Warrior("Рагнар", 0));
        guards.add(new Warrior("Борг", 0));

        System.out.println("\n-- Squad<Monster>: стая монстров");
        Squad<Monster> pack = new Squad<>("Стая гоблинов");
        pack.add(new Monster("Гоблин-1", 100, 10, new AggressiveTactic()));
        pack.add(new Monster("Гоблин-2", 100, 10, new CowardlyTactic(40)));

        System.out.println("\n-- обобщённый метод takeAll<U>: герои принимают стражу (U = Warrior)");
        party.takeAll(guards);
        System.out.println(party.getName() + ": " + party.size() + " чел., в страже осталось: "
                + guards.size());

        System.out.println("\n-- обычные методы");
        System.out.println(party.getName() + ": живых " + party.countAlive()
                + ", суммарный урон за ход " + party.getTotalAttackDamage());
        System.out.println(pack.getName() + ": живых " + pack.countAlive()
                + ", суммарный урон за ход " + pack.getTotalAttackDamage());

        System.out.println("\n-- attackAll: отряд героев атакует первого гоблина (через Combatant)");
        party.attackAll(pack.get(0));   // pack.get(0) это Monster, а не Combatant

        System.out.println("\n-- countIf: монстры со здоровьем ниже 50%");
        int wounded = pack.countIf(monster -> monster.getHealthPercent() < 50);
        System.out.println("ранено: " + wounded + ", отряд разгромлен: " + pack.isDefeated());

        System.out.println("\n-- forEach: описания героев");
        party.forEach(hero -> System.out.println("  " + hero));

        // Типы, которые не проходят ограничение, не компилируются:
        // Squad<Item> items = new Squad<>("Предметы");   // Item не реализует Combatant
        // pack.takeAll(guards);                           // Warrior не наследник Monster

        System.out.println("\n-- конец функции");
    }
}
