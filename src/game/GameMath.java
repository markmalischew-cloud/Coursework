package game;

public final class GameMath {

    private GameMath() {}

    // Обобщённый метод с ограничением типа: принимает Integer, Double, Long и другие числа,
    // а String или Gold не скомпилируются (они не наследники Number).
    // Арифметику над T написать нельзя, поэтому значение берётся через doubleValue(),
    // и результат всегда double. Это отличие от шаблона C++, где результат имеет тип T
    public static <T extends Number> double applyPercent(T value, int percent) {
        return value.doubleValue() * (100 + percent) / 100.0;
    }
}
