// edu/hitsz/prop/BombPropFactory.java
package edu.hitsz.prop;
public class BombPropFactory implements PropFactory {
    @Override public AbstractProp create(int x,int y){ return new BombProp(x,y,2); }
}
