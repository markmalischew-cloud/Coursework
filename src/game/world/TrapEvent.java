//
// ФАЙЛ TrapEvent.java
//
package game;

/** Ловушка: если удачи героя не хватает, он теряет что-то из параметров. */
public final class TrapEvent extends RoomEvent {

    private final TrapEffect effect;
    private final int luckToAvoid;

    public TrapEvent(TrapEffect effect, int luckToAvoid) {
        if (effect == null) {
            throw new IllegalArgumentException("потеря ловушки не задана");
        }
        if (luckToAvoid < 0) {
            throw new IllegalArgumentException("порог удачи не может быть отрицательным");
        }
        this.effect = effect;
        this.luckToAvoid = luckToAvoid;
    }

    @Override public String getKind() { return "ловушка"; }

    @Override
    public String describe() {
        return "ловушка (" + TrapEffects.describe(effect) + ", удача для обхода: " + luckToAvoid + ")";
    }

    @Override public int getDanger() { return TrapEffects.severity(effect); }

    @Override
    protected void doResolve(BaseHero hero) {
        if (hero.getLuck() >= luckToAvoid) {
            System.out.println("[Ловушка] удачи хватило (" + hero.getLuck() + "), ловушка обезврежена");
            return;
        }
        System.out.println("[Ловушка] удачи не хватило (" + hero.getLuck() + " из " + luckToAvoid + ")");
        TrapEffects.apply(hero, effect);
    }
}
