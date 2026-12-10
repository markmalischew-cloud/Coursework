# Лабораторная работа 7. Коллекции, Stream API и лямбда-выражения (Java)

Проект «Пошаговое текстовое подземелье». Продолжение ЛР 6. Нужна Java 21 или новее
(`switch` по типу с `sealed interface` и `record`).

## Сборка и запуск

Из папки `src`:

```
javac -encoding UTF-8 -d out game/*.java
java -Dstdout.encoding=UTF-8 -cp out game.Main
```

## Что где лежит

| C++ | Java | Где |
|---|---|---|
| `std::array` | массив `int[]` | `Levels.java` |
| `std::vector` | `ArrayList` | `Inventory`, `Squad`, `Dungeon` |
| `std::list` | `LinkedList` | `StatusEffects` |
| `std::map` | `TreeMap` | `Merchant` |
| `std::span` | `List.subList`, `Collections.unmodifiableList` | `Inventory.getItems`, `Squad.getMembers`, `Dungeon.getEvents` |
| `std::variant` + `std::visit` | `sealed interface` + `record` + `switch` | `TrapEffect`, `TrapEffects` |
| `std::function` в поле | `Function<T, R>` | `Merchant.pricePolicy`, `LambdaTactic` |
| обобщённая лямбда | обобщённый метод | `Main.printAll<T>` |
