//
// ФАЙЛ squad.hpp
//
#pragma once

#include "combat.hpp"
#include "i_combatant.hpp"

#include <concepts>
#include <cstddef>
#include <memory>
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
        std::size_t count = 0;
        for (const auto& member : m_members)
        {
            if (member->IsAlive())
            {
                ++count;
            }
        }
        return count;
    }

    [[nodiscard]] bool IsDefeated() const
    {
        return CountAlive() == 0;
    }

    // Суммарный урон живых участников за один ход
    [[nodiscard]] int GetTotalAttackDamage() const
    {
        int total = 0;
        for (const auto& member : m_members)
        {
            if (member->IsAlive())
            {
                total += member->GetAttackDamage();
            }
        }
        return total;
    }

    // Индекс возвращает T&, а не ICombatant&: доступны все методы типа T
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
        for (auto& member : other.ReleaseAll())
        {
            m_members.push_back(std::move(member)); // unique_ptr<U> -> unique_ptr<T>
        }
    }

    // Выполнить действие над каждым участником. Func любая функция или лямбда
    template <std::invocable<T&> Func>
    void ForEach(Func&& func)
    {
        for (auto& member : m_members)
        {
            func(*member);
        }
    }

    // Сколько участников подходит под условие
    template <std::predicate<const T&> Pred>
    [[nodiscard]] std::size_t CountIf(Pred pred) const
    {
        std::size_t count = 0;
        for (const auto& member : m_members)
        {
            if (pred(*member))
            {
                ++count;
            }
        }
        return count;
    }
};

} // namespace game
