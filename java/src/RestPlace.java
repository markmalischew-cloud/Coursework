package game;

import java.util.List;

public final class RestPlace extends RoomEvent {
    @Override
    public void resolve(Context c) {
        Hero h = c.hero;
        Ui.story("Тихая ниша с догорающим костром. Кто-то ушёл отсюда в спешке... или не ушёл.", Ui.CYAN);
        String pick = c.ask("rest", List.of(new Option("Поспать (+50% здоровья, +30% маны)", "sleep"),
                new Option("Медитировать (+80% маны, +15% здоровья)", "meditate"),
                new Option("Наточить оружие (+3 урона навсегда)", "sharpen")));
        if (pick.equals("sharpen")) {
            h.weapon().sharpen(3);
            Ui.say("Лезвие поёт на камне.", Ui.GREEN);
            return;
        }
        h.heal(h.maxHealth() * (pick.equals("sleep") ? 50 : 15) / 100);
        h.restoreMana(h.maxMana() * (pick.equals("sleep") ? 30 : 80) / 100);
        Ui.say("Силы возвращаются.", Ui.GREEN);
    }
}
