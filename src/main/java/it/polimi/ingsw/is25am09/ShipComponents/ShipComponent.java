package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;

import java.util.*;

// CHIAMO removeBattery SOLO SE internalState == -5

public class ShipComponent{
    protected Map<Side, Integer> connectorsMap;   //Gli interi vanno da 0 (liscio) a 3 (universale)
    protected int x;
    protected int y;
    protected boolean flipped;
    protected ShipBoard ownerShip;
    protected Game game;
    protected int precState;

    //Constructor methods

    public ShipComponent(Map<Side, Integer> connectorsMap,
                         int x, int y, boolean flipped,
                         ShipBoard ownerShip, Game game) {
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
    public List<InhabitantsType> getInhabitants(){return null;}
    public void removeAnAstroDude() throws Exception {}
    public void addAnAstroDude(InhabitantsType inhabitant){}
    public void setInhabitants(List<InhabitantsType> inhabitants){}

    public double getFirePower(){return 0;}
    public boolean isDouble(){return false; }
    public Side getPointing(){return null;}
    public void setPointing(Side pointing){}

    public void activate() throws Exception {
        List<ShipComponent> energysources;
        ShipBoard ownerShip = this.game.getCurrentPlayer().getShipBoard();
        energysources=ownerShip.getAllCoordinates(ShipComponentType.ENERGY_HOLDER).stream()
                .filter(x -> ownerShip.isUsableCoordinates(x[0], x[1]))
                .map(x -> ownerShip.getComponent(x[0], x[1]))
                .filter(comp -> comp.getNumOfBatteries()>0)
                .toList();

        if(energysources.isEmpty()){
            refuse();
            throw new Exception("You don't have any battery to remove");
        }
        else {
            // sdiventera un upodate della view
            for(ShipComponent comp : energysources){
                int[] coord;
                try {
                    coord = this.game.getCurrentPlayer().getShipBoard().getComponentCoordinates(comp);
                } catch (Exception e) {
                    throw new Exception(e);
                }
                System.out.println("Componente: " + coord[0] + " " + coord[1]);
            }
        }
        this.precState = game.getInternalState();
        this.game.setInternalState(-5);
    }

    public void removeBattery(int x, int y, Player player) throws Exception
    {
        if (this.game.getInternalState() != -5)
        {
            throw new Exception("The game is not in the right state to remove a battery");
        }
        ShipComponent selected;
        if (player != this.game.getCurrentPlayer())
        {
            throw new Exception("The selected player is not the current player");
        }

        try {
            selected = this.game.getCurrentPlayer().getShipBoard().getComponent(x, y);
        } catch (Exception e) {
            throw new Exception(e);
        }

        if (selected.getType() != ShipComponentType.ENERGY_HOLDER) {
            throw new Exception("Cannot remove battery from a non-energy holder component");
        }

        try {
            selected.useBattery();
        } catch (Exception e) {
            throw new Exception(e);
        }
        this.game.setInternalState(this.precState);
    }

    public void refuse(){}

    public RocketColor getColor(){return null;}

    public int getSize(){return 0;}
    public int getNumOfBatteries(){return 0;}
    public void setN(int numOfBatteries){}
    public void useBattery() throws Exception{}
    public void addBattery() throws Exception{}

    public int getEnginePower(){return 0;}

    public Map<ResourceType, Integer> getResourceMap(){return null;}
    public void removeNResources(ResourceType resourceType, int n) throws Exception {}
    public boolean isSpecial(){return false;}
    public void addResources(ResourceType resourceType, int n) throws Exception {}

    public Side[] getPointingArray(){return null;}
    public void setPointingArray(Side pointing){}
    public boolean isSideProtected(Side side){return false;};

    public AlienType getVitalColor(){return null;}
    public void fillBattery(){

    }
}