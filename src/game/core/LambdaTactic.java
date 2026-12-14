//
// ФАЙЛ LambdaTactic.java
//
package game;

import java.util.function.Function;

/**
 * Та же роль, что у AggressiveTactic и CowardlyTactic, но поведение хранится в поле Function:
 * новое правило это новая лямбда, а не новый класс.
 */
public final class LambdaTactic implements MonsterTactic {

    private final String name;
    private final Function<Integer, MonsterAction> rule;

    public LambdaTactic(String name, Function<Integer, MonsterAction> rule) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("название тактики не может быть пустым");
        }
        if (rule == null) {
            throw new IllegalArgumentException("правило тактики не задано");
        }
        this.name = name;
        this.rule = rule;
    }

    @Override public MonsterAction decide(int healthPercent) { return rule.apply(healthPercent); }
    @Override public String getName() { return name; }
}
