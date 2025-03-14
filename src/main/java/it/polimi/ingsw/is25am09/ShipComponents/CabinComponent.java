package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class CabinComponent extends ShipComponent{
    private List<InhabitantsType> inhabitants;

    public CabinComponent(Map<Side, Integer> connectorsMap,
                          int x, int y, boolean flipped,
                          ShipBoard ownerShip, List<InhabitantsType> inhabitants) {
        super(connectorsMap, x, y, flipped, ownerShip);
        this.inhabitants = inhabitants;
    }

    //+getInhabitants() : List<InhabitantsType>
    @Override
    public List<InhabitantsType> getInhabitants(){
        return inhabitants;
    }

    //+removeAnAstroDude() : void
    @Override
    public void removeAnAstroDude() throws Exception{
        if(!inhabitants.isEmpty()){
            inhabitants.removeFirst();
        }else{
            throw new Exception("The cabin is empty");
        }

    }

    //+addAnAstroDude() : void
    @Override
    public void addAnAstroDude(InhabitantsType inhabitant){
        if(inhabitants.isEmpty()){
            inhabitants.add(inhabitant);
        }
        else if(inhabitants.size()==1 && inhabitant.equals(InhabitantsType.NORMAL)){
            inhabitants.add(inhabitant);
        }
    }

    //+setInhabitants(inhabitants : List<InhabitantsType>) : void
    @Override
    public void setInhabitants(List<InhabitantsType> inhabitants){
        this.inhabitants = inhabitants;
    }
}
