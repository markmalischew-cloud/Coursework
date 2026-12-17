package game;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class Main {
    private static void intro() {
        Ui.clear();
        Ui.say("""
   ▓█████▄  █    ██  ███▄    █   ▄████ ▓█████  ▒█████   ███▄    █
   ▒██▀ ██▌ ██  ▓██▒ ██ ▀█   █  ██▒ ▀█▒▓█   ▀ ▒██▒  ██▒ ██ ▀█   █
   ░██   █▌▓██  ▒██░▓██  ▀█ ██▒▒██░▄▄▄░▒███   ▒██░  ██▒▓██  ▀█ ██▒
   ░▓█▄   ▌▓▓█  ░██░▓██▒  ▐▌██▒░▓█  ██▓▒▓█  ▄ ▒██   ██░▓██▒  ▐▌██▒
   ░▒████▓ ▒▒█████▓ ▒██░   ▓██░░▒▓███▀▒░▒████▒░ ████▓▒░▒██░   ▓██░

                     M  A  S  T  E  R""", Ui.RED);
        Ui.story("Третью зиму идёт война. Деревни пустеют, реки несут пепел.", Ui.PURPLE);
        Ui.story("Старая жрица сказала: на дне подземелья лежит Сердце Рассвета — артефакт,", Ui.PURPLE);
        Ui.story("способный остановить войну. За ним уходили многие. Не вернулся никто.", Ui.PURPLE);
        Ui.story("Сегодня спускаетесь вы.\n", Ui.PURPLE);
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        for (String a : args) if (a.equals("--fast")) Ui.slow = false;
        var controller = new ConsoleController();
        while (true) {
            intro();
            Ui.say("Как вас зовут, герой?");
            String name = Ui.readLine().replace("\0", "").trim();
            if (name.isEmpty()) name = "Безымянный";
            Ui.say("\nКем вы были до войны?");
            String cls = controller.choose(new Menu("class", List.of(
                    new Option("Воин — крепкий, +15% урона воинским оружием. Способность: Сокрушение", "warrior"),
                    new Option("Маг — много маны, сильные заклинания. Способность: Резонанс", "mage"),
                    new Option("Вор — удачлив, ловок, красноречив. Способность: Удар из тени", "thief")), null, null));
            Hero hero = switch (cls) {
                case "warrior" -> new Warrior(name);
                case "mage" -> new Mage(name);
                default -> new Thief(name);
            };
            Ui.say("\nСложность:");
            String mode = controller.choose(new Menu("mode", List.of(new Option("Искатель (враги бьют слабее)", "easy"),
                    new Option("Герой (как задумано)", "normal")), null, null));
            Ui.say("\nСОВЕТ: читайте, что собирается сделать враг. Замах встречайте защитой или Землёй.", Ui.CYAN);
            Ui.pause();
            var session = new Game(hero, controller, mode.equals("easy") ? 75 : 100);
            GameState result = session.run();
            if (result == GameState.QUIT) break;
            if (result == GameState.WON) {
                Ui.title("ПОБЕДА", Ui.GREEN);
                Ui.story("Сердце Рассвета тёплое, как живое. Когда вы выходите на поверхность,", Ui.GREEN);
                Ui.story("над полем боя впервые за три года встаёт чистое солнце. Мечи опускаются.", Ui.GREEN);
            } else {
                Ui.title("ВЫ ПОГИБЛИ", Ui.RED);
                Ui.story("Факел гаснет. Во тьме кто-то неторопливо забирает ваше имя.", Ui.RED);
            }
            Ui.say("Пройдено залов: " + session.depth() + ", уровень " + session.hero().level());
            Ui.say("\nЕщё раз?");
            if (controller.choose(new Menu("again", List.of(new Option("Да", "yes"),
                    new Option("Нет, выйти", "no")), null, null)).equals("no")) break;
        }
    }
}
