// edu/hitsz/prop/FireProp.java
package edu.hitsz.prop;
import edu.hitsz.aircraft.*;
public class FireProp extends AbstractProp {
    public FireProp(int x,int y,int speedY){ super(x,y,speedY); }
    @Override public void apply(HeroAircraft hero){
        // 简单做法：增强英雄机原有多发/伤害（你已有shoot实现会读取）
        // 如需策略版：hero 持有策略字段后也可 hero.setShootStrategy(new FanShoot(true,12,8,5));
        // 这里先用参数增强，保持与你现有HeroAircraft兼容：
        try {
            HeroAircraft.class.getMethod("setShootNum", int.class).invoke(hero, 5);
            HeroAircraft.class.getMethod("setPower", int.class).invoke(hero, 40);
        } catch (Exception ignore) {}
        this.vanish();
    }
}
