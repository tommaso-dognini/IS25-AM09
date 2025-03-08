package it.polimi.ingsw.is25am09.shipcomponents;

import java.util.*;

public class CabinComponent extends ShipComponent{
    private List<InhabitantsType> inhabitants;

    public CabinComponent(String name, ShipComponentType type,
                          Map<Side, Integer> connectorsMap, int x, int y, boolean flipped,
                          ShipBoard ownerShip, List<InhabitantsType> inhabitants) {
        super(name, type, connectorsMap, x, y, flipped, ownerShip);
        this.inhabitants = inhabitants;
    }

    //+getInhabitants() : List<InhabitantsType>

    public List<InhabitantsType> getInhabitants(){
        return inhabitants;
    }

    //+removeAnAstroDude() : void

    public void removeAnAstroDude(){
        if(!inhabitants.isEmpty()){
            inhabitants.removeFirst();
        }
    }

    //+addAnAstroDude() : void

    public void addAnAstroDude(InhabitantsType inhabitant){
        if(inhabitants.isEmpty()){
            inhabitants.add(inhabitant);
        }
        else if(inhabitants.size()==1 && inhabitant.equals(InhabitantsType.NORMAL)){
            inhabitants.add(inhabitant);
        }
    }

    //+setInhabitants(inhabitants : List<InhabitantsType>) : void

    public void setInhabitants(List<InhabitantsType> inhabitants){
        this.inhabitants = inhabitants;
    }
}
