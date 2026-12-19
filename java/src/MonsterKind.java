package game;

import java.util.Set;

public record MonsterKind(String name, int floor, int health, int damage, int dodge, Set<Trait> traits,
        SpellElement weakness, SpellElement resist, int tactic, boolean talks,
        String hint, String intro, String taunt, String death) { }
