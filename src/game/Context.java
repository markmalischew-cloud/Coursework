package game;

import java.util.List;

public final class Context {
    public final Hero hero;
    private final Controller controller;
    public int floor = 1;
    public final int damagePercent;

    public Context(Hero hero, Controller controller, int damagePercent) {
        this.hero = hero;
        this.controller = controller;
        this.damagePercent = damagePercent;
    }
    public String ask(String kind, List<Option> options) { return ask(kind, options, null); }
    public String ask(String kind, List<Option> options, Monster monster) {
        return controller.choose(new Menu(kind, options, hero, monster));
    }
}
