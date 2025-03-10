package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class VitalSupportComponent extends ShipComponent{
    private final AlienType color;

    public VitalSupportComponent(Map<Side, Integer> connectorsMap,
                                 int x, int y, boolean flipped,
                                 ShipBoard ownerShip, AlienType color){
        super(connectorsMap, x, y, flipped, ownerShip);
        this.color = color;
    }

    //+getColor() : color
    @Override
    public AlienType getVitalColor(){
        return color;
    }

}
