package game;

import java.util.Optional;

// Абстрактный класс героя. Реализует контракт Combatant:
// getAttackDamage() остаётся абстрактным и приходит из интерфейса.
// Реализует Comparable<BaseHero> - упорядочивание героев по имени.
public abstract class BaseHero implements Combatant, Comparable<BaseHero> {

    private static int lastId = 0;

    private final int id;
    private final String name;
    private int health;
    private int mana;
    private int luck;
    private Gold gold;
    private boolean inCombat;
    private Item equipped;       // герой пользуется, но не владеет
    private Room room;           // комната общая
    private final Inventory inventory = new Inventory(); // инвентарь свой

    private final int maxHealth;
    private final int maxMana;
    private int experience;
    private final StatusEffects effects = new StatusEffects();

    // Создать объект может только наследник
    protected BaseHero(String name, int health, int mana, int luck, int gold) {
        // Раньше неверные значения молча заменялись, теперь это исключение
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("имя героя не может быть пустым");
        }
        if (health <= 0) {
            throw new IllegalArgumentException("здоровье героя должно быть больше нуля");
        }
        if (mana < 0 || luck < 0 || gold < 0) {
            throw new IllegalArgumentException("мана, удача и золото не могут быть отрицательными");
        }

        this.id = ++lastId; // номер выдаётся только когда герой точно создан
        this.name = name;
        this.health = health;
        this.maxHealth = health;
        this.maxMana = mana;
        this.mana = mana;
        this.luck = luck;
        this.gold = new Gold(gold);

