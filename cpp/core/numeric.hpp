//
// ФАЙЛ numeric.hpp
//
#pragma once

#include <concepts>

namespace game
{

// Концепт: тип это целое число (кроме bool) или число с плавающей точкой
template <typename T>
concept Numeric = (std::integral<T> && !std::same_as<T, bool>) || std::floating_point<T>;

// Прибавляет к значению процентный бонус: 20 и 15% дают 23.
// Одна формула работает и для целых, и для дробных чисел,
// а строка или Gold отклоняются при компиляции
template <Numeric T>
[[nodiscard]] constexpr T ApplyPercent(T value, int percent)
{
    return static_cast<T>(value * (100 + percent) / 100);
}

} // namespace game
