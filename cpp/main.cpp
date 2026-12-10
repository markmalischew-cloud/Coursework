//
// ФАЙЛ main.cpp
//
// Лабораторная работа 7: контейнеры, алгоритмы и лямбда-функции
//

#include "base_hero.hpp"
#include "dungeon.hpp"
#include "game_error.hpp"
#include "gold.hpp"
#include "item.hpp"
#include "levels.hpp"
#include "mage.hpp"
#include "merchant.hpp"
#include "monster.hpp"
#include "monster_tactics.hpp"
#include "numeric.hpp"
#include "room_event.hpp"
#include "squad.hpp"
#include "status_effect.hpp"
#include "thief.hpp"
#include "trap_effect.hpp"
#include "warrior.hpp"

#include <algorithm>
#include <array>
#include <cstddef>
#include <iostream>
#include <iterator>
#include <list>
#include <memory>
#include <numeric>
#include <ranges>
#include <span>
#include <string>
#include <string_view>
#include <vector>

namespace
{

using namespace game;

void Section(std::string_view title)
{
    std::cout << "\n=== " << title << " ===\n\n";
}

std::shared_ptr<Item> MakeItem(std::string_view name, ItemType type, ItemRarity rarity, int price)
{
    return std::make_shared<Item>(name, type, rarity, Gold{ price });
}

// Принимает «окно» на предметы: инвентарь, вектор, часть вектора. Ничего не копирует
Gold TotalPrice(std::span<const std::shared_ptr<Item>> items)
{
    return std::accumulate(items.begin(), items.end(), Gold{}, [](Gold sum, const auto& item) {
        return sum + item->GetPrice();
    });
}

int Sum(std::span<const int> values)
{
    return std::accumulate(values.begin(), values.end(), 0);
}

// Обобщённая лямбда: параметр auto, поэтому одна запись печатает любой контейнер.
// Как печатать элемент, говорит третий параметр, тоже обобщённый
const auto PrintAll = [](std::string_view title, auto&& range, auto project) {
    std::cout << "  " << title << ": ";
    bool first = true;
    std::ranges::for_each(range, [&first, &project](const auto& element) {
        std::cout << (first ? "" : "; ") << project(element);
        first = false;
    });
    std::cout << "\n";
};

const auto Identity = [](const auto& value) { return value; };

// ---------------------------------------------------------------------------

void DemoContainers()
{
    Section("1. КОНТЕЙНЕРЫ");

    std::cout << "-- std::array: таблица уровней (размер известен при компиляции, не меняется)\n";
    PrintAll("опыт для уровней 1..10", XP_FOR_LEVEL, Identity);
    std::cout << "  опыта 260 -> уровень " << LevelForExperience(260) << "\n";

    std::cout << "\n-- std::vector<unique_ptr<BaseHero>>: отряд (объекты базового и производных классов)\n";
    Squad<BaseHero> party{ "Авантюристы" };
    party.Add(std::make_unique<Warrior>("Конан", 200));
    party.Add(std::make_unique<Mage>("Мерлин", 150));
    party.Add(std::make_unique<Thief>("Алиса", 80));
    std::cout << "  в отряде: " << party.Size() << "\n";
    // Элемент вектора: unique_ptr<BaseHero>. Разыменуем его: печатается описание настоящего типа
    std::ranges::for_each(party.GetMembers(), [](const std::unique_ptr<BaseHero>& hero) {
        std::cout << "  " << *hero << "\n";
    });

    std::cout << "\n-- std::vector<shared_ptr<Item>>: инвентарь героя (порядок = номера слотов)\n";
    BaseHero& conan = party[0];
    conan.PickUpItem(MakeItem("Стальной меч", ItemType::eWeapon, ItemRarity::eRare, 80));
    conan.PickUpItem(MakeItem("Дубовый щит", ItemType::eArmor, ItemRarity::eCommon, 30));
    conan.PickUpItem(MakeItem("Зелье лечения", ItemType::eConsumable, ItemRarity::eUncommon, 15));
    conan.PickUpItem(MakeItem("Древняя корона", ItemType::eTreasure, ItemRarity::eLegendary, 500));
    conan.PickUpItem(MakeItem("Кинжал", ItemType::eWeapon, ItemRarity::eCommon, 20));
    PrintAll("названия", conan.GetInventory().GetNames(), Identity);

    std::cout << "\n-- std::span: одна функция для разных контейнеров, без копирования\n";
    const auto&            inventory = conan.GetInventory();
    const std::vector<int> bonuses{ 5, 10, 20 };
    std::cout << "  стоимость инвентаря целиком: " << TotalPrice(inventory.GetItems()) << "\n";
    std::cout << "  стоимость первых двух слотов: " << TotalPrice(inventory.GetItems().first(2)) << "\n";
    std::cout << "  сумма таблицы опыта (array): " << Sum(XP_FOR_LEVEL) << "\n";
    std::cout << "  сумма бонусов (vector): " << Sum(bonuses) << "\n";
    std::cout << "  сумма первых четырёх порогов (часть array): " << Sum(GetLevelTable().first(4)) << "\n";

    std::cout << "\n-- std::list: статус-эффекты (накладываются и снимаются в любом порядке)\n";
    Monster goblin{ "Гоблин", 80, 10, std::make_unique<CowardlyTactic>(30) };
    goblin.ApplyEffect(StatusEffect::FromSpell(SpellElement::eFire));
    goblin.ApplyEffect(StatusEffect::FromSpell(SpellElement::eWater));
    goblin.ApplyEffect(StatusEffect::FromSpell(SpellElement::eFire)); // повтор: не складывается
    goblin.ApplyEffect(StatusEffect::FromSpell(SpellElement::eAir));
    const auto describeEffect = [](const StatusEffect& effect) {
        return std::string{ effect.GetName() } + " (ходов " + std::to_string(effect.GetTurnsLeft()) + ")";
    };
    PrintAll("эффекты на гоблине", goblin.GetEffects().GetAll(), describeEffect);
    std::cout << "  урон в ход суммарно: " << goblin.GetEffects().GetDamagePerTurn() << "\n";
    goblin.TickEffects();
    std::cout << "  снимаем промокание из середины списка: "
              << (goblin.RemoveEffect(SpellElement::eWater) ? "снято" : "не было") << "\n";
    PrintAll("эффекты после хода", goblin.GetEffects().GetAll(), describeEffect);

    std::cout << "\n-- std::map: прилавок торговца, ключ - название товара (вывод по алфавиту)\n";
    Merchant boris{ "Борис", Gold{ 200 }, 25 };
    boris.AddToStock(MakeItem("Зелье лечения", ItemType::eConsumable, ItemRarity::eUncommon, 40));
    boris.AddToStock(MakeItem("Эльфийский лук", ItemType::eWeapon, ItemRarity::eEpic, 300));
    boris.AddToStock(MakeItem("Амулет удачи", ItemType::eTreasure, ItemRarity::eRare, 120));
    boris.AddToStock(MakeItem("Кожаная броня", ItemType::eArmor, ItemRarity::eCommon, 60));
    boris.PrintStock();
    try
    {
        boris.AddToStock(MakeItem("Эльфийский лук", ItemType::eWeapon, ItemRarity::eRare, 1));
    }
    catch (const std::invalid_argument& error)
    {
        std::cout << "  повторный ключ отклонён: " << error.what() << "\n";
    }
}

void DemoAlgorithms()
{
    Section("2. АЛГОРИТМЫ");

    Squad<BaseHero> party{ "Авантюристы" };
    party.Add(std::make_unique<Warrior>("Конан", 200));
    party.Add(std::make_unique<Mage>("Мерлин", 150));
    party.Add(std::make_unique<Thief>("Алиса", 80));
    // Ссылки на САМИХ героев остаются верными после сортировки отряда: сортировка переставляет
    // только unique_ptr в векторе, а объекты в куче не двигаются. Недействительными стали бы
    // ссылки на элементы вектора (на сами unique_ptr), поэтому их мы не храним
    BaseHero& conan  = party[0];
    BaseHero& merlin = party[1];
    BaseHero& alice  = party[2];
    conan.PickUpItem(MakeItem("Стальной меч", ItemType::eWeapon, ItemRarity::eRare, 80));
    conan.PickUpItem(MakeItem("Дубовый щит", ItemType::eArmor, ItemRarity::eCommon, 30));
    conan.PickUpItem(MakeItem("Зелье лечения", ItemType::eConsumable, ItemRarity::eUncommon, 15));
    conan.PickUpItem(MakeItem("Древняя корона", ItemType::eTreasure, ItemRarity::eLegendary, 500));
    conan.PickUpItem(MakeItem("Кинжал", ItemType::eWeapon, ItemRarity::eCommon, 20));
    Inventory& inventory = conan.GetInventory();

    Dungeon dungeon{ "Подземелье Теней" };
    dungeon.AddEvent(std::make_unique<MonsterEvent>(
        std::make_unique<Monster>("Огр", 120, 25, std::make_unique<AggressiveTactic>()), 200));
    dungeon.AddEvent(std::make_unique<TrapEvent>(TrapEffect{ LoseHealth{ 30 } }, 12));
    dungeon.AddEvent(std::make_unique<RestEvent>(50));
    dungeon.AddEvent(std::make_unique<ChestEvent>(std::vector<std::shared_ptr<Item>>{
        MakeItem("Рубиновое кольцо", ItemType::eTreasure, ItemRarity::eEpic, 300) }));
    dungeon.AddEvent(std::make_unique<TrapEvent>(TrapEffect{ LoseGold{ Gold{ 40 } } }, 8));

    Merchant boris{ "Борис", Gold{ 200 }, 25 };
    boris.AddToStock(MakeItem("Зелье лечения", ItemType::eConsumable, ItemRarity::eUncommon, 40));
    boris.AddToStock(MakeItem("Эльфийский лук", ItemType::eWeapon, ItemRarity::eEpic, 300));
    boris.AddToStock(MakeItem("Амулет удачи", ItemType::eTreasure, ItemRarity::eRare, 120));
    boris.AddToStock(MakeItem("Кожаная броня", ItemType::eArmor, ItemRarity::eCommon, 60));

    const auto itemName = [](const std::shared_ptr<Item>& item) { return std::string{ item->GetName() }; };
    const auto kindName = [](const std::unique_ptr<RoomEvent>& event) { return event->Describe(); };

    std::cout << "-- min_element / max_element\n";
    std::cout << "  самый дорогой предмет: " << inventory.GetMostValuable()->GetName() << "\n";
    std::cout << "  самый дешёвый предмет: " << inventory.GetCheapest()->GetName() << "\n";
    std::cout << "  самый сильный в отряде: " << party.Strongest()->GetName()
              << " (урон " << party.Strongest()->GetAttackDamage() << ")\n";
    std::cout << "  самое опасное событие: " << dungeon.FindMostDangerous()->Describe() << "\n";
    std::cout << "  самый дешёвый товар торговца: " << *boris.FindCheapest() << "\n";

    std::cout << "\n-- find / find_if\n";
    const std::vector<std::string> names = inventory.GetNames();
    const auto                     shield = std::ranges::find(names, "Дубовый щит");
    std::cout << "  find по значению: \"Дубовый щит\" "
              << (shield == names.end() ? "не найден"
                                        : "в позиции " + std::to_string(shield - names.begin())) << "\n";
    const auto slot = inventory.FindItem("корон");
    std::cout << "  find_if (FindItem по части названия \"корон\"): слот " << (slot ? *slot : 0) << "\n";
    const RoomEvent* firstTrap = dungeon.FindFirst("ловушка");
    std::cout << "  find_if по подземелью, первая ловушка: " << firstTrap->Describe() << "\n";

    std::cout << "\n-- copy / copy_if\n";
    const auto all = inventory.GetAll();
    std::cout << "  copy: копия на " << all.size() << " предметов, общие владельцы у "
              << all.front()->GetName() << ": " << all.front().use_count() << "\n";
    PrintAll("copy_if (только оружие)", inventory.GetItemsOfType(ItemType::eWeapon), itemName);

    std::cout << "\n-- sort\n";
    inventory.SortByPrice();
    PrintAll("инвентарь от дорогих к дешёвым", inventory.GetItems(), itemName);
    dungeon.SortByDanger();
    PrintAll("подземелье от безопасных к опасным", dungeon.GetEvents(), kindName);
    party.SortByDamage();
    PrintAll("отряд по урону", party.GetMembers(), [](const std::unique_ptr<BaseHero>& hero) {
        return std::string{ hero->GetName() } + " " + std::to_string(hero->GetAttackDamage());
    });

    std::cout << "\n-- any_of\n";
    std::cout << std::boolalpha;
    std::cout << "  есть ли в инвентаре сокровища: " << inventory.HasItemOfType(ItemType::eTreasure) << "\n";
    std::cout << "  есть ли броня у Мерлина: " << merlin.GetInventory().HasItemOfType(ItemType::eArmor) << "\n";
    std::cout << "  есть ли в подземелье ловушка: " << dungeon.HasKind("ловушка") << "\n";

    std::cout << "\n-- views::filter и views::transform (ленивые представления, ничего не копируют)\n";
    // Дорогие предметы -> их названия, без промежуточных векторов
    auto expensiveNames = inventory.GetItems()
                        | std::views::filter([](const auto& item) { return item->GetPrice() >= Gold{ 50 }; })
                        | std::views::transform(itemName);
    PrintAll("предметы от 50 золота", expensiveNames, Identity);
    alice.TakeDamage(1000); // Алиса погибает
    PrintAll("живые в отряде (filter + transform внутри Squad)", party.GetAliveNames(), Identity);
    PrintAll("товары Бориса дешевле 100 (filter + keys)", boris.GetAffordableNames(Gold{ 100 }), Identity);
    PrintAll("неразрешённые события (filter + transform)", dungeon.DescribePending(), Identity);

    std::cout << "\n-- transform (с записью в новый вектор)\n";
    std::vector<int> severities;
    std::vector<TrapEffect> effects{ LoseHealth{ 30 }, LoseMana{ 15 }, LoseGold{ Gold{ 50 } }, LoseItem{} };
    std::ranges::transform(effects, std::back_inserter(severities), GetTrapSeverity);
    PrintAll("тяжесть потерь", severities, Identity);

    std::cout << "\n-- remove / remove_if вместе с erase\n";
    std::cout << "  инвентарь до: " << inventory.GetSize() << " предметов\n";
    const auto dagger = inventory.FindItem("Кинжал");
    if (dagger)
    {
        // Берём предмет в переменную: Discard принимает именно этот объект
        const std::shared_ptr<Item> target = inventory.GetItem(*dagger);
        std::cout << "  std::erase: убрано предметов \"" << target->GetName() << "\": "
                  << inventory.Discard(target) << "\n";
    }
    std::cout << "  erase_if: убрано дешевле 25 золота: " << inventory.RemoveCheaperThan(Gold{ 25 }) << "\n";
    std::cout << "  инвентарь после: " << inventory.GetSize() << " предметов\n";

    // Разрешаем два события: они помечаются разрешёнными, потом remove_if + erase их убирает
    dungeon.FindFirst("отдых")->Resolve(conan);
    dungeon.FindFirst("сундук")->Resolve(conan);
    std::cout << "  remove_if + erase: убрано разрешённых событий: " << dungeon.RemoveResolved()
              << ", осталось " << dungeon.Size() << "\n";
    const std::size_t dead = party.RemoveDead(); // сначала удаляем: деструктор печатает свои строки
    std::cout << "  erase_if в отряде: убрано погибших: " << dead << ", осталось " << party.Size() << "\n";
}

void DemoVariantAndDungeon()
{
    Section("3. std::variant: ЛОВУШКИ И ПОДЗЕМЕЛЬЕ");

    std::vector<TrapEffect> effects{ LoseHealth{ 25 }, LoseMana{ 10 }, LoseGold{ Gold{ 30 } }, LoseItem{} };

    Warrior conan{ "Конан", 100 };
    conan.PickUpItem(MakeItem("Дубовый щит", ItemType::eArmor, ItemRarity::eCommon, 30));
    conan.PickUpItem(MakeItem("Зелье лечения", ItemType::eConsumable, ItemRarity::eUncommon, 15));

    std::cout << "-- каждый вид потери обрабатывается своей лямбдой через std::visit\n";
    std::ranges::for_each(effects, [&conan](const TrapEffect& effect) {
        std::cout << "\n  " << DescribeTrapEffect(effect) << " (тяжесть " << GetTrapSeverity(effect) << ")\n";
        ApplyTrapEffect(conan, effect);
    });

    std::cout << "\n-- подземелье: события разных видов в одном vector<unique_ptr<RoomEvent>>\n";
    Dungeon dungeon{ "Подземелье Теней" };
    dungeon.AddEvent(std::make_unique<TrapEvent>(TrapEffect{ LoseHealth{ 20 } }, 10));
    dungeon.AddEvent(std::make_unique<ChestEvent>(std::vector<std::shared_ptr<Item>>{
        MakeItem("Серебряный меч", ItemType::eWeapon, ItemRarity::eRare, 90),
        MakeItem("Рубиновое кольцо", ItemType::eTreasure, ItemRarity::eEpic, 300) }));
    dungeon.AddEvent(std::make_unique<MonsterEvent>(
        std::make_unique<Monster>("Гоблин", 60, 12, std::make_unique<AggressiveTactic>()), 120));
    dungeon.AddEvent(std::make_unique<RestEvent>(50));
    dungeon.AddEvent(std::make_unique<MonsterEvent>(
        std::make_unique<Monster>("Огр", 100, 20, std::make_unique<AggressiveTactic>()), 200));

    PrintAll("события", dungeon.GetEvents(), [](const std::unique_ptr<RoomEvent>& event) {
        return event->Describe();
    });
    dungeon.RunAll(conan);

    std::cout << "\n  итог: здоровье " << conan.GetHealth() << "/" << conan.GetMaxHealth()
              << ", опыт " << conan.GetExperience() << ", уровень " << conan.GetLevel()
              << ", неразрешённых событий: " << dungeon.CountPending() << "\n";
}

void DemoLambdas()
{
    Section("4. ЛЯМБДА-ФУНКЦИИ");

    Warrior conan{ "Конан", 300 };
    conan.PickUpItem(MakeItem("Стальной меч", ItemType::eWeapon, ItemRarity::eRare, 80));
    conan.PickUpItem(MakeItem("Дубовый щит", ItemType::eArmor, ItemRarity::eCommon, 30));
    conan.PickUpItem(MakeItem("Древняя корона", ItemType::eTreasure, ItemRarity::eLegendary, 500));
    const auto items = conan.GetInventory().GetItems();

    std::cout << "-- захват по значению и по ссылке\n";
    int priceLimit = 50;
    const auto byValue     = [priceLimit](const auto& item) { return item->GetPrice() > Gold{ priceLimit }; };
    const auto byReference = [&priceLimit](const auto& item) { return item->GetPrice() > Gold{ priceLimit }; };
    priceLimit = 100; // меняем переменную ПОСЛЕ создания лямбд
    std::cout << "  priceLimit теперь " << priceLimit << " (при создании было 50)\n";
    std::cout << "  по значению (копия 50): дороже 50 золота предметов "
              << std::ranges::count_if(items, byValue) << "\n";
    std::cout << "  по ссылке (видит 100): дороже 100 золота предметов "
              << std::ranges::count_if(items, byReference) << "\n";

    std::cout << "\n-- захват [this] внутри методов торговца\n";
    Merchant boris{ "Борис", Gold{ 200 }, 25 };
    boris.AddToStock(MakeItem("Зелье лечения", ItemType::eConsumable, ItemRarity::eUncommon, 40));
    boris.AddToStock(MakeItem("Эльфийский лук", ItemType::eWeapon, ItemRarity::eEpic, 300));
    boris.AddToStock(MakeItem("Амулет удачи", ItemType::eTreasure, ItemRarity::eRare, 120));
    std::cout << "  стоимость товара по базовым ценам: " << boris.GetStockValue() << "\n";
    std::cout << "  по ценам торговца (метод с [this]): " << boris.GetStockValueAtSellPrice() << "\n";
    PrintAll("по карману при 160 золота (метод с [this, budget])", boris.GetAffordableNames(Gold{ 160 }), Identity);

    std::cout << "\n-- std::function в поле: правило цены торговца меняется лямбдой\n";
    const Item potion{ "Зелье", ItemType::eConsumable, ItemRarity::eCommon, Gold{ 40 } };
    std::cout << "  обычное правило (+25%): зелье за 40 стоит " << boris.GetSellPrice(potion) << "\n";
    const int discount = 20;
    boris.SetPricePolicy([discount](const Item& item) {
        return Gold{ ApplyPercent(item.GetPrice().GetAmount(), -discount) };
    });
    std::cout << "  скидочный час (-20%): товар стоит " << boris.GetStockValueAtSellPrice() << "\n";
    boris.SetPricePolicy([](const Item& item) {
        // сокровища дороже вдвое, остальное по базовой цене
        const Gold base = item.GetPrice();
        return item.GetType() == ItemType::eTreasure ? base * 2 : base;
    });
    std::cout << "  правило «сокровища вдвое»: товар стоит " << boris.GetStockValueAtSellPrice() << "\n";
    boris.PrintStock();
    try
    {
        boris.Sell(conan, "Амулет удачи");
        boris.Sell(conan, "Эльфийский лук"); // не хватит золота
    }
    catch (const GameError& error)
    {
        std::cout << "  покупка не удалась: " << error.what() << "\n";
    }

    std::cout << "\n-- сравнение с объектом поведения из ЛР 5: те же решения монстра\n";
    const CowardlyTactic objectTactic{ 30 };
    const LambdaTactic   lambdaTactic{ "трусливая (лямбда)", [](int healthPercent) {
                                          return healthPercent < 30 ? MonsterAction::eFlee : MonsterAction::eAttack;
                                      } };
    const std::array<int, 4> healthLevels{ 100, 50, 29, 5 };
    std::ranges::for_each(healthLevels, [&](int percent) {
        std::cout << "  здоровье " << percent << "%: класс -> " << ToString(objectTactic.Decide(percent))
                  << ", лямбда -> " << ToString(lambdaTactic.Decide(percent)) << "\n";
    });

    std::cout << "\n-- обобщённая лямбда: один вызов для разных типов\n";
    PrintAll("vector<string>", conan.GetInventory().GetNames(), Identity);
    PrintAll("array<int>", healthLevels, Identity);
    PrintAll("list<StatusEffect>", std::list<StatusEffect>{ StatusEffect::FromSpell(SpellElement::eFire) },
             [](const StatusEffect& effect) { return effect.GetName(); });
    // C++20: шаблонная лямбда с явным параметром типа
    const auto printVectorSize = []<typename T>(const std::vector<T>& values) {
        std::cout << "  шаблонная лямбда: vector из " << values.size() << " элементов\n";
    };
    printVectorSize(conan.GetInventory().GetNames());
    printVectorSize(std::vector<int>{ 1, 2, 3 });
}

} // namespace

int main()
{
    try
    {
        DemoContainers();
        DemoAlgorithms();
        DemoVariantAndDungeon();
        DemoLambdas();
    }
    catch (const std::exception& error)
    {
        std::cout << "\nОшибка: " << error.what() << "\n";
        return 1;
    }
    std::cout << "\nКонец программы\n";
    return 0;
}
