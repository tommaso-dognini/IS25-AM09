package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a cannon component for ship weaponry.
 * Extends ShipComponent and provides functionality for directional pointing and rotation.
 * Can be either single or double cannon (extended by DoubleCannonComponent).
 */
public sealed class CannonComponent extends ShipComponent permits DoubleCannonComponent {
    protected Side pointing;

    /**
     * Constructs a new CannonComponent with the specified connectors and image path.
     * The cannon initially points North and is not flipped.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     */
    public CannonComponent(Map<Side, Integer> connectorsMap, String path){
        super(connectorsMap, path);
        this.flipped=false;
        this.pointing = Side.NORTH;
    }

    /**
     * Rotates the cannon counter-clockwise and updates its pointing direction.
     */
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

    /**
     * Rotates the cannon clockwise and updates its pointing direction.
     */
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

    /**
     * Checks if this is a double cannon.
     * @return false for single cannon, true for double cannon (overridden in subclass)
     */
    @Override
    public boolean isDouble(){
        return false;
    }

    /**
     * Gets the direction the cannon is currently pointing.
     * @return the side the cannon is pointing towards
     */
    @Override
    public Side getPointing(){
        return pointing;
    }

    /**
     * Sets the direction the cannon should point.
     * @param pointing the side the cannon should point towards
     */
    @Override
    public void setPointing(Side pointing){
        this.pointing = pointing;
    }

}
