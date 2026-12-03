package game;

// Ближайший аналог дружественной функции из C++.
// Класс без модификатора public виден только внутри пакета game и читает поля Monster
// без геттеров, потому что лежит в том же пакете.
// Отличие от friend: доступ получает не этот класс "по приглашению" Monster,
// а любой класс пакета, и Monster не может ни выбрать, ни запретить это
final class MonsterReport {

    private MonsterReport() {}

    static String describe(Monster monster) {
        return "Монстр " + monster.name
                + " | ХП: " + monster.health + "/" + monster.maxHealth
                + " (" + monster.getHealthPercent() + "%)"
                + " | Урон: " + monster.attackDamage
                + " | Тактика: " + monster.tactic.getName();
    }
}
