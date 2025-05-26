package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a shield component that provides protection from two adjacent sides.
 * The shield can be rotated and activated to defend against attacks.
 * Always protects two adjacent sides simultaneously.
 */
public final class ShieldComponent extends ShipComponent{
    private Side[] pointing = new Side[2];
    private boolean active;

    /**
     * Constructs a new ShieldComponent with the specified parameters.
     * The shield protects the specified side and the adjacent counter-clockwise side.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param pointing the primary side this shield should protect
     */
    public ShieldComponent(Map<Side, Integer> connectorsMap, String path,
                           Side pointing){
        super(connectorsMap, path);
        this.flipped=false;
        this.pointing[0] = pointing;
        if(pointing == Side.NORTH) this.pointing[1] = Side.WEST;
        else if(pointing == Side.WEST) this.pointing[1] = Side.SOUTH;
        else if(pointing == Side.SOUTH) this.pointing[1] = Side.EAST;
        else if(pointing == Side.EAST) this.pointing[1] = Side.NORTH;
        this.active = false;
    }

    /**
     * Gets the array of sides this shield is currently protecting.
     * @return array containing the two protected sides
     */
    @Override
    public Side[] getPointingArray(){
        return pointing;
    }

    /**
     * Rotates the shield counter-clockwise and updates both protected sides.
     */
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

    /**
     * Rotates the shield clockwise and updates both protected sides.
     */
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

    /**
     * Sets the pointing array for the shield.
     * Sets the specified side and the next counter-clockwise side as protected.
     * @param pointing the primary side to protect
     */
    @Override
    public void setPointingArray(Side pointing ){
        this.pointing[0] = pointing;
        if(pointing == Side.NORTH) this.pointing[1] = Side.WEST;
        else if(pointing == Side.WEST) this.pointing[1] = Side.SOUTH;
        else if(pointing == Side.SOUTH) this.pointing[1] = Side.EAST;
        else if(pointing == Side.EAST) this.pointing[1] = Side.NORTH;
    }

    /**
     * Checks if a specific side is protected by this shield.
     * @param side the side to check
     * @return true if the side is protected, false otherwise
     */
    @Override
    public boolean isSideProtected(Side side){
        return pointing[0] == side || pointing[1] == side;
    }

    /**
     * Activates the shield component.
     * @throws Exception if activation fails
     */
    @Override
    public void activate() throws Exception {
        try {
            super.activate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.active = true;
    }

    /**
     * Deactivates the shield component.
     */
    @Override
    public void refuse(){
        this.active = false;
    }
}
