package game;

public record Spell(String name, int damage, int manaCost, int effectChance, String hint) {
    public static final Spell[] ALL = {
        new Spell("Огонь", 32, 28, 75, "горение, не даёт лечиться"),
        new Spell("Вода", 20, 16, 80, "мокрый враг бьёт слабее"),
        new Spell("Земля", 24, 24, 55, "оглушает, сбивает замах"),
        new Spell("Воздух", 17, 12, 80, "сажает летающих; по мокрому: лёд") };
}
