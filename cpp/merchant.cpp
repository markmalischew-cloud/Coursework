//
// ФАЙЛ merchant.cpp
//

#include "merchant.hpp"

#include "base_hero.hpp"
#include "game_error.hpp"
#include "numeric.hpp"

#include <iostream>
#include <stdexcept>

namespace game
{

Merchant::Merchant(std::string_view name, Gold cash, int markupPercent)
    : m_name{ name }
    , m_cash{ cash }
    , m_markupPercent{ markupPercent }
{
    if (m_name.empty())
    {
        throw std::invalid_argument{ "имя торговца не может быть пустым" };
    }

    if (m_cash < Gold{})
    {
        throw std::invalid_argument{ "касса торговца не может быть отрицательной" };
    }

    if (m_markupPercent < 0)
    {
        throw std::invalid_argument{ "наценка не может быть отрицательной" };
    }

    std::cout << "[Торговец] Создан: " << m_name << " (наценка " << m_markupPercent
              << "%, касса " << m_cash << ")\n";
}

Merchant::~Merchant() noexcept
{
    std::cout << "[Торговец] Уничтожен: " << m_name << "\n";
}

void Merchant::AddToStock(const std::shared_ptr<Item>& item)
{
    if (!item)
    {
        throw std::invalid_argument{ "товар не задан" };
    }
    m_stock.push_back(item);
}

Gold Merchant::GetSellPrice(const Item& item) const
{
    // Шаблонная функция считает наценку по целому числу золотых
    return Gold{ ApplyPercent(item.GetPrice().GetAmount(), m_markupPercent) };
}

Gold Merchant::GetStockValue() const
{
    Gold total{};
    for (const auto& item : m_stock)
    {
        total += item->GetPrice();
    }
    return total;
}

void Merchant::Sell(BaseHero& hero, std::size_t stockIndex)
{
    if (stockIndex >= m_stock.size())
    {
        throw std::out_of_range{ "на прилавке нет товара в слоте " + std::to_string(stockIndex) };
    }

    const std::shared_ptr<Item> item = m_stock[stockIndex];
    const Gold price = GetSellPrice(*item);

    std::cout << "[Торговец] " << m_name << " продаёт \"" << item->GetName()
              << "\" герою " << hero.GetName() << " за " << price << "\n";

    // Все проверки идут до изменений: гарантия "всё или ничего"
    if (hero.GetGold() < price)
    {
        throw NotEnoughGoldError{ price.GetAmount(), hero.GetGold().GetAmount() };
    }

    hero.PickUpItem(item);   // может бросить исключение: тогда золото ещё не тронуто
    hero.SpendGold(price);   // золота хватает: проверено выше
    m_cash += price;

    m_stock.erase(m_stock.begin() + static_cast<std::ptrdiff_t>(stockIndex));
    std::cout << "[Торговец] Сделка завершена, касса: " << m_cash << "\n";
}

void Merchant::PrintStock() const
{
    std::cout << "--- Прилавок: " << m_name << " ---\n";
    for (std::size_t i = 0; i < m_stock.size(); ++i)
    {
        std::cout << " Слот " << i << ": " << m_stock[i]->GetName()
                  << ", цена " << GetSellPrice(*m_stock[i]) << "\n";
    }
}

} // namespace game
