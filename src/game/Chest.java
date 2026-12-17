package game;

import java.util.List;

public final class Chest extends RoomEvent {
    @Override
    public void resolve(Context c) {
        Hero h = c.hero;
        boolean mimic = Rng.chance(25);
        Ui.story("Посреди зала стоит сундук. Вокруг — чьи-то кости и свежие царапины на полу.", Ui.PURPLE);
        String pick = c.ask("chest", List.of(new Option("Открыть", "open"),
                new Option("Сначала осмотреть (проверка удачи)", "check"), new Option("Не трогать и уйти", "leave")));
        if (pick.equals("check")) {
            if (mimic && Rng.chance(40 + h.luck() * 4)) {
                Ui.say("Сундук ДЫШИТ. Это мимик!", Ui.RED);
                pick = c.ask("mimic", List.of(new Option("Напасть первым", "open"), new Option("Тихо уйти", "leave")));
            } else {
                Ui.say("Ничего подозрительного... кажется.", Ui.DIM);
                pick = c.ask("chest2", List.of(new Option("Открыть", "open"), new Option("Уйти", "leave")));
            }
        }
        if (pick.equals("leave")) return;
        if (mimic) {
            var battle = new Battle(Bestiary.make(Bestiary.MIMIC, c.floor, h.level(), false));
            battle.resolve(c);
            if (battle.result() == Outcome.WON && h.isAlive()) h.give(Loot.random(c.floor, h.heroClass()));
            return;
        }
        Ui.say("Внутри:", Ui.GREEN);
        int gold = Rng.range(25, 45) * c.floor;
        h.earn(gold);
        Ui.say("  + " + gold + " зол.", Ui.GREEN);
        h.give(Loot.random(c.floor, h.heroClass()));
        if (Rng.chance(30 + h.luck() * 2)) h.give(Loot.random(c.floor, h.heroClass()));
    }
}
