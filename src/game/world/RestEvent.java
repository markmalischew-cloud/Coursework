//
// ФАЙЛ RestEvent.java
//
package game;

/** Место отдыха: восстанавливает здоровье и ману. */
public final class RestEvent extends RoomEvent {

    private final int restorePercent;

    public RestEvent(int restorePercent) {
        if (restorePercent < 0 || restorePercent > 100) {
            throw new IllegalArgumentException("доля восстановления должна быть от 0 до 100 процентов");
        }
        this.restorePercent = restorePercent;
    }

    @Override public String getKind() { return "отдых"; }

    @Override public String describe() { return "место отдыха (восстановление " + restorePercent + "%)"; }

    @Override public int getDanger() { return 0; }

    @Override
    protected void doResolve(BaseHero hero) {
        hero.heal(hero.getMaxHealth() * restorePercent / 100);
        hero.restoreMana(hero.getMaxMana() * restorePercent / 100);
    }
}
