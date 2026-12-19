package game;

import java.util.Set;

public final class Monster extends Combatant {
    private final MonsterKind kind;
    private final MonsterTactic tactic;
    private final boolean boss;
    private Set<Trait> traits;
    private int damage;
    private Intent intent = Intent.STRIKE;
    private int sinceHeavy;
    public int stunned;

    public Monster(MonsterKind kind, int level, int health, int damage, boolean boss) {
        super(kind.name(), level, health);
        this.kind = kind;
        this.traits = kind.traits();
        this.damage = damage;
        this.boss = boss;
        this.tactic = switch (kind.tactic()) {
            case 1 -> new CowardlyTactic();
            case 2 -> new BeggingTactic();
            default -> new AggressiveTactic();
        };
    }
    public MonsterKind kind() { return kind; }
    public boolean is(Trait t) { return traits.contains(t); }
    public boolean isBoss() { return boss; }
    public int damage() { return damage; }
    public Intent next() { return intent; }
    public MonsterAction chooseAction() { return tactic.decide(healthPercent()); }
    public void setIntent(Intent i) { intent = i; }
    public void setTraits(Set<Trait> t) { traits = t; }
    public void enrage(int percent) { damage = damage * (100 + percent) / 100; }

    public void planNext() {
        ++sinceHeavy;
        if (sinceHeavy >= 2 && (sinceHeavy >= 4 || Rng.chance(boss ? 40 : 28))) {
            intent = Intent.HEAVY;
            sinceHeavy = 0;
        } else if (is(Trait.ARMORED) && Rng.chance(20)) {
            intent = Intent.GUARD;
        } else if ((boss || is(Trait.MANAEATER)) && Rng.chance(15)) {
            intent = Intent.HOWL;
        } else {
            intent = Intent.STRIKE;
        }
    }

    public String traitText() {
        var text = new StringBuilder();
        String[] info = {
            "Панцирь: оружие вязнет (тяжёлое пробивает лучше). Бейте магией.",
            "Бесплотный: сталь проходит насквозь. Нужна магия.",
            "Летает: трудно попасть, пока не сбит Воздухом.",
            "Регенерация: раны затягиваются, пока не горит.",
            "Шипы: удары оружием ранят и вас.",
            "Амулет тьмы: заклинания гаснут. Только оружие.",
            "Вампиризм: лечится, попадая по вам. Защищайтесь и уклоняйтесь.",
            "Яд: его укусы отравляют.",
            "Пожирает ману.",
            "Раздут газом: взорвётся при смерти, если не горит." };
        for (Trait t : Trait.values()) {
            if (is(t)) text.append("  • ").append(info[t.ordinal()]).append('\n');
        }
        String[] el = { "Огонь", "Вода", "Земля", "Воздух" };
        if (kind.weakness() != SpellElement.NONE) text.append("  Слабость: ").append(el[kind.weakness().ordinal()]).append('\n');
        if (kind.resist() != SpellElement.NONE) text.append("  Устойчивость: ").append(el[kind.resist().ordinal()]).append('\n');
        return text.toString();
    }
}
