#include "status_effect.hpp"

#include <algorithm>
#include <iostream>
#include <numeric>
#include <stdexcept>

namespace game
{

StatusEffect::StatusEffect(SpellElement element, int damagePerTurn, int turns)
    : m_element{ element }
    , m_damagePerTurn{ damagePerTurn }
    , m_turnsLeft{ turns }
{
    if (m_damagePerTurn < 0 || m_turnsLeft <= 0)
    {
        throw std::invalid_argument{ "урон эффекта не может быть отрицательным, срок должен быть положительным" };
    }
}

StatusEffect StatusEffect::FromSpell(SpellElement element)
{
    const SpellEffectInfo info = GetSpellEffectInfo(element);
    return StatusEffect{ element, info.damagePerTurn, info.turns };
}

int StatusEffect::Tick()
{
    --m_turnsLeft;
    return m_damagePerTurn;
}

void StatusEffect::Refresh(int turns)
{
    m_turnsLeft = std::max(m_turnsLeft, turns);
}

void StatusEffects::Apply(const StatusEffect& effect)
{
    const auto same = std::ranges::find_if(m_effects, [&effect](const StatusEffect& current) {
        return current.GetElement() == effect.GetElement();
    });
    if (same != m_effects.end())
    {
        same->Refresh(effect.GetTurnsLeft());
        std::cout << "[Эффект] " << effect.GetName() << " уже действует: срок обновлён до "
                  << same->GetTurnsLeft() << " (урон не складывается)\n";
        return;
    }
    m_effects.push_back(effect);
    std::cout << "[Эффект] наложено: " << effect.GetName() << " (" << effect.GetDamagePerTurn()
              << " в ход, ходов: " << effect.GetTurnsLeft() << ")\n";
}

void StatusEffects::Tick(ICombatant& target)
{
    // Лямбда захватывает target по ссылке: она живёт только внутри этого вызова
    std::ranges::for_each(m_effects, [&target](StatusEffect& effect) {
        const int damage = effect.Tick();
        std::cout << "[Эффект] " << effect.GetName() << " жжёт " << target.GetName() << "\n";
        target.TakeDamage(damage);
    });
    const auto removed = std::erase_if(m_effects, [](const StatusEffect& effect) {
        return effect.IsExpired();
    });
    if (removed > 0)
    {
        std::cout << "[Эффект] закончилось эффектов: " << removed << "\n";
    }
}

bool StatusEffects::Remove(SpellElement element)
{
    return std::erase_if(m_effects, [element](const StatusEffect& effect) {
               return effect.GetElement() == element;
           }) > 0;
}

bool StatusEffects::Has(SpellElement element) const
{
    return std::ranges::any_of(m_effects, [element](const StatusEffect& effect) {
        return effect.GetElement() == element;
    });
}

int StatusEffects::GetDamagePerTurn() const
{
    return std::accumulate(m_effects.begin(), m_effects.end(), 0,
                           [](int sum, const StatusEffect& effect) {
                               return sum + effect.GetDamagePerTurn();
                           });
}

} // namespace game
