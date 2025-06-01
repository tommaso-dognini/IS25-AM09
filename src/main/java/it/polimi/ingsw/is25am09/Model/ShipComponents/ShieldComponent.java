package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.Map;

/**
 * The type Shield component.
 */
public final class ShieldComponent extends ShipComponent{
    private Side[] pointing = new Side[2];
    private boolean active;

    /**
     * Instantiates a new Shield component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     * @param pointing      the pointing
     */
    public ShieldComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent,
                           Side pointing) {
        super(connectorsMap, path, dumbComponent);
        this.flipped = false;
        this.pointing[0] = pointing;
        if (pointing == Side.NORTH) this.pointing[1] = Side.WEST;
        else if (pointing == Side.WEST) this.pointing[1] = Side.SOUTH;
        else if (pointing == Side.SOUTH) this.pointing[1] = Side.EAST;
        else if (pointing == Side.EAST) this.pointing[1] = Side.NORTH;
        this.active = false;
    }

    @Override
    public Side[] getPointingArray(){
        return pointing;
    }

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

    @Override
    public boolean isSideProtected(Side side){
        return pointing[0] == side || pointing[1] == side;
    }

    @Override
    public void activate() throws Exception {
        try {
            super.activate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.active = true;
    }
}
