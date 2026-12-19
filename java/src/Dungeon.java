package game;

import java.util.List;

public final class Dungeon {
    public static final int FLOORS = 3;
    public static final int ROOMS_PER_FLOOR = 8;
    private int sinceMerchant;

    public List<Room> doors(int floor, int room) {
        if (room == ROOMS_PER_FLOOR) return List.of(new Room(RoomKind.BOSS, Bestiary.boss(floor)));
        if (sinceMerchant >= 3) return List.of(new Room(RoomKind.MERCHANT));
        if (room == ROOMS_PER_FLOOR - 1) return List.of(new Room(RoomKind.REST), new Room(RoomKind.MERCHANT));
        if (room % 2 == 1) return List.of(monster(floor), monster(floor));
        Room first = any(floor);
        Room second = any(floor);
        while (second.kind() == first.kind()) second = any(floor);
        return List.of(first, second);
    }

    public void visit(Room room) { sinceMerchant = room.kind() == RoomKind.MERCHANT ? 0 : sinceMerchant + 1; }

    private static Room monster(int floor) { return new Room(RoomKind.MONSTER, Bestiary.random(floor)); }

    private static Room any(int floor) {
        int roll = Rng.range(1, 100);
        if (roll <= 28) return new Room(RoomKind.CHEST);
        if (roll <= 45) return new Room(RoomKind.TRAP);
        if (roll <= 60) return new Room(RoomKind.ALTAR);
        if (roll <= 70) return new Room(RoomKind.REST);
        if (roll <= 82) return new Room(RoomKind.MERCHANT);
        return monster(floor);
    }
}
