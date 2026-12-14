//
// ФАЙЛ MonsterEvent.java
//
package game;

/** Монстр: простой бой до победы одной из сторон или до бегства монстра. */
public final class MonsterEvent extends RoomEvent {

    private final Monster monster;
    private final int experienceReward;

    public MonsterEvent(Monster monster, int experienceReward) {
        if (monster == null) {
            throw new IllegalArgumentException("монстр не задан");
        }
        if (experienceReward <= 0) {
            throw new IllegalArgumentException("награда опытом должна быть больше нуля");
        }
        this.monster = monster;
        this.experienceReward = experienceReward;
    }

    @Override public String getKind() { return "монстр"; }

    @Override public String describe() { return "монстр " + monster.getName(); }

    @Override public int getDanger() { return monster.getHealth() + monster.getAttackDamage() * 2; }

    @Override
    protected void doResolve(BaseHero hero) {
        hero.enterCombat();
        while (hero.isAlive() && monster.isAlive()) {
            Combat.attack(hero, monster);
            if (!monster.isAlive()) {
                break;
            }
            monster.tickEffects();
            if (!monster.isAlive()) {
                break;
            }
            MonsterAction action = monster.chooseAction();
            if (action != MonsterAction.ATTACK) {
                System.out.println("[Бой] " + monster.getName() + " решает: " + action.getTitle());
                break;
            }
            Combat.attack(monster, hero);
            hero.tickEffects();
        }
        hero.leaveCombat();

        if (hero.isAlive() && !monster.isAlive()) {
            hero.gainExperience(experienceReward);
        }
    }
}
