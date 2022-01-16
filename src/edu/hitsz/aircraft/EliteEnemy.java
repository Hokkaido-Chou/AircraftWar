// edu/hitsz/aircraft/EliteEnemy.java
package edu.hitsz.aircraft;
import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.prop.Subscriber;
import java.util.*;
public class EliteEnemy extends AbstractAircraft implements Subscriber {
    private ShootStrategy strategy = new DirectShoot(false, 10, 6); // 默认直射
    public EliteEnemy(int x,int y,int speedX,int speedY,int hp){ super(x,y,speedX,speedY,hp); }
    public void setShootStrategy(ShootStrategy s){ this.strategy = s; }
    @Override public void forward(){ super.forward(); if(locationY>= Main.WINDOW_HEIGHT){ vanish(); } }
    @Override public List<BaseBullet> shoot(){ return strategy==null? new LinkedList<>() : strategy.shoot(this); }
    @Override public void update(){ this.vanish(); } // 炸弹通知
}
