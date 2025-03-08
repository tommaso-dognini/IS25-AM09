package it.polimi.ingsw.is25am09.shipcomponents;

import java.awt.*;
import java.util.List;
import java.util.Map;

public class CannonComponent extends ShipComponent{
    private final boolean isdouble;
    private Side pointing;

    public CannonComponent(String name, ShipComponentType type,
                           Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                           ShipBoard ownerShip, boolean isdouble, Side pointing){
        super(name, type, connectorsMap, x, y, flipped, ownerShip);
        this.isdouble = isdouble;
        this.pointing = pointing;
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

    public double getFirePower(){
        double power = 0;
        if(pointing==Side.NORTH) power=1;
        else power=0.5;
        return isdouble ? power*2 : power;
    }

    //+isDouble(): bool

    public boolean isDouble(){
        return isdouble;
    }

    //+getPointing() : Side

    public Side getPointing(){
        return pointing;
    }

    //+setPointing(side : Side) : CannonComponent

    public void setPointing(Side pointing){
        this.pointing = pointing;
    }

    //+activate(): void

    public void activate(){
        if(isdouble) {
            //CHE SI FA?
        }
    }

    //+refuse(): void

    public void refuse(){
        if(isdouble) {
            //CHE SI FA?
        }
    }

}
