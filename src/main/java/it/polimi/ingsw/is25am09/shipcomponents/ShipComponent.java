package it.polimi.ingsw.is25am09.shipcomponents;

import com.sun.jdi.StringReference;

import java.util.*;

public class ShipComponent{
    protected String name;
    protected ShipComponentType type;
    protected Map<Side, Integer> connectorsMap;   //Gli interi vanno da 0 (liscio) a 3 (universale)
    protected int x;
    protected int y;
    protected boolean flipped;
    protected ShipBoard ownerShip;

    //Constructor method

    public ShipComponent(String name, ShipComponentType type,
                         Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                         ShipBoard ownerShip){
        this.name = name;
        this.type = type;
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

    //+getName() : String

    public String getName(){
        return name;
    }

    //+getType(): ShipComponentType

    public ShipComponentType getType(){
        return type;
    }

    //+getConnectors(side: Side) : int

    public int getConnectors(Side side) throws NullPointerException{
        return connectorsMap.get(side);
    }

    //+getConnectedComponents() : List<ShipComponent>

    public List<ShipComponent> getConnectedComponents() {
        List<ShipComponent> connectedComponents = new ArrayList<>();
        if(ownerShip.isValidCoordinates(x+1, y)){
            if(ownerShip.isUsable(x+1, y)) connectedComponents.add(ownerShip.getComponent(x+1, y));
        }
        if(ownerShip.isValidCoordinates(x-1, y)){
            if(ownerShip.isUsable(x-1, y)) connectedComponents.add(ownerShip.getComponent(x-1, y));
        }
        if(ownerShip.isValidCoordinates(x, y+1)){
            if(ownerShip.isUsable(x, y+1)) connectedComponents.add(ownerShip.getComponent(x, y+1));
        }
        if(ownerShip.isValidCoordinates(x, y-1)){
            if(ownerShip.isUsable(x, y-1)) connectedComponents.add(ownerShip.getComponent(x, y-1));
        }
        return connectedComponents;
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
}