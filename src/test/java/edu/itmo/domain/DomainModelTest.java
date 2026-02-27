package edu.itmo.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Доменная модель для текста")
public class DomainModelTest {

    @Test
    @DisplayName("Касание критической панели фиксирует опасное действие")
    void criticalPanelDangerousActionRequiresTouch() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);
        panel.triggerDangerousAction();
        assertFalse(panel.isDangerousActionTriggered());

        // act
        panel.touch();
        panel.triggerDangerousAction();

        // assert
        assertTrue(panel.isDangerousActionTriggered());
    }

    @Test
    @DisplayName("Обычная панель не активирует опасное действие")
    void normalPanelDoesNotTriggerDanger() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.NORMAL);

        // act
        panel.touch();
        panel.triggerDangerousAction();

        // assert
        assertFalse(panel.isDangerousActionTriggered());
    }

    @Test
    @DisplayName("Снятие руки сбрасывает состояние панели")
    void releaseResetsPanelState() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);

        // act
        panel.touch();
        panel.triggerDangerousAction();
        panel.release();

        // assert
        assertFalse(panel.isTouched());
        assertFalse(panel.isDangerousActionTriggered());
    }

    @Test
    @DisplayName("Человек может положить и убрать руку с панели")
    void personHandStateChanges() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);
        Person person = new Person("Egor", EnumSet.of(Trait.IMPULSIVE), UnderstandingLevel.NONE);

        // act
        person.placeHandOnPanel(panel);
        assertEquals(HandState.ON_PANEL, person.getHandState());
        assertTrue(panel.isTouched());

        person.removeHandFromPanel(panel);

        // assert
        assertEquals(HandState.AWAY, person.getHandState());
        assertFalse(panel.isTouched());
    }

    @Test
    @DisplayName("Триллиан убирает руку другого человека")
    void interventionRemovesHandFromTarget() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);
        Person he = new Person("He", EnumSet.of(Trait.IMPULSIVE), UnderstandingLevel.NONE);
        Person trillian = new Person("Trillian", EnumSet.noneOf(Trait.class), UnderstandingLevel.FULL);

        // act
        he.placeHandOnPanel(panel);
        assertEquals(HandState.ON_PANEL, he.getHandState());
        trillian.placeHandOnPanel(panel);
        trillian.removeHandFromPanel(he, panel);

        // assert
        assertEquals(HandState.AWAY, he.getHandState());
        assertFalse(panel.isTouched());
    }

    @Test
    @DisplayName("Удаление руки не делает ничего, если рука уже убрана")
    void interventionDoesNothingIfAlreadyAway() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);
        Person he = new Person("He", EnumSet.of(Trait.IMPULSIVE), UnderstandingLevel.NONE);
        Person trillian = new Person("Trillian", EnumSet.noneOf(Trait.class), UnderstandingLevel.FULL);

        // act
        trillian.removeHandFromPanel(he, panel);

        // assert
        assertEquals(HandState.AWAY, he.getHandState());
        assertFalse(panel.isTouched());
    }

    @Test
    @DisplayName("Барабанение пальцами работает только при касании панели")
    void drumFingersRequiresHandOnPanel() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);
        Person he = new Person("He", EnumSet.of(Trait.RESTLESS), UnderstandingLevel.NONE);

        // act
        he.drumFingers(panel);
        assertFalse(panel.isDangerousActionTriggered());

        he.placeHandOnPanel(panel);
        he.drumFingers(panel);

        // assert
        assertTrue(panel.isDangerousActionTriggered());
    }

    @Test
    @DisplayName("Корабль сломается при опасном действии у беспечного человека")
    void shipDestroyedWhenCareless() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);
        Person he = new Person("He", EnumSet.of(Trait.IMPULSIVE), UnderstandingLevel.NONE);
        Ship ship = new Ship();

        // act
        he.placeHandOnPanel(panel);
        he.drumFingers(panel);
        ship.applyPanelInteraction(panel, he);

        // assert
        assertEquals(ShipStatus.DESTROYED, ship.getStatus());
    }

    @Test
    @DisplayName("Корабль в опасности, если человек не беспечный")
    void shipInDangerWhenNotCareless() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.CRITICAL);
        Person careful = new Person("Egor",
                EnumSet.of(Trait.BRAVADO), UnderstandingLevel.FULL);
        Ship ship = new Ship();

        // act
        careful.placeHandOnPanel(panel);
        careful.drumFingers(panel);
        ship.applyPanelInteraction(panel, careful);

        //assert
        assertEquals(ShipStatus.IN_DANGER, ship.getStatus());
    }

    @Test
    @DisplayName("Корабль остается в безопасности, если панель некритическая")
    void shipRemainsSafeWithoutDanger() {
        // arrange
        ControlPanel panel = new ControlPanel(PanelImportance.NORMAL);
        Person he = new Person("He", EnumSet.of(Trait.IMPULSIVE), UnderstandingLevel.NONE);
        Ship ship = new Ship();

        // act
        he.placeHandOnPanel(panel);
        he.drumFingers(panel);
        ship.applyPanelInteraction(panel, he);

        // assert
        assertEquals(ShipStatus.SAFE, ship.getStatus());
    }

    @Test
    @DisplayName("Оценка жизни зависит от черт и понимания")
    void narratorAssessmentUsesTraitsAndUnderstanding() {
        // arrange
        Narrator narrator = new Narrator();
        Person he = new Person("He",
                EnumSet.of(Trait.IMPULSIVE, Trait.BRAVADO, Trait.ARROGANT, Trait.RESTLESS),
                UnderstandingLevel.NONE);
        Person other = new Person("Other",
                EnumSet.of(Trait.IMPULSIVE, Trait.BRAVADO, Trait.ARROGANT),
                UnderstandingLevel.PARTIAL);
        Person aware = new Person("Third",
                EnumSet.of(Trait.IMPULSIVE, Trait.BRAVADO, Trait.ARROGANT, Trait.RESTLESS),
                UnderstandingLevel.FULL);

        // assert & act
        assertEquals(LifeAssessment.TURBULENT_AND_LUCKY, narrator.assessLife(he));
        assertEquals(LifeAssessment.ORDINARY, narrator.assessLife(other));
        assertEquals(LifeAssessment.ORDINARY, narrator.assessLife(aware));
    }

    @Test
    @DisplayName("isCareless определяется по чертам характера")
    void isCarelessDependsOnTraits() {
        // arrange
        Person restless = new Person("Restless",
                EnumSet.of(Trait.RESTLESS), UnderstandingLevel.NONE);
        Person impulsive = new Person("Impulsive",
                EnumSet.of(Trait.IMPULSIVE), UnderstandingLevel.NONE);
        Person calm = new Person("Calm",
                EnumSet.of(Trait.BRAVADO), UnderstandingLevel.FULL);

        // assert & act
        assertTrue(restless.isCareless());
        assertTrue(impulsive.isCareless());
        assertFalse(calm.isCareless());
    }
}
