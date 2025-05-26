package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents an energy holder component that stores batteries for the ship.
 * Manages battery capacity and usage for powering ship systems.
 * Can store a limited number of batteries based on its size.
 */
public final class EnergyHolderComponent extends ShipComponent{
    private final int size;
    private final int totalNumOfBatteries;
    private int numOfBatteries;

    /**
     * Constructs a new EnergyHolderComponent with specified capacity.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param size maximum number of batteries this component can hold
     * @param numOfBatteries initial number of batteries in the component
     */
    public EnergyHolderComponent(Map<Side, Integer> connectorsMap, String path,
                                 int size, int numOfBatteries){
        super(connectorsMap, path);
        this.flipped=false;
        this.size = size;
        this.totalNumOfBatteries = numOfBatteries;
    }

    /**
     * Fills the component to its maximum battery capacity.
     */
    @Override
    public void fillBattery(){
        this.numOfBatteries = this.totalNumOfBatteries;
    }

    /**
     * Gets the maximum capacity of this energy holder.
     * @return the maximum number of batteries this component can hold
     */
    @Override
    public int getSize(){
        return size;
    }

    /**
     * Gets the current number of batteries in this component.
     * @return the current number of batteries
     */
    @Override
    public int getNumOfBatteries(){
        return this.numOfBatteries;
    }

    /**
     * Sets the number of batteries in this component.
     * @param numOfBatteries the new number of batteries
     */
    @Override
    public void setN(int numOfBatteries){
        this.numOfBatteries = numOfBatteries;
    }

    /**
     * Uses one battery from this component.
     * @throws Exception if there are no batteries available
     */
    @Override
    public void useBattery() throws Exception{
        if(numOfBatteries > 0){
            numOfBatteries--;
        }
        else throw new Exception("No more batteries");
    }

    /**
     * Adds one battery to this component.
     * @throws Exception if the component is already at full capacity
     */
    @Override
    public void addBattery() throws Exception{
        if(numOfBatteries < size){
            numOfBatteries++;
        }
        else throw new Exception("Already full of batteries");
    }

}
