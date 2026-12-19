package game;

public final class ConsoleController extends Controller {
    @Override
    public String choose(Menu menu) {
        var options = menu.options();
        for (int i = 0; i < options.size(); i++) {
            Option o = options.get(i);
            System.out.println((o.enabled() ? Ui.BOLD : Ui.DIM) + "  " + (i + 1) + ") " + o.label() + Ui.RESET);
        }
        while (true) {
            System.out.print(Ui.YELLOW + "> " + Ui.RESET);
            String line = Ui.readLine().trim();
            for (int i = 0; i < options.size(); i++) {
                if (line.equals(String.valueOf(i + 1))) {
                    if (options.get(i).enabled()) return options.get(i).tag();
                    System.out.println("Сейчас это недоступно.");
                }
            }
            System.out.println("Введите номер действия из списка.");
        }
    }
}
