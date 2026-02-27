package edu.itmo.domain;

// корабль
public class Ship {
    private ShipStatus status = ShipStatus.SAFE;

    public ShipStatus getStatus() {
        return status;
    }

    // применить взаимодействие с панелью
    public void applyPanelInteraction(ControlPanel panel, Person actor) {
        if (panel.isDangerousActionTriggered()) {
            if (actor.isCareless()) {
                status = ShipStatus.DESTROYED;
            } else {
                status = ShipStatus.IN_DANGER;
            }
        }
    }
}
