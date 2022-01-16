// edu/hitsz/aircraft/FanShoot.java
package edu.hitsz.aircraft;
import edu.hitsz.bullet.*;
import java.util.*;
public class FanShoot implements ShootStrategy {
    private final boolean fromHero; private final int power; private final int speedY; private final int count;
    public FanShoot(boolean fromHero, int power, int speedY, int count){
        this.fromHero=fromHero; this.power=power; this.speedY=speedY; this.count=Math.max(3, count);
    }
    @Override public List<BaseBullet> shoot(AbstractAircraft a){
        List<BaseBullet> list=new ArrayList<>(); int mid=count/2, x=a.getLocationX(), y=a.getLocationY();
        for(int i=-mid;i<=mid;i++){
            int offX=i*10;
            BaseBullet b = fromHero
                    ? new HeroBullet(x+offX,y-a.getHeight()/2,0,-Math.abs(speedY),power)
                    : new EnemyBullet(x+offX,y+a.getHeight()/2,0, Math.abs(speedY),power);
            list.add(b);
        }
        return list;
    }
}
