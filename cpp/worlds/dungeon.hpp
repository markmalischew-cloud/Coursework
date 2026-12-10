//
// ФАЙЛ dungeon.hpp
//
#pragma once
#include "base_hero.hpp"
#include "room_event.hpp"

#include <cstddef>
#include <memory>
#include <span>
#include <string>
#include <string_view>
#include <vector>

namespace game
{

// Подземелье: цепочка событий. События разных видов лежат в одном векторе
// как умные указатели на базовый класс RoomEvent, поэтому vector, а не массив объектов:
// объекты производных классов по значению в контейнере базового типа обрезались бы (срезка)
class Dungeon
{
public:
    explicit Dungeon(std::string_view name);

    void AddEvent(std::unique_ptr<RoomEvent> event);

    // Проходит неразрешённые события по порядку, пока герой жив
    void RunAll(BaseHero& hero);

    [[nodiscard]] std::size_t Size() const { return m_events.size(); }
    [[nodiscard]] std::size_t CountPending() const;
    [[nodiscard]] bool        HasKind(std::string_view kind) const;
    [[nodiscard]] RoomEvent*  FindFirst(std::string_view kind) const;
    [[nodiscard]] const RoomEvent* FindMostDangerous() const;
    [[nodiscard]] const RoomEvent* FindSafest() const;

    // Указатели на неразрешённые события. Они действительны, пока подземелье не изменилось
    [[nodiscard]] std::vector<const RoomEvent*> GetPending() const;
    // Описания неразрешённых событий
    [[nodiscard]] std::vector<std::string> DescribePending() const;

    void SortByDanger();            // от безопасных к опасным
    std::size_t RemoveResolved();   // возвращает, сколько событий убрано

    [[nodiscard]] std::span<const std::unique_ptr<RoomEvent>> GetEvents() const { return m_events; }
    [[nodiscard]] std::string_view GetName() const { return m_name; }

private:
    std::string                             m_name;
    std::vector<std::unique_ptr<RoomEvent>> m_events{};
};

} // namespace game
