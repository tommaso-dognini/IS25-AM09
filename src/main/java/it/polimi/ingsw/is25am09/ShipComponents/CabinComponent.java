package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public sealed class CabinComponent extends ShipComponent permits CentralCabinComponent {
    private List<InhabitantsType> inhabitants;

    public CabinComponent(Map<Side, Integer> connectorsMap, boolean flipped,
                          List<InhabitantsType> inhabitants) {
        super(connectorsMap, flipped);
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
