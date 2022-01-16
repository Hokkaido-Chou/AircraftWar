// edu/hitsz/aircraft/EliteEnemyFactory.java
package edu.hitsz.aircraft;
import java.util.concurrent.ThreadLocalRandom;
public class EliteEnemyFactory implements EnemyFactory {
    private final int gameWidth;
    public EliteEnemyFactory(int gameWidth){ this.gameWidth=gameWidth; }
    @Override public AbstractAircraft create(){
        int x=ThreadLocalRandom.current().nextInt(30, Math.max(31, gameWidth-30));
        EliteEnemy e=new EliteEnemy(x, -20, 0, 3, 60);
        // 如需扇形：e.setShootStrategy(new FanShoot(false, 10, 6, 3));
        return e;
    }
}
