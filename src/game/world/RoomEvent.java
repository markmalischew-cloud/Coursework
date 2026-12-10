//
// ФАЙЛ RoomEvent.java
//
package game;

/** Событие в комнате. Каждый вид события разрешается по-своему. */
public abstract class RoomEvent {

    private boolean resolved;

    /** Шаблонный метод: общая часть (повторно разрешить нельзя) и свой шаг у наследников. */
    public final void resolve(BaseHero hero) {
        if (resolved) {
            throw new IllegalStateException("событие уже разрешено");
        }
        System.out.println("\n[Комната] " + hero.getName() + " встречает: " + describe());
        doResolve(hero);
        resolved = true;
    }

    protected abstract void doResolve(BaseHero hero);

    public boolean isResolved() { return resolved; }

    public abstract String getKind();

    public abstract String describe();

    /** Насколько событие опасно для героя: чем больше, тем хуже. */
    public abstract int getDanger();
}
