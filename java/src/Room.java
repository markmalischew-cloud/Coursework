package game;

public record Room(RoomKind kind, MonsterKind monster) {
    public Room(RoomKind kind) { this(kind, null); }

    public String hint() {
        return switch (kind) {
            case MONSTER -> "За ней слышно: " + monster.hint();
            case CHEST -> "Тянет сыростью старого дерева и блеском металла";
            case TRAP -> "Подозрительно чистый пол и запах ржавчины";
            case MERCHANT -> "Свет фонаря и звон весов: торговец";
            case REST -> "Треск догорающего костра";
            case ALTAR -> "Шёпот, зовущий вас по имени";
            case BOSS -> "ОГРОМНЫЕ ВРАТА. За ними " + monster.hint();
        };
    }
}
