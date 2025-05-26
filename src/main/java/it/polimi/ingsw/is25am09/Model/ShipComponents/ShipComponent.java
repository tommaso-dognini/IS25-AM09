package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Abstract base class for all ship components.
 * Provides common functionality for connectors, rotation, flipping, and welding.
 * Extended by specific component types like cabins, cannons, engines, etc.
 */
public sealed class ShipComponent permits CabinComponent, CannonComponent, EnergyHolderComponent, EngineComponent, HoldComponent, ShieldComponent, VitalSupportComponent {
    /** Map of connector types for each side (values range from 0 (smooth) to 3 (universal)) */
    protected Map<Side, Integer> connectorsMap;
    protected boolean flipped;
    protected boolean welded = false;
    protected String imagePath;
    protected int rotated=0;

    /**
     * Constructs a new ShipComponent with the specified connectors and image path.
     * @param connectorsMap map of connector types for each side of the component
     * @param path path to the component's image resource
     */
    public ShipComponent(Map<Side, Integer> connectorsMap, String path) {
        this.connectorsMap = connectorsMap;
        this.flipped = false;
        this.imagePath = path;
    }

    /**
     * Checks if this component is welded to the ship.
     * @return true if welded, false otherwise
     */
    public boolean isWelded() {
        return welded;
    }

    /**
     * Welds this component to the ship, making it permanent.
     */
    public void weld() {
        welded = true;
    }

    /**
     * Rotates the component counter-clockwise by 90 degrees.
     * Updates connector positions accordingly.
     */
    public void leftRotate(){
        int mem = connectorsMap.get(Side.NORTH);
        connectorsMap.put(Side.NORTH, connectorsMap.get(Side.EAST));
        connectorsMap.put(Side.EAST, connectorsMap.get(Side.SOUTH));
        connectorsMap.put(Side.SOUTH, connectorsMap.get(Side.WEST));
        connectorsMap.put(Side.WEST, mem);
        rotated = (rotated - 1) % 4;
    }

    /**
     * Rotates the component clockwise by 90 degrees.
     * Updates connector positions accordingly.
     */
    public void rightRotate(){
        int mem = connectorsMap.get(Side.NORTH);
        connectorsMap.put(Side.NORTH, connectorsMap.get(Side.WEST));
        connectorsMap.put(Side.WEST, connectorsMap.get(Side.SOUTH));
        connectorsMap.put(Side.SOUTH, connectorsMap.get(Side.EAST));
        connectorsMap.put(Side.EAST, mem);
        rotated = (rotated + 1) % 4;
    }

    /**
     * Gets the image URL for this component.
     * @return the path to the component's image
     */
    public String getImageUrl() {
        return this.imagePath;
    }

    /**
     * Gets the type of this ship component.
     * @return the component type enum value
     */
    public ShipComponentType getType() {
        return switch (this) {
            case CabinComponent cabinComponent -> ShipComponentType.CABIN;
            case CannonComponent cannonComponent -> ShipComponentType.CANNON;
            case EnergyHolderComponent energyHolderComponent -> ShipComponentType.ENERGY_HOLDER;
            case EngineComponent engineComponent -> ShipComponentType.ENGINE;
            case HoldComponent holdComponent -> ShipComponentType.HOLD;
            case ShieldComponent shieldComponent -> ShipComponentType.SHIELD;
            case VitalSupportComponent vitalSupportComponent -> ShipComponentType.VITAL_SUPPORT;
            default -> ShipComponentType.PIPE;
        };
    }

    /**
     * Gets the connector type for the specified side.
     * @param side the side to check
     * @return the connector type (0-3), or 0 if no connector exists
     */
    public int getConnectors(Side side){
        if(connectorsMap.get(side) == null){
            return 0;
        }else{
            return connectorsMap.get(side);
        }
    }

    /**
     * Checks if this component is flipped.
     * @return true if flipped, false otherwise
     */
    public boolean isFlipped(){
        return flipped;
    }

    /**
     * Flips this component.
     */
    public void flip(){
        flipped = true;
    }

    /**
     * Gets the number of 90-degree rotations applied to this component.
     * @return rotation count (0-3)
     */
    public int getRotated(){
        return rotated;
    }

    /**
     * Gets the image path for this component.
     * @return the path to the component's image
     */
    public String getImagePath() {
        return imagePath;
    }

    // Subclass-specific methods with default implementations
    public List<InhabitantsType> getInhabitants(){return null;}
    public void removeAnAstroDude() throws Exception {}
    public void addAnAstroDude(InhabitantsType inhabitant) throws Exception{}
    public void setInhabitants(List<InhabitantsType> inhabitants){}

    public double getFirePower(){return 0;}
    public boolean isDouble(){return false; }
    public Side getPointing(){return null;}
    public void setPointing(Side pointing){}

    public void activate() throws Exception {}

    public void refuse(){}

    public RocketColor getColor(){return null;}

    public int getSize(){return 0;}
    public int getNumOfBatteries(){return 0;}
    public void setN(int numOfBatteries){}
    public void useBattery() throws Exception{}
    public void addBattery() throws Exception{}

    public Map<ResourceType, Integer> getResourceMap(){return null;}
    public void removeNResources(ResourceType resourceType, int n) throws Exception {}
    public boolean isSpecial(){return false;}
    public void addResources(ResourceType resourceType, int n) throws Exception {}

    protected int getNumTotalResources() {
        return 0;
    }

    public Side[] getPointingArray(){return null;}
    public void setPointingArray(Side pointing){}
    public boolean isSideProtected(Side side){return false;}

    public AlienType getVitalColor(){return null;}
    public void fillBattery(){
    }
}