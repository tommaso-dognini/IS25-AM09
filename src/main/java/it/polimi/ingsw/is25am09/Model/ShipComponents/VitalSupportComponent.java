package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public final class VitalSupportComponent extends ShipComponent{
    private final AlienType color;

    public VitalSupportComponent(Map<Side, Integer> connectorsMap, String path,
                                 AlienType color){
        super(connectorsMap, path);
        this.flipped=false;
        this.color = color;
    }

    //+getColor() : color
    @Override
    public AlienType getVitalColor(){
        return color;
    }

}
