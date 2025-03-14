package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;

import java.util.*;

public class DoubleCannonComponent extends CannonComponent{

    public DoubleCannonComponent(Map<Side, Integer> connectorsMap, int x, int y, boolean flipped, ShipBoard ownerShip, Side pointing) {
        super(connectorsMap, x, y, flipped, ownerShip, pointing);
    }

    @Override
    public void activate(){
        super.activate();
        this.active = true;
    }

    //+refuse(): void
    @Override
    public void refuse(){
        this.active = false;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return true;
    }
}
