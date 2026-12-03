package game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

// Отряд участников боя. Отряду всё равно, кто в нём: герои или монстры.
// Важно только, чтобы они реализовывали контракт Combatant.
// Это требование записано ограничением типа T extends Combatant
public class Squad<T extends Combatant> {

    private final String name;
    private final List<T> members = new ArrayList<>();

    public Squad(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("название отряда не может быть пустым");
        }
        this.name = name;
    }

    // ----- обычные методы: всё нужное задано параметром класса T -----

    public void add(T member) {
        if (member == null) {
            throw new IllegalArgumentException("участник отряда не задан");
        }
        members.add(member);
    }

    public String getName() { return name; }
    public int size()       { return members.size(); }

    // Метод интерфейса Combatant вызывается у типа T без проверок типа
    public int countAlive() {
        int count = 0;
        for (T member : members) {
            if (member.isAlive()) {
                ++count;
            }
        }
        return count;
    }

    public boolean isDefeated() { return countAlive() == 0; }

    // Суммарный урон живых участников за один ход
    public int getTotalAttackDamage() {
        int total = 0;
        for (T member : members) {
            if (member.isAlive()) {
                total += member.getAttackDamage();
            }
        }
        return total;
    }

    // Возвращает T, а не Combatant: доступны все методы типа T
    public T get(int index) {
        if (index < 0 || index >= members.size()) {
            throw new IndexOutOfBoundsException("в отряде нет участника с номером " + index);
        }
        return members.get(index);
    }

    // Каждый живой участник атакует цель; Combat.attack() работает через Combatant
    public void attackAll(Combatant target) {
        for (T member : members) {
            if (!target.isAlive()) {
                break;
            }
            if (member.isAlive()) {
                Combat.attack(member, target);
            }
        }
    }

    // Отдать всех участников и остаться пустым
    public List<T> releaseAll() {
        List<T> released = new ArrayList<>(members);
        members.clear();
        return released;
    }

    // ----- методы с собственными параметрами типа -----

    // Обобщённый метод: забрать всех из другого отряда. U должен быть наследником T:
    // Squad<BaseHero> примет воинов, а Squad<Monster> воинов не примет
    public <U extends T> void takeAll(Squad<U> other) {
        members.addAll(other.releaseAll());
    }

    // Выполнить действие над каждым участником.
    // "? super T": подойдёт действие, написанное для T или для любого его предка
    public void forEach(Consumer<? super T> action) {
        for (T member : members) {
            action.accept(member);
        }
    }

    // Сколько участников подходит под условие
    public int countIf(Predicate<? super T> condition) {
        int count = 0;
        for (T member : members) {
            if (condition.test(member)) {
                ++count;
            }
        }
        return count;
    }
}
