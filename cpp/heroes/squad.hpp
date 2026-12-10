//
// ФАЙЛ squad.hpp
//
#pragma once

#include "combat.hpp"
#include "i_combatant.hpp"

#include <algorithm>
#include <concepts>
#include <cstddef>
#include <memory>
#include <numeric>
#include <ranges>
#include <span>
#include <iterator>
#include <stdexcept>
#include <string>
#include <string_view>
#include <utility>
#include <vector>

namespace game
{

// Отряд участников боя. Отряду всё равно, кто в нём: герои или монстры.
// Важно только, чтобы они реализовывали контракт ICombatant.
// Это требование записано концептом std::derived_from
template <typename T>
requires std::derived_from<T, ICombatant>
class Squad
{
private:
    std::string                     m_name{};
    std::vector<std::unique_ptr<T>> m_members{};

public:
    explicit Squad(std::string_view name)
        : m_name{ name }
    {
        if (m_name.empty())
        {
            throw std::invalid_argument{ "название отряда не может быть пустым" };
        }
    }

    // ----- обычные методы: всё нужное задано параметром класса T -----

    void Add(std::unique_ptr<T> member)
    {
        if (!member)
        {
            throw std::invalid_argument{ "участник отряда не задан" };
        }
        m_members.push_back(std::move(member));
    }

    [[nodiscard]] std::string_view GetName() const
    {
        return m_name;
    }

    [[nodiscard]] std::size_t Size() const
    {
        return m_members.size();
    }

    // Метод интерфейса ICombatant вызывается у типа T без каких-либо проверок типа
    [[nodiscard]] std::size_t CountAlive() const
    {
        return static_cast<std::size_t>(std::ranges::count_if(m_members, IsAliveMember));
    }

    [[nodiscard]] bool IsDefeated() const
    {
        return !std::ranges::any_of(m_members, IsAliveMember);
    }

    // Суммарный урон живых: представление берёт только живых, затем преобразует в урон
    [[nodiscard]] int GetTotalAttackDamage() const
    {
        auto damages = m_members
                     | std::views::filter(IsAliveMember)
                     | std::views::transform([](const std::unique_ptr<T>& member) {
                           return member->GetAttackDamage();
                       });
        return std::accumulate(damages.begin(), damages.end(), 0);
    }

    // Самый сильный из живых; nullptr, если живых нет
    [[nodiscard]] const T* Strongest() const
    {
        auto alive = m_members | std::views::filter(IsAliveMember);
        const auto it = std::ranges::max_element(alive, [](const auto& left, const auto& right) {
            return left->GetAttackDamage() < right->GetAttackDamage();
        });
        return it == alive.end() ? nullptr : it->get();
    }

    // Имена живых участников
    [[nodiscard]] std::vector<std::string> GetAliveNames() const
    {
        auto names = m_members
                   | std::views::filter(IsAliveMember)
                   | std::views::transform([](const std::unique_ptr<T>& member) {
                         return std::string{ member->GetName() };
                     });
        std::vector<std::string> result;
        std::ranges::copy(names, std::back_inserter(result));
        return result;
    }

    // От сильных к слабым. После сортировки порядок участников изменился
    void SortByDamage()
    {
        std::ranges::sort(m_members, [](const auto& left, const auto& right) {
            return left->GetAttackDamage() > right->GetAttackDamage();
        });
    }

    // Убирает погибших, возвращает их число. Ссылки на участников после этого недействительны
    std::size_t RemoveDead()
    {
        return std::erase_if(m_members, [](const std::unique_ptr<T>& member) {
            return !member->IsAlive();
        });
    }

    // Окно на участников: смотреть можно, владеть и менять состав нельзя
    [[nodiscard]] std::span<const std::unique_ptr<T>> GetMembers() const
    {
        return m_members;
    }

    T& operator[](std::size_t index)
    {
        return *m_members.at(index); // at проверяет границы
    }

    const T& operator[](std::size_t index) const
    {
        return *m_members.at(index);
    }

    // Каждый живой участник атакует цель; Attack() работает через ICombatant
    void AttackAll(ICombatant& target)
    {
        // Ручной цикл оправдан: после каждой атаки цель могла погибнуть, нужен досрочный выход
        for (auto& member : m_members)
        {
            if (!target.IsAlive())
            {
                break;
            }
            if (member->IsAlive())
            {
                Attack(*member, target);
            }
        }
    }

    // Отдать всех участников и остаться пустым
    std::vector<std::unique_ptr<T>> ReleaseAll()
    {
        return std::exchange(m_members, {});
    }

    // ----- шаблонные методы: у каждого свой параметр шаблона, помимо T -----

    // Забрать всех из другого отряда. U должен быть наследником T:
    // Squad<BaseHero> примет воинов, а Squad<Warrior> не примет магов
    template <typename U>
    requires std::derived_from<U, T>
    void TakeAll(Squad<U>& other)
    {
        // Ручной цикл оправдан: каждый unique_ptr<U> перемещается в unique_ptr<T> с преобразованием
        for (auto& member : other.ReleaseAll())
        {
            m_members.push_back(std::move(member)); // unique_ptr<U> -> unique_ptr<T>
        }
    }

    // Выполнить действие над каждым участником. Func любая функция или лямбда
    template <std::invocable<T&> Func>
    void ForEach(Func&& func)
    {
        std::ranges::for_each(m_members, [&func](std::unique_ptr<T>& member) { func(*member); });
    }

    template <std::predicate<const T&> Pred>
    [[nodiscard]] std::size_t CountIf(Pred pred) const
    {
        return static_cast<std::size_t>(std::ranges::count_if(m_members, [&pred](const std::unique_ptr<T>& member) {
            return pred(*member);
        }));
    }

private:
    static bool IsAliveMember(const std::unique_ptr<T>& member)
    {
        return member->IsAlive();
    }
};

} // namespace game
