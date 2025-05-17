package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public sealed class CabinComponent extends ShipComponent permits CentralCabinComponent {
    private List<InhabitantsType> inhabitants;

    public CabinComponent(Map<Side, Integer> connectorsMap, String path, List<InhabitantsType> inhabitants) {
        super(connectorsMap, path);
        this.flipped=false;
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
    public void addAnAstroDude(InhabitantsType inhabitant) throws Exception{
        if(inhabitants.isEmpty()){
            inhabitants.add(inhabitant);
        }
        else if ((inhabitants.size() == 1 &&
                 (inhabitants.getFirst().equals(InhabitantsType.BROWN_ALIEN) ||
                  inhabitants.getFirst().equals(InhabitantsType.PURPLE_ALIEN))) ||
                  inhabitants.size() == 2){
            throw new Exception("The cabin is full");
        } else if (inhabitants.size() == 1 &&
                inhabitants.getFirst().equals(InhabitantsType.NORMAL) && !inhabitant.equals(InhabitantsType.NORMAL)) {
            throw new Exception("You can't add this inhabitant to the cabin");
        }
        else if (inhabitants.size() == 1 &&
                inhabitants.getFirst().equals(InhabitantsType.NORMAL) && inhabitant.equals(InhabitantsType.NORMAL)){
            inhabitants.add(inhabitant);
        }
    }

    //+setInhabitants(inhabitants : List<InhabitantsType>) : void
    @Override
    public void setInhabitants(List<InhabitantsType> inhabitants){
        this.inhabitants = inhabitants;
    }
}
