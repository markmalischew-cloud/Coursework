//
// ФАЙЛ status_effect.hpp
//
#pragma once
#include "i_combatant.hpp"
#include "spell.hpp"

#include <cstddef>
#include <list>
#include <string_view>

namespace game
{

// Периодический эффект: каждый ход наносит урон, пока не кончится срок
class StatusEffect
{
public:
    StatusEffect(SpellElement element, int damagePerTurn, int turns);

    // Эффект, который накладывает заклинание этой стихии
    [[nodiscard]] static StatusEffect FromSpell(SpellElement element);

    [[nodiscard]] SpellElement     GetElement() const { return m_element; }
    [[nodiscard]] int              GetDamagePerTurn() const { return m_damagePerTurn; }
    [[nodiscard]] int              GetTurnsLeft() const { return m_turnsLeft; }
    [[nodiscard]] std::string_view GetName() const { return GetSpellEffectInfo(m_element).name; }
    [[nodiscard]] bool             IsExpired() const { return m_turnsLeft <= 0; }

    // Один ход действия: возвращает урон и уменьшает срок
    int Tick();
    // Повторное наложение не складывает урон, а только продлевает срок
    void Refresh(int turns);

private:
    SpellElement m_element;
    int          m_damagePerTurn;
    int          m_turnsLeft;
};

// Эффекты, действующие на одного участника боя.
// Они накладываются и снимаются по ходу боя в любом порядке, поэтому std::list:
// удаление из середины не сдвигает остальные элементы
class StatusEffects
{
public:
    // Правило 6: эффекты одной стихии не складываются, а лишь обновляют срок
    void Apply(const StatusEffect& effect);
    // Один ход: каждый эффект бьёт цель, затем истёкшие снимаются
    void Tick(ICombatant& target);
    // Снять эффект данной стихии; возвращает, был ли он
    bool Remove(SpellElement element);

    [[nodiscard]] bool        Has(SpellElement element) const;
    [[nodiscard]] int         GetDamagePerTurn() const;
    [[nodiscard]] std::size_t Size() const { return m_effects.size(); }
    [[nodiscard]] const std::list<StatusEffect>& GetAll() const { return m_effects; }

private:
    std::list<StatusEffect> m_effects{};
};

} // namespace game
