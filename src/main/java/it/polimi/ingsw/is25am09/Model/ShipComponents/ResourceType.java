package it.polimi.ingsw.is25am09.Model.ShipComponents;

public enum ResourceType {
    RED,
    YELLOW,
    GREEN,
    BLUE;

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
