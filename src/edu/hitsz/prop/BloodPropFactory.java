// edu/hitsz/prop/BloodPropFactory.java
package edu.hitsz.prop;
public class BloodPropFactory implements PropFactory {
    private final int heal, heroMaxHp;
    public BloodPropFactory(int heal,int heroMaxHp){ this.heal=heal; this.heroMaxHp=heroMaxHp; }
    @Override public AbstractProp create(int x,int y){ return new BloodProp(x,y,2,heal,heroMaxHp); }
}
