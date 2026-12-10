#include "room_event.hpp"
#include "combat.hpp"
#include "game_error.hpp"

#include <algorithm>
#include <iostream>
#include <ranges>
#include <stdexcept>

namespace game
{

void RoomEvent::Resolve(BaseHero& hero)
{
    if (m_resolved)
    {
        throw std::logic_error{ "событие уже разрешено" };
    }
    std::cout << "\n[Комната] " << hero.GetName() << " встречает: " << Describe() << "\n";
    DoResolve(hero);
    m_resolved = true;
}

TrapEvent::TrapEvent(TrapEffect effect, int luckToAvoid)
    : m_effect{ std::move(effect) }
    , m_luckToAvoid{ luckToAvoid }
{
    if (m_luckToAvoid < 0)
    {
        throw std::invalid_argument{ "порог удачи не может быть отрицательным" };
    }
}

std::string TrapEvent::Describe() const
{
    return "ловушка (" + DescribeTrapEffect(m_effect) + ", удача для обхода: "
           + std::to_string(m_luckToAvoid) + ")";
}

void TrapEvent::DoResolve(BaseHero& hero)
{
    if (hero.GetLuck() >= m_luckToAvoid)
    {
        std::cout << "[Ловушка] удачи хватило (" << hero.GetLuck() << "), ловушка обезврежена\n";
        return;
    }
    std::cout << "[Ловушка] удачи не хватило (" << hero.GetLuck() << " из " << m_luckToAvoid << ")\n";
    ApplyTrapEffect(hero, m_effect);
}

ChestEvent::ChestEvent(std::vector<std::shared_ptr<Item>> loot)
    : m_loot{ std::move(loot) }
{
}

std::string ChestEvent::Describe() const
{
    return "сундук (предметов: " + std::to_string(m_loot.size()) + ")";
}

void ChestEvent::DoResolve(BaseHero& hero)
{
    // Сначала самое ценное
    std::ranges::sort(m_loot, [](const auto& left, const auto& right) {
        return left->GetPrice() > right->GetPrice();
    });

    const std::size_t count = std::min(m_loot.size(), static_cast<std::size_t>(1 + hero.GetLuck() / 10));
    std::cout << "[Сундук] удача " << hero.GetLuck() << ": герой заберёт предметов: " << count << "\n";

    auto best = m_loot | std::views::take(static_cast<std::ptrdiff_t>(count));
    std::ranges::for_each(best, [&hero](const std::shared_ptr<Item>& item) {
        try
        {
            hero.PickUpItem(item);
        }
        catch (const std::exception& error)
        {
            std::cout << "[Сундук] не удалось взять \"" << item->GetName() << "\": " << error.what() << "\n";
        }
    });
}

RestEvent::RestEvent(int restorePercent)
    : m_restorePercent{ restorePercent }
{
    if (m_restorePercent < 0 || m_restorePercent > 100)
    {
        throw std::invalid_argument{ "доля восстановления должна быть от 0 до 100 процентов" };
    }
}

std::string RestEvent::Describe() const
{
    return "место отдыха (восстановление " + std::to_string(m_restorePercent) + "%)";
}

void RestEvent::DoResolve(BaseHero& hero)
{
    hero.Heal(hero.GetMaxHealth() * m_restorePercent / 100);
    hero.RestoreMana(hero.GetMaxMana() * m_restorePercent / 100);
}

MonsterEvent::MonsterEvent(std::unique_ptr<Monster> monster, int experienceReward)
    : m_monster{ std::move(monster) }
    , m_experienceReward{ experienceReward }
{
    if (!m_monster)
    {
        throw std::invalid_argument{ "монстр не задан" };
    }
    if (m_experienceReward <= 0)
    {
        throw std::invalid_argument{ "награда опытом должна быть больше нуля" };
    }
}

std::string MonsterEvent::Describe() const
{
    return "монстр " + std::string{ m_monster->GetName() };
}

int MonsterEvent::GetDanger() const
{
    return m_monster->GetHealth() + m_monster->GetAttackDamage() * 2;
}

void MonsterEvent::DoResolve(BaseHero& hero)
{
    hero.EnterCombat();
    while (hero.IsAlive() && m_monster->IsAlive())
    {
        Attack(hero, *m_monster);
        if (!m_monster->IsAlive())
        {
            break;
        }
        m_monster->TickEffects();
        if (!m_monster->IsAlive())
        {
            break;
        }
        const MonsterAction action = m_monster->ChooseAction();
        if (action != MonsterAction::eAttack)
        {
            std::cout << "[Бой] " << m_monster->GetName() << " решает: " << ToString(action) << "\n";
            break;
        }
        Attack(*m_monster, hero);
        hero.TickEffects();
    }
    hero.LeaveCombat();

    if (hero.IsAlive() && !m_monster->IsAlive())
    {
        hero.GainExperience(m_experienceReward);
    }
}

} // namespace game
