package it.polimi.ingsw.is25am09.Model.ShipComponents;

/**
 * The enum Resource type.
 */
public enum ResourceType {
    /**
     * Red resource type.
     */
    RED,
    /**
     * Yellow resource type.
     */
    YELLOW,
    /**
     * Green resource type.
     */
    GREEN,
    /**
     * Blue resource type.
     */
    BLUE;

    /**
     * Gets value.
     *
     * @return the value
     */
    int getValue() {
        switch(this){
            case RED: return 4;
            case YELLOW: return 3;
            case GREEN: return 2;
            case BLUE: return 1;
            default: return 0;
        }
    }
}
