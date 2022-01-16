// edu/hitsz/aircraft/DirectShoot.java
package edu.hitsz.aircraft;
import edu.hitsz.bullet.*;
import java.util.*;
public class DirectShoot implements ShootStrategy {
    private final boolean fromHero; private final int power; private final int speedY;
    public DirectShoot(boolean fromHero, int power, int speedY){
        this.fromHero = fromHero; this.power = power; this.speedY = speedY;
    }
    @Override public List<BaseBullet> shoot(AbstractAircraft a){
        int x=a.getLocationX(), y=a.getLocationY();
        BaseBullet b = fromHero
                ? new HeroBullet(x, y - a.getHeight()/2, 0, -Math.abs(speedY), power)
                : new EnemyBullet(x, y + a.getHeight()/2, 0,  Math.abs(speedY), power);
        return Collections.singletonList(b);
    }
}