        System.out.println("[Герой] Создан: " + name + " (№" + id + ")");
    }

    // ----- абстрактные методы наследников -----

    public abstract String getClassName();
    public abstract BaseHero clone();

    // ----- описание -----

    public String describe() {
        StringBuilder sb = new StringBuilder(header());
        sb.append(" | Класс: ").append(getClassName());
        sb.append(" | ХП: ").append(health);
        sb.append(" | Мана: ").append(mana);
        sb.append(" | Удача: ").append(luck);
        sb.append(" | Золото: ").append(gold.amount());
        sb.append(" | Предметов: ").append(inventory.size());
        sb.append(" | Комната: ").append(room == null ? "нет" : room.getName());
        return sb.toString();
    }

    // Вывод героя: println(hero) вызывает toString(). Метод виртуальный, поэтому через
    // ссылку на BaseHero печатается описание настоящего типа (то же, что operator<< в C++)
    @Override
    public String toString() {
        return describe();
    }

    // РАННЕЕ СВЯЗЫВАНИЕ в Java: static-метод НЕ виртуален,
    // версия выбирается при компиляции по типу класса/ссылки.
    // Наследник может объявить свой static-метод с тем же именем -
    // это "скрытие" (method hiding), а не переопределение.
    public static String getKind() {
        return "герой";
    }

    protected String header() {
        return name + " (№" + id + ")";
    }

    // ----- контракт Combatant -----

    @Override public String getName()  { return name; }
    @Override public boolean isAlive() { return health > 0; }

    @Override
    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("урон не может быть отрицательным");
        }
        health -= damage;
        if (health < 0) health = 0;
        System.out.println("[Герой] " + name + " получил " + damage
                + " урона. Осталось здоровья: " + health);
    }

    // ----- ресурсы: проверки до изменения - строгая гарантия -----

    public void useMana(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("расход маны должен быть больше нуля");
        }
        if (mana < amount) {
            throw new NotEnoughManaException(amount, mana);
        }
        mana -= amount;
        System.out.println("[Герой] " + name + " потратил " + amount
                + " маны. Осталось маны: " + mana);
    }

    public void spendGold(Gold amount) {
        if (amount.compareTo(Gold.ZERO) <= 0) {
            throw new IllegalArgumentException("сумма трат должна быть больше нуля");
        }
        if (gold.compareTo(amount) < 0) {
            throw new NotEnoughGoldException(amount.amount(), gold.amount());
        }
        gold = gold.minus(amount); // вместо gold -= amount
        System.out.println("[Герой] " + name + " потратил " + amount
                + " | осталось: " + gold);
    }

    public void earnGold(Gold amount) {
        if (amount.compareTo(Gold.ZERO) <= 0) {
            throw new IllegalArgumentException("доход должен быть больше нуля");
        }
        gold = gold.plus(amount); // вместо gold += amount
        System.out.println("[Герой] " + name + " получил " + amount
                + " | всего: " + gold);
    }

    // ----- инвентарь -----

    public void pickUpItem(Item item) {
        System.out.println("[Герой] " + name + " пытается подобрать предмет...");
        inventory.addItem(item);
    }

    public Item dropItem(int index) {
        System.out.println("[Герой] " + name + " выбрасывает предмет из слота " + index + "...");
        return inventory.removeItem(index);
    }

    public void equipItem(int index) {
        // Правило 3: во время боя экипировку менять нельзя
        if (inCombat) {
            throw new ForbiddenInCombatException("сменить экипировку");
        }
        Item item = inventory.getItem(index);
        if (item.getType() != Item.Type.WEAPON && item.getType() != Item.Type.ARMOR) {
            throw new IllegalArgumentException("предмет '" + item.getName() + "' нельзя экипировать");
        }
        equipped = item;
        System.out.println("[Герой] " + name + " экипировал: " + item.getName());
    }

    public void showEquipped() {
        if (equipped != null) {
            System.out.println("[Герой] " + name + ": экипировано " + equipped.getName());
        } else {
            System.out.println("[Герой] " + name + ": экипировки нет");
        }
    }

    // ----- бой и комната -----

    public void enterCombat() {
        inCombat = true;
        System.out.println("[Герой] " + name + " вступает в бой");
    }

    public void leaveCombat() {
        inCombat = false;
        System.out.println("[Герой] " + name + " выходит из боя");
    }

    public boolean isInCombat() { return inCombat; }

    public void enterRoom(Room room) {
        this.room = room;
        if (room != null) room.welcome(this);
    }

    public void renameRoom(String newName) {
        if (room != null) room.rename(newName);
    }

    public void inspect() {
        System.out.println("========================================");
        System.out.println(describe());
        inventory.printItems();
        System.out.println("========================================");
    }

    // ----- строковые операции -----

    public String getFullTitle() { return getClassName() + " " + name; }

    public String getShortName() {
        int pos = name.indexOf(' ');
        return pos < 0 ? name : name.substring(0, pos);
    }

    public boolean isNamed(String other) { return name.equals(other); }

    // Перегрузка: поиск по названию, редкости или типу предмета
    public Optional<Integer> findItem(String part)         { return inventory.findItem(part); }
    public Optional<Integer> findItem(Item.Rarity rarity)  { return inventory.findItem(rarity); }
    public Optional<Integer> findItem(Item.Type type)      { return inventory.findItem(type); }

    // ----- общая часть заклинания -----

    // Тратит ману (может бросить исключение) и возвращает урон с учётом бонуса класса
    // ---- Лабораторная 7: восстановление, потери, опыт и эффекты ----

    /** Лечение не выше максимума. */
    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("лечение не может быть отрицательным");
        }
        health = Math.min(health + amount, maxHealth);
        System.out.println("[Герой] " + name + " лечится. Здоровье: " + health + "/" + maxHealth);
    }

    public void restoreMana(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("восстановление маны не может быть отрицательным");
        }
        mana = Math.min(mana + amount, maxMana);
        System.out.println("[Герой] " + name + " восстанавливает ману. Мана: " + mana + "/" + maxMana);
    }

    /** Потеря маны не ниже нуля. */
    public void drainMana(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("потеря маны не может быть отрицательной");
        }
        mana = Math.max(mana - amount, 0);
        System.out.println("[Герой] " + name + " теряет ману. Мана: " + mana);
    }

    /** Забирает не больше, чем есть у героя; возвращает забранное. */
    public Gold confiscateGold(Gold amount) {
        Gold taken = amount.compareTo(gold) < 0 ? amount : gold;
        gold = gold.minus(taken);
        System.out.println("[Герой] " + name + " теряет золото: " + taken + " | осталось: " + gold);
        return taken;
    }

    /** Теряется самый дешёвый предмет; если инвентарь пуст, ничего. */
    public Optional<Item> loseCheapestItem() {
        Optional<Item> cheapest = inventory.getCheapest();
        if (cheapest.isEmpty()) {
            System.out.println("[Герой] " + name + ": терять нечего, инвентарь пуст");
            return cheapest;
        }
        inventory.discard(cheapest.get());
        System.out.println("[Герой] " + name + " теряет предмет: " + cheapest.get().getName());
        return cheapest;
    }

    public void gainExperience(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("опыт должен быть больше нуля");
        }
        int before = getLevel();
        experience += amount;
        System.out.println("[Герой] " + name + " получает опыт: +" + amount + " (всего " + experience + ")");
        if (getLevel() > before) {
            System.out.println("[Герой] " + name + " поднимается до уровня " + getLevel() + "!");
        }
    }

    public int getLevel()      { return Levels.levelForExperience(experience); }
    public int getExperience() { return experience; }
    public int getMaxHealth()  { return maxHealth; }
    public int getMaxMana()    { return maxMana; }

    public void applyEffect(StatusEffect effect)    { effects.apply(effect); }
    public void tickEffects()                       { effects.tick(this); }
    public boolean removeEffect(SpellElement element) { return effects.remove(element); }
    public StatusEffects getEffects()               { return effects; }
    public Inventory getInventory()                 { return inventory; }

    protected int performSpell(SpellElement element, int bonusPercent) {
        SpellInfo spell = SpellInfo.of(element);
        useMana(spell.manaCost()); // сначала мана: при нехватке исключение до любых изменений
        int damage = (int) GameMath.applyPercent(spell.damage(), bonusPercent);
        System.out.println("[Герой] " + name + " колдует " + spell.name()
                + ": урон " + damage);
        return damage;
    }

    // ----- геттеры -----

    public int  getId()            { return id; }
    public int  getHealth()        { return health; }
    public int  getMana()          { return mana; }
    public int  getLuck()          { return luck; }
    public Gold getGold()          { return gold; }
    public Gold getInventoryValue() { return inventory.getTotalValue(); }
    public int  getInventorySize() { return inventory.size(); }
    public static int getCreatedCount() { return lastId; }

    // ----- Comparable<BaseHero>: упорядочивание по имени -----

    @Override
    public int compareTo(BaseHero other) {
        return this.name.compareTo(other.name);
    }
}
