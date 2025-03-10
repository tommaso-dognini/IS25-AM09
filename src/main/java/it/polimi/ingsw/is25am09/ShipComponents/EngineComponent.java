package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class EngineComponent extends ShipComponent{
    protected boolean active;

    public EngineComponent(Map<Side, Integer> connectorsMap,
                           int x, int y, boolean flipped,
                           ShipBoard ownerShip){
        super(connectorsMap, x, y, flipped, ownerShip);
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
