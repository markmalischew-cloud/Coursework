package game;

import java.util.List;
import java.util.Set;

public final class Bestiary {
    public static final List<MonsterKind> KINDS = List.of(
        new MonsterKind("Гоблин-падальщик", 1, 90, 95, 10, Set.of(),
            SpellElement.NONE, SpellElement.NONE, 1, true,
            "хихиканье и звон монет",
            "Гоблин облизывает нож и косится на ваш кошель.",
            "«Блестяшки! Отдай блестяшки!»",
            "«Не... мои... блестяшки...»"),
        new MonsterKind("Скелет-страж", 1, 80, 100, 5, Set.of(Trait.ARMORED),
            SpellElement.EARTH, SpellElement.AIR, 0, false,
            "сухой стук кости о щит",
            "Груда костей в ржавом панцире поднимается с пола.",
            "Челюсть щёлкает: он считает ваши рёбра.",
            "Кости рассыпаются. Череп всё ещё смотрит."),
        new MonsterKind("Пещерная тварь-нетопырь", 1, 70, 90, 35, Set.of(Trait.FLYING, Trait.VAMPIRE),
            SpellElement.AIR, SpellElement.NONE, 0, false,
            "хлопанье кожистых крыльев",
            "С потолка срывается нетопырь размером с собаку.",
            "Визг впивается в уши.",
            "Тварь шлёпается в лужу и долго дёргается."),
        new MonsterKind("Крысиный король", 1, 100, 90, 8, Set.of(Trait.VENOM),
            SpellElement.FIRE, SpellElement.NONE, 1, false,
            "сотни коготков по камню",
            "Клубок крыс со сросшимися хвостами шевелится в углу.",
            "Десятки глоток пищат в унисон.",
            "Клубок распадается и разбегается по щелям."),
        new MonsterKind("Раздутый мертвец", 1, 110, 80, 0, Set.of(Trait.VOLATILE),
            SpellElement.FIRE, SpellElement.WATER, 0, false,
            "булькающее дыхание и вонь",
            "Утопленник, раздувшийся от газов, бредёт к вам.",
            "«Хххолодно...»",
            "Тело оседает."),
        new MonsterKind("Тролль-копатель", 2, 130, 95, 3, Set.of(Trait.REGEN),
            SpellElement.FIRE, SpellElement.NONE, 0, true,
            "чавканье и тяжёлые шаги",
            "Тролль отрывается от чьей-то ноги и ухмыляется.",
            "«Мясо само пришло!»",
            "«Мясо... кусается...»"),
        new MonsterKind("Каменный голем", 2, 90, 110, 0, Set.of(Trait.ARMORED),
            SpellElement.WATER, SpellElement.FIRE, 0, false,
            "скрежет камня о камень",
            "Стена оказывается не стеной. Она открывает глаза.",
            "Гул, от которого крошатся зубы.",
            "Голем разваливается на валуны."),
        new MonsterKind("Плакальщица", 2, 75, 100, 15, Set.of(Trait.ETHEREAL, Trait.MANAEATER),
            SpellElement.FIRE, SpellElement.WATER, 0, true,
            "тихий женский плач",
            "Полупрозрачная женщина поднимает лицо без глаз.",
            "«Ты видел моего сына?..»",
            "Плач обрывается. Становится ещё страшнее."),
        new MonsterKind("Шипастый ползун", 2, 90, 90, 8, Set.of(Trait.THORNS, Trait.VENOM),
            SpellElement.EARTH, SpellElement.NONE, 0, false,
            "шорох игл по стенам",
            "Многоножка в панцире из игл разворачивается кольцами.",
            "Жвала капают зелёным.",
            "Ползун сворачивается и затихает."),
        new MonsterKind("Культист Глубин", 2, 95, 105, 10, Set.of(Trait.ANTIMAGIC),
            SpellElement.NONE, SpellElement.NONE, 2, true,
            "монотонный шёпот молитвы",
            "Человек в капюшоне улыбается. На нём амулет, пьющий свет.",
            "«Он уже знает твоё имя.»",
            "«Он... всё равно... проснётся...»"),
        new MonsterKind("Рыцарь-отступник", 3, 100, 105, 8, Set.of(Trait.ARMORED),
            SpellElement.EARTH, SpellElement.NONE, 2, true,
            "лязг латных сапог",
            "Рыцарь в чёрных латах медленно опускает забрало.",
            "«Я тоже пришёл сюда героем.»",
            "«Наконец-то... тишина...»"),
        new MonsterKind("Кровавый граф", 3, 100, 100, 18, Set.of(Trait.VAMPIRE),
            SpellElement.FIRE, SpellElement.WATER, 2, true,
            "звон бокала и смех",
            "Бледный господин промокает губы кружевным платком.",
            "«Какой редкий букет у вашего страха.»",
            "«Как... вульгарно...»"),
        new MonsterKind("Тень без имени", 3, 80, 105, 20, Set.of(Trait.ETHEREAL),
            SpellElement.AIR, SpellElement.EARTH, 0, false,
            "ничего. Даже ваших шагов",
            "Ваша тень встаёт с пола. Только она выше вас.",
            "Она повторяет ваши слова раньше, чем вы их скажете.",
            "Тень ложится на место. Почти на место."),
        new MonsterKind("Глазастая мерзость", 3, 110, 95, 5, Set.of(Trait.ANTIMAGIC, Trait.REGEN),
            SpellElement.FIRE, SpellElement.NONE, 0, false,
            "мокрое моргание множества век",
            "Комок плоти открывает сразу сорок глаз.",
            "Все глаза смотрят в одну точку: в вашу.",
            "Глаза закрываются по одному."),
        new MonsterKind("Костяная виверна", 3, 105, 110, 28, Set.of(Trait.FLYING, Trait.VENOM),
            SpellElement.AIR, SpellElement.NONE, 1, false,
            "свист крыльев без перепонок",
            "Скелет крылатого ящера падает из темноты.",
            "Костяной рёв сотрясает своды.",
            "Виверна ломается о камни."));

