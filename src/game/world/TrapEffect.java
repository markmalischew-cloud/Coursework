//
// ФАЙЛ TrapEffect.java
//
package game;

/**
 * Ловушка сбрасывает один из параметров героя. У каждого вида потери свои данные,
 * а значение бывает ровно одного вида. В C++ это std::variant, в Java sealed interface с record.
 * Слово sealed перечисляет все допустимые виды, поэтому компилятор проверяет,
 * что switch обработал каждый (как std::visit).
 */
public sealed interface TrapEffect
        permits TrapEffect.LoseHealth, TrapEffect.LoseMana, TrapEffect.LoseGold, TrapEffect.LoseItem {

    record LoseHealth(int amount) implements TrapEffect {}

    record LoseMana(int amount) implements TrapEffect {}

    record LoseGold(Gold amount) implements TrapEffect {}

    /** У потери предмета своих данных нет: пропадает самый дешёвый. */
    record LoseItem() implements TrapEffect {}
}
