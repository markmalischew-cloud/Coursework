package game;

public final class CowardlyTactic implements MonsterTactic { @Override public MonsterAction decide(int hp) { return hp < 22 ? MonsterAction.FLEE : MonsterAction.ATTACK; } }
