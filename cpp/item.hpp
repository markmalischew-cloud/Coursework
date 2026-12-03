//
// ФАЙЛ item.hpp
//
#pragma once

#include "gold.hpp"

#include <compare>
#include <cstdint>
#include <string>
#include <string_view>

namespace game
{

enum class ItemType
{
    eWeapon,
    eArmor,
    eConsumable,
    eTreasure
};

enum class ItemRarity
{
    eCommon = 1,
    eUncommon = 2,
    eRare = 3,
    eEpic = 4,
    eLegendary = 5
};

class Item
{
public:
    Item(std::string_view name, ItemType type, ItemRarity rarity, Gold price);
    Item(const Item&)            = delete;
    Item(Item&&)                 = delete;
    Item& operator=(const Item&) = delete;
    Item& operator=(Item&&)      = delete;
    ~Item() noexcept;

    // Предметы равны, если совпали все поля: это сравнение по значению, а не по адресу
    bool operator==(const Item&) const = default;

    // Порядок: сначала редкость, затем цена, затем название, затем тип.
    // Эквивалентными предметы считаются только при совпадении всех полей,
    // поэтому <=> не противоречит ==
    std::strong_ordering operator<=>(const Item& other) const
    {
        if (const auto result = m_rarity <=> other.m_rarity; result != 0)
        {
            return result;
        }
        if (const auto result = m_price <=> other.m_price; result != 0)
        {
            return result;
        }
        if (const auto result = m_name <=> other.m_name; result != 0)
        {
            return result;
        }
        return m_type <=> other.m_type;
    }

    [[nodiscard]] std::string_view GetName() const
    {
        return m_name;
    }

    [[nodiscard]] ItemType GetType() const
    {
        return m_type;
    }

    [[nodiscard]] ItemRarity GetRarity() const
    {
        return m_rarity;
    }

    [[nodiscard]] Gold GetPrice() const
    {
        return m_price;
    }

private:
    std::string m_name{};
    ItemType    m_type{};
    ItemRarity  m_rarity{};
    Gold        m_price{};
};

} // namespace game
