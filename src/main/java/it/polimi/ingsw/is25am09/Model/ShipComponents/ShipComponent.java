package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * The type Ship component.
 */
public sealed class ShipComponent implements Serializable permits CabinComponent, CannonComponent, EnergyHolderComponent, EngineComponent, HoldComponent, ShieldComponent, VitalSupportComponent {
    /**
     * The Connectors map.
     */
    protected Map<Side, Integer> connectorsMap;
    /**
     * The Flipped.
     */
    protected boolean flipped;
    /**
     * The Welded.
     */
    protected boolean welded = false;
    /**
     * The Image path.
     */
    protected String imagePath;
    /**
     * The Rotated.
     */
    protected int rotated=0;

    /**
     * The Dumb component.
     */
    protected boolean dumbComponent = false;

    /**
     * Instantiates a new Ship component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent the dumb component
     */
    public ShipComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent) {
        this.connectorsMap = connectorsMap;
        this.flipped = false;
        this.imagePath = path;
        this.dumbComponent = dumbComponent;
    }

    /**
     * Is welded boolean.
     *
     * @return the boolean
     */
    public boolean isWelded() {
        return welded && !dumbComponent;
    }

    /**
     * Weld.
     */
    public void weld() {
        welded = true;
    }

    /**
     * Left rotate.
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
     * Right rotate.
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
     * Gets image url.
     *
     * @return the image url
     */
    public String getImageUrl() {
        return this.imagePath;
    }

    /**
     * Gets type.
     *
     * @return the type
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
     * Get connectors int.
     *
     * @param side the side
     * @return the int
     */
    public int getConnectors(Side side){
        if(connectorsMap.get(side) == null){
            return 0;
        }else{
            return connectorsMap.get(side);
        }
    }

    /**
     * Is flipped boolean.
     *
     * @return the boolean
     */
    public boolean isFlipped(){
        return flipped;
    }

    /**
     * Flip.
     */
    public void flip(){
        flipped = true;
    }

    /**
     * Get rotated int.
     *
     * @return the int
     */
    public int getRotated(){
        return rotated;
    }

    /**
     * Gets image path.
     *
     * @return the image path
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Get inhabitants list.
     *
     * @return the list
     */
// Subclass-specific methods with default implementations
    public List<InhabitantsType> getInhabitants(){return null;}

    /**
     * Remove an astro dude.
     *
     * @throws Exception the exception
     */
    public void removeAnAstroDude() throws Exception {}

    /**
     * Add an astro dude.
     *
     * @param inhabitant the inhabitant
     * @throws Exception the exception
     */
    public void addAnAstroDude(InhabitantsType inhabitant) throws Exception{}

    /**
     * Set inhabitants.
     *
     * @param inhabitants the inhabitants
     */
    public void setInhabitants(List<InhabitantsType> inhabitants){}

    /**
     * Get fire power double.
     *
     * @return the double
     */
    public double getFirePower(){return 0;}

    /**
     * Is double boolean.
     *
     * @return the boolean
     */
    public boolean isDouble(){return false; }

    /**
     * Get pointing side.
     *
     * @return the side
     */
    public Side getPointing(){return null;}

    /**
     * Set pointing.
     *
     * @param pointing the pointing
     */
    public void setPointing(Side pointing){}

    /**
     * Activate.
     *
     * @throws Exception the exception
     */
    public void activate() throws Exception {}

    /**
     * Get color rocket color.
     *
     * @return the rocket color
     */
    public RocketColor getColor(){return null;}

    /**
     * Get size int.
     *
     * @return the int
     */
    public int getSize(){return 0;}

    /**
     * Get num of batteries int.
     *
     * @return the int
     */
    public int getNumOfBatteries(){return 0;}

    /**
     * Set n.
     *
     * @param numOfBatteries the num of batteries
     */
    public void setN(int numOfBatteries){}

    /**
     * Use battery.
     *
     * @throws Exception the exception
     */
    public void useBattery() throws Exception{}

    /**
     * Get resource map map.
     *
     * @return the map
     */
    public Map<ResourceType, Integer> getResourceMap(){return null;}

    /**
     * Remove n resources.
     *
     * @param resourceType the resource type
     * @param n            the n
     * @throws Exception the exception
     */
    public void removeNResources(ResourceType resourceType, int n) throws Exception {}

    /**
     * Is special boolean.
     *
     * @return the boolean
     */
    public boolean isSpecial(){return false;}

    /**
     * Add resources.
     *
     * @param resourceType the resource type
     * @param n            the n
     * @throws Exception the exception
     */
    public void addResources(ResourceType resourceType, int n) throws Exception {}

    /**
     * Gets num total resources.
     *
     * @return the num total resources
     */
    protected int getNumTotalResources() {
        return 0;
    }

    /**
     * Get pointing array side [ ].
     *
     * @return the side [ ]
     */
    public Side[] getPointingArray(){return null;}

    /**
     * Is side protected boolean.
     *
     * @param side the side
     * @return the boolean
     */
    public boolean isSideProtected(Side side){return false;}

    /**
     * Get vital color alien type.
     *
     * @return the alien type
     */
    public AlienType getVitalColor(){return null;}

    /**
     * Fill battery.
     */
    public void fillBattery(){
    }
}