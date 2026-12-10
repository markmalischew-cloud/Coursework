//
// ФАЙЛ trap_effect.hpp
//
#pragma once
#include "base_hero.hpp"
#include "gold.hpp"

#include <string>
#include <variant>

namespace game
{

// Ловушка сбрасывает один из параметров героя. У каждого вида потери свои данные,
// а значение бывает ровно одного вида, поэтому std::variant
struct LoseHealth
{
    int amount{ 0 };
};

struct LoseMana
{
    int amount{ 0 };
};

struct LoseGold
{
    Gold amount{};
};

struct LoseItem // у потери предмета своих данных нет: пропадает самый дешёвый
{
};

using TrapEffect = std::variant<LoseHealth, LoseMana, LoseGold, LoseItem>;

// Применить потерю к герою. Если забыть обработать один из видов, код не скомпилируется
void ApplyTrapEffect(BaseHero& hero, const TrapEffect& effect);

[[nodiscard]] std::string DescribeTrapEffect(const TrapEffect& effect);

// Числовая «тяжесть» потери (для сортировки ловушек): общая лямбда с auto
[[nodiscard]] int GetTrapSeverity(const TrapEffect& effect);

} // namespace game
