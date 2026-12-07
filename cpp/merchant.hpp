//
// ФАЙЛ merchant.hpp
//
#pragma once

#include "gold.hpp"
#include "item.hpp"

#include <cstddef>
#include <memory>
#include <string>
#include <string_view>
#include <vector>

namespace game
{

class BaseHero;

// Заготовка торговца: продаёт предметы героям за золото
class Merchant
{
public:
    Merchant(std::string_view name, Gold cash, int markupPercent);
    Merchant(const Merchant&)            = delete;
    Merchant(Merchant&&)                 = delete;
    Merchant& operator=(const Merchant&) = delete;
    Merchant& operator=(Merchant&&)      = delete;
    ~Merchant() noexcept;

    void AddToStock(const std::shared_ptr<Item>& item);

    // Цена для героя: базовая цена предмета плюс наценка торговца
    [[nodiscard]] Gold GetSellPrice(const Item& item) const;

    // Общая стоимость товара на прилавке по базовым ценам
    [[nodiscard]] Gold GetStockValue() const;

    // Продаёт предмет из слота прилавка.
    // Бросает исключение, если золота или места в инвентаре не хватает;
    // при этом ни герой, ни торговец не меняются
    void Sell(BaseHero& hero, std::size_t stockIndex);

    void PrintStock() const;

    [[nodiscard]] std::string_view GetName() const { return m_name; }
    [[nodiscard]] Gold GetCash() const { return m_cash; }
    [[nodiscard]] std::size_t GetStockSize() const { return m_stock.size(); }

private:
    std::string                        m_name;
    Gold                               m_cash;
    int                                m_markupPercent;
    std::vector<std::shared_ptr<Item>> m_stock{};
};

} // namespace game
