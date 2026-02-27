package edu.itmo.domain;

import java.util.EnumSet;
import java.util.Set;

// рассказчик
public class Narrator {
    private static final Set<Trait> IMPULSIVE_SET = EnumSet.of(
            Trait.IMPULSIVE,
            Trait.BRAVADO,
            Trait.ARROGANT,
            Trait.RESTLESS
    );

    public LifeAssessment assessLife(Person person) { // оценить жизнь
        if (person.getUnderstandingLevel() != UnderstandingLevel.FULL
                && person.getTraits().containsAll(IMPULSIVE_SET)) {
            return LifeAssessment.TURBULENT_AND_LUCKY;
        }
        return LifeAssessment.ORDINARY;
    }
}
