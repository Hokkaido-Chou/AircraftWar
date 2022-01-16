// edu/hitsz/prop/Subject.java
package edu.hitsz.prop;
public interface Subject {
    void addSubscriber(Subscriber s);
    void removeSubscriber(Subscriber s);
    void notifyAllSubscribers();
}
