//
// ФАЙЛ Dungeon.java
//
package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Подземелье: цепочка событий. События разных видов лежат в одном списке
 * как ссылки на базовый класс RoomEvent. В Java коллекции хранят ссылки, поэтому
 * объекты производных классов кладутся напрямую, без умных указателей и без срезки.
 */
public class Dungeon {

    private final String name;
    private final List<RoomEvent> events = new ArrayList<>();

    public Dungeon(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("название подземелья не может быть пустым");
        }
        this.name = name;
    }

    public void addEvent(RoomEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("событие не задано");
        }
        events.add(event);
    }

    /** Проходит неразрешённые события по порядку, пока герой жив. */
    public void runAll(BaseHero hero) {
        // Цикл нужен: после каждого события нужно заново проверить, жив ли герой
        while (hero.isAlive()) {
            Optional<RoomEvent> next = events.stream().filter(event -> !event.isResolved()).findFirst();
            if (next.isEmpty()) {
                break;
            }
            next.get().resolve(hero);
        }
    }

    public int size() { return events.size(); }

    public int countPending() {
        return (int) events.stream().filter(event -> !event.isResolved()).count();
    }

    public boolean hasKind(String kind) {
        return events.stream().anyMatch(event -> event.getKind().equals(kind));
    }

    public Optional<RoomEvent> findFirst(String kind) {
        return events.stream().filter(event -> event.getKind().equals(kind)).findFirst();
    }

    public Optional<RoomEvent> findMostDangerous() {
        return events.stream().max(Comparator.comparingInt(RoomEvent::getDanger));
    }

    public Optional<RoomEvent> findSafest() {
        return events.stream().min(Comparator.comparingInt(RoomEvent::getDanger));
    }

    public List<RoomEvent> getPending() {
        return events.stream().filter(event -> !event.isResolved()).toList();
    }

    public List<String> describePending() {
        return events.stream().filter(event -> !event.isResolved()).map(RoomEvent::describe).toList();
    }

    /** От безопасных к опасным. List.sort устойчива: события одной опасности не меняют порядок. */
    public void sortByDanger() {
        events.sort(Comparator.comparingInt(RoomEvent::getDanger));
    }

    /** Возвращает, сколько событий убрано. */
    public int removeResolved() {
        int before = events.size();
        events.removeIf(RoomEvent::isResolved);
        return before - events.size();
    }

    /** Окно на события только для чтения. */
    public List<RoomEvent> getEvents() { return Collections.unmodifiableList(events); }

    public String getName() { return name; }
}
