#include "trap_effect.hpp"
#include "overloaded.hpp"

namespace game
{

void ApplyTrapEffect(BaseHero& hero, const TrapEffect& effect)
{
    std::visit(Overloaded{
        [&hero](const LoseHealth& loss) { hero.TakeDamage(loss.amount); },
        [&hero](const LoseMana& loss) { hero.DrainMana(loss.amount); },
        [&hero](const LoseGold& loss) { hero.ConfiscateGold(loss.amount); },
        [&hero](const LoseItem&) { hero.LoseCheapestItem(); },
    }, effect);
}

std::string DescribeTrapEffect(const TrapEffect& effect)
{
    return std::visit(Overloaded{
        [](const LoseHealth& loss) { return "потеря здоровья: " + std::to_string(loss.amount); },
        [](const LoseMana& loss) { return "потеря маны: " + std::to_string(loss.amount); },
        [](const LoseGold& loss) { return "потеря золота: " + std::to_string(loss.amount.GetAmount()); },
        [](const LoseItem&) { return std::string{ "потеря самого дешёвого предмета" }; },
    }, effect);
}

int GetTrapSeverity(const TrapEffect& effect)
{
    // Одна обобщённая лямбда на все виды: что у вида есть поле amount, то и берём.
    // if constexpr отбрасывает неподходящие ветки при компиляции
    return std::visit([](const auto& loss) {
        if constexpr (requires { loss.amount.GetAmount(); })
        {
            return loss.amount.GetAmount();
        }
        else if constexpr (requires { loss.amount; })
        {
            return loss.amount;
        }
        else
        {
            return 10; // потеря предмета: фиксированная тяжесть
        }
    }, effect);
}

} // namespace game
