package game;

import java.util.List;
import java.util.Random;

public final class Rng {
    public static final Random RANDOM = new Random();
    private Rng() { }
    public static int range(int low, int high) { return low + RANDOM.nextInt(high - low + 1); }
    public static boolean chance(int percent) { return range(1, 100) <= percent; }
    public static <T> T pick(List<T> values) { return values.get(RANDOM.nextInt(values.size())); }
}
