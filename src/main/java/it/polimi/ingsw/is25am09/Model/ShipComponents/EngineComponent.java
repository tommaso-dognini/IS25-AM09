package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public sealed class EngineComponent extends ShipComponent permits DoubleEngineComponent {
    protected boolean active;

    public EngineComponent(Map<Side, Integer> connectorsMap){
        super(connectorsMap);
        this.flipped=false;
        this.active = false;
    }

    //+leftRotate() : void        /'Non possono ruotare (ovveride)'/
    @Override
    public void leftRotate(){}

    //+rightRotate() : void       /'Non possono ruotare (ovveride)'/
    @Override
    public void rightRotate(){}

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return false;
    }

}
