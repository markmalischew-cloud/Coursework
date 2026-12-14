#include "inventory.hpp"
#include "game_error.hpp"

#include <algorithm>
#include <iostream>
#include <iterator>
#include <numeric>
#include <stdexcept>
#include <string>
#include <utility>

namespace game
{

Inventory::Inventory()
{
    m_items.reserve(CAPACITY);
    std::cout << "[Инвентарь] Создан\n";
}

Inventory::Inventory(const Inventory& other)
    : m_items{ other.m_items }
{
    m_items.reserve(CAPACITY);
    std::cout << "[Инвентарь] Скопирован (предметов: " << m_items.size() << ")\n";
}

Inventory::Inventory(Inventory&& other) noexcept
    : m_items{ std::move(other.m_items) }
{
    other.m_items.clear(); // после перемещения источник гарантированно пуст
    std::cout << "[Инвентарь] Перемещён (предметов: " << m_items.size() << ")\n";
}

Inventory& Inventory::operator=(const Inventory& other)
{
    if (this == &other)
    {
        return *this;
    }
    m_items = other.m_items;
    return *this;
}

Inventory& Inventory::operator=(Inventory&& other) noexcept
{
    if (this == &other)
    {
        return *this;
    }
    m_items = std::move(other.m_items);
    other.m_items.clear();
    return *this;
}

Inventory::~Inventory() noexcept
{
    std::cout << "[Инвентарь] Уничтожен\n";
}

void Inventory::AddItem(const std::shared_ptr<Item>& item)
{
    if (!item)
    {
        throw std::invalid_argument{ "предмет не задан" };
    }
    if (std::ranges::find(m_items, item) != m_items.end())
    {
        throw std::invalid_argument{ "этот предмет уже лежит в инвентаре" };
    }
    if (m_items.size() >= CAPACITY)
    {
        throw InventoryFullError{ CAPACITY };
    }
    m_items.push_back(item);
}

std::shared_ptr<Item> Inventory::RemoveItem(std::size_t index)
{
    if (index >= m_items.size())
    {
        throw std::out_of_range{ "неверный индекс слота: " + std::to_string(index) };
    }
    const auto position = m_items.begin() + static_cast<std::ptrdiff_t>(index);
    std::shared_ptr<Item> removed = std::move(*position);
    m_items.erase(position); // последующие предметы сдвигаются на слот влево
    return removed;
}

std::shared_ptr<Item> Inventory::GetItem(std::size_t index) const
{
    if (index >= m_items.size())
    {
        throw std::out_of_range{ "в слоте " + std::to_string(index) + " нет предмета" };
    }
    return m_items[index];
}

template <typename Pred>
std::optional<std::size_t> Inventory::FindSlot(Pred pred) const
{
    const auto found = std::ranges::find_if(m_items, [&pred](const std::shared_ptr<Item>& item) {
        return pred(*item);
    });
    if (found == m_items.end())
    {
        return std::nullopt;
    }
    return static_cast<std::size_t>(std::distance(m_items.begin(), found));
}

std::optional<std::size_t> Inventory::FindItem(std::string_view part) const
{
    return FindSlot([part](const Item& item) {
        return item.GetName().find(part) != std::string_view::npos;
    });
}

std::optional<std::size_t> Inventory::FindItem(ItemRarity rarity) const
{
    return FindSlot([rarity](const Item& item) { return item.GetRarity() == rarity; });
}

std::optional<std::size_t> Inventory::FindItem(ItemType type) const
{
    return FindSlot([type](const Item& item) { return item.GetType() == type; });
}

Gold Inventory::GetTotalValue() const
{
    return std::accumulate(m_items.begin(), m_items.end(), Gold{},
                           [](Gold sum, const std::shared_ptr<Item>& item) {
                               return sum + item->GetPrice();
                           });
}

std::shared_ptr<Item> Inventory::GetMostValuable() const
{
    const auto it = std::ranges::max_element(m_items, [](const auto& left, const auto& right) {
        return left->GetPrice() < right->GetPrice();
    });
    return it == m_items.end() ? nullptr : *it;
}

std::shared_ptr<Item> Inventory::GetCheapest() const
{
    const auto it = std::ranges::min_element(m_items, [](const auto& left, const auto& right) {
        return left->GetPrice() < right->GetPrice();
    });
    return it == m_items.end() ? nullptr : *it;
}

void Inventory::SortByPrice()
{
    // Правило сравнения: «левый строго раньше правого»
    std::ranges::sort(m_items, [](const auto& left, const auto& right) {
        if (left->GetPrice() != right->GetPrice())
        {
            return left->GetPrice() > right->GetPrice();
        }
        return left->GetName() < right->GetName();
    });
}

std::vector<std::shared_ptr<Item>> Inventory::GetAll() const
{
    std::vector<std::shared_ptr<Item>> copy;
    std::ranges::copy(m_items, std::back_inserter(copy));
    return copy;
}

std::vector<std::shared_ptr<Item>> Inventory::GetItemsOfType(ItemType type) const
{
    std::vector<std::shared_ptr<Item>> result;
    std::ranges::copy_if(m_items, std::back_inserter(result), [type](const auto& item) {
        return item->GetType() == type;
    });
    return result;
}

std::vector<std::string> Inventory::GetNames() const
{
    std::vector<std::string> names;
    std::ranges::transform(m_items, std::back_inserter(names), [](const auto& item) {
        return std::string{ item->GetName() };
    });
    return names;
}

bool Inventory::HasItemOfType(ItemType type) const
{
    return std::ranges::any_of(m_items, [type](const auto& item) { return item->GetType() == type; });
}

std::size_t Inventory::CountAtLeast(ItemRarity minimum) const
{
    return static_cast<std::size_t>(std::ranges::count_if(m_items, [minimum](const auto& item) {
        return item->GetRarity() >= minimum;
    }));
}

std::size_t Inventory::RemoveCheaperThan(Gold limit)
{
    return std::erase_if(m_items, [limit](const auto& item) { return item->GetPrice() < limit; });
}

std::size_t Inventory::Discard(const std::shared_ptr<Item>& item)
{
    return std::erase(m_items, item);
}

void Inventory::PrintItems() const
{
    std::cout << "--- Инвентарь (" << m_items.size() << "/" << CAPACITY << ") ---\n";
    for (std::size_t slot = 0; slot < m_items.size(); ++slot) // номер слота нужен в выводе
    {
        std::cout << " Слот " << slot << ": " << m_items[slot]->GetName()
                  << ", цена " << m_items[slot]->GetPrice()
                  << " (владельцев: " << m_items[slot].use_count() << ")\n";
    }
}

} // namespace game
