//
// ФАЙЛ base_hero.cpp
//

#include "base_hero.hpp"

#include "game_error.hpp"
#include "numeric.hpp"

#include <algorithm>
#include <iostream>
#include <ostream>
#include <stdexcept>
#include <utility>

namespace game
{

BaseHero::BaseHero(std::string_view name, int health, int mana, int luck, int gold)
    : m_name{ name }
    , m_health{ health }
    , m_mana{ mana }
    , m_luck{ luck }
    , m_gold{ gold }
    , m_maxHealth{ health }
    , m_maxMana{ mana }
{
    // Раньше неверные значения молча заменялись, теперь это исключение.
    // Если оно вылетит, Inventory уже создан и будет уничтожен автоматически
    if (m_name.empty())
    {
        throw std::invalid_argument{ "имя героя не может быть пустым" };
    }

    if (m_health <= 0)
    {
        throw std::invalid_argument{ "здоровье героя должно быть больше нуля" };
    }

    if (m_mana < 0 || m_luck < 0 || m_gold < Gold{})
    {
        throw std::invalid_argument{ "мана, удача и золото не могут быть отрицательными" };
    }

    // Номер выдаётся только когда герой точно создан
    m_id = NextId();

    std::cout << "[Герой] Создан: " << m_name << " (№" << m_id << ")\n";
}

// Копия это новый герой: свой номер, общая комната, свой инвентарь, не в бою
BaseHero::BaseHero(const BaseHero& other)
    : ICombatant{ other }
    , m_id{ NextId() }
    , m_name{ other.m_name }
    , m_health{ other.m_health }
    , m_mana{ other.m_mana }
    , m_luck{ other.m_luck }
    , m_gold{ other.m_gold }
    , m_inCombat{ false }
    , m_equipped{ other.m_equipped }
    , m_room{ other.m_room }
    , m_inventory{ other.m_inventory }
    , m_maxHealth{ other.m_maxHealth }
    , m_maxMana{ other.m_maxMana }
    , m_experience{ other.m_experience }
    , m_effects{ other.m_effects }
{
    std::cout << "[Герой] Копия: " << m_name << " (№" << m_id
              << ", оригинал №" << other.m_id << ")\n";
}

// Перемещение это тот же герой: номер сохраняется, прежний объект опустошается
BaseHero::BaseHero(BaseHero&& other) noexcept
    : ICombatant{ other }
    , m_id{ other.m_id }
    , m_name{ std::move(other.m_name) }
    , m_health{ other.m_health }
    , m_mana{ other.m_mana }
    , m_luck{ other.m_luck }
    , m_gold{ other.m_gold }
    , m_inCombat{ other.m_inCombat }
    , m_equipped{ std::move(other.m_equipped) }
    , m_room{ std::move(other.m_room) }
    , m_inventory{ std::move(other.m_inventory) }
    , m_maxHealth{ other.m_maxHealth }
    , m_maxMana{ other.m_maxMana }
    , m_experience{ other.m_experience }
    , m_effects{ std::move(other.m_effects) }
{
    std::cout << "[Герой] Перемещён: " << m_name << " (№" << m_id << ")\n";
}

BaseHero& BaseHero::operator=(const BaseHero& other)
{
    if (this == &other)
    {
        std::cout << "[Герой] Самоприсваивание " << m_name << ": ничего не делаем\n";
        return *this;
    }

    // Номер остаётся своим: присваивание не создаёт нового героя
    m_name      = other.m_name;
    m_health    = other.m_health;
    m_mana      = other.m_mana;
    m_luck      = other.m_luck;
    m_gold      = other.m_gold;
    m_equipped  = other.m_equipped;
    m_room      = other.m_room;
    m_inventory = other.m_inventory;
    m_maxHealth = other.m_maxHealth;
    m_maxMana   = other.m_maxMana;
    m_experience = other.m_experience;
    m_effects   = other.m_effects;

    std::cout << "[Герой] Присвоено: №" << m_id << " теперь " << m_name << "\n";
    return *this;
}

BaseHero& BaseHero::operator=(BaseHero&& other) noexcept
{
    if (this == &other)
    {
        return *this;
    }

    m_name      = std::move(other.m_name);
    m_health    = other.m_health;
    m_mana      = other.m_mana;
    m_luck      = other.m_luck;
    m_gold      = other.m_gold;
    m_equipped  = std::move(other.m_equipped);
    m_room      = std::move(other.m_room);
    m_inventory = std::move(other.m_inventory);

    return *this;
}

BaseHero::~BaseHero() noexcept
{
    std::cout << "[Герой] Уничтожен: " << (m_name.empty() ? "<перемещён>" : m_name)
              << " (№" << m_id << ")\n";
}

std::string BaseHero::Header() const
{
    return m_name + " (№" + std::to_string(m_id) + ")";
}

std::string BaseHero::Describe() const
{
    std::string result = Header();
    result += " | Класс: ";
    result += GetClassName();
    result += " | ХП: " + std::to_string(m_health);
    result += " | Мана: " + std::to_string(m_mana);
    result += " | Удача: " + std::to_string(m_luck);
    result += " | Золото: " + std::to_string(m_gold.GetAmount());
    result += " | Предметов: " + std::to_string(m_inventory.GetSize());
    result += " | Комната: ";
    if (m_room)
    {
        result += m_room->GetName();
    }
    else
    {
        result += "нет";
    }
    return result;
}

void BaseHero::TakeDamage(int damage)
{
    if (damage < 0)
    {
        throw std::invalid_argument{ "урон не может быть отрицательным" };
    }

    m_health -= damage;
    if (m_health < 0)
    {
        m_health = 0;
    }

    std::cout << "[Герой] " << m_name << " получил " << damage
              << " урона. Осталось здоровья: " << m_health << "\n";
}

void BaseHero::UseMana(int amount)
{
    if (amount <= 0)
    {
        throw std::invalid_argument{ "расход маны должен быть больше нуля" };
    }

    // Проверка идёт до изменения: при ошибке мана остаётся прежней
    if (m_mana < amount)
    {
        throw NotEnoughManaError{ amount, m_mana };
    }

    m_mana -= amount;
    std::cout << "[Герой] " << m_name << " потратил " << amount
              << " маны. Осталось маны: " << m_mana << "\n";
}

void BaseHero::Heal(int amount)
{
    if (amount < 0)
    {
        throw std::invalid_argument{ "лечение не может быть отрицательным" };
    }
    m_health = std::min(m_health + amount, m_maxHealth);
    std::cout << "[Герой] " << m_name << " лечится. Здоровье: " << m_health << "/" << m_maxHealth << "\n";
}

void BaseHero::RestoreMana(int amount)
{
    if (amount < 0)
    {
        throw std::invalid_argument{ "восстановление маны не может быть отрицательным" };
    }
    m_mana = std::min(m_mana + amount, m_maxMana);
    std::cout << "[Герой] " << m_name << " восстанавливает ману. Мана: " << m_mana << "/" << m_maxMana << "\n";
}

void BaseHero::DrainMana(int amount)
{
    if (amount < 0)
    {
        throw std::invalid_argument{ "потеря маны не может быть отрицательной" };
    }
    m_mana = std::max(m_mana - amount, 0);
    std::cout << "[Герой] " << m_name << " теряет ману. Мана: " << m_mana << "\n";
}

Gold BaseHero::ConfiscateGold(Gold amount)
{
    const Gold taken = std::min(amount, m_gold);
    m_gold -= taken;
    std::cout << "[Герой] " << m_name << " теряет золото: " << taken << " | осталось: " << m_gold << "\n";
    return taken;
}

std::shared_ptr<Item> BaseHero::LoseCheapestItem()
{
    const std::shared_ptr<Item> item = m_inventory.GetCheapest();
    if (!item)
    {
        std::cout << "[Герой] " << m_name << ": терять нечего, инвентарь пуст\n";
        return nullptr;
    }
    m_inventory.Discard(item);
    std::cout << "[Герой] " << m_name << " теряет предмет: " << item->GetName() << "\n";
    return item;
}

void BaseHero::GainExperience(int experience)
{
    if (experience <= 0)
    {
        throw std::invalid_argument{ "опыт должен быть больше нуля" };
    }
    const int before = GetLevel();
    m_experience += experience;
    std::cout << "[Герой] " << m_name << " получает опыт: +" << experience
              << " (всего " << m_experience << ")\n";
    if (GetLevel() > before)
    {
        std::cout << "[Герой] " << m_name << " поднимается до уровня " << GetLevel() << "!\n";
    }
}

void BaseHero::SpendGold(Gold amount)
{
    if (amount <= Gold{})
    {
        throw std::invalid_argument{ "сумма трат должна быть больше нуля" };
    }

    if (m_gold < amount)
    {
        throw NotEnoughGoldError{ amount.GetAmount(), m_gold.GetAmount() };
    }

    m_gold -= amount;
    std::cout << "[Герой] " << m_name << " потратил " << amount
              << " | осталось: " << m_gold << "\n";
}

void BaseHero::EarnGold(Gold amount)
{
    if (amount <= Gold{})
    {
        throw std::invalid_argument{ "доход должен быть больше нуля" };
    }

    m_gold += amount;
    std::cout << "[Герой] " << m_name << " получил " << amount
              << " | всего: " << m_gold << "\n";
}

void BaseHero::PickUpItem(const std::shared_ptr<Item>& item)
{
    std::cout << "[Герой] " << m_name << " пытается подобрать предмет...\n";
    m_inventory.AddItem(item);
}

std::shared_ptr<Item> BaseHero::DropItem(std::size_t index)
{
    std::cout << "[Герой] " << m_name << " выбрасывает предмет из слота " << index << "...\n";
    return m_inventory.RemoveItem(index);
}

void BaseHero::EquipItem(std::size_t index)
{
    // Правило 3: во время боя экипировку менять нельзя
    if (m_inCombat)
    {
        throw ForbiddenInCombatError{ "сменить экипировку" };
    }

    const std::shared_ptr<Item> item = m_inventory.GetItem(index);

    if (item->GetType() != ItemType::eWeapon && item->GetType() != ItemType::eArmor)
    {
        throw std::invalid_argument{ "предмет '" + std::string(item->GetName())
                                     + "' нельзя экипировать" };
    }

    m_equipped = item;
    std::cout << "[Герой] " << m_name << " экипировал: " << item->GetName() << "\n";
}

void BaseHero::ShowEquipped() const
{
    if (const std::shared_ptr<Item> item = m_equipped.lock())
    {
        std::cout << "[Герой] " << m_name << ": экипировано " << item->GetName() << "\n";
    }
    else
    {
        std::cout << "[Герой] " << m_name << ": экипировки нет\n";
    }
}

void BaseHero::EnterCombat()
{
    m_inCombat = true;
    std::cout << "[Герой] " << m_name << " вступает в бой\n";
}

void BaseHero::LeaveCombat()
{
    m_inCombat = false;
    std::cout << "[Герой] " << m_name << " выходит из боя\n";
}

void BaseHero::EnterRoom(const std::shared_ptr<Room>& room)
{
    m_room = room;
    if (m_room)
    {
        // Передаём текущий объект комнате
        m_room->Welcome(*this);
    }
}

void BaseHero::RenameRoom(std::string_view name)
{
    if (m_room)
    {
        m_room->Rename(name);
    }
}

void BaseHero::Inspect() const
{
    std::cout << "========================================\n";
    std::cout << Describe() << "\n";
    m_inventory.PrintItems();
    std::cout << "========================================\n";
}

std::string BaseHero::GetFullTitle() const
{
    return std::string{ GetClassName() } + " " + m_name;
}

std::string BaseHero::GetShortName() const
{
    const std::size_t pos = m_name.find(' ');
    if (pos == std::string::npos)
    {
        return m_name;
    }
    return m_name.substr(0, pos);
}

bool BaseHero::IsNamed(std::string_view name) const
{
    return m_name == name;
}

std::optional<std::size_t> BaseHero::FindItem(std::string_view part) const
{
    return m_inventory.FindItem(part);
}

std::optional<std::size_t> BaseHero::FindItem(ItemRarity rarity) const
{
    return m_inventory.FindItem(rarity);
}

std::optional<std::size_t> BaseHero::FindItem(ItemType type) const
{
    return m_inventory.FindItem(type);
}

int BaseHero::PerformSpell(SpellElement element, int bonusPercent)
{
    const SpellInfo spell = GetSpellInfo(element);

    // Сначала мана: если её не хватает, исключение вылетит до любых изменений
    UseMana(spell.manaCost);

    const int damage = ApplyPercent(spell.damage, bonusPercent);
    std::cout << "[Герой] " << m_name << " колдует " << spell.name
              << ": урон " << damage << "\n";
    return damage;
}

std::ostream& operator<<(std::ostream& out, const BaseHero& hero)
{
    return out << hero.Describe();   // позднее связывание внутри
}

} // namespace game
