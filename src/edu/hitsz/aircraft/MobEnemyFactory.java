// edu/hitsz/aircraft/MobEnemyFactory.java
package edu.hitsz.aircraft;
import java.util.concurrent.ThreadLocalRandom;
public class MobEnemyFactory implements EnemyFactory {
    private final int gameWidth;
    public MobEnemyFactory(int gameWidth){ this.gameWidth=gameWidth; }
    @Override public AbstractAircraft create(){
        int x=ThreadLocalRandom.current().nextInt(30, Math.max(31, gameWidth-30));
        return new MobEnemy(x, -20, 0, 4, 30);
    }
}
