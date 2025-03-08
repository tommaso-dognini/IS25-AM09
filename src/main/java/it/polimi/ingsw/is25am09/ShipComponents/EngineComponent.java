package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public class EngineComponent extends ShipComponent{
    private boolean isdouble;
    private boolean active;

    public EngineComponent(String name, ShipComponentType type,
                           Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                           ShipBoard ownerShip, boolean isdouble){
        super(name, type, connectorsMap, x, y, flipped, ownerShip);
        this.isdouble = isdouble;
        this.active = false;
    }

    //+leftRotate() : void        /'Non possono ruotare (ovveride)'/
    @Override
    public void leftRotate(){}

    //+rightRotate() : void       /'Non possono ruotare (ovveride)'/
    @Override
    public void rightRotate(){}

    //+getEnginePower() : int

    public int getEnginePower(){
        return isdouble ? 2 : 1;
    }

    //+isDouble(): bool

    public boolean isDouble(){
        return isdouble;
    }

    //+activate(): void

    public void activate(){
        if(isdouble){
            //CHE SI FA?
        }
    }

    //+refuse(): void

    public void refuse(){
        if(isdouble){
            //CHE SI FA?
        }
    }

}
