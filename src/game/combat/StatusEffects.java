//
// ФАЙЛ StatusEffects.java
//
package game;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * Эффекты, действующие на одного участника боя.
 * Они накладываются и снимаются по ходу боя в любом порядке, поэтому LinkedList
 * (в C++ это std::list): удаление из середины не сдвигает остальные элементы.
 */
public class StatusEffects {

    private final LinkedList<StatusEffect> effects = new LinkedList<>();

    /** Правило 6: эффекты одной стихии не складываются, а лишь обновляют срок. */
    public void apply(StatusEffect effect) {
        Optional<StatusEffect> same = effects.stream()
                .filter(current -> current.getElement() == effect.getElement())
                .findFirst();
        if (same.isPresent()) {
            same.get().refresh(effect.getTurnsLeft());
            System.out.println("[Эффект] " + effect.getName() + " уже действует: срок обновлён до "
                    + same.get().getTurnsLeft() + " (урон не складывается)");
            return;
        }
        effects.add(effect);
        System.out.println("[Эффект] наложено: " + effect.getName() + " (" + effect.getDamagePerTurn()
                + " в ход, ходов: " + effect.getTurnsLeft() + ")");
    }

    /** Один ход: каждый эффект бьёт цель, затем истёкшие снимаются. */
    public void tick(Combatant target) {
        // Лямбда использует target из окружающего метода: он не меняется после создания лямбды
        effects.forEach(effect -> {
            int damage = effect.tick();
            System.out.println("[Эффект] " + effect.getName() + " жжёт " + target.getName());
            target.takeDamage(damage);
        });
        int before = effects.size();
        effects.removeIf(StatusEffect::isExpired);
        if (before != effects.size()) {
            System.out.println("[Эффект] закончилось эффектов: " + (before - effects.size()));
        }
    }

    /** Снять эффект данной стихии; возвращает, был ли он. */
    public boolean remove(SpellElement element) {
        return effects.removeIf(effect -> effect.getElement() == element);
    }

    public boolean has(SpellElement element) {
        return effects.stream().anyMatch(effect -> effect.getElement() == element);
    }

    public int getDamagePerTurn() {
        return effects.stream().mapToInt(StatusEffect::getDamagePerTurn).sum();
    }

    public int size() { return effects.size(); }

    /** Список только для чтения: менять эффекты можно лишь методами этого класса. */
    public List<StatusEffect> getAll() {
        return Collections.unmodifiableList(effects);
    }
}
