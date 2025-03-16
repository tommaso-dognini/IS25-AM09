package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public sealed class CannonComponent extends ShipComponent permits DoubleCannonComponent {
    protected Side pointing;
    protected boolean active;

    public CannonComponent(Map<Side, Integer> connectorsMap,
                           boolean flipped, Side pointing){
        super(connectorsMap, flipped);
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

    //+isDouble(): bool
    @Override
    public boolean isDouble(){
        return false;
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

}
