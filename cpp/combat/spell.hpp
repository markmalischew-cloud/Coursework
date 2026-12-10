//
// ФАЙЛ spell.hpp
//
#pragma once

#include <stdexcept>
#include <string_view>

namespace game
{

enum class SpellElement
{
    eFire,
    eWater,
    eEarth,
    eAir
};

struct SpellInfo
{
    std::string_view name;
    int              damage;
    int              manaCost;
};

[[nodiscard]] constexpr SpellInfo GetSpellInfo(SpellElement element)
{
    switch (element)
    {
        case SpellElement::eFire:  return { "Огонь", 40, 80 };
        case SpellElement::eWater: return { "Вода", 25, 25 };
        case SpellElement::eEarth: return { "Земля", 30, 40 };
        case SpellElement::eAir:   return { "Воздух", 20, 20 };
    }
    throw std::invalid_argument{ "неизвестная стихия" };
}

// Статус-эффект, который заклинание может наложить: урон каждый ход и срок действия
struct SpellEffectInfo
{
    std::string_view name;
    int              damagePerTurn;
    int              turns;
};

[[nodiscard]] constexpr SpellEffectInfo GetSpellEffectInfo(SpellElement element)
{
    switch (element)
    {
        case SpellElement::eFire:  return { "горение", 5, 3 };
        case SpellElement::eWater: return { "промокание", 2, 2 };
        case SpellElement::eEarth: return { "оцепенение", 3, 2 };
        case SpellElement::eAir:   return { "удушье", 1, 3 };
    }
    throw std::invalid_argument{ "неизвестная стихия" };
}

} // namespace game
