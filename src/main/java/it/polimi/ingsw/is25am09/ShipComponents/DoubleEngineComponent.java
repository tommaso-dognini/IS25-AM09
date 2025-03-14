package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;

import java.util.*;

public class DoubleEngineComponent extends EngineComponent{

    public DoubleEngineComponent(Map<Side, Integer> connectorsMap, int x, int y, boolean flipped, ShipBoard ownerShip) {
        super(connectorsMap, x, y, flipped, ownerShip);
    }

    @Override
    public void activate(){
        super.activate();
        this.active = true;
    }

    //+refuse(): void
    @Override
    public void refuse(){
        this.active=false;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return true;
    }
}
