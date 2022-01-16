// edu/hitsz/prop/AbstractProp.java
package edu.hitsz.prop;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.aircraft.HeroAircraft;
public abstract class AbstractProp extends AbstractFlyingObject {
    public AbstractProp(int x,int y,int speedY){ super(x,y,0,speedY); }
    public abstract void apply(HeroAircraft hero);
}
