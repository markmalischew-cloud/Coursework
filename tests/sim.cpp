// Прогон баланса: бот проходит игру тысячи раз. Два стиля: "умный" и "только атака"
#include "game.hpp"

#include <cstdio>
#include <map>

using namespace game;

class Bot final : public Controller
{
public:
    explicit Bot(bool smart) : m_smart{ smart } {}
    int turns = 0;
    std::map<std::string, int> killers;
    std::string last;

    std::string Choose(const Menu& menu) override
    {
        const auto has = [&](const std::string& prefix) -> std::string {
            for (const auto& o : menu.options)
                if (o.enabled && o.tag.rfind(prefix, 0) == 0) return o.tag;
            return "";
        };
        const Hero* h = menu.hero;
        const Monster* m = menu.monster;
        const int hp = h ? h->GetHealth() * 100 / h->GetMaxHealth() : 100;
        const std::string& k = menu.kind;
        if (k == "battle")
        {
            ++turns;
            last = m->GetName();
            if (hp < 35 && h->Bag().Count(PotionKind::eHealth)) { m_potion = "health"; return "potion"; }
            if (!m_smart) return "attack";
            if (m->stunned == 0 && m->Next() == Intent::eHeavy)
            {
                if (h->Mana() >= h->SpellCost(SpellElement::eEarth) && !m->Is(ANTIMAGIC)) { m_spell = "earth"; return "spell"; }
                return "defend";
            }
            if (h->Charge() == MAX_CHARGE) return "ability";
            const bool mage = h->GetClass() == HeroClass::eMage;
            if (!m->Is(ANTIMAGIC) && (mage || m->Is(ETHEREAL) || m->Is(ARMORED) || m->Is(FLYING) || m->Is(REGEN) || m->Is(VOLATILE)))
            {
                m_spell = "";
                if ((m->Is(REGEN) || m->Is(VOLATILE)) && !m->Has(SpellElement::eFire)) m_spell = "fire";
                else if (m->Is(FLYING) && !m->Has(SpellElement::eAir)) m_spell = "air";
                else if (mage || m->Is(ETHEREAL) || m->Is(ARMORED))
                {
                    const int weak = static_cast<int>(m->Kind().weakness);
                    static const char* tags[] = { "fire", "water", "earth", "air", "" };
                    m_spell = tags[weak];
                    if (m_spell.empty()) m_spell = m->Has(SpellElement::eWater) ? "air" : (m->Kind().resist == SpellElement::eWater ? "fire" : "water");
                }
                if (!m_spell.empty())
                {
                    const int index = m_spell == "fire" ? 0 : m_spell == "water" ? 1 : m_spell == "earth" ? 2 : 3;
                    if (h->Mana() >= h->SpellCost(static_cast<SpellElement>(index))) return "spell";
                }
                if (mage && h->Bag().Count(PotionKind::eMana) && h->Mana() < 20) { m_potion = "mana"; return "potion"; }
            }
            if (m->Next() == Intent::eGuard) return "defend";
            return "attack";
        }
        if (k == "spell")  return has(m_spell).empty() ? "back" : m_spell;
        if (k == "potion") return m_potion;
        if (k == "beg")    return "kill";
        if (k == "levelup") return "hp";
        if (k == "door")
        {
            if (hp < 55 && !has("door:0:rest").empty()) return has("door:0:rest");
            return has("door:0");
        }
        if (k == "bag")    return "back";
        if (k == "chest" || k == "chest2" || k == "mimic") return "open";
        if (k == "trap")   return has("shield").empty() || h->GetClass() == HeroClass::eThief ? "careful" : "shield";
        if (k == "rest")   return hp < 70 ? "sleep" : "sharpen";
        if (k == "altar")  return "leave";
        if (k == "equipnow") return "yes";
        if (k == "sell")   return "back";
        if (k == "shop")
        {
            for (const auto& o : menu.options)
            {
                if (!o.enabled || o.tag.rfind("buy:", 0) != 0) continue;
                const bool wanted = o.tag.find("+") != std::string::npos
                    || (o.tag.find("health") != std::string::npos && h->Bag().Count(PotionKind::eHealth) < 3)
                    || (o.tag.find("mana") != std::string::npos && h->Bag().Count(PotionKind::eMana) < 2 && h->GetClass() == HeroClass::eMage);
                if (wanted) return o.tag;
            }
            return "leave";
        }
        return menu.options.front().tag;
    }

private:
    bool m_smart;
    std::string m_spell, m_potion;
};

int main(int argc, char** argv)
{
    ui::quiet = true;
    rng::engine.seed(12345);
    const int runs = argc > 1 ? std::atoi(argv[1]) : 1000;
    const char* names[] = { "Воин", "Маг", "Вор" };
    for (int percent : { 100, 75 })
        for (bool smart : { true, false })
            for (int cls = 0; cls < 3; ++cls)
            {
                Bot bot{ smart };
                int wins = 0, depth = 0, level = 0;
                for (int i = 0; i < runs; ++i)
                {
                    std::unique_ptr<Hero> hero;
                    if (cls == 0)      hero = std::make_unique<Warrior>("t");
                    else if (cls == 1) hero = std::make_unique<Mage>("t");
                    else               hero = std::make_unique<Thief>("t");
                    Game session{ std::move(hero), bot, percent };
                    if (session.Run() == GameState::eWon) ++wins;
                    else ++bot.killers[bot.last];
                    depth += session.Depth();
                    level += session.GetHero().GetLevel();
                }
                std::printf("сложн.%3d %-12s %s: побед %5.1f%%, залов %.1f, ур. %.1f, ходов боя %d\n", percent,
                            smart ? "тактик" : "только атака", names[cls], wins * 100.0 / runs, double(depth) / runs,
                            double(level) / runs, bot.turns / runs);
                if (percent == 100 && smart)
                    for (auto& [n, v] : bot.killers)
                        if (v * 100 / runs >= 3) std::printf("      гибель: %s %d%%\n", n.c_str(), v * 100 / runs);
            }
}
