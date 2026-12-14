//
// ФАЙЛ Main.java
//
// Лабораторная работа 7: коллекции, Stream API и лямбда-выражения
//
package game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class Main {

    public static void main(String[] args) {
        demoContainers();
        demoAlgorithms();
        demoVariantAndDungeon();
        demoLambdas();

        System.out.println("\nКонец программы");
    }

    // ------------------------------------------------------------------------------------

    private static void section(String title) {
        System.out.println("\n=== " + title + " ===\n");
    }

    private static Item makeItem(String name, Item.Type type, Item.Rarity rarity, int price) {
        return new Item(name, type, rarity, new Gold(price));
    }

    /**
     * Принимает «окно» на предметы: инвентарь, список, часть списка (subList). Ничего не копирует.
     * В C++ это std::span.
     */
    private static Gold totalPrice(List<Item> items) {
        return items.stream().map(Item::getPrice).reduce(Gold.ZERO, Gold::plus);
    }

    private static int sum(List<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Печатает любую коллекцию. В C++ для этого обобщённая лямбда с auto; обобщённых лямбд
     * в Java нет, поэтому обычный обобщённый метод: один и тот же код для любого типа T.
     */
    private static <T> void printAll(String title, Iterable<T> items, Function<? super T, ?> project) {
        String line = StreamSupport.stream(items.spliterator(), false)
                .map(element -> String.valueOf(project.apply(element)))
                .collect(Collectors.joining("; "));
        System.out.println("  " + title + ": " + line);
    }

    private static <T> void printAll(String title, Iterable<T> items) {
        printAll(title, items, element -> element);
    }

    // ------------------------------------------------------------------------------------

    private static void demoContainers() {
        section("1. КОНТЕЙНЕРЫ (КОЛЛЕКЦИИ)");

        System.out.println("-- массив int[]: таблица уровней (размер известен заранее, не меняется)");
        printAll("опыт для уровней 1..10", Levels.table());
        System.out.println("  опыта 260 -> уровень " + Levels.levelForExperience(260));

        System.out.println("\n-- ArrayList<BaseHero>: отряд (объекты базового и производных классов)");
        Squad<BaseHero> party = new Squad<>("Авантюристы");
        party.add(new Warrior("Конан", 200));
        party.add(new Mage("Мерлин", 150));
        party.add(new Thief("Алиса", 80));
        System.out.println("  в отряде: " + party.size());
        // Коллекция хранит ссылки на базовый тип; describe() вызывается у настоящего типа
        party.getMembers().forEach(hero -> System.out.println("  " + hero));

        System.out.println("\n-- ArrayList<Item>: инвентарь героя (порядок = номера слотов)");
        BaseHero conan = party.get(0);
        conan.pickUpItem(makeItem("Стальной меч", Item.Type.WEAPON, Item.Rarity.RARE, 80));
        conan.pickUpItem(makeItem("Дубовый щит", Item.Type.ARMOR, Item.Rarity.COMMON, 30));
        conan.pickUpItem(makeItem("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, 15));
        conan.pickUpItem(makeItem("Древняя корона", Item.Type.TREASURE, Item.Rarity.LEGENDARY, 500));
        conan.pickUpItem(makeItem("Кинжал", Item.Type.WEAPON, Item.Rarity.COMMON, 20));
        printAll("названия", conan.getInventory().getNames());

        System.out.println("\n-- List.subList: одна функция для разных списков, без копирования");
        Inventory inventory = conan.getInventory();
        List<Integer> bonuses = new ArrayList<>(List.of(5, 10, 20));
        System.out.println("  стоимость инвентаря целиком: " + totalPrice(inventory.getItems()));
        System.out.println("  стоимость первых двух слотов: " + totalPrice(inventory.getItems().subList(0, 2)));
        System.out.println("  сумма таблицы опыта (массив): " + sum(Levels.table()));
        System.out.println("  сумма бонусов (ArrayList): " + sum(bonuses));
        System.out.println("  сумма первых четырёх порогов (часть списка): " + sum(Levels.table().subList(0, 4)));

        System.out.println("\n-- LinkedList: статус-эффекты (накладываются и снимаются в любом порядке)");
        Monster goblin = new Monster("Гоблин", 80, 10, new CowardlyTactic(30));
        goblin.applyEffect(StatusEffect.fromSpell(SpellElement.FIRE));
        goblin.applyEffect(StatusEffect.fromSpell(SpellElement.WATER));
        goblin.applyEffect(StatusEffect.fromSpell(SpellElement.FIRE)); // повтор: не складывается
        goblin.applyEffect(StatusEffect.fromSpell(SpellElement.AIR));
        Function<StatusEffect, String> describeEffect =
                effect -> effect.getName() + " (ходов " + effect.getTurnsLeft() + ")";
        printAll("эффекты на гоблине", goblin.getEffects().getAll(), describeEffect);
        System.out.println("  урон в ход суммарно: " + goblin.getEffects().getDamagePerTurn());
        goblin.tickEffects();
        System.out.println("  снимаем промокание из середины списка: "
                + (goblin.removeEffect(SpellElement.WATER) ? "снято" : "не было"));
        printAll("эффекты после хода", goblin.getEffects().getAll(), describeEffect);

        System.out.println("\n-- TreeMap: прилавок торговца, ключ - название товара (вывод по алфавиту)");
        Merchant boris = new Merchant("Борис", new Gold(200), 25);
        boris.addToStock(makeItem("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, 40));
        boris.addToStock(makeItem("Эльфийский лук", Item.Type.WEAPON, Item.Rarity.EPIC, 300));
        boris.addToStock(makeItem("Амулет удачи", Item.Type.TREASURE, Item.Rarity.RARE, 120));
        boris.addToStock(makeItem("Кожаная броня", Item.Type.ARMOR, Item.Rarity.COMMON, 60));
        boris.printStock();
        try {
            boris.addToStock(makeItem("Эльфийский лук", Item.Type.WEAPON, Item.Rarity.RARE, 1));
        } catch (IllegalArgumentException error) {
            System.out.println("  повторный ключ отклонён: " + error.getMessage());
        }
    }

    private static void demoAlgorithms() {
        section("2. АЛГОРИТМЫ (КОЛЛЕКЦИИ И STREAM API)");

        Squad<BaseHero> party = new Squad<>("Авантюристы");
        party.add(new Warrior("Конан", 200));
        party.add(new Mage("Мерлин", 150));
        party.add(new Thief("Алиса", 80));
        // Ссылки на САМИХ героев остаются верными после сортировки отряда:
        // сортировка переставляет ссылки внутри списка, а объекты не меняются
        BaseHero conan = party.get(0);
        BaseHero merlin = party.get(1);
        BaseHero alice = party.get(2);
        conan.pickUpItem(makeItem("Стальной меч", Item.Type.WEAPON, Item.Rarity.RARE, 80));
        conan.pickUpItem(makeItem("Дубовый щит", Item.Type.ARMOR, Item.Rarity.COMMON, 30));
        conan.pickUpItem(makeItem("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, 15));
        conan.pickUpItem(makeItem("Древняя корона", Item.Type.TREASURE, Item.Rarity.LEGENDARY, 500));
        conan.pickUpItem(makeItem("Кинжал", Item.Type.WEAPON, Item.Rarity.COMMON, 20));
        Inventory inventory = conan.getInventory();

        Dungeon dungeon = new Dungeon("Подземелье Теней");
        dungeon.addEvent(new MonsterEvent(new Monster("Огр", 120, 25, new AggressiveTactic()), 200));
        dungeon.addEvent(new TrapEvent(new TrapEffect.LoseHealth(30), 12));
        dungeon.addEvent(new RestEvent(50));
        dungeon.addEvent(new ChestEvent(List.of(
                makeItem("Рубиновое кольцо", Item.Type.TREASURE, Item.Rarity.EPIC, 300))));
        dungeon.addEvent(new TrapEvent(new TrapEffect.LoseGold(new Gold(40)), 8));

        Merchant boris = new Merchant("Борис", new Gold(200), 25);
        boris.addToStock(makeItem("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, 40));
        boris.addToStock(makeItem("Эльфийский лук", Item.Type.WEAPON, Item.Rarity.EPIC, 300));
        boris.addToStock(makeItem("Амулет удачи", Item.Type.TREASURE, Item.Rarity.RARE, 120));
        boris.addToStock(makeItem("Кожаная броня", Item.Type.ARMOR, Item.Rarity.COMMON, 60));

        System.out.println("-- Collections.min/max, stream().min/max");
        System.out.println("  самый дорогой предмет: " + inventory.getMostValuable().get().getName());
        System.out.println("  самый дешёвый предмет: " + inventory.getCheapest().get().getName());
        BaseHero strongest = party.strongest().get();
        System.out.println("  самый сильный в отряде: " + strongest.getName()
                + " (урон " + strongest.getAttackDamage() + ")");
        System.out.println("  самое опасное событие: " + dungeon.findMostDangerous().get().describe());
        System.out.println("  самый дешёвый товар торговца: " + boris.findCheapest().get());

        System.out.println("\n-- indexOf, contains, stream().filter(...).findFirst()");
        List<String> names = inventory.getNames();
        int shield = names.indexOf("Дубовый щит");
        System.out.println("  indexOf по значению: \"Дубовый щит\" "
                + (shield < 0 ? "не найден" : "в позиции " + shield));
        System.out.println("  contains: есть ли \"Кинжал\": " + names.contains("Кинжал"));
        Optional<Integer> slot = inventory.findItem("корон");
        System.out.println("  filter + findFirst (findItem по части названия \"корон\"): слот "
                + slot.orElse(0));
        System.out.println("  первая ловушка: " + dungeon.findFirst("ловушка").get().describe());

        System.out.println("\n-- new ArrayList<>(...), stream().filter(...).toList()");
        List<Item> all = inventory.getAll();
        System.out.println("  копия списка на " + all.size() + " предметов; новый список: "
                + (all != inventory.getItems()) + ", но предметы те же: "
                + (all.get(0) == inventory.getItems().get(0)));
        printAll("фильтр (только оружие)", inventory.getItemsOfType(Item.Type.WEAPON), Item::getName);

        System.out.println("\n-- list.sort(Comparator)");
        inventory.sortByPrice();
        printAll("инвентарь от дорогих к дешёвым", inventory.getItems(), Item::getName);
        dungeon.sortByDanger();
        printAll("подземелье от безопасных к опасным", dungeon.getEvents(), RoomEvent::describe);
        party.sortByDamage();
        printAll("отряд по урону", party.getMembers(),
                hero -> hero.getName() + " " + hero.getAttackDamage());

        System.out.println("\n-- stream().anyMatch");
        System.out.println("  есть ли в инвентаре сокровища: " + inventory.hasItemOfType(Item.Type.TREASURE));
        System.out.println("  есть ли броня у Мерлина: " + merlin.getInventory().hasItemOfType(Item.Type.ARMOR));
        System.out.println("  есть ли в подземелье ловушка: " + dungeon.hasKind("ловушка"));

        System.out.println("\n-- stream().filter и stream().map (ленивые: считаются при toList())");
        // Дорогие предметы -> их названия. Пока нет завершающей операции toList(), ничего не вычисляется
        List<String> expensiveNames = inventory.getItems().stream()
                .filter(item -> item.getPrice().compareTo(new Gold(50)) >= 0)
                .map(Item::getName)
                .toList();
        printAll("предметы от 50 золота", expensiveNames);
        alice.takeDamage(1000); // Алиса погибает
        printAll("живые в отряде (filter + map внутри Squad)", party.getAliveNames());
        printAll("товары Бориса дешевле 100 (filter + map)", boris.getAffordableNames(new Gold(100)));
        printAll("неразрешённые события (filter + map)", dungeon.describePending());

        System.out.println("\n-- stream().map (преобразование в новый список)");
        List<TrapEffect> effects = List.of(new TrapEffect.LoseHealth(30), new TrapEffect.LoseMana(15),
                new TrapEffect.LoseGold(new Gold(50)), new TrapEffect.LoseItem());
        List<Integer> severities = effects.stream().map(TrapEffects::severity).toList();
        printAll("тяжесть потерь", severities);

        System.out.println("\n-- remove, removeIf");
        System.out.println("  инвентарь до: " + inventory.size() + " предметов");
        Optional<Integer> dagger = inventory.findItem("Кинжал");
        if (dagger.isPresent()) {
            // Берём предмет в переменную: discard убирает именно этот объект
            Item target = inventory.getItem(dagger.get());
            System.out.println("  remove по ссылке: убрано предметов \"" + target.getName() + "\": "
                    + inventory.discard(target));
        }
        System.out.println("  removeIf: убрано дешевле 25 золота: " + inventory.removeCheaperThan(new Gold(25)));
        System.out.println("  инвентарь после: " + inventory.size() + " предметов");

        // Разрешаем два события: они помечаются разрешёнными, потом removeIf их убирает
        dungeon.findFirst("отдых").get().resolve(conan);
        dungeon.findFirst("сундук").get().resolve(conan);
        System.out.println("  removeIf по событиям: убрано разрешённых: " + dungeon.removeResolved()
                + ", осталось " + dungeon.size());
        int dead = party.removeDead();
        System.out.println("  removeIf в отряде: убрано погибших: " + dead + ", осталось " + party.size());
    }

    private static void demoVariantAndDungeon() {
        section("3. sealed interface + record + switch: ЛОВУШКИ И ПОДЗЕМЕЛЬЕ");

        List<TrapEffect> effects = List.of(new TrapEffect.LoseHealth(25), new TrapEffect.LoseMana(10),
                new TrapEffect.LoseGold(new Gold(30)), new TrapEffect.LoseItem());

        Warrior conan = new Warrior("Конан", 100);
        conan.pickUpItem(makeItem("Дубовый щит", Item.Type.ARMOR, Item.Rarity.COMMON, 30));
        conan.pickUpItem(makeItem("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, 15));

        System.out.println("-- каждый вид потери обрабатывается своей веткой switch");
        effects.forEach(effect -> {
            System.out.println("\n  " + TrapEffects.describe(effect) + " (тяжесть " + TrapEffects.severity(effect) + ")");
            TrapEffects.apply(conan, effect);
        });

        System.out.println("\n-- подземелье: события разных видов в одном List<RoomEvent>");
        Dungeon dungeon = new Dungeon("Подземелье Теней");
        dungeon.addEvent(new TrapEvent(new TrapEffect.LoseHealth(20), 10));
        dungeon.addEvent(new ChestEvent(List.of(
                makeItem("Серебряный меч", Item.Type.WEAPON, Item.Rarity.RARE, 90),
                makeItem("Рубиновое кольцо", Item.Type.TREASURE, Item.Rarity.EPIC, 300))));
        dungeon.addEvent(new MonsterEvent(new Monster("Гоблин", 60, 12, new AggressiveTactic()), 120));
        dungeon.addEvent(new RestEvent(50));
        dungeon.addEvent(new MonsterEvent(new Monster("Огр", 100, 20, new AggressiveTactic()), 200));

        printAll("события", dungeon.getEvents(), RoomEvent::describe);
        dungeon.runAll(conan);

        System.out.println("\n  итог: здоровье " + conan.getHealth() + "/" + conan.getMaxHealth()
                + ", опыт " + conan.getExperience() + ", уровень " + conan.getLevel()
                + ", неразрешённых событий: " + dungeon.countPending());
    }

    private static void demoLambdas() {
        section("4. ЛЯМБДА-ВЫРАЖЕНИЯ");

        Warrior conan = new Warrior("Конан", 300);
        conan.pickUpItem(makeItem("Стальной меч", Item.Type.WEAPON, Item.Rarity.RARE, 80));
        conan.pickUpItem(makeItem("Дубовый щит", Item.Type.ARMOR, Item.Rarity.COMMON, 30));
        conan.pickUpItem(makeItem("Древняя корона", Item.Type.TREASURE, Item.Rarity.LEGENDARY, 500));
        List<Item> items = conan.getInventory().getItems();

        System.out.println("-- захват переменных в Java");
        int priceLimit = 50;
        Predicate<Item> byValue = item -> item.getPrice().compareTo(new Gold(priceLimit)) > 0;
        // priceLimit = 100;
        // ^ если раскомментировать, javac отказывается собирать:
        //   error: local variables referenced from a lambda expression must be final or effectively final
        // Лямбда захватывает ЗНАЧЕНИЕ переменной, поэтому менять её после этого запрещено
        System.out.println("  по значению (priceLimit = 50, менять нельзя): дороже 50 золота предметов "
                + items.stream().filter(byValue).count());

        // Чтобы лямбда видела изменения, нужен изменяемый «ящик»: сама ссылка не меняется,
        // а число внутри меняется. Это обходной путь, аналог захвата по ссылке [&] из C++
        AtomicInteger sharedLimit = new AtomicInteger(50);
        Predicate<Item> byBox = item -> item.getPrice().amount() > sharedLimit.get();
        sharedLimit.set(100);
        System.out.println("  через AtomicInteger (поставили 100 после создания лямбды): дороже "
                + sharedLimit.get() + " золота предметов " + items.stream().filter(byBox).count());

        System.out.println("\n-- this в лямбдах внутри методов торговца");
        Merchant boris = new Merchant("Борис", new Gold(200), 25);
        boris.addToStock(makeItem("Зелье лечения", Item.Type.CONSUMABLE, Item.Rarity.UNCOMMON, 40));
        boris.addToStock(makeItem("Эльфийский лук", Item.Type.WEAPON, Item.Rarity.EPIC, 300));
        boris.addToStock(makeItem("Амулет удачи", Item.Type.TREASURE, Item.Rarity.RARE, 120));
        System.out.println("  стоимость товара по базовым ценам: " + boris.getStockValue());
        System.out.println("  по ценам торговца (this::getSellPrice): " + boris.getStockValueAtSellPrice());
        printAll("по карману при 160 золота (лямбда с getSellPrice и budget)",
                boris.getAffordableNames(new Gold(160)));

        System.out.println("\n-- Function в поле: правило цены торговца меняется лямбдой");
        Item potion = new Item("Зелье", Item.Type.CONSUMABLE, Item.Rarity.COMMON, new Gold(40));
        System.out.println("  обычное правило (+25%): зелье за 40 стоит " + boris.getSellPrice(potion));
        final int discount = 20;
        boris.setPricePolicy(item -> new Gold((int) GameMath.applyPercent(item.getPrice().amount(), -discount)));
        System.out.println("  скидочный час (-20%): товар стоит " + boris.getStockValueAtSellPrice());
        boris.setPricePolicy(item -> item.getType() == Item.Type.TREASURE
                ? item.getPrice().times(2)
                : item.getPrice()); // сокровища дороже вдвое, остальное по базовой цене
        System.out.println("  правило «сокровища вдвое»: товар стоит " + boris.getStockValueAtSellPrice());
        boris.printStock();
        try {
            boris.sell(conan, "Амулет удачи");
            boris.sell(conan, "Эльфийский лук"); // не хватит золота
        } catch (GameException error) {
            System.out.println("  покупка не удалась: " + error.getMessage());
        }

        System.out.println("\n-- сравнение с объектом поведения из ЛР 5: те же решения монстра");
        MonsterTactic objectTactic = new CowardlyTactic(30);
        MonsterTactic lambdaTactic = new LambdaTactic("трусливая (лямбда)",
                healthPercent -> healthPercent < 30 ? MonsterAction.FLEE : MonsterAction.ATTACK);
        int[] healthLevels = {100, 50, 29, 5};
        Arrays.stream(healthLevels).forEach(percent -> System.out.println("  здоровье " + percent
                + "%: класс -> " + objectTactic.decide(percent).getTitle()
                + ", лямбда -> " + lambdaTactic.decide(percent).getTitle()));

        System.out.println("\n-- обобщённых лямбд в Java нет: вместо них обобщённый метод printAll<T>");
        printAll("List<String>", conan.getInventory().getNames());
        printAll("List<Integer>", Arrays.stream(healthLevels).boxed().toList());
        printAll("LinkedList<StatusEffect>",
                new LinkedList<>(List.of(StatusEffect.fromSpell(SpellElement.FIRE))), StatusEffect::getName);
    }
}
