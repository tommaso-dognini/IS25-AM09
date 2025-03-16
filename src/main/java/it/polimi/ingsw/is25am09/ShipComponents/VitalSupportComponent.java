package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public final class VitalSupportComponent extends ShipComponent{
    private final AlienType color;

    public VitalSupportComponent(Map<Side, Integer> connectorsMap,
                                 boolean flipped, AlienType color){
        super(connectorsMap, flipped);
        this.color = color;
    }

    //+getColor() : color
    @Override
    public AlienType getVitalColor(){
        return color;
    }

}
