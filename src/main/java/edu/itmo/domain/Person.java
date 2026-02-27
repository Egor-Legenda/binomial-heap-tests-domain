package edu.itmo.domain;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

// человек
public class Person {
    private final String name;
    private final EnumSet<Trait> traits;
    private UnderstandingLevel understandingLevel; // уровень понимания
    private HandState handState = HandState.AWAY; // состояние руки

    public Person(String name, EnumSet<Trait> traits, UnderstandingLevel understandingLevel) {
        this.name = name;
        this.traits = traits.clone();
        this.understandingLevel = understandingLevel;
    }

    public Set<Trait> getTraits() {
        return Collections.unmodifiableSet(traits);
    }

    public UnderstandingLevel getUnderstandingLevel() {
        return understandingLevel;
    }

    public HandState getHandState() {
        return handState;
    }

    public boolean isCareless() { // является ли человек беспечным
        return traits.contains(Trait.IMPULSIVE) || traits.contains(Trait.RESTLESS);
    }

    public void placeHandOnPanel(ControlPanel panel) {
        handState = HandState.ON_PANEL;
        panel.touch();
    }

    public void removeHandFromPanel(ControlPanel panel) {
        handState = HandState.AWAY;
        panel.release();
    }

    public void removeHandFromPanel(Person target, ControlPanel panel) {
        if (target.handState == HandState.ON_PANEL) {
            target.handState = HandState.AWAY;
            panel.release();
        }
    }

    public void drumFingers(ControlPanel panel) { // стучать пальцами по панели
        if (handState == HandState.ON_PANEL) {
            panel.triggerDangerousAction();
        }
    }
}
