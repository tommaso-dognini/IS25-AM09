package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public class EngineComponent extends ShipComponent{
    private boolean isdouble;
    private boolean active;

    public EngineComponent(Map<Side, Integer> connectorsMap,
                           int x, int y, boolean flipped,
                           ShipBoard ownerShip, boolean isdouble){
        super(connectorsMap, x, y, flipped, ownerShip);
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
    @Override
    public int getEnginePower(){
        if(isdouble && !active) return 0;
        return isdouble ? 2 : 1;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return isdouble;
    }

    //+activate(): void
    @Override
    public void activate(EnergyHolderComponent energy){
        if(isdouble) {
            energy.useBattery();
            this.active = true;
        }
    }

    //+refuse(): void
    @Override
    public void refuse(){
        if(isdouble){
            if(isdouble) {
                this.active = false;
            }
        }
    }

}
