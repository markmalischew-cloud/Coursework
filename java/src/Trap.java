package game;

import java.util.List;

public final class Trap extends RoomEvent {
    @Override
    public void resolve(Context c) {
        Hero h = c.hero;
        int kind = Rng.range(0, 2);
        String[] intro = { "Плита под ногой щёлкает. Из стен выдвигаются ржавые копья!",
                "На полу вспыхивают руны, и воздух начинает высасывать силы!",
                "Коридор наполняется зелёным газом. Где-то смеются." };
        Ui.story(intro[kind], Ui.RED);
        int cost = 15 + 5 * c.floor;
        boolean thief = h.heroClass() == HeroClass.THIEF;
        String pick = c.ask("trap", List.of(
                new Option("Рвануть вперёд (удача; при провале полный урон)", "dash"),
                new Option(thief ? "Обезвредить (воровская сноровка)" : "Пробираться осторожно (урон меньше, но почти наверняка)", "careful"),
                new Option("Прикрыться магией (" + cost + " маны, без риска)", "shield", h.mana() >= cost)));
        int percent = 0;
        if (pick.equals("shield")) h.spendMana(cost);
        else if (pick.equals("dash")) percent = Rng.chance(40 + h.luck() * 3) ? 0 : 28;
        else if (thief) percent = Rng.chance(80 + h.luck()) ? 0 : 14;
        else percent = Rng.chance(15 + h.luck()) ? 0 : 12;
        if (percent == 0) {
            Ui.say("Вы невредимы.", Ui.GREEN);
            return;
        }
        int damage = Math.min(h.health() - 1, h.maxHealth() * percent / 100);
        h.takeDamage(damage);
        Ui.say("Вы теряете " + damage + " здоровья.", Ui.RED);
        if (kind == 1) {
            h.spendMana(h.maxMana() / 5);
            Ui.say("Руны выпили часть маны.", Ui.PURPLE);
        }
    }
}
