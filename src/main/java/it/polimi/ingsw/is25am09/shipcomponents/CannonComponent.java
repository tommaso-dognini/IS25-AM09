package it.polimi.ingsw.is25am09.shipcomponents;

import java.awt.*;
import java.util.List;
import java.util.Map;

public class CannonComponent extends ShipComponent{
    private final boolean isdouble;
    private Side pointing;
    private boolean active;

    public CannonComponent(Map<Side, Integer> connectorsMap,
                           int x, int y, boolean flipped,
                           ShipBoard ownerShip, boolean isdouble, Side pointing){
        super(connectorsMap, x, y, flipped, ownerShip);
        this.isdouble = isdouble;
        this.pointing = pointing;
        this.active = false;
    }

    //+leftRotate() : void
    @Override
    public void leftRotate(){
        super.leftRotate();
        switch (pointing){
            case Side.NORTH -> pointing = Side.WEST;
            case Side.WEST -> pointing = Side.SOUTH;
            case Side.SOUTH -> pointing = Side.EAST;
            case Side.EAST -> pointing = Side.NORTH;
        }
    }

    //+rightRotate() : void
    @Override
    public void rightRotate(){
        super.rightRotate();
        switch (pointing) {
            case Side.NORTH -> pointing = Side.EAST;
            case Side.EAST -> pointing = Side.SOUTH;
            case Side.SOUTH -> pointing = Side.WEST;
            case Side.WEST -> pointing = Side.NORTH;
        }
    }

    //+getFirePower() : int
    @Override
    public double getFirePower(){
        double power = 0;
        if(pointing==Side.NORTH) power=1;
        else power=0.5;
        if(isdouble && !active) return 0;
        return isdouble ? power*2 : power;
    }

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return isdouble;
    }

    //+getPointing() : Side
    @Override
    public Side getPointing(){
        return pointing;
    }

    //+setPointing(side : Side) : CannonComponent
    @Override
    public void setPointing(Side pointing){
        this.pointing = pointing;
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
        if(isdouble) {
            this.active = false;
        }
    }

}
