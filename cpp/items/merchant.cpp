#include "merchant.hpp"
#include "base_hero.hpp"
#include "game_error.hpp"
#include "numeric.hpp"

#include <algorithm>
#include <iostream>
#include <iterator>
#include <numeric>
#include <ranges>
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

    // Правило по умолчанию: базовая цена плюс наценка.
    // Наценка захвачена ПО ЗНАЧЕНИЮ: у лямбды своя копия, она не зависит от объекта торговца
    m_pricePolicy = [markup = m_markupPercent](const Item& item) {
        return Gold{ ApplyPercent(item.GetPrice().GetAmount(), markup) };
    };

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
    const bool inserted = m_stock.emplace(std::string{ item->GetName() }, item).second;
    if (!inserted)
    {
        throw std::invalid_argument{ "товар \"" + std::string{ item->GetName() } + "\" уже на прилавке" };
    }
}

void Merchant::SetPricePolicy(PricePolicy policy)
{
    if (!policy) // пустой std::function при вызове бросил бы std::bad_function_call
    {
        throw std::invalid_argument{ "правило цены не задано" };
    }
    m_pricePolicy = std::move(policy);
    std::cout << "[Торговец] " << m_name << " меняет правило цены\n";
}

Gold Merchant::GetSellPrice(const Item& item) const
{
    return m_pricePolicy(item);
}

Gold Merchant::GetStockValue() const
{
    return std::accumulate(m_stock.begin(), m_stock.end(), Gold{}, [](Gold sum, const auto& entry) {
        return sum + entry.second->GetPrice();
    });
}

Gold Merchant::GetStockValueAtSellPrice() const
{
    // [this]: лямбде нужен метод GetSellPrice и правило цены самого торговца.
    // Лямбда живёт только внутри вызова, поэтому указатель на объект не повиснет
    return std::accumulate(m_stock.begin(), m_stock.end(), Gold{}, [this](Gold sum, const auto& entry) {
        return sum + GetSellPrice(*entry.second);
    });
}

void Merchant::Sell(BaseHero& hero, std::string_view itemName)
{
    const auto entry = m_stock.find(itemName);
    if (entry == m_stock.end())
    {
        throw std::out_of_range{ "на прилавке нет товара \"" + std::string{ itemName } + "\"" };
    }

    const std::shared_ptr<Item> item = entry->second;
    const Gold price = GetSellPrice(*item);
    std::cout << "[Торговец] " << m_name << " продаёт \"" << item->GetName()
              << "\" герою " << hero.GetName() << " за " << price << "\n";

    if (hero.GetGold() < price)
    {
        throw NotEnoughGoldError{ price.GetAmount(), hero.GetGold().GetAmount() };
    }

    hero.PickUpItem(item);   // может бросить исключение: тогда золото ещё не тронуто
    hero.SpendGold(price);   // золота хватает: проверено выше
    m_cash += price;
    m_stock.erase(entry);    // entry больше не используем: итератор после erase недействителен

    std::cout << "[Торговец] Сделка завершена, касса: " << m_cash << "\n";
}

std::vector<std::string> Merchant::GetAffordableNames(Gold budget) const
{
    // [this, budget]: this нужен для GetSellPrice, бюджет копируется
    auto affordable = [this, budget](const auto& entry) {
        return GetSellPrice(*entry.second) <= budget;
    };
    auto names = m_stock | std::views::filter(affordable) | std::views::keys;

    std::vector<std::string> result;
    std::ranges::copy(names, std::back_inserter(result));
    return result;
}

std::optional<std::string> Merchant::FindCheapest() const
{
    const auto it = std::ranges::min_element(m_stock, [this](const auto& left, const auto& right) {
        return GetSellPrice(*left.second) < GetSellPrice(*right.second);
    });
    if (it == m_stock.end())
    {
        return std::nullopt;
    }
    return it->first;
}

std::size_t Merchant::RemoveStockOfRarity(ItemRarity rarity)
{
    return std::erase_if(m_stock, [rarity](const auto& entry) {
        return entry.second->GetRarity() == rarity;
    });
}

void Merchant::PrintStock() const
{
    std::cout << "--- Прилавок: " << m_name << " ---\n";
    std::ranges::for_each(m_stock, [this](const auto& entry) {
        std::cout << " " << entry.first << ", цена " << GetSellPrice(*entry.second) << "\n";
    });
}

} // namespace game
