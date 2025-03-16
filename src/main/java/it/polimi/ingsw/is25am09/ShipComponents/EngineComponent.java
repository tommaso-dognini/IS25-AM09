package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public sealed class EngineComponent extends ShipComponent permits DoubleEngineComponent {
    protected boolean active;

    public EngineComponent(Map<Side, Integer> connectorsMap,
                           boolean flipped){
        super(connectorsMap, flipped);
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
