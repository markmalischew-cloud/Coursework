//
// ФАЙЛ base_hero.hpp
//
#pragma once

#include "gold.hpp"
#include "i_combatant.hpp"
#include "inventory.hpp"
#include "levels.hpp"
#include "status_effect.hpp"
#include "room.hpp"
#include "spell.hpp"

#include <cstddef>
#include <iosfwd>
#include <memory>
#include <optional>
#include <string>
#include <string_view>

namespace game
{

// Абстрактный класс героя. Реализует контракт ICombatant:
// GetAttackDamage() остаётся чисто виртуальным и приходит из интерфейса
class BaseHero : public ICombatant
{
public:
    ~BaseHero() noexcept override;

    [[nodiscard]] virtual std::string_view GetClassName() const = 0;
    [[nodiscard]] virtual std::unique_ptr<BaseHero> Clone() const = 0;

    // Есть реализация; наследник может дополнить её или заменить
    [[nodiscard]] virtual std::string Describe() const;

    // Раннее связывание: невиртуальный метод, версия выбирается по типу ссылки
    [[nodiscard]] std::string_view GetKind() const { return "герой"; }

    // Контракт ICombatant
    [[nodiscard]] std::string_view GetName() const override { return m_name; }
    void TakeDamage(int damage) override;
    [[nodiscard]] bool IsAlive() const override { return m_health > 0; }

    // Следующие методы бросают исключение, если правило нарушено,
    // и при этом не меняют героя
    void UseMana(int amount);

    // Лабораторная 7: восстановление, потери и опыт
    void Heal(int amount);                       // не выше максимума
    void RestoreMana(int amount);                // не выше максимума
    void DrainMana(int amount);                  // не ниже нуля
    Gold ConfiscateGold(Gold amount);            // забирает не больше, чем есть; возвращает забранное
    std::shared_ptr<Item> LoseCheapestItem();    // теряется самый дешёвый предмет (или ничего)
    void GainExperience(int experience);
    [[nodiscard]] int GetLevel() const { return LevelForExperience(m_experience); }
    [[nodiscard]] int GetExperience() const { return m_experience; }
    [[nodiscard]] int GetMaxHealth() const { return m_maxHealth; }
    [[nodiscard]] int GetMaxMana() const { return m_maxMana; }

    void ApplyEffect(const StatusEffect& effect) { m_effects.Apply(effect); }
    void TickEffects() { m_effects.Tick(*this); }
    bool RemoveEffect(SpellElement element) { return m_effects.Remove(element); }
    [[nodiscard]] const StatusEffects& GetEffects() const { return m_effects; }
    [[nodiscard]] Inventory&       GetInventory() { return m_inventory; }
    [[nodiscard]] const Inventory& GetInventory() const { return m_inventory; }
    void SpendGold(Gold amount);
    void EarnGold(Gold amount);

    void PickUpItem(const std::shared_ptr<Item>& item);
    std::shared_ptr<Item> DropItem(std::size_t index);

    void EquipItem(std::size_t index);
    void ShowEquipped() const;

    void EnterCombat();
    void LeaveCombat();
    [[nodiscard]] bool IsInCombat() const { return m_inCombat; }

    void EnterRoom(const std::shared_ptr<Room>& room);
    void RenameRoom(std::string_view name);

    void Inspect() const;

    // Работа со строками
    [[nodiscard]] std::string GetFullTitle() const;
    [[nodiscard]] std::string GetShortName() const;
    [[nodiscard]] bool IsNamed(std::string_view name) const;

    // Перегрузка: поиск по названию, редкости или типу предмета
    [[nodiscard]] std::optional<std::size_t> FindItem(std::string_view part) const;
    [[nodiscard]] std::optional<std::size_t> FindItem(ItemRarity rarity) const;
    [[nodiscard]] std::optional<std::size_t> FindItem(ItemType type) const;

    [[nodiscard]] int GetId() const { return m_id; }
    [[nodiscard]] int GetHealth() const { return m_health; }
    [[nodiscard]] int GetMana() const { return m_mana; }
    [[nodiscard]] int GetLuck() const { return m_luck; }
    [[nodiscard]] Gold GetGold() const { return m_gold; }
    [[nodiscard]] Gold GetInventoryValue() const { return m_inventory.GetTotalValue(); }
    [[nodiscard]] std::size_t GetInventorySize() const { return m_inventory.GetSize(); }

    // Сколько героев создано за всё время (одно значение на весь класс)
    [[nodiscard]] static int GetCreatedCount() { return m_lastId; }

protected:
    // Создать объект может только наследник
    BaseHero(std::string_view name, int health, int mana, int luck, int gold);

    // Копирование и перемещение недоступны снаружи: нет срезки.
    // Копируют только наследники и Clone()
    BaseHero(const BaseHero& other);
    BaseHero(BaseHero&& other) noexcept;
    BaseHero& operator=(const BaseHero& other);
    BaseHero& operator=(BaseHero&& other) noexcept;

    // Общая часть описания: нужна наследникам, остальному коду не нужна
    [[nodiscard]] std::string Header() const;

    // Общая часть заклинания: тратит ману (может бросить исключение)
    // и возвращает урон с учётом бонуса класса
    [[nodiscard]] int PerformSpell(SpellElement element, int bonusPercent);

private:
    [[nodiscard]] static int NextId() { return ++m_lastId; }

    inline static int m_lastId{ 0 };

    int         m_id{ 0 };
    std::string m_name;
    int         m_health{ 100 };
    int         m_mana{ 50 };
    int         m_luck{ 5 };
    Gold        m_gold{};
    bool        m_inCombat{ false };

    // Герой пользуется экипировкой, но не владеет ею
    std::weak_ptr<Item> m_equipped;

    // Комната общая: несколько героев могут быть в одной комнате (поверхностная копия)
    std::shared_ptr<Room> m_room;

    // Инвентарь свой у каждого героя (композиция, глубокая копия)
    Inventory m_inventory;

    int           m_maxHealth{ 100 };
    int           m_maxMana{ 50 };
    int           m_experience{ 0 };
    StatusEffects m_effects{};
};

// Вывод героя в поток. Через ссылку на BaseHero печатается описание настоящего типа:
// оператор не может быть виртуальным, поэтому работу делает виртуальный Describe().
// Describe() открытый, поэтому friend здесь не нужен
std::ostream& operator<<(std::ostream& out, const BaseHero& hero);

} // namespace game
