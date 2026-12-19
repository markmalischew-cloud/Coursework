package game;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class Ui {
    public static boolean quiet = false;
    public static boolean slow = true;
    public static final String RESET = "\033[0m", BOLD = "\033[1m", DIM = "\033[2m", RED = "\033[91m",
            GREEN = "\033[92m", YELLOW = "\033[93m", BLUE = "\033[94m", PURPLE = "\033[95m", CYAN = "\033[96m";
    private static final BufferedReader IN =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

    private Ui() { }

    public static void say(String text) { say(text, ""); }

    public static void say(String text, String color) {
        if (!quiet) System.out.println(color + text + RESET);
    }

    public static void story(String text) { story(text, ""); }

    public static void story(String text, String color) {
        if (quiet) return;
        if (!slow || System.console() == null) {
            say(text, color);
            return;
        }
        System.out.print(color);
        for (char c : text.toCharArray()) {
            System.out.print(c);
            System.out.flush();
            try {
                Thread.sleep(9);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println(RESET);
    }

    public static void title(String text, String color) { say("\n══════════ " + text + " ══════════", color); }

    public static void clear() {
        if (!quiet && System.console() != null) System.out.print("\033[2J\033[H");
    }

    public static String readLine() {
        try {
            String line = IN.readLine();
            if (line == null) System.exit(0);
            return line;
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    public static void pause() {
        if (!quiet) {
            System.out.print(DIM + "\n[Enter — дальше]" + RESET);
            readLine();
        }
    }

    public static String bar(int value, int max, String color) {
        int width = 18;
        int filled = max > 0 ? (value * width + max - 1) / max : 0;
        return color + "█".repeat(filled) + "░".repeat(width - filled) + RESET + " " + value + "/" + max;
    }
}
