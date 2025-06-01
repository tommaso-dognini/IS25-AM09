package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.Map;

/**
 * The type Cannon component.
 */
public sealed class CannonComponent extends ShipComponent permits DoubleCannonComponent {
    /**
     * The Pointing.
     */
    protected Side pointing;

    /**
     * Instantiates a new Cannon component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     */
    public CannonComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent) {
        super(connectorsMap, path, dumbComponent);
        this.flipped = false;
        this.pointing = Side.NORTH;
    }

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

    @Override
    public boolean isDouble(){
        return false;
    }

    @Override
    public Side getPointing(){
        return pointing;
    }

    @Override
    public void setPointing(Side pointing){
        this.pointing = pointing;
    }

}
