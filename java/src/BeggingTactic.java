package game;

public final class BeggingTactic implements MonsterTactic { @Override public MonsterAction decide(int hp) { return hp < 22 ? MonsterAction.BEG : MonsterAction.ATTACK; } }
