//
// ФАЙЛ inventory.hpp
//
#pragma once

#include "gold.hpp"
#include "item.hpp"

#include <cstddef>
#include <memory>
#include <optional>
#include <string_view>

namespace game
{

class Inventory
{
public:
    Inventory();
    Inventory(const Inventory& other);
    Inventory(Inventory&& other) noexcept;
    Inventory& operator=(const Inventory& other);
    Inventory& operator=(Inventory&& other) noexcept;
    ~Inventory() noexcept;

    // Бросает исключение, если предмет добавить нельзя; инвентарь при этом не меняется
    void AddItem(const std::shared_ptr<Item>& item);
    std::shared_ptr<Item> RemoveItem(std::size_t index);
    void PrintItems() const;

    // Поиск предмета, в названии которого встречается подстрока
    // Перегрузка: три версии одного действия, версию выбирает компилятор по типу аргумента.
    // Каждая возвращает слот первого подходящего предмета
    [[nodiscard]] std::optional<std::size_t> FindItem(std::string_view part) const;   // по названию
    [[nodiscard]] std::optional<std::size_t> FindItem(ItemRarity rarity) const;       // по редкости
    [[nodiscard]] std::optional<std::size_t> FindItem(ItemType type) const;           // по типу

    // Суммарная цена всех предметов
    [[nodiscard]] Gold GetTotalValue() const;

    // Бросает std::out_of_range, если в слоте нет предмета
    [[nodiscard]] std::shared_ptr<Item> GetItem(std::size_t index) const;

    [[nodiscard]] std::size_t GetSize() const
    {
        return m_size;
    }

    [[nodiscard]] static constexpr std::size_t GetCapacity()
    {
        return CAPACITY;
    }

private:
    void Clear();

    static constexpr std::size_t CAPACITY = 20;

    std::shared_ptr<Item> m_items[CAPACITY]{};
    std::size_t           m_size{ 0 };
};

} // namespace game
