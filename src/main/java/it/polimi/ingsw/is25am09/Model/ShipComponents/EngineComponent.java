package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public sealed class EngineComponent extends ShipComponent permits DoubleEngineComponent {
    protected boolean active;
    protected Side pointing;

    public EngineComponent(Map<Side, Integer> connectorsMap, String path){
        super(connectorsMap, path);
        this.flipped=false;
        this.active = false;
        this.pointing = Side.SOUTH;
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
