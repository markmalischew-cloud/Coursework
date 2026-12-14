//
// ФАЙЛ inventory.hpp
//
#pragma once
#include "gold.hpp"
#include "item.hpp"

#include <cstddef>
#include <memory>
#include <optional>
#include <span>
#include <string>
#include <string_view>
#include <vector>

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

    // Перегрузка: три версии одного действия, версию выбирает компилятор по типу аргумента.
    // Каждая возвращает слот первого подходящего предмета
    [[nodiscard]] std::optional<std::size_t> FindItem(std::string_view part) const;   // по названию
    [[nodiscard]] std::optional<std::size_t> FindItem(ItemRarity rarity) const;       // по редкости
    [[nodiscard]] std::optional<std::size_t> FindItem(ItemType type) const;           // по типу

    // Суммарная цена всех предметов
    [[nodiscard]] Gold GetTotalValue() const;

    // Бросает std::out_of_range, если в слоте нет предмета
    [[nodiscard]] std::shared_ptr<Item> GetItem(std::size_t index) const;

    [[nodiscard]] std::size_t GetSize() const { return m_items.size(); }
    [[nodiscard]] static constexpr std::size_t GetCapacity() { return CAPACITY; }

    // ---- Лабораторная 7 ----

    // Окно на предметы: без копирования и без права менять состав инвентаря.
    // Действует, пока инвентарь не изменился
    [[nodiscard]] std::span<const std::shared_ptr<Item>> GetItems() const { return m_items; }

    // Самый дорогой и самый дешёвый предмет; nullptr, если инвентарь пуст
    [[nodiscard]] std::shared_ptr<Item> GetMostValuable() const;
    [[nodiscard]] std::shared_ptr<Item> GetCheapest() const;

    // Порядок: от дорогих к дешёвым, при равной цене по названию
    void SortByPrice();

    [[nodiscard]] std::vector<std::shared_ptr<Item>> GetAll() const;                       // копия всех
    [[nodiscard]] std::vector<std::shared_ptr<Item>> GetItemsOfType(ItemType type) const;  // копия подходящих
    [[nodiscard]] std::vector<std::string>           GetNames() const;
    [[nodiscard]] bool        HasItemOfType(ItemType type) const;
    [[nodiscard]] std::size_t CountAtLeast(ItemRarity minimum) const;

    // Возвращают, сколько предметов убрано
    std::size_t RemoveCheaperThan(Gold limit);
    std::size_t Discard(const std::shared_ptr<Item>& item);

private:
    template <typename Pred>
    [[nodiscard]] std::optional<std::size_t> FindSlot(Pred pred) const;

    static constexpr std::size_t CAPACITY = 20;

    // Предметов не больше CAPACITY, но обычно меньше, и порядок важен (номер слота),
    // поэтому vector: доступ по номеру быстрый, добавление в конец тоже
    std::vector<std::shared_ptr<Item>> m_items{};
};

} // namespace game
