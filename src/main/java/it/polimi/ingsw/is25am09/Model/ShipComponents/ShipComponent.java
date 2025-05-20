package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

// CHIAMO removeBattery SOLO SE internalState == -5

public sealed class ShipComponent permits CabinComponent, CannonComponent, EnergyHolderComponent, EngineComponent, HoldComponent, ShieldComponent, VitalSupportComponent {
    protected Map<Side, Integer> connectorsMap;   //Gli interi vanno da 0 (liscio) a 3 (universale)
    protected boolean flipped;
    protected boolean welded = false;
    protected String imagePath;
    protected int rotated=0;

    //Constructor methods

    public ShipComponent(Map<Side, Integer> connectorsMap, String path) {
        this.connectorsMap = connectorsMap;
        this.flipped = false;
        this.imagePath = path;
    }

    //+isWelded() : bool
    public boolean isWelded() {
        return welded;
    }

    //+weld() : void
    public void weld() {
        welded = true;
    }

    //+leftRotate() : void

    public void leftRotate(){
        int mem = connectorsMap.get(Side.NORTH);
        connectorsMap.put(Side.NORTH, connectorsMap.get(Side.EAST));
        connectorsMap.put(Side.EAST, connectorsMap.get(Side.SOUTH));
        connectorsMap.put(Side.SOUTH, connectorsMap.get(Side.WEST));
        connectorsMap.put(Side.WEST, mem);
        rotated = (rotated - 1) % 4;
    }

    //+rightRotate() : void

    public void rightRotate(){
        int mem = connectorsMap.get(Side.NORTH);
        connectorsMap.put(Side.NORTH, connectorsMap.get(Side.WEST));
        connectorsMap.put(Side.WEST, connectorsMap.get(Side.SOUTH));
        connectorsMap.put(Side.SOUTH, connectorsMap.get(Side.EAST));
        connectorsMap.put(Side.EAST, mem);
        rotated = (rotated + 1) % 4;
    }

    public String getImageUrl() {
        return this.imagePath;
    }

    //+getType() : ShipComponentType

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

    //+getConnectors(side: Side) : int

    public int getConnectors(Side side){
        if(connectorsMap.get(side) == null){
            return 0;
        }else{
            return connectorsMap.get(side);
        }
    }

    //    +isFlipped() : bool

    public boolean isFlipped(){
        return flipped;
    }

    //    +flip() : void

    public void flip(){
        flipped = true;
    }

    public int getRotated(){
        return rotated;
    }

    //subclasses methods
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
    public boolean isSideProtected(Side side){return false;};

    public AlienType getVitalColor(){return null;}
    public void fillBattery(){
    }
    public String getImagePath() {
        return imagePath;
    }
}