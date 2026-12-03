//
// ФАЙЛ main.cpp
//

#include "base_hero.hpp"
#include "game_error.hpp"
#include "gold.hpp"
#include "item.hpp"
#include "mage.hpp"
#include "merchant.hpp"
#include "monster.hpp"
#include "monster_tactics.hpp"
#include "numeric.hpp"
#include "squad.hpp"
#include "thief.hpp"
#include "warrior.hpp"

#include <compare>
#include <cstddef>
#include <iostream>
#include <memory>
#include <optional>
#include <stdexcept>
#include <string_view>
#include <vector>

namespace
{

void PrintSearchResult(std::string_view what, const std::optional<std::size_t>& slot)
{
    std::cout << "  " << what << ": ";
    if (slot)
    {
        std::cout << "слот " << *slot << "\n";
    }
    else
    {
        std::cout << "не найден\n";
    }
}

void DemoOverloading()
{
    std::cout << "\n=== 1. ПЕРЕГРУЗКА: FindItem ===\n\n";

    game::Warrior conan{ "Конан", 100 };
    conan.PickUpItem(std::make_shared<game::Item>("Стальной меч", game::ItemType::eWeapon,
                                                  game::ItemRarity::eRare, game::Gold{ 80 }));
    conan.PickUpItem(std::make_shared<game::Item>("Дубовый щит", game::ItemType::eArmor,
                                                  game::ItemRarity::eCommon, game::Gold{ 30 }));
    conan.PickUpItem(std::make_shared<game::Item>("Зелье лечения", game::ItemType::eConsumable,
                                                  game::ItemRarity::eUncommon, game::Gold{ 15 }));
    conan.PickUpItem(std::make_shared<game::Item>("Древняя корона", game::ItemType::eTreasure,
                                                  game::ItemRarity::eLegendary, game::Gold{ 500 }));

    std::cout << "\n-- одно имя FindItem, версию выбирает компилятор по типу аргумента:\n";
    PrintSearchResult("FindItem(\"щит\")           [string_view]", conan.FindItem("щит"));
    PrintSearchResult("FindItem(eLegendary)      [ItemRarity] ", conan.FindItem(game::ItemRarity::eLegendary));
    PrintSearchResult("FindItem(eConsumable)     [ItemType]   ", conan.FindItem(game::ItemType::eConsumable));

    std::cout << "\n-- ничего не найдено:\n";
    PrintSearchResult("FindItem(\"копьё\")         [string_view]", conan.FindItem("копьё"));
    PrintSearchResult("FindItem(eEpic)           [ItemRarity] ", conan.FindItem(game::ItemRarity::eEpic));

    std::cout << "\nобщая цена предметов в инвентаре: " << conan.GetInventoryValue() << "\n";

    std::cout << "\n-- конец функции\n";
}

void DemoOperators()
{
    std::cout << "\n=== 2. ПЕРЕГРУЗКА ОПЕРАТОРОВ: Gold и Item ===\n\n";
    std::cout << std::boolalpha;

    const game::Gold wage{ 15 };
    game::Gold total = wage * 4 + game::Gold{ 5 };
    std::cout << "wage * 4 + 5 зол.  = " << total << "\n";

    total += game::Gold{ 10 };
    std::cout << "total += 10        = " << total << "\n";

    total *= 2;
    std::cout << "total *= 2         = " << total << "\n";

    total -= game::Gold{ 50 };
    std::cout << "total -= 50        = " << total << "\n";

    std::cout << "2 * wage           = " << 2 * wage << "   (работает и с числом слева)\n";

    std::cout << "\n-- сравнение золота:\n";
    std::cout << "Gold{10} == Gold{10}: " << (game::Gold{ 10 } == game::Gold{ 10 }) << "\n";
    std::cout << "Gold{10} != Gold{20}: " << (game::Gold{ 10 } != game::Gold{ 20 }) << "\n";
    std::cout << "Gold{10} <  Gold{20}: " << (game::Gold{ 10 } < game::Gold{ 20 }) << "\n";
    std::cout << "Gold{30} >= Gold{20}: " << (game::Gold{ 30 } >= game::Gold{ 20 }) << "\n";
    std::cout << "(Gold{10} <=> Gold{20}) < 0: " << ((game::Gold{ 10 } <=> game::Gold{ 20 }) < 0) << "\n";

    std::cout << "\n-- сравнение предметов (по значению, а не по адресу):\n";
    const game::Item swordA{ "Стальной меч", game::ItemType::eWeapon, game::ItemRarity::eRare, game::Gold{ 80 } };
    const game::Item swordB{ "Стальной меч", game::ItemType::eWeapon, game::ItemRarity::eRare, game::Gold{ 80 } };
    const game::Item shield{ "Дубовый щит", game::ItemType::eArmor, game::ItemRarity::eCommon, game::Gold{ 30 } };

    std::cout << "swordA == swordB: " << (swordA == swordB)
              << "   (разные объекты, но все поля равны)\n";
    std::cout << "&swordA == &swordB: " << (&swordA == &swordB) << "   (адреса разные)\n";
    std::cout << "swordA != shield: " << (swordA != shield) << "\n";
    std::cout << "shield <  swordA: " << (shield < swordA) << "   (меньше редкость)\n";
    std::cout << "swordA <= swordB: " << (swordA <= swordB) << "   (согласовано с ==)\n";

    std::cout << "\n-- конец функции\n";
}

void DemoMerchant()
{
    std::cout << "\n=== 3. ПОКУПКА У ТОРГОВЦА: золото вычитается оператором ===\n\n";

    game::Warrior conan{ "Конан", 100 };
    game::Merchant boris{ "Борис", game::Gold{ 200 }, 25 };

    boris.AddToStock(std::make_shared<game::Item>("Зелье лечения", game::ItemType::eConsumable,
                                                  game::ItemRarity::eUncommon, game::Gold{ 40 }));
    boris.AddToStock(std::make_shared<game::Item>("Эльфийский лук", game::ItemType::eWeapon,
                                                  game::ItemRarity::eEpic, game::Gold{ 300 }));

    std::cout << "\n";
    boris.PrintStock();
    std::cout << "стоимость товара по базовым ценам: " << boris.GetStockValue() << "\n";
    std::cout << "золото героя: " << conan.GetGold() << "\n";

    std::cout << "\n-- покупка по карману:\n";
    boris.Sell(conan, 0);   // 40 + 25% = 50 зол.
    std::cout << "золото героя: " << conan.GetGold() << ", касса торговца: " << boris.GetCash() << "\n";

    std::cout << "\n-- покупка не по карману:\n";
    try
    {
        boris.Sell(conan, 0);   // лук: 300 + 25% = 375 зол.
    }
    catch (const game::NotEnoughGoldError& error)
    {
        std::cout << "Покупка не удалась: " << error.what() << "\n";
    }
    std::cout << "золото героя: " << conan.GetGold() << " (не изменилось), на прилавке: "
              << boris.GetStockSize() << "\n";

    std::cout << "\n-- конец функции\n";
}

void DemoFriendOutput()
{
    std::cout << "\n=== 4. ДРУЖЕСТВЕННЫЙ operator<< ===\n\n";

    std::cout << "-- Gold (friend, читает m_amount):\n";
    std::cout << "  " << game::Gold{ 250 } << "\n";

    std::cout << "\n-- Monster (friend, читает закрытые поля):\n";
    game::Monster goblin{ "Гоблин", 100, 12, std::make_unique<game::AggressiveTactic>() };
    game::Warrior conan{ "Конан", 100 };
    game::Attack(conan, goblin);
    std::cout << "  " << goblin << "\n";

    std::cout << "\n-- иерархия героев: вывод через ссылку на абстрактный BaseHero:\n";
    std::vector<std::unique_ptr<game::BaseHero>> heroes;
    heroes.push_back(std::make_unique<game::Warrior>("Рагнар", 50));
    heroes.push_back(std::make_unique<game::Mage>("Мерлин", 40));
    heroes.push_back(std::make_unique<game::Thief>("Алиса", 20));

    for (const auto& hero : heroes)
    {
        const game::BaseHero& ref = *hero;
        std::cout << "  " << ref << "\n";
    }

    std::cout << "\n-- конец функции\n";
}

void DemoTemplateFunction()
{
    std::cout << "\n=== 5. ШАБЛОННАЯ ФУНКЦИЯ ApplyPercent<Numeric T> ===\n\n";

    const int    physical = game::ApplyPercent(20, 15);      // создана ApplyPercent<int>
    const double critical = game::ApplyPercent(12.5, 20);    // создана ApplyPercent<double>
    const long   bounty   = game::ApplyPercent(1000L, 50);   // создана ApplyPercent<long>

    std::cout << "ApplyPercent(20, 15)     = " << physical << "\n";
    std::cout << "ApplyPercent(12.5, 20)   = " << critical << "\n";
    std::cout << "ApplyPercent(1000L, 50)  = " << bounty << "\n";

    // Недопустимые типы не проходят концепт Numeric и не компилируются:
    // game::ApplyPercent(std::string{ "20" }, 15);
    // game::ApplyPercent(game::Gold{ 100 }, 15);
    // game::ApplyPercent(true, 15);

    std::cout << "\n-- та же функция внутри заклинания мага (бонус +20%):\n";
    game::Mage merlin{ "Мерлин", 40 };
    const int damage = merlin.CastSpell(game::SpellElement::eFire);   // 40 -> 48
    std::cout << "урон заклинания: " << damage << "\n";

    std::cout << "\n-- конец функции\n";
}

void DemoTemplateClass()
{
    std::cout << "\n=== 6. ШАБЛОННЫЙ КЛАСС Squad<T> ===\n\n";

    std::cout << "-- Squad<BaseHero>: отряд героев разных классов\n";
    game::Squad<game::BaseHero> party{ "Отряд героев" };
    party.Add(std::make_unique<game::Warrior>("Конан", 0));
    party.Add(std::make_unique<game::Mage>("Мерлин", 0));

    std::cout << "\n-- Squad<Warrior>: стража, только воины\n";
    game::Squad<game::Warrior> guards{ "Стража" };
    guards.Add(std::make_unique<game::Warrior>("Рагнар", 0));
    guards.Add(std::make_unique<game::Warrior>("Борг", 0));

    std::cout << "\n-- Squad<Monster>: стая монстров\n";
    game::Squad<game::Monster> pack{ "Стая гоблинов" };
    pack.Add(std::make_unique<game::Monster>("Гоблин-1", 100, 10,
                                             std::make_unique<game::AggressiveTactic>()));
    pack.Add(std::make_unique<game::Monster>("Гоблин-2", 100, 10,
                                             std::make_unique<game::CowardlyTactic>(40)));

    std::cout << "\n-- шаблонный метод TakeAll<U>: герои принимают стражу (U = Warrior)\n";
    party.TakeAll(guards);
    std::cout << party.GetName() << ": " << party.Size() << " чел., в страже осталось: "
              << guards.Size() << "\n";

    std::cout << "\n-- обычные методы\n";
    std::cout << party.GetName() << ": живых " << party.CountAlive()
              << ", суммарный урон за ход " << party.GetTotalAttackDamage() << "\n";
    std::cout << pack.GetName() << ": живых " << pack.CountAlive()
              << ", суммарный урон за ход " << pack.GetTotalAttackDamage() << "\n";

    std::cout << "\n-- AttackAll: отряд героев атакует первого гоблина (через ICombatant)\n";
    party.AttackAll(pack[0]);   // pack[0] это Monster&, а не ICombatant&

    std::cout << "\n-- шаблонный метод CountIf<Pred>: монстры со здоровьем ниже 50%\n";
    const std::size_t wounded = pack.CountIf([](const game::Monster& monster)
    {
        return monster.GetHealthPercent() < 50;
    });
    std::cout << "ранено: " << wounded << ", отряд разгромлен: " << std::boolalpha
              << pack.IsDefeated() << "\n";

    std::cout << "\n-- шаблонный метод ForEach<Func>: описания героев\n";
    party.ForEach([](game::BaseHero& hero)
    {
        std::cout << "  " << hero << "\n";
    });

    // Типы, которые не проходят ограничение, не компилируются:
    // game::Squad<game::Item> items{ "Предметы" };   // Item не наследник ICombatant
    // pack.TakeAll(guards);                           // Warrior не наследник Monster

    std::cout << "\n-- конец функции\n";
}

} // namespace

int main()
{
    DemoOverloading();
    DemoOperators();
    DemoMerchant();
    DemoFriendOutput();
    DemoTemplateFunction();
    DemoTemplateClass();

    std::cout << "\n=== Программа успешно завершена ===\n";
    return 0;
}
