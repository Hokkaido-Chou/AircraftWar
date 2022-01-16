// edu/hitsz/prop/BombProp.java
package edu.hitsz.prop;
import edu.hitsz.aircraft.HeroAircraft;
import java.util.*;
public class BombProp extends AbstractProp implements Subject {
    private final List<Subscriber> subs = new ArrayList<>();
    public BombProp(int x,int y,int speedY){ super(x,y,speedY); }
    @Override public void addSubscriber(Subscriber s){ if(s!=null) subs.add(s); }
    @Override public void removeSubscriber(Subscriber s){ subs.remove(s); }
    @Override public void notifyAllSubscribers(){ for(var s:new ArrayList<>(subs)) s.update(); }
    @Override public void apply(HeroAircraft hero){ notifyAllSubscribers(); this.vanish(); }
}
