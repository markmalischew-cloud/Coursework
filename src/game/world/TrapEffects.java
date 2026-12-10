//
// ФАЙЛ TrapEffects.java
//
package game;

/** Операции над видами потерь. Каждая записана одним switch по типу. */
public final class TrapEffects {

    private TrapEffects() {}

    /** Применить потерю к герою. Если забыть обработать один из видов, код не скомпилируется. */
    public static void apply(BaseHero hero, TrapEffect effect) {
        switch (effect) {
            case TrapEffect.LoseHealth loss -> hero.takeDamage(loss.amount());
            case TrapEffect.LoseMana loss   -> hero.drainMana(loss.amount());
            case TrapEffect.LoseGold loss   -> hero.confiscateGold(loss.amount());
            case TrapEffect.LoseItem loss   -> hero.loseCheapestItem();
        }
    }

    public static String describe(TrapEffect effect) {
        return switch (effect) {
            case TrapEffect.LoseHealth loss -> "потеря здоровья: " + loss.amount();
            case TrapEffect.LoseMana loss   -> "потеря маны: " + loss.amount();
            case TrapEffect.LoseGold loss   -> "потеря золота: " + loss.amount().amount();
            case TrapEffect.LoseItem loss   -> "потеря самого дешёвого предмета";
        };
    }

    /**
     * Числовая «тяжесть» потери (для сортировки). В C++ это обобщённая лямбда с auto;
     * в Java обобщённых лямбд нет, поэтому один switch по типу.
     */
    public static int severity(TrapEffect effect) {
        return switch (effect) {
            case TrapEffect.LoseHealth loss -> loss.amount();
            case TrapEffect.LoseMana loss   -> loss.amount();
            case TrapEffect.LoseGold loss   -> loss.amount().amount();
            case TrapEffect.LoseItem loss   -> 10; // потеря предмета: фиксированная тяжесть
        };
    }
}
