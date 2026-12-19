package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class Battle extends RoomEvent {
    private final Monster m;
    private Outcome outcome = Outcome.WON;
    private boolean over, defending, vanished, talked;
    private int poisonTurns, stunGuard, phase;

    public Battle(Monster monster) { this.m = monster; }
    public Outcome result() { return outcome; }

    private static int vary(int v) { return v * Rng.range(85, 115) / 100; }

    private static int power(Hero h) {
        Weapon w = h.weapon();
        int perLevel = w.speed() == WeaponSpeed.FAST ? 2 : 3;
        return (w.damage() + perLevel * (h.level() - 1)) * (100 + h.weaponBonus(w)) / 100;
    }

    public static void levelUp(Context c, int levels) {
        for (int i = 0; i < levels; i++) {
            Ui.say("\n*** НОВЫЙ УРОВЕНЬ! Вы чувствуете, как крепнет тело. Что развить?", Ui.YELLOW);
            String pick = c.ask("levelup", List.of(new Option("Живучесть (+20 здоровья)", "hp"),
                    new Option("Разум (+20 маны)", "mp"),
                    new Option("Удачу (+2: криты, уклонение, ловушки)", "luck")));
            if (pick.equals("hp")) c.hero.addMaxHealth(20);
            else if (pick.equals("mp")) c.hero.addMaxMana(20);
            else c.hero.addLuck(2);
        }
    }

    @Override
    public void resolve(Context c) {
        Hero h = c.hero;
        Ui.title(m.name() + " (ур. " + m.level() + ")", Ui.RED);
        Ui.story(m.kind().intro(), Ui.PURPLE);
        Ui.story(m.kind().taunt(), Ui.RED);
        Ui.say(m.traitText(), Ui.CYAN);
        m.planNext();
        m.setIntent(Intent.STRIKE);
        if (m.level() > h.level() && Rng.chance(50 - h.luck())) {
            Ui.say("Враг опытнее вас и бьёт первым!", Ui.RED);
            monsterHit(c, 80, false);
        }
        while (!over && h.isAlive() && m.isAlive()) {
            defending = false;
            showState(c);
            if (!playerTurn(c) || !m.isAlive()) break;
            int burn = m.tickEffects();
            if (burn > 0) Ui.say(m.name() + " страдает от эффектов: -" + burn, Ui.YELLOW);
            if (!m.isAlive()) break;
            checkPhase();
            monsterTurn(c);
            if (over) break;
            if (poisonTurns > 0 && h.isAlive()) {
                int poison = 3 + 3 * c.floor;
                h.takeDamage(poison);
                poisonTurns--;
                Ui.say("Яд жжёт вены: -" + poison, Ui.GREEN);
            }
        }
        if (!h.isAlive()) {
            outcome = Outcome.DEAD;
            return;
        }
        if (!m.isAlive()) {
            Ui.story("\n" + m.kind().death(), Ui.PURPLE);
            if (m.is(Trait.VOLATILE) && !m.has(SpellElement.FIRE)) {
                int blast = defending ? 6 : 24;
                h.takeDamage(Math.min(blast, h.health() - 1));
                Ui.say("Труп лопается! Взрыв гнили: -" + blast + " (огонь бы этого не допустил)", Ui.RED);
            }
            reward(c, 100, true);
        }
    }

    private void showState(Context c) {
        Hero h = c.hero;
        Ui.say("\n" + m.name() + "  " + Ui.bar(m.health(), m.maxHealth(), Ui.RED));
        String status = (m.has(SpellElement.FIRE) ? "[горит] " : "") + (m.has(SpellElement.WATER) ? "[мокрый] " : "")
                + (m.has(SpellElement.AIR) ? "[сбит на землю] " : "") + (m.stunned > 0 ? "[оглушён] " : "");
        if (!status.isEmpty()) Ui.say("  " + status, Ui.YELLOW);
        Ui.say(h.name() + "  HP " + Ui.bar(h.health(), h.maxHealth(), Ui.GREEN));
        String charge = "■".repeat(h.charge()) + "□".repeat(Hero.MAX_CHARGE - h.charge());
        Ui.say("  MP " + Ui.bar(h.mana(), h.maxMana(), Ui.BLUE) + "   заряд " + charge
                + (poisonTurns > 0 ? "   [отравлен]" : ""));
        if (m.stunned > 0) Ui.say("» Враг не может пошевелиться.", Ui.CYAN);
        else if (m.next() == Intent.HEAVY) Ui.say("(!) " + m.name() + " ЗАМАХИВАЕТСЯ для сокрушительного удара!", Ui.RED);
        else if (m.next() == Intent.GUARD) Ui.say("» Враг закрывается щитом: оружие сейчас почти бесполезно.", Ui.CYAN);
        else if (m.next() == Intent.HOWL) Ui.say("» Враг набирает воздух для жуткого воя (лечение и кража маны).", Ui.PURPLE);
        else Ui.say("» Враг готовится атаковать.", Ui.DIM);
    }

    private boolean playerTurn(Context c) {
        Hero h = c.hero;
        while (true) {
            String ability = h.abilityName() + " (" + h.abilityText() + ")"
                    + (h.charge() < Hero.MAX_CHARGE ? " — нужен заряд ■■■" : " — ГОТОВО!");
            String pick = c.ask("battle", List.of(
                    new Option("Атаковать: " + h.weapon().name(), "attack"),
                    new Option("Защита (урон сильно меньше, +мана, +заряд, перевязать яд)", "defend"),
                    new Option("Магия стихий", "spell"),
                    new Option(ability, "ability", h.charge() == Hero.MAX_CHARGE),
                    new Option("Предмет из сумки", "potion"),
                    new Option("Заговорить", "talk", !talked && !m.isBoss()),
                    new Option("Сбежать", "flee", !m.isBoss()),
                    new Option("Изучить врага (бесплатно)", "info")), m);
            switch (pick) {
                case "attack" -> { attack(c); return true; }
                case "ability" -> { ability(c); return true; }
                case "spell" -> { if (castMenu(c)) return true; }
                case "potion" -> { if (potionMenu(c)) return !over; }
                case "info" -> Ui.say(m.traitText().isEmpty() ? "Обычный противник, без хитростей." : m.traitText(), Ui.CYAN);
                case "defend" -> {
                    defending = true;
                    poisonTurns = 0;
                    h.addCharge(1);
                    h.restoreMana(h.maxMana() / 10);
                    Ui.say("Вы уходите в защиту и переводите дыхание.", Ui.CYAN);
                    return true;
                }
                case "talk" -> {
                    talked = true;
                    int chance = 18 + h.luck() * 2 + (h.heroClass() == HeroClass.THIEF ? 22 : 0) - (m.level() - h.level()) * 6;
                    if (m.kind().talks() && Rng.chance(chance)) {
                        Ui.story("Вы находите нужные слова. " + m.name() + " отступает во тьму и бросает вам кошель.", Ui.GREEN);
                        h.earn(20 * c.floor);
                        outcome = Outcome.ESCAPED;
                        return false;
                    }
                    Ui.say(m.kind().talks() ? "«Поздно для разговоров!»" : "Оно не понимает слов.", Ui.RED);
                    return true;
                }
                case "flee" -> {
                    if (Rng.chance(45 + h.luck() * 2 + (h.heroClass() == HeroClass.THIEF ? 15 : 0))) {
                        Ui.say("Вы захлопываете за собой дверь. Сердце колотится.", Ui.YELLOW);
                        outcome = Outcome.ESCAPED;
                        return false;
                    }
                    Ui.say("Побег не удался: удар в спину!", Ui.RED);
                    monsterHit(c, 100, false);
                    return true;
                }
                default -> throw new IllegalStateException(pick);
            }
        }
    }

    private boolean castMenu(Context c) {
        String[] tags = { "fire", "water", "earth", "air" };
        var options = new ArrayList<Option>();
        for (int i = 0; i < 4; i++) {
            int cost = c.hero.spellCost(SpellElement.values()[i]);
            options.add(new Option(Spell.ALL[i].name() + " — " + cost + " маны: " + Spell.ALL[i].hint(), tags[i], c.hero.mana() >= cost));
        }
        options.add(new Option("Назад", "back"));
        String pick = c.ask("spell", options, m);
        for (int i = 0; i < 4; i++) {
            if (pick.equals(tags[i])) {
                cast(c, SpellElement.values()[i]);
                return true;
            }
        }
        return false;
    }

    private static Option potion(Hero h, String name, PotionKind kind, String tag) {
        int n = h.bag().count(kind);
        return new Option(name + " x" + n, tag, n > 0);
    }

    private boolean potionMenu(Context c) {
        Hero h = c.hero;
        String pick = c.ask("potion", List.of(potion(h, "Зелье исцеления", PotionKind.HEALTH, "health"),
                potion(h, "Зелье маны", PotionKind.MANA, "mana"), potion(h, "Противоядие", PotionKind.ANTIDOTE, "antidote"),
                potion(h, "Огненная склянка", PotionKind.BOMB, "bomb"), potion(h, "Дымовая шашка", PotionKind.SMOKE, "smoke"),
                new Option("Назад", "back")), m);
        if (pick.equals("health") && h.bag().consume(PotionKind.HEALTH)) {
            h.heal(h.maxHealth() * 45 / 100);
            Ui.say("Тепло растекается по телу.", Ui.GREEN);
        } else if (pick.equals("mana") && h.bag().consume(PotionKind.MANA)) {
            h.restoreMana(h.maxMana() / 2);
            Ui.say("Разум проясняется.", Ui.BLUE);
        } else if (pick.equals("antidote") && h.bag().consume(PotionKind.ANTIDOTE)) {
            poisonTurns = 0;
            h.heal(10);
            Ui.say("Яд отступает.", Ui.GREEN);
        } else if (pick.equals("bomb") && h.bag().consume(PotionKind.BOMB)) {
            Ui.say("Склянка разбивается в огненный цветок!", Ui.YELLOW);
            m.applyEffect(SpellElement.FIRE, 3, 5 + 3 * c.floor);
            hurt(20 + 22 * c.floor);
        } else if (pick.equals("smoke") && !m.isBoss() && h.bag().consume(PotionKind.SMOKE)) {
            Ui.say("Дым скрывает ваш отход.", Ui.YELLOW);
            outcome = Outcome.ESCAPED;
            over = true;
        } else {
            if (pick.equals("smoke")) Ui.say("От такого врага дым не спасёт.", Ui.RED);
            return false;
        }
        return true;
    }

    private void hurt(int damage) {
        m.takeDamage(damage);
        Ui.say("  " + m.name() + ": -" + damage, Ui.YELLOW);
    }

    private void attack(Context c) {
        Hero h = c.hero;
        Weapon w = h.weapon();
        boolean slow = w.speed() == WeaponSpeed.SLOW;
        int strikes = w.speed() == WeaponSpeed.FAST ? 2 : 1;
        if (w.speed() == WeaponSpeed.MEDIUM && Rng.chance(10 + h.luck())) {
            strikes = 2;
            Ui.say("Вы ловите ритм и бьёте дважды!", Ui.CYAN);
        }
        int dodge = Math.max(0, Math.min(55, m.kind().dodge() + (m.level() - h.level()) * 3 - h.luck() / 2));
        if (m.has(SpellElement.AIR) || m.stunned > 0) dodge = 0;
        boolean landed = false;
        for (int i = 0; i < strikes && m.isAlive(); i++) {
            if (!Rng.chance((slow ? 84 : 95) - dodge)) {
                Ui.say("  Промах! Враг уходит из-под удара.", Ui.DIM);
                continue;
            }
            int damage = vary(power(h));
            if (m.is(Trait.ETHEREAL)) {
                damage = damage * 25 / 100;
                Ui.say("  Сталь проходит сквозь туман...", Ui.DIM);
            } else if (m.is(Trait.ARMORED)) {
                damage = damage * (slow ? 80 : 45) / 100;
                Ui.say("  Панцирь гасит удар.", Ui.DIM);
            }
            if (m.next() == Intent.GUARD && m.stunned == 0) damage = damage * 25 / 100;
            if (Rng.chance(w.crit() + h.luck())) {
                damage = damage * 170 / 100;
                Ui.say("  КРИТИЧЕСКИЙ УДАР!", Ui.YELLOW);
            }
            hurt(Math.max(1, damage));
            landed = true;
            if (m.is(Trait.THORNS)) {
                int back = Math.max(1, damage / 5);
                h.takeDamage(back);
                Ui.say("  Шипы впиваются в руку: -" + back, Ui.RED);
            }
        }
        if (landed) {
            h.addCharge(1);
            if (slow && m.isAlive() && Rng.chance(22) && stun()) Ui.say("  Тяжёлый удар оглушает врага!", Ui.CYAN);
        }
    }

    private boolean stun() {
        if (stunGuard > 0 || (m.isBoss() && !Rng.chance(60))) return false;
        m.stunned = 1;
        stunGuard = 3;
        return true;
    }

    private void cast(Context c, SpellElement element) {
        Hero h = c.hero;
        Spell spell = Spell.ALL[element.ordinal()];
        h.spendMana(h.spellCost(element));
        h.addCharge(1);
        Ui.say("Вы взываете к стихии: " + spell.name() + "!", Ui.BLUE);
        int damage = vary(spell.damage() * (100 + 13 * (h.level() - 1)) / 100 * (100 + h.spellBonus()) / 100);
        if (m.is(Trait.ANTIMAGIC)) {
            Ui.say("  Амулет тьмы пожирает чары!", Ui.PURPLE);
            hurt(damage * 20 / 100);
            return;
        }
        boolean weak = m.kind().weakness() == element;
        if (weak) {
            damage = damage * 160 / 100;
            Ui.say("  Уязвимость!", Ui.YELLOW);
        }
        if (m.kind().resist() == element) {
            damage = damage * 45 / 100;
            Ui.say("  Враг почти не замечает этого.", Ui.DIM);
        }
        boolean wasWet = m.has(SpellElement.WATER);
        hurt(damage);
        boolean interrupt = element == SpellElement.EARTH && m.next() == Intent.HEAVY;
        boolean proc = Rng.chance(spell.effectChance() + h.weapon().effectBonus() + (weak ? 20 : 0));
        switch (element) {
            case FIRE -> {
                if (proc) {
                    m.applyEffect(element, 3, 4 + 2 * h.level());
                    Ui.say("  Враг вспыхивает!", Ui.YELLOW);
                }
            }
            case WATER -> {
                if (proc) {
                    m.applyEffect(element, 3, 0);
                    Ui.say("  Враг промок: его удары слабее.", Ui.CYAN);
                }
            }
            case EARTH -> {
                if (interrupt) {
                    m.setIntent(Intent.STRIKE);
                    m.stunned = 1;
                    Ui.say("  Камень бьёт под колени: замах сорван!", Ui.GREEN);
                } else if (proc && stun()) {
                    Ui.say("  Враг оцепенел.", Ui.CYAN);
                }
            }
            default -> {
                if (proc) {
                    m.applyEffect(element, 3, 2 + h.level());
                    Ui.say("  Вихрь прижимает врага к земле.", Ui.CYAN);
                    if (wasWet && stun()) {
                        m.removeEffect(SpellElement.WATER);
                        Ui.say("  КОМБО! Влага схватывается льдом: враг заморожен.", Ui.CYAN);
                    }
                }
            }
        }
    }

    private void ability(Context c) {
        Hero h = c.hero;
        h.spendCharge();
        Ui.say("*** " + h.abilityName() + "! ***", Ui.YELLOW);
        if (h.heroClass() == HeroClass.WARRIOR) {
            hurt(power(h) * (m.is(Trait.ETHEREAL) ? 110 : 220) / 100);
            if (stun()) Ui.say("  Враг оглушён.", Ui.CYAN);
        } else if (h.heroClass() == HeroClass.MAGE) {
            hurt(vary(45 + 13 * h.level()));
            h.restoreMana(h.maxMana() * 35 / 100);
        } else {
            hurt(power(h) * (m.is(Trait.ETHEREAL) ? 130 : 340) / 100);
            int loot = 8 * c.floor + Rng.range(0, h.luck());
            h.earn(loot);
            Ui.say("  Заодно вы срезаете кошель: +" + loot + " зол.", Ui.GREEN);
            vanished = true;
        }
    }

    private void monsterHit(Context c, int percent, boolean heavy) {
        Hero h = c.hero;
        if (vanished) {
            vanished = false;
            Ui.say(m.name() + " бьёт по пустой тени.", Ui.CYAN);
            return;
        }
        int dodge = Math.max(3, Math.min(45, h.dodge() + (h.level() - m.level()) * 3));
        if (heavy) dodge /= 2;
        if (Rng.chance(dodge)) {
            Ui.say("Вы уклоняетесь! (+заряд)", Ui.GREEN);
            h.addCharge(1);
            return;
        }
        int damage = vary(m.damage() * percent / 100) * c.damagePercent / 100;
        if (m.has(SpellElement.WATER)) damage = damage * 70 / 100;
        if (defending) damage = damage * (heavy ? 22 : 40) / 100;
        if (Rng.chance(7)) {
            damage = damage * 140 / 100;
            Ui.say("Враг находит брешь в защите!", Ui.RED);
        }
        damage = Math.max(1, damage - h.defense());
        h.takeDamage(damage);
        Ui.say(m.name() + " бьёт: вы теряете " + damage + " здоровья.", Ui.RED);
        if (defending) {
            if (heavy) {
                h.addCharge(1);
                Ui.say("Замах принят на защиту! +заряд", Ui.GREEN);
            }
            return;
        }
        if (m.is(Trait.VAMPIRE)) {
            m.heal(damage * 90 / 100);
            Ui.say("Он пьёт вашу кровь и крепнет.", Ui.PURPLE);
        }
        if (m.is(Trait.VENOM) && Rng.chance(45)) {
            poisonTurns = 3;
            Ui.say("Яд проникает в рану!", Ui.GREEN);
        }
        if (m.is(Trait.MANAEATER)) {
            h.spendMana(12);
            Ui.say("Вы чувствуете, как уходит мана.", Ui.PURPLE);
        }
    }

    private void monsterTurn(Context c) {
        if (m.is(Trait.REGEN) && !m.has(SpellElement.FIRE)) {
            m.heal(m.maxHealth() * (m.isBoss() ? 4 : 9) / 100);
            Ui.say("Раны врага затягиваются на глазах...", Ui.PURPLE);
        }
        if (stunGuard > 0) stunGuard--;
        if (m.stunned > 0) {
            m.stunned--;
            Ui.say(m.name() + " пропускает ход.", Ui.CYAN);
            m.planNext();
            return;
        }
        MonsterAction action = m.isBoss() ? MonsterAction.ATTACK : m.chooseAction();
        if (action == MonsterAction.FLEE && Rng.chance(60)) {
            Ui.story(m.name() + " с визгом убегает в темноту!", Ui.YELLOW);
            over = true;
            reward(c, 60, false);
            return;
        }
        if (action == MonsterAction.BEG && !talked) {
            talked = true;
            Ui.story(m.name() + " падает на колени: «Пощади! Я отдам всё, что есть!»", Ui.YELLOW);
            String pick = c.ask("beg", List.of(new Option("Пощадить (золото и удача)", "spare"),
                    new Option("Добить (опыт)", "kill")), m);
            over = true;
            if (pick.equals("spare")) {
                c.hero.earn(25 * c.floor);
                c.hero.addLuck(1);
                Ui.say("Милосердие в таком месте — редкость. Удача это заметила.", Ui.GREEN);
                reward(c, 60, false);
            } else {
                Ui.story(m.kind().death(), Ui.PURPLE);
                reward(c, 120, true);
            }
            return;
        }
        switch (m.next()) {
            case STRIKE -> monsterHit(c, 100, false);
            case HEAVY -> monsterHit(c, 230, true);
            case GUARD -> Ui.say(m.name() + " отсиживается за щитом.", Ui.DIM);
            case HOWL -> {
                m.heal(m.maxHealth() * 7 / 100);
                c.hero.spendMana(18);
                Ui.say("Вой пробирает до костей: враг лечится, ваша мана тает.", Ui.PURPLE);
            }
        }
        if (m.isBoss() && Rng.chance(30)) Ui.story(m.kind().taunt(), Ui.RED);
        m.planNext();
    }

    private void checkPhase() {
        if (!m.isBoss()) return;
        boolean last = m.name().equals("Повелитель Глубин");
        if (phase == 0 && m.healthPercent() < (last ? 66 : 50)) {
            phase = 1;
            if (last) {
                m.setTraits(Set.of(Trait.ANTIMAGIC));
                Ui.story("\n*** Панцирь трескается. Под ним — пустота, пожирающая чары. Теперь только сталь! ***", Ui.RED);
            } else {
                m.enrage(15);
                Ui.story("\n*** " + m.name() + " приходит в ярость! ***", Ui.RED);
            }
        } else if (last && phase == 1 && m.healthPercent() < 33) {
            phase = 2;
            m.setTraits(Set.of(Trait.REGEN, Trait.VAMPIRE));
            Ui.story("\n*** Амулет лопается. Повелитель пьёт кровь и срастается: жгите его и берегитесь! ***", Ui.RED);
        }
    }

    private void reward(Context c, int xpPercent, boolean loot) {
        Hero h = c.hero;
        int[] base = { 80, 170, 310 };
        int xp = base[c.floor - 1] * xpPercent / 100 * (m.isBoss() ? 25 : 10) / 10;
        int gold = Rng.range(14, 26) * c.floor * (m.isBoss() ? 4 : 1);
        h.earn(gold);
        Ui.say("\nПобеда. Опыт +" + xp + ", золото +" + gold, Ui.GREEN);
        if (m.isBoss()) {
            int tier = Math.min(3, c.floor + 1);
            h.give(Loot.weapon(tier, h.heroClass()));
            h.give(Loot.armor(tier));
            h.give(new Potion(PotionKind.HEALTH));
            h.heal(h.maxHealth());
            h.restoreMana(h.maxMana());
            Ui.say("Сила поверженного врага исцеляет вас полностью.", Ui.GREEN);
        } else {
            if (loot && Rng.chance(40 + h.luck())) h.give(Loot.random(c.floor, h.heroClass()));
            h.heal(h.maxHealth() * 12 / 100);
            h.restoreMana(h.maxMana() * 18 / 100);
        }
        levelUp(c, h.gainExperience(xp));
    }
}
