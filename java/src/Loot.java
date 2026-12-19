package game;

public final class Loot {
    private Loot() { }

    public static Weapon weapon(int tier, HeroClass heroClass) {
        if (Rng.chance(25)) heroClass = HeroClass.values()[Rng.range(0, 2)];
        int t = tier - 1;
        if (heroClass == HeroClass.MAGE) {
            String[] n = { "Посох тлеющих углей", "Посох бурь", "Посох Бездны" };
            return new MagicStaff(n[t], 80 + 90 * t, 14 + 7 * t, 15 + 5 * t, 10 + 8 * t);
        }
        if (heroClass == HeroClass.THIEF) {
            String[] n = { "Парные клинки", "Стилеты тени", "Клыки виверны" };
            return new Weapon(n[t], 80 + 90 * t, 13 + 6 * t, WeaponSpeed.FAST, 18 + 4 * t, HeroClass.THIEF);
        }
        if (Rng.chance(50)) {
            String[] n = { "Боевой молот", "Секира палача", "Молот Гнева" };
            return new Weapon(n[t], 85 + 90 * t, 32 + 13 * t, WeaponSpeed.SLOW, 8, HeroClass.WARRIOR);
        }
        String[] n = { "Рыцарский клинок", "Клинок дозорного", "Меч Рассвета" };
        return new Weapon(n[t], 80 + 90 * t, 23 + 10 * t, WeaponSpeed.MEDIUM, 12 + 3 * t, HeroClass.WARRIOR);
    }

    public static Armor armor(int tier) {
        int t = tier - 1;
        if (Rng.chance(40)) {
            String[] n = { "Плащ теней", "Шкура ночного зверя", "Доспех призрака" };
            return new Armor(n[t], 70 + 70 * t, 3 + 3 * t, 6 + 2 * t);
        }
        String[] n = { "Кольчуга", "Пластинчатый доспех", "Латы павшего короля" };
        return new Armor(n[t], 75 + 80 * t, 5 + 4 * t, -4);
    }

    public static Item random(int tier, HeroClass heroClass) {
        int roll = Rng.range(1, 100);
        if (roll <= 20) return weapon(tier, heroClass);
        if (roll <= 35) return armor(tier);
        if (roll <= 60) return new Potion(PotionKind.HEALTH);
        if (roll <= 72) return new Potion(PotionKind.MANA);
        if (roll <= 82) return new Potion(PotionKind.ANTIDOTE);
        if (roll <= 93) return new Potion(PotionKind.BOMB);
        return new Potion(PotionKind.SMOKE);
    }
}
