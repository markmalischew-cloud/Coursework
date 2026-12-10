//
// ФАЙЛ room_event.hpp
//
#pragma once
#include "base_hero.hpp"
#include "item.hpp"
#include "monster.hpp"
#include "trap_effect.hpp"

#include <memory>
#include <string>
#include <string_view>
#include <vector>

namespace game
{

// Событие в комнате. Каждый вид события разрешается по-своему
class RoomEvent
{
public:
    virtual ~RoomEvent() = default;

    // Шаблонный метод: общая часть (повторно разрешить нельзя) и свой шаг у наследников
    void Resolve(BaseHero& hero);

    [[nodiscard]] bool IsResolved() const { return m_resolved; }
    [[nodiscard]] virtual std::string_view GetKind() const = 0;
    [[nodiscard]] virtual std::string Describe() const = 0;
    // Насколько событие опасно для героя: чем больше, тем хуже
    [[nodiscard]] virtual int GetDanger() const = 0;

private:
    virtual void DoResolve(BaseHero& hero) = 0;

    bool m_resolved{ false };
};

// Ловушка: если удачи героя не хватает, он теряет что-то из параметров
class TrapEvent final : public RoomEvent
{
public:
    TrapEvent(TrapEffect effect, int luckToAvoid);

    [[nodiscard]] std::string_view GetKind() const override { return "ловушка"; }
    [[nodiscard]] std::string Describe() const override;
    [[nodiscard]] int GetDanger() const override { return GetTrapSeverity(m_effect); }

private:
    void DoResolve(BaseHero& hero) override;

    TrapEffect m_effect;
    int        m_luckToAvoid;
};

// Сундук: герой забирает лучшую добычу; чем выше удача, тем больше предметов
class ChestEvent final : public RoomEvent
{
public:
    explicit ChestEvent(std::vector<std::shared_ptr<Item>> loot);

    [[nodiscard]] std::string_view GetKind() const override { return "сундук"; }
    [[nodiscard]] std::string Describe() const override;
    [[nodiscard]] int GetDanger() const override { return 0; }

private:
    void DoResolve(BaseHero& hero) override;

    std::vector<std::shared_ptr<Item>> m_loot;
};

// Место отдыха: восстанавливает здоровье и ману
class RestEvent final : public RoomEvent
{
public:
    explicit RestEvent(int restorePercent);

    [[nodiscard]] std::string_view GetKind() const override { return "отдых"; }
    [[nodiscard]] std::string Describe() const override;
    [[nodiscard]] int GetDanger() const override { return 0; }

private:
    void DoResolve(BaseHero& hero) override;

    int m_restorePercent;
};

// Монстр: простой бой до победы одной из сторон или до бегства монстра
class MonsterEvent final : public RoomEvent
{
public:
    MonsterEvent(std::unique_ptr<Monster> monster, int experienceReward);

    [[nodiscard]] std::string_view GetKind() const override { return "монстр"; }
    [[nodiscard]] std::string Describe() const override;
    [[nodiscard]] int GetDanger() const override;

private:
    void DoResolve(BaseHero& hero) override;

    std::unique_ptr<Monster> m_monster;
    int                      m_experienceReward;
};

} // namespace game
