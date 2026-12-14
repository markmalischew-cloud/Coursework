//
// ФАЙЛ Squad.java
//
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Отряд участников боя. Отряду всё равно, кто в нём: герои или монстры.
 * Важно только, чтобы они реализовывали контракт Combatant (ограничение T extends Combatant).
 */
public class Squad<T extends Combatant> {

    private final String name;
    private final List<T> members = new ArrayList<>();

    public Squad(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("название отряда не может быть пустым");
        }
        this.name = name;
    }

    public void add(T member) {
        if (member == null) {
            throw new IllegalArgumentException("участник отряда не задан");
        }
        members.add(member);
    }

    public String getName() { return name; }
    public int size()       { return members.size(); }

    public int countAlive() {
        return (int) members.stream().filter(Combatant::isAlive).count();
    }

    public boolean isDefeated() {
        return members.stream().noneMatch(Combatant::isAlive);
    }

    /** Суммарный урон живых. */
    public int getTotalAttackDamage() {
        return members.stream().filter(Combatant::isAlive).mapToInt(Combatant::getAttackDamage).sum();
    }

    /** Самый сильный из живых; пустой Optional, если живых нет. */
    public Optional<T> strongest() {
        return members.stream()
                .filter(Combatant::isAlive)
                .max(Comparator.comparingInt(Combatant::getAttackDamage));
    }

    /** Имена живых участников. */
    public List<String> getAliveNames() {
        return members.stream().filter(Combatant::isAlive).map(Combatant::getName).toList();
    }

    /** От сильных к слабым. После сортировки порядок участников изменился. */
    public void sortByDamage() {
        members.sort(Comparator.comparingInt(Combatant::getAttackDamage).reversed());
    }

    /** Убирает погибших, возвращает их число. */
    public int removeDead() {
        int before = members.size();
        members.removeIf(member -> !member.isAlive());
        return before - members.size();
    }

    /** Окно на участников только для чтения: смотреть можно, менять состав нельзя. */
    public List<T> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public T get(int index) {
        if (index < 0 || index >= members.size()) {
            throw new IndexOutOfBoundsException("в отряде нет участника с номером " + index);
        }
        return members.get(index);
    }

    /** Каждый живой участник атакует цель. */
    public void attackAll(Combatant target) {
        // Цикл оправдан: после каждой атаки цель могла погибнуть, нужен досрочный выход
        for (T member : members) {
            if (!target.isAlive()) {
                break;
            }
            if (member.isAlive()) {
                Combat.attack(member, target);
            }
        }
    }

    public List<T> releaseAll() {
        List<T> released = new ArrayList<>(members);
        members.clear();
        return released;
    }

    /** Принять участников другого отряда. U extends T: воины могут вступить в отряд героев. */
    public <U extends T> void takeAll(Squad<U> other) {
        members.addAll(other.releaseAll());
    }

    public void forEach(Consumer<? super T> action) {
        members.forEach(action);
    }

    public int countIf(Predicate<? super T> condition) {
        return (int) members.stream().filter(condition).count();
    }
}
