//
// ФАЙЛ Levels.java
//
package game;

import java.util.Arrays;
import java.util.List;

/**
 * Таблица уровней. Размер известен заранее и не меняется, поэтому обычный массив
 * (в C++ это std::array).
 */
public final class Levels {

    public static final int MAX_LEVEL = 10;

    // Элемент с номером i: сколько опыта нужно, чтобы достичь уровня i + 1
    private static final int[] XP_FOR_LEVEL = {0, 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200};

    private Levels() {}

    /** Уровень по накопленному опыту: сколько порогов таблицы уже пройдено. */
    public static int levelForExperience(int experience) {
        return (int) Arrays.stream(XP_FOR_LEVEL).filter(required -> experience >= required).count();
    }

    /**
     * Таблица как список только для чтения. Это копия значений: прямого аналога std::span
     * для массива в Java нет, а для списков его роль играет subList().
     */
    public static List<Integer> table() {
        return Arrays.stream(XP_FOR_LEVEL).boxed().toList();
    }
}
