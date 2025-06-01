package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.Map;

/**
 * The type Energy holder component.
 */
public final class EnergyHolderComponent extends ShipComponent{
    private final int size;
    private final int totalNumOfBatteries;
    private int numOfBatteries;

    /**
     * Instantiates a new Energy holder component.
     *
     * @param connectorsMap  the connectors map
     * @param path           the path
     * @param dumbComponent  if it is a dumb component
     * @param size           the size
     * @param numOfBatteries the num of batteries
     */
    public EnergyHolderComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent,
                                 int size, int numOfBatteries) {
        super(connectorsMap, path, dumbComponent);
        this.flipped = false;
        this.size = size;
        this.totalNumOfBatteries = numOfBatteries;
    }

    @Override
    public void fillBattery(){
        this.numOfBatteries = this.totalNumOfBatteries;
    }

    @Override
    public int getSize(){
        return size;
    }

    @Override
    public int getNumOfBatteries(){
        return this.numOfBatteries;
    }

    @Override
    public void setN(int numOfBatteries){
        this.numOfBatteries = numOfBatteries;
    }

    @Override
    public void useBattery() throws Exception{
        if(numOfBatteries > 0){
            numOfBatteries--;
        }
        else throw new Exception("No more batteries");
    }
}
