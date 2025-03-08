package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public class EnergyHolderComponent extends ShipComponent{
    private final int size;
    private int numOfBatteries;

    public EnergyHolderComponent(String name, ShipComponentType type,
                                 Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                                 ShipBoard ownerShip, int size, int numOfBatteries){
        super(name, type, connectorsMap, x, y, flipped, ownerShip);
        this.size = size;
        this.numOfBatteries = numOfBatteries;
    }

    //+getSize() : int

    public int getSize(){
        return size;
    }

    //+getNumOfBatteries() : int

    public int getNumOfBatteries(){
        return numOfBatteries;
    }

    //+setN(numOfBatteries : int) : void

    public void setN(int numOfBatteries){
        this.numOfBatteries = numOfBatteries;
    }

    //+useBattery() : void

    public void useBattery(){
        if(numOfBatteries > 0){
            numOfBatteries--;
        }
    }

    //+addBattery() : void

    public void addBattery(){
        if(numOfBatteries < size){
            numOfBatteries++;
        }
    }

}