    public static final MonsterKind MIMIC =
        new MonsterKind("Мимик", 1, 110, 110, 5, Set.of(Trait.ARMORED),
            SpellElement.FIRE, SpellElement.NONE, 0, false,
            "",
            "Крышка сундука распахивается: внутри зубы, зубы, зубы.",
            "Сундук чавкает.",
            "Мимик выплёвывает проглоченное.");

    public static final List<MonsterKind> BOSSES = List.of(
        new MonsterKind("Костяной Надзиратель", 1, 100, 100, 5, Set.of(Trait.ARMORED),
            SpellElement.EARTH, SpellElement.AIR, 0, false,
            "удары цепи о решётку",
            "Великан из сотен костей волочит цепь с крюком. «ПОБЕГОВ НЕ БУДЕТ».",
            "«ВЕРНИСЬ В СВОЮ МОГИЛУ!»",
            "Цепь падает. Где-то внизу открываются ворота."),
        new MonsterKind("Матерь Пауков", 2, 100, 95, 12, Set.of(Trait.VENOM),
            SpellElement.FIRE, SpellElement.NONE, 0, false,
            "стрекот и плач младенца",
            "Паутина вздрагивает. То, что вы приняли за свод пещеры, спускается на восьми ногах.",
            "«Мои деточки голодны...»",
            "Матерь поджимает лапы. Тысячи мелких глаз гаснут."),
        new MonsterKind("Повелитель Глубин", 3, 100, 100, 10, Set.of(Trait.ARMORED),
            SpellElement.NONE, SpellElement.NONE, 0, false,
            "биение огромного сердца",
            "На троне из черепов сидит тот, кто называет себя вашим именем. За его спиной мерцает артефакт.",
            "«Все герои кормят меня. Накорми и ты.»",
            "Повелитель рассыпается пеплом, и сердце подземелья замолкает."));

    private static final int[] HEALTH = { 82, 178, 280 };
    private static final int[] DAMAGE = { 16, 28, 41 };
    private static final int[] BOSS_HEALTH = { 230, 480, 820 };
    private static final int[] BOSS_DAMAGE = { 19, 32, 45 };

    private Bestiary() { }

    public static MonsterKind random(int floor) {
        return Rng.pick(KINDS.stream().filter(k -> k.floor() == floor).toList());
    }

    public static MonsterKind boss(int floor) { return BOSSES.get(floor - 1); }

    public static Monster make(MonsterKind kind, int floor, int heroLevel, boolean boss) {
        int f = floor - 1;
        int expected = 1 + f * 3 + Rng.range(0, 2) + (boss ? 1 : 0);
        int level = Math.max(Math.max(1, heroLevel - 3), Math.min(Math.min(10, heroLevel + 3), expected));
        int health = boss ? BOSS_HEALTH[f] : HEALTH[f] * kind.health() / 100;
        int damage = (boss ? BOSS_DAMAGE[f] : DAMAGE[f]) * kind.damage() / 100;
        return new Monster(kind, level, health, damage, boss);
    }
}
