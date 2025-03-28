package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

public class BatteryMarker extends PhysicalComponent {
    private boolean batteryStatus;

    public BatteryMarker(String name, String description) {
        super(name, description);
        this.batteryStatus = true;
    }

    public boolean checkStatus() {
        return batteryStatus;
    }

    public void useEnergy() {
        this.batteryStatus = false;
    }
}
