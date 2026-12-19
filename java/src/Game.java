package game;

import java.util.ArrayList;
import java.util.List;

public final class Game {
    private static final String[] FLOOR_NAME = { "КАТАКОМБЫ", "ГНИЛЫЕ КОПИ", "ЧЕРТОГИ БЕЗДНЫ" };
    private static final String[] FLOOR_TEXT = {
            "Дверь наверху захлопывается. Факел дрожит. Пахнет мокрой землёй и чем-то сладковатым.",
            "Ступени уходят вниз. Крепи стонут, будто копи жуют сами себя. На стене ногтями: «НЕ СПИ».",
            "Здесь нет эха. Стены тёплые и едва заметно пульсируют, как будто вы внутри чего-то живого." };
    private static final List<String> WHISPERS = List.of(
            "Где-то позади капает вода. Или не вода.",
            "Ваш факел на миг гаснет. Кто-то дышит рядом.",
            "На стене отпечаток ладони. Свежий.",
            "Вдалеке кричит человек. Крик обрывается на полуслове.",
            "Записка под камнем: «Голем боится воды. Я узнал это слишком поздно».",
            "Записка: «Если враг замахнулся — не геройствуй. Закройся или выбей землю из-под ног».",
            "Записка: «Мокрого бей воздухом. Замёрзнет, как зимний пруд».",
            "Вам кажется, что коридор за спиной стал короче.",
            "Чей-то голос шепчет ваше имя: «%NAME%...»");

    private final Hero hero;
    private final Controller controller;
    private final Dungeon dungeon = new Dungeon();
    private final int damagePercent;
    private int depth;

    public Game(Hero hero, Controller controller, int damagePercent) {
        this.hero = hero;
        this.controller = controller;
        this.damagePercent = damagePercent;
    }

    public Hero hero() { return hero; }
    public int depth() { return depth; }

    private void camp(Context c) {
        while (true) {
            var options = new ArrayList<Option>();
            var items = hero.bag().items();
            for (int i = 0; i < items.size(); i++) {
                options.add(new Option(items.get(i).name() + " — " + items.get(i).describe()
                        + (hero.isEquipped(items.get(i)) ? " [надето]" : ""), String.valueOf(i)));
            }
            options.add(new Option("Назад", "back"));
            Ui.title("СУМКА (выберите, чтобы надеть или выпить)", Ui.CYAN);
            String pick = c.ask("bag", options);
            if (pick.equals("back")) return;
            int slot = Integer.parseInt(pick);
            Item item = hero.bag().items().get(slot);
            if (item instanceof Potion p) {
                if (p.kind() == PotionKind.HEALTH) hero.heal(hero.maxHealth() * 45 / 100);
                else if (p.kind() == PotionKind.MANA) hero.restoreMana(hero.maxMana() / 2);
                else {
                    Ui.say("Это пригодится только в бою.", Ui.DIM);
                    continue;
                }
                hero.bag().remove(slot);
                Ui.say("Выпито.", Ui.GREEN);
            } else {
                hero.equip(item);
            }
        }
    }

    public GameState run() {
        var c = new Context(hero, controller, damagePercent);
        Hero h = hero;
        for (int floor = 1; floor <= Dungeon.FLOORS; floor++) {
            c.floor = floor;
            Ui.clear();
            Ui.title("ЭТАЖ " + floor + ": " + FLOOR_NAME[floor - 1], Ui.RED);
            Ui.story(FLOOR_TEXT[floor - 1], Ui.PURPLE);
            for (int number = 1; number <= Dungeon.ROOMS_PER_FLOOR; number++) {
                List<Room> doors = new ArrayList<>(dungeon.doors(floor, number));
                if (floor == Dungeon.FLOORS && h.level() >= Hero.MAX_LEVEL) {
                    doors = new ArrayList<>(List.of(new Room(RoomKind.BOSS, Bestiary.boss(floor))));
                } else if (floor == Dungeon.FLOORS && h.level() >= 8 && number < Dungeon.ROOMS_PER_FLOOR) {
                    doors.add(new Room(RoomKind.BOSS, Bestiary.boss(floor)));
                }
                String pick;
                while (true) {
                    Ui.title("Этаж " + floor + " · зал " + number + "/8", Ui.YELLOW);
                    if (Rng.chance(45)) Ui.story(Rng.pick(WHISPERS).replace("%NAME%", h.name()), Ui.DIM);
                    Ui.say(h.name() + " · " + h.className() + " · ур. " + h.level() + " · опыт " + h.experience()
                            + " · удача " + h.luck() + " · " + h.gold() + " зол.");
                    Ui.say("HP " + Ui.bar(h.health(), h.maxHealth(), Ui.GREEN) + "\nMP " + Ui.bar(h.mana(), h.maxMana(), Ui.BLUE));
                    if (h.healthPercent() < 30) Ui.say("Кровь заливает глаза. Ещё один такой бой — и всё.", Ui.RED);
                    var options = new ArrayList<Option>();
                    for (int i = 0; i < doors.size(); i++) {
                        RoomKind k = doors.get(i).kind();
                        String suffix = k == RoomKind.MONSTER ? ":monster" : k == RoomKind.MERCHANT ? ":merchant"
                                : k == RoomKind.REST ? ":rest" : ":other";
                        options.add(new Option("Дверь. " + doors.get(i).hint(), "door:" + i + suffix));
                    }
                    options.add(new Option("Открыть сумку (сменить оружие/броню, выпить зелье)", "bag"));
                    options.add(new Option("Выйти из игры", "quit"));
                    pick = c.ask("door", options);
                    if (!pick.equals("bag")) break;
                    camp(c);
                }
                if (pick.equals("quit")) return GameState.QUIT;
                Room room = doors.get(Integer.parseInt(pick.split(":")[1]));
                dungeon.visit(room);
                depth++;
                Ui.clear();
                RoomEvent event = switch (room.kind()) {
                    case CHEST -> new Chest();
                    case TRAP -> new Trap();
                    case MERCHANT -> new Merchant();
                    case REST -> new RestPlace();
                    case ALTAR -> new Altar();
                    case MONSTER, BOSS -> new Battle(Bestiary.make(room.monster(), floor, h.level(), room.kind() == RoomKind.BOSS));
                };
                event.resolve(c);
                if (!h.isAlive()) return GameState.LOST;
                Ui.pause();
                Ui.clear();
                if (room.kind() == RoomKind.BOSS) {
                    if (floor == Dungeon.FLOORS) return GameState.WON;
                    break;
                }
            }
        }
        return GameState.WON;
    }
}
