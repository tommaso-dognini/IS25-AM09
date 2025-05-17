package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public final class EnergyHolderComponent extends ShipComponent{
    private final int size;
    private final int totalNumOfBatteries;
    private int numOfBatteries;

    public EnergyHolderComponent(Map<Side, Integer> connectorsMap, String path,
                                 int size, int numOfBatteries){
        super(connectorsMap, path);
        this.flipped=false;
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
        return this.numOfBatteries;
    }

    //+setN(numOfBatteries : int) : void
    @Override
    public void setN(int numOfBatteries){
        this.numOfBatteries = numOfBatteries;
    }

    //+useBattery() : void
    @Override
    public void useBattery() throws Exception{
        if(numOfBatteries > 0){
            numOfBatteries--;
        }
        else throw new Exception("No more batteries");
    }

    //+addBattery() : void
    @Override
    public void addBattery() throws Exception{
        if(numOfBatteries < size){
            numOfBatteries++;
        }
        else throw new Exception("Already full of batteries");
    }

}
