# Лабораторная работа 7. Контейнеры, алгоритмы и лямбда-функции (C++)

Проект «Пошаговое текстовое подземелье». Продолжение ЛР 6.

## Сборка и запуск

Стандарт C++20, компилятор g++ 11 или новее (проверено на g++ 13).

```
cd cpp
g++ -std=c++20 -Wall -Wextra -Wpedantic -o app *.cpp
./app
```

Проверка с санитайзерами:

```
g++ -std=c++20 -Wall -Wextra -Wpedantic -fsanitize=address,undefined -g -o app *.cpp
```

## Что где лежит

| Контейнер | Где | Зачем |
|---|---|---|
| `std::array` | `levels.hpp` | таблица опыта по уровням: размер 10 известен при компиляции |
| `std::vector` | `Inventory`, `Squad<T>`, `Dungeon` | предметы по слотам; отряд (герои разных классов); события комнат |
| `std::list` | `StatusEffects` | статус-эффекты накладываются и снимаются по ходу боя |
| `std::map` | `Merchant` | прилавок: поиск товара по названию, вывод по алфавиту |
| `std::span` | `Inventory::GetItems`, `Squad::GetMembers`, `Dungeon::GetEvents`, `TotalPrice`, `Sum` | окно на чужие данные без копирования |

`std::variant` и `std::visit`: `trap_effect.hpp/.cpp` (потери при ловушке).
`std::function` в поле: `Merchant::m_pricePolicy` (правило цены), `LambdaTactic` (тактика монстра).

Алгоритмы: см. методы `Inventory`, `Squad`, `Dungeon`, `Merchant`, `StatusEffects`
и раздел 2 вывода программы.
