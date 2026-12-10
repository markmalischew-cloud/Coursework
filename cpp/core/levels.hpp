//
// ФАЙЛ levels.hpp
//
#pragma once
#include <algorithm>
#include <array>
#include <span>

namespace game
{

inline constexpr int MAX_LEVEL = 10;

// Таблица уровней: размер известен при компиляции и не меняется, поэтому std::array.
// Элемент с номером i: сколько опыта нужно, чтобы достичь уровня i + 1
inline constexpr std::array<int, MAX_LEVEL> XP_FOR_LEVEL{
    0, 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200
};

// Уровень героя по накопленному опыту: сколько порогов таблицы уже пройдено
[[nodiscard]] constexpr int LevelForExperience(int experience)
{
    return static_cast<int>(std::ranges::count_if(XP_FOR_LEVEL, [experience](int required) {
        return experience >= required;
    }));
}

// Таблицу отдаём как span: получатель видит элементы, но не владеет ими и не меняет их
[[nodiscard]] constexpr std::span<const int> GetLevelTable()
{
    return XP_FOR_LEVEL;
}

} // namespace game
