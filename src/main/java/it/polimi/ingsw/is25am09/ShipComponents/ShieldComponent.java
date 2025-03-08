package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public class ShieldComponent extends ShipComponent{
    private Side[] pointing;

    public ShieldComponent(String name, ShipComponentType type,
                           Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                           ShipBoard ownerShip, Side[] pointing){
        super(name, type, connectorsMap, x, y, flipped, ownerShip);
        this.pointing = pointing;
    }

    //+getPointingArray() : Side[2]

    public Side[] getPointingArray(){
        return pointing;
    }

    //+leftRotate() : void
    @Override
    public void leftRotate(){
        super.leftRotate();
        switch (pointing[0]){
            case Side.NORTH -> pointing[0] = Side.WEST;
            case Side.WEST -> pointing[0] = Side.SOUTH;
            case Side.SOUTH -> pointing[0] = Side.EAST;
            case Side.EAST -> pointing[0] = Side.NORTH;
        }
        switch (pointing[1]){
            case Side.NORTH -> pointing[1] = Side.WEST;
            case Side.WEST -> pointing[1] = Side.SOUTH;
            case Side.SOUTH -> pointing[1] = Side.EAST;
            case Side.EAST -> pointing[1] = Side.NORTH;
        }
    }

    //+rightRotate() : void
    @Override
    public void rightRotate(){
        super.rightRotate();
        switch (pointing[0]) {
            case Side.NORTH -> pointing[0] = Side.EAST;
            case Side.EAST -> pointing[0] = Side.SOUTH;
            case Side.SOUTH -> pointing[0] = Side.WEST;
            case Side.WEST -> pointing[0] = Side.NORTH;
        }
        switch (pointing[1]) {
            case Side.NORTH -> pointing[1] = Side.EAST;
            case Side.EAST -> pointing[1] = Side.SOUTH;
            case Side.SOUTH -> pointing[1] = Side.WEST;
            case Side.WEST -> pointing[1] = Side.NORTH;
        }
    }

    //+setPointingArray(sides : Side[2]) : void

    public void setPointingArray(Side[] pointing){
        this.pointing = pointing;
    }

    //+isSideProtected(side : Side) : bool

    public boolean isSideProtected(Side side){
        return pointing[0] == side || pointing[1] == side;
    }

    //+activate(): void

    public void activate(){
        /*CHE SI FA?*/
    }

    //+refuse(): void

    public void refuse(){
        /*CHE SI FA?*/
    }
}
