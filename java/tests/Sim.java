import game.*;

/** Прогон баланса: бот проходит игру много раз. */
public class Sim {
    static final class Bot extends Controller {
        private String spell = "", potion = "";
        private final boolean smart;
        Bot(boolean smart) { this.smart = smart; }

        private static String find(Menu m, String prefix) {
            return m.options().stream().filter(o -> o.enabled() && o.tag().startsWith(prefix))
                    .map(Option::tag).findFirst().orElse("");
        }

        @Override
        public String choose(Menu menu) {
            Hero h = menu.hero();
            Monster m = menu.monster();
            int hp = h == null ? 100 : h.healthPercent();
            switch (menu.kind()) {
                case "battle": {
                    if (hp < 35 && h.bag().count(PotionKind.HEALTH) > 0) { potion = "health"; return "potion"; }
                    if (!smart) return "attack";
                    if (m.stunned == 0 && m.next() == Intent.HEAVY) {
                        if (h.mana() >= h.spellCost(SpellElement.EARTH) && !m.is(Trait.ANTIMAGIC)) { spell = "earth"; return "spell"; }
                        return "defend";
                    }
                    if (h.charge() == Hero.MAX_CHARGE) return "ability";
                    boolean mage = h.heroClass() == HeroClass.MAGE;
                    if (!m.is(Trait.ANTIMAGIC) && (mage || m.is(Trait.ETHEREAL) || m.is(Trait.ARMORED) || m.is(Trait.FLYING)
                            || m.is(Trait.REGEN) || m.is(Trait.VOLATILE))) {
                        spell = "";
                        if ((m.is(Trait.REGEN) || m.is(Trait.VOLATILE)) && !m.has(SpellElement.FIRE)) spell = "fire";
                        else if (m.is(Trait.FLYING) && !m.has(SpellElement.AIR)) spell = "air";
                        else if (mage || m.is(Trait.ETHEREAL) || m.is(Trait.ARMORED)) {
                            SpellElement w = m.kind().weakness();
                            if (w != SpellElement.NONE) spell = w.name().toLowerCase();
                            else spell = m.has(SpellElement.WATER) ? "air" : m.kind().resist() == SpellElement.WATER ? "fire" : "water";
                        }
                        if (!spell.isEmpty() && h.mana() >= h.spellCost(SpellElement.valueOf(spell.toUpperCase()))) return "spell";
                        if (mage && h.bag().count(PotionKind.MANA) > 0 && h.mana() < 20) { potion = "mana"; return "potion"; }
                    }
                    return m.next() == Intent.GUARD ? "defend" : "attack";
                }
                case "spell": return find(menu, spell).isEmpty() ? "back" : spell;
                case "potion": return potion;
                case "beg": return "kill";
                case "levelup": return "hp";
                case "door": return hp < 55 && !find(menu, "door:0:rest").isEmpty() ? find(menu, "door:0:rest") : find(menu, "door:0");
                case "bag", "sell": return "back";
                case "chest", "chest2", "mimic": return "open";
                case "trap": return find(menu, "shield").isEmpty() || h.heroClass() == HeroClass.THIEF ? "careful" : "shield";
                case "rest": return hp < 70 ? "sleep" : "sharpen";
                case "altar": return "leave";
                case "equipnow": return "yes";
                case "shop":
                    for (Option o : menu.options()) {
                        String t = o.tag();
                        if (!o.enabled() || !t.startsWith("buy:")) continue;
                        if (t.contains("+") || (t.endsWith("health") && h.bag().count(PotionKind.HEALTH) < 3)
                                || (t.endsWith("mana") && h.heroClass() == HeroClass.MAGE && h.bag().count(PotionKind.MANA) < 2)) return t;
                    }
                    return "leave";
                default: return menu.options().get(0).tag();
            }
        }
    }

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        Ui.quiet = true;
        Rng.RANDOM.setSeed(12345);
        int runs = 2000;
        String[] names = { "Воин", "Маг", "Вор" };
        for (boolean smart : new boolean[] { true, false }) {
            for (int cls = 0; cls < 3; cls++) {
                int wins = 0;
                for (int i = 0; i < runs; i++) {
                    Hero h = cls == 0 ? new Warrior("t") : cls == 1 ? new Mage("t") : new Thief("t");
                    if (new Game(h, new Bot(smart), 100).run() == GameState.WON) wins++;
                }
                System.out.printf("%s %s: побед %.1f%%%n", smart ? "тактик" : "только атака", names[cls], wins * 100.0 / runs);
            }
        }
    }
}
