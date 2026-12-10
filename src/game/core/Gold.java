package game;

// Значимый класс: количество золота.
//
// В Java нельзя перегружать операторы (+, -, *, +=): для объектов они не работают,
// кроме + у String. Поэтому вместо операторов здесь методы plus, minus и times,
// а вместо сравнения операторами - compareTo и equals.
//
// record: неизменяемый класс. equals, hashCode и доступ к полю создаёт компилятор.
// Раз объект неизменяем, "+=" превращается в total = total.plus(x)
public record Gold(int amount) implements Comparable<Gold> {

    public static final Gold ZERO = new Gold(0);

    // Аналог operator+
    public Gold plus(Gold other) {
        return new Gold(amount + other.amount);
    }

    // Аналог operator-
    public Gold minus(Gold other) {
        return new Gold(amount - other.amount);
    }

    // Аналог operator*
    public Gold times(int count) {
        return new Gold(amount * count);
    }

    // Аналог operator<=>: порядок по количеству золота. Согласован с equals
    @Override
    public int compareTo(Gold other) {
        return Integer.compare(amount, other.amount);
    }

    // Аналог operator<<
    @Override
    public String toString() {
        return amount + " зол.";
    }
}
