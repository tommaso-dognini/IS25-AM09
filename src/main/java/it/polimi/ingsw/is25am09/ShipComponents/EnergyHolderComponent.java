package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class EnergyHolderComponent extends ShipComponent{
    private final int size;
    private final int totalNumOfBatteries;
    private int numOfBatteries;

    public EnergyHolderComponent(Map<Side, Integer> connectorsMap,
                                 int x, int y, boolean flipped,
                                 ShipBoard ownerShip, int size, int numOfBatteries){
        super(connectorsMap, x, y, flipped, ownerShip);
        this.size = size;
        this.totalNumOfBatteries = numOfBatteries;
    }

    @Override
    public void fillBattery(){
        this.numOfBatteries = this.totalNumOfBatteries;
    }

    //+getSize() : int
    @Override
    public int getSize(){
        return size;
    }

    //+getNumOfBatteries() : int
    @Override
    public int getNumOfBatteries(){
        return numOfBatteries;
    }

    //+setN(numOfBatteries : int) : void
    @Override
    public void setN(int numOfBatteries){
        this.numOfBatteries = numOfBatteries;
    }

    //+useBattery() : void
    @Override
    public void useBattery() throws IllegalStateException{
        if(numOfBatteries > 0){
            numOfBatteries--;
            super.ownerShip.removeBattery();
        }
        else throw new IllegalStateException("Non ci sono abbastanza batterie");
    }

    //+addBattery() : void
    @Override
    public void addBattery() throws IllegalStateException{
        if(numOfBatteries < size){
            numOfBatteries++;
        }
        else throw new IllegalStateException("Vano batterie pieno");
    }

}
