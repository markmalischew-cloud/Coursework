package game;

import java.util.List;

public final class Altar extends RoomEvent {
    @Override
    public void resolve(Context c) {
        Hero h = c.hero;
        Ui.story("Чёрный алтарь. Желоба для крови ещё влажные. Голос внутри головы: «Поделись».", Ui.PURPLE);
        int price = h.maxHealth() / 4;
        String pick = c.ask("altar", List.of(
                new Option("Отдать кровь (-" + price + " HP): дар алтаря", "blood", h.health() > price),
                new Option("Отдать золото (50): +2 удачи", "gold", h.gold() >= 50),
                new Option("Уйти не оглядываясь", "leave")));
        if (pick.equals("blood")) {
            h.takeDamage(price);
            int tier = Math.min(3, c.floor + 1);
            h.give(Rng.chance(50) ? Loot.weapon(tier, h.heroClass()) : Loot.armor(tier));
        } else if (pick.equals("gold") && h.spend(50)) {
            h.addLuck(2);
            Ui.say("Монеты тонут в камне. Вам странно везёт.", Ui.GREEN);
        }
    }
}
