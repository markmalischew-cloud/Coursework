//
// ФАЙЛ merchant.hpp
//
#pragma once
#include "gold.hpp"
#include "item.hpp"

#include <cstddef>
#include <functional>
#include <map>
#include <memory>
#include <optional>
#include <string>
#include <string_view>
#include <vector>

namespace game
{

class BaseHero;

// Правило цены: по предмету возвращает, сколько за него просит торговец.
// Одна короткая функция, поэтому хранится как std::function и задаётся лямбдой
using PricePolicy = std::function<Gold(const Item&)>;

// Торговец продаёт предметы героям за золото
class Merchant
{
public:
    Merchant(std::string_view name, Gold cash, int markupPercent);

    Merchant(const Merchant&)            = delete;
    Merchant(Merchant&&)                 = delete;
    Merchant& operator=(const Merchant&) = delete;
    Merchant& operator=(Merchant&&)      = delete;

    ~Merchant() noexcept;

    // Ключ на прилавке: название предмета. Два предмета с одним названием не кладутся
    void AddToStock(const std::shared_ptr<Item>& item);

    // Поведение объекта меняется во время работы: новое правило цены заменяет прежнее
    void SetPricePolicy(PricePolicy policy);

    [[nodiscard]] Gold GetSellPrice(const Item& item) const;
    [[nodiscard]] Gold GetStockValue() const;              // по базовым ценам
    [[nodiscard]] Gold GetStockValueAtSellPrice() const;   // по ценам торговца

    // Продаёт предмет с прилавка по названию.
    // Бросает исключение, если товара нет, золота или места в инвентаре не хватает;
    // при этом ни герой, ни торговец не меняются
    void Sell(BaseHero& hero, std::string_view itemName);

    // Названия товаров, которые по карману покупателю с таким бюджетом
    [[nodiscard]] std::vector<std::string> GetAffordableNames(Gold budget) const;
    [[nodiscard]] std::optional<std::string> FindCheapest() const;
    // Убирает с прилавка все предметы такой редкости, возвращает их число
    std::size_t RemoveStockOfRarity(ItemRarity rarity);

    void PrintStock() const;

    [[nodiscard]] std::string_view GetName() const { return m_name; }
    [[nodiscard]] Gold GetCash() const { return m_cash; }
    [[nodiscard]] std::size_t GetStockSize() const { return m_stock.size(); }

private:
    std::string m_name;
    Gold        m_cash;
    int         m_markupPercent;

    // Нужен быстрый поиск товара по названию и вывод по алфавиту: std::map.
    // std::less<> позволяет искать по string_view без создания строки
    std::map<std::string, std::shared_ptr<Item>, std::less<>> m_stock{};
    PricePolicy                                               m_pricePolicy{};
};

} // namespace game
