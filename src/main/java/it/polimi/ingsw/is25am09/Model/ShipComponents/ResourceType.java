package it.polimi.ingsw.is25am09.Model.ShipComponents;

/**
 * Enumeration representing the different types of resources that can be stored in ship holds.
 * Each resource type has a different value and strategic importance.
 */
public enum ResourceType {
    /** Red resources - highest value, can only be stored in special holds */
    RED,
    /** Yellow resources - second highest value */
    YELLOW,
    /** Green resources - medium value */
    GREEN,
    /** Blue resources - lowest value */
    BLUE;

    /**
     * Gets the point value of this resource type.
     * @return the point value (4 for red, 3 for yellow, 2 for green, 1 for blue)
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
