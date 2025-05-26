package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents an engine component for ship propulsion.
 * Extends ShipComponent and provides functionality for directional pointing, rotation, and activation.
 * Can be either single engine or extended by DoubleEngineComponent.
 */
public sealed class EngineComponent extends ShipComponent permits DoubleEngineComponent {
    protected boolean active;
    protected Side pointing;

    /**
     * Constructs a new EngineComponent with the specified connectors and image path.
     * The engine initially points South and is inactive.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     */
    public EngineComponent(Map<Side, Integer> connectorsMap, String path){
        super(connectorsMap, path);
        this.flipped=false;
        this.active = false;
        this.pointing = Side.SOUTH;
    }

    /**
     * Rotates the engine counter-clockwise and updates its pointing direction.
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
     * Rotates the engine clockwise and updates its pointing direction.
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
     * Checks if this is a double engine.
     * @return false for single engine, true for double engine (overridden in subclass)
     */
    @Override
    public boolean isDouble(){
        return false;
    }

    /**
     * Gets the direction the engine is currently pointing.
     * @return the side the engine is pointing towards
     */
    @Override
    public Side getPointing(){
        return pointing;
    }

    /**
     * Sets the direction the engine should point.
     * @param pointing the side the engine should point towards
     */
    @Override
    public void setPointing(Side pointing){
        this.pointing = pointing;
    }
}
