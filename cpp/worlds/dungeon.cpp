#include "dungeon.hpp"

#include <algorithm>
#include <iostream>
#include <iterator>
#include <ranges>
#include <stdexcept>

namespace game
{

Dungeon::Dungeon(std::string_view name)
    : m_name{ name }
{
    if (m_name.empty())
    {
        throw std::invalid_argument{ "название подземелья не может быть пустым" };
    }
}

void Dungeon::AddEvent(std::unique_ptr<RoomEvent> event)
{
    if (!event)
    {
        throw std::invalid_argument{ "событие не задано" };
    }
    m_events.push_back(std::move(event));
}

void Dungeon::RunAll(BaseHero& hero)
{
    // Цикл здесь нужен: после каждого события нужно заново проверить, жив ли герой
    while (hero.IsAlive())
    {
        const auto next = std::ranges::find_if(m_events, [](const std::unique_ptr<RoomEvent>& event) {
            return !event->IsResolved();
        });
        if (next == m_events.end())
        {
            break;
        }
        (*next)->Resolve(hero);
    }
}

std::size_t Dungeon::CountPending() const
{
    return static_cast<std::size_t>(std::ranges::count_if(m_events, [](const auto& event) {
        return !event->IsResolved();
    }));
}

bool Dungeon::HasKind(std::string_view kind) const
{
    return std::ranges::any_of(m_events, [kind](const auto& event) { return event->GetKind() == kind; });
}

RoomEvent* Dungeon::FindFirst(std::string_view kind) const
{
    const auto it = std::ranges::find_if(m_events, [kind](const auto& event) {
        return event->GetKind() == kind;
    });
    return it == m_events.end() ? nullptr : it->get();
}

const RoomEvent* Dungeon::FindMostDangerous() const
{
    const auto it = std::ranges::max_element(m_events, [](const auto& left, const auto& right) {
        return left->GetDanger() < right->GetDanger();
    });
    return it == m_events.end() ? nullptr : it->get();
}

const RoomEvent* Dungeon::FindSafest() const
{
    const auto it = std::ranges::min_element(m_events, [](const auto& left, const auto& right) {
        return left->GetDanger() < right->GetDanger();
    });
    return it == m_events.end() ? nullptr : it->get();
}

std::vector<const RoomEvent*> Dungeon::GetPending() const
{
    auto pending = m_events
                 | std::views::filter([](const std::unique_ptr<RoomEvent>& event) { return !event->IsResolved(); })
                 | std::views::transform([](const std::unique_ptr<RoomEvent>& event) -> const RoomEvent* {
                       return event.get();
                   });
    std::vector<const RoomEvent*> result;
    std::ranges::copy(pending, std::back_inserter(result));
    return result;
}

std::vector<std::string> Dungeon::DescribePending() const
{
    const std::vector<const RoomEvent*> pending = GetPending();
    std::vector<std::string>            result;
    std::ranges::transform(pending, std::back_inserter(result), [](const RoomEvent* event) {
        return event->Describe();
    });
    return result;
}

void Dungeon::SortByDanger()
{
    // stable_sort сохраняет порядок событий одинаковой опасности
    std::ranges::stable_sort(m_events, [](const auto& left, const auto& right) {
        return left->GetDanger() < right->GetDanger();
    });
}

std::size_t Dungeon::RemoveResolved()
{
    // remove_if переставляет нужные элементы в начало и возвращает хвост;
    // сами элементы удаляет только erase
    const auto tail = std::ranges::remove_if(m_events, [](const std::unique_ptr<RoomEvent>& event) {
        return event->IsResolved();
    });
    const auto removed = static_cast<std::size_t>(std::ranges::distance(tail));
    m_events.erase(tail.begin(), tail.end());
    return removed;
}

} // namespace game
