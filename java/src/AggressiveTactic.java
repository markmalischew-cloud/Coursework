package game;

public final class AggressiveTactic implements MonsterTactic { @Override public MonsterAction decide(int hp) { return MonsterAction.ATTACK; } }
