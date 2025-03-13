package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

// NOTE
// da RIMUOVERE LE coordinate e ownership : ne teniamo traccia nella shipBoard (altrimenti per ogni componte ce da settare tutto)

public class ShipComponent{
    protected Map<Side, Integer> connectorsMap;   //Gli interi vanno da 0 (liscio) a 3 (universale)
    protected int x;
    protected int y;
    protected boolean flipped;
    protected ShipBoard ownerShip;

    //Constructor methods

    public ShipComponent(Map<Side, Integer> connectorsMap,
                         int x, int y, boolean flipped,
                         ShipBoard ownerShip){
        this.connectorsMap = connectorsMap;
        this.x = x;
        this.y = y;
        this.flipped = flipped;
        this.ownerShip = ownerShip;
    }

    //+leftRotate() : void

    public void leftRotate(){
        int mem = connectorsMap.get(Side.NORTH);
        connectorsMap.put(Side.NORTH, connectorsMap.get(Side.EAST));
        connectorsMap.put(Side.EAST, connectorsMap.get(Side.SOUTH));
        connectorsMap.put(Side.SOUTH, connectorsMap.get(Side.WEST));
        connectorsMap.put(Side.WEST, mem);
    }

    //+rightRotate() : void

    public void rightRotate(){
        int mem = connectorsMap.get(Side.NORTH);
        connectorsMap.put(Side.NORTH, connectorsMap.get(Side.WEST));
        connectorsMap.put(Side.WEST, connectorsMap.get(Side.SOUTH));
        connectorsMap.put(Side.SOUTH, connectorsMap.get(Side.EAST));
        connectorsMap.put(Side.EAST, mem);
    }

    //+getType() : ShipComponentType

    public ShipComponentType getType() {
        if(this instanceof CabinComponent){return ShipComponentType.CABIN;}
        else if(this instanceof CannonComponent){return ShipComponentType.CANNON;}
        else if(this instanceof EnergyHolderComponent){return ShipComponentType.ENERGY_HOLDER;}
        else if(this instanceof EngineComponent){return ShipComponentType.ENGINE;}
        else if(this instanceof HoldComponent){return ShipComponentType.HOLD;}
        else if(this instanceof ShieldComponent){return ShipComponentType.SHIELD;}
        else if(this instanceof VitalSupportComponent){return ShipComponentType.VITAL_SUPPORT;}
        else return ShipComponentType.PIPE;
    }

    //+getConnectors(side: Side) : int

    public int getConnectors(Side side) throws NullPointerException{
        return connectorsMap.get(side);
    }

    //+getConnectedComponents() : List<ShipComponent>

    public List<ShipComponent> getConnectedComponents() throws RuntimeException{
        try {
            return ownerShip.getConnectedComponents(x, y);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //    +getCoordinates() : int[2]

    public int[] getCoordinates(){
        int[] coordinates = new int[2];
        coordinates[0] = this.x;
        coordinates[1] = this.y;
        return coordinates;
    }

    //    +setCoordinates(x : int, y : int) : void

    public void setCoordinates(int x, int y){
        this.x = x;
        this.y = y;
    }

    //    +isFlipped() : bool

    public boolean isFlipped(){
        return flipped;
    }

    //    +flip() : void

    public void flip(){
        flipped = !flipped;
    }

    //subclasses methods
    public List<InhabitantsType> getInhabitants(){return this.getInhabitants();}
    public void removeAnAstroDude(){this.removeAnAstroDude();}
    public void addAnAstroDude(InhabitantsType inhabitant){this.addAnAstroDude(inhabitant);}
    public void setInhabitants(List<InhabitantsType> inhabitants){this.setInhabitants(inhabitants);}

    public double getFirePower(){return this.getFirePower();}
    public boolean isDouble(){return this.isDouble();}
    public Side getPointing(){return this.getPointing();}
    public void setPointing(Side pointing){this.setPointing(pointing);}
    public void activate() throws Exception{this.activate();}
    public void refuse(){this.refuse();}

    public RocketColor getColor(){return this.getColor();}

    public int getSize(){return this.getSize();}
    public int getNumOfBatteries(){return this.getNumOfBatteries();}
    public void setN(int numOfBatteries){this.setN(numOfBatteries);}
    public void useBattery(){this.useBattery();}
    public void addBattery(){this.addBattery();}

    public int getEnginePower(){return this.getEnginePower();}

    public Map<ResourceType, Integer> getResourceMap(){return this.getResourceMap();}
    public void removeNResources(ResourceType resourceType, int n) {this.removeNResources(resourceType, n);}
    public boolean isSpecial(){return this.isSpecial();}
    public void addResources(ResourceType resourceType, int n){this.addResources(resourceType, n);}

    public Side[] getPointingArray(){return this.getPointingArray();}
    public void setPointingArray(Side pointing){this.setPointingArray(pointing);}
    public boolean isSideProtected(Side side){return this.isSideProtected(side);};

    public AlienType getVitalColor(){return this.getVitalColor();}
}