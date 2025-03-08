package it.polimi.ingsw.is25am09.shipcomponents;

import java.util.*;

public class VitalSupportComponent extends ShipComponent{
    private AlienType color;

    public VitalSupportComponent(String name, ShipComponentType type,
                                 Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                                 ShipBoard ownerShip, AlienType color){
        super(name, type, connectorsMap, x, y, flipped, ownerShip);
        this.color = color;
    }

    //+getColor() : color

    public AlienType getColor(){
        return color;
    }

}
