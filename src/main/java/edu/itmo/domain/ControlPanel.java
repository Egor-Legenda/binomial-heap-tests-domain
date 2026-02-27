package edu.itmo.domain;

// панель управления кораблем
public class ControlPanel {
    private final PanelImportance importance; // значимость
    private boolean touched;  // касаются ли ее
    private boolean dangerousActionTriggered; // вызвала ли она опасное действие

    public ControlPanel(PanelImportance importance) {
        this.importance = importance;
    }

    public boolean isTouched() {
        return touched;
    }

    public boolean isDangerousActionTriggered() {
        return dangerousActionTriggered;
    }

    public void touch() {
        touched = true;
    }

    public void release() {
        touched = false;
        dangerousActionTriggered = false;
    }

    public void triggerDangerousAction() {
        if (touched && importance == PanelImportance.CRITICAL) {
            dangerousActionTriggered = true;
        }
    }
}
