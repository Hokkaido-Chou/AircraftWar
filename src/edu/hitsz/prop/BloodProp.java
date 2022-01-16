// edu/hitsz/prop/BloodProp.java
package edu.hitsz.prop;
import edu.hitsz.aircraft.HeroAircraft;
public class BloodProp extends AbstractProp {
    private final int heal, maxHp;
    public BloodProp(int x,int y,int speedY,int heal,int maxHp){ super(x,y,speedY); this.heal=heal; this.maxHp=maxHp; }
    @Override public void apply(HeroAircraft hero){
        int after = Math.min(maxHp, hero.getHp() + heal);
        hero.decreaseHp(-(after - hero.getHp())); // 负扣血 = 加血（复用现有接口）
        this.vanish();
    }
}
