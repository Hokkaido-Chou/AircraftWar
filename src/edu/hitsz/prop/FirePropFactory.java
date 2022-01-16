// edu/hitsz/prop/FirePropFactory.java
package edu.hitsz.prop;
public class FirePropFactory implements PropFactory {
    @Override public AbstractProp create(int x,int y){ return new FireProp(x,y,2); }
}
