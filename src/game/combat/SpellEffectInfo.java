//
// ФАЙЛ SpellEffectInfo.java
//
package game;

/** Статус-эффект, который может наложить заклинание: урон за ход и срок действия. */
public record SpellEffectInfo(String name, int damagePerTurn, int turns) {

    public static SpellEffectInfo of(SpellElement element) {
        return switch (element) {
            case FIRE  -> new SpellEffectInfo("горение", 5, 3);
            case WATER -> new SpellEffectInfo("промокание", 2, 2);
            case EARTH -> new SpellEffectInfo("оцепенение", 3, 2);
            case AIR   -> new SpellEffectInfo("удушье", 1, 3);
        };
    }
}
