package game;

import java.util.EnumMap;

public abstract class Combatant {
    protected final String name;
    protected int level;
    protected int health;
    protected int maxHealth;
    private final EnumMap<SpellElement, StatusEffect> effects = new EnumMap<>(SpellElement.class);

    protected Combatant(String name, int level, int health) {
        this.name = name;
        this.level = level;
        this.health = health;
        this.maxHealth = health;
    }
    public String name() { return name; }
    public int level() { return level; }
    public int health() { return health; }
    public int maxHealth() { return maxHealth; }
    public int healthPercent() { return health * 100 / maxHealth; }
    public boolean isAlive() { return health > 0; }
    public void takeDamage(int damage) { health = Math.max(0, health - Math.max(0, damage)); }
    public void heal(int amount) { health = Math.min(maxHealth, health + Math.max(0, amount)); }
    public void applyEffect(SpellElement e, int turns, int damage) { effects.put(e, new StatusEffect(turns, damage)); }
    public void removeEffect(SpellElement e) { effects.remove(e); }
    public boolean has(SpellElement e) { return effects.containsKey(e); }

    public int tickEffects() {
        int total = 0;
        for (var e : SpellElement.values()) {
            StatusEffect effect = effects.get(e);
            if (effect == null) continue;
            total += effect.damagePerTurn();
            if (effect.turnsLeft() <= 1) effects.remove(e);
            else effects.put(e, new StatusEffect(effect.turnsLeft() - 1, effect.damagePerTurn()));
        }
        takeDamage(total);
        return total;
    }
}
