//
// ФАЙЛ StatusEffect.java
//
package game;

/** Периодический эффект: каждый ход наносит урон, пока не кончится срок. */
public class StatusEffect {

    private final SpellElement element;
    private final int damagePerTurn;
    private int turnsLeft;

    public StatusEffect(SpellElement element, int damagePerTurn, int turns) {
        if (element == null) {
            throw new IllegalArgumentException("стихия эффекта не задана");
        }
        if (damagePerTurn < 0 || turns <= 0) {
            throw new IllegalArgumentException(
                    "урон эффекта не может быть отрицательным, срок должен быть положительным");
        }
        this.element = element;
        this.damagePerTurn = damagePerTurn;
        this.turnsLeft = turns;
    }

    /** Эффект, который накладывает заклинание этой стихии. */
    public static StatusEffect fromSpell(SpellElement element) {
        SpellEffectInfo info = SpellEffectInfo.of(element);
        return new StatusEffect(element, info.damagePerTurn(), info.turns());
    }

    public SpellElement getElement()  { return element; }
    public int getDamagePerTurn()     { return damagePerTurn; }
    public int getTurnsLeft()         { return turnsLeft; }
    public String getName()           { return SpellEffectInfo.of(element).name(); }
    public boolean isExpired()        { return turnsLeft <= 0; }

    /** Один ход действия: возвращает урон и уменьшает срок. */
    public int tick() {
        --turnsLeft;
        return damagePerTurn;
    }

    /** Повторное наложение не складывает урон, а только продлевает срок. */
    public void refresh(int turns) {
        turnsLeft = Math.max(turnsLeft, turns);
    }
}
