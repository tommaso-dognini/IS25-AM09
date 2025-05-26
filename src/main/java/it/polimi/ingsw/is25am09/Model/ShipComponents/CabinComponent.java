package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a cabin component that can house inhabitants.
 * Extends ShipComponent and provides functionality for managing inhabitants.
 * Can house astronauts or aliens with specific rules for occupancy.
 */
public sealed class CabinComponent extends ShipComponent permits CentralCabinComponent {
    private List<InhabitantsType> inhabitants;

    /**
     * Constructs a new CabinComponent with the specified connectors, image path, and inhabitants.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param inhabitants list of current inhabitants in the cabin
     */
    public CabinComponent(Map<Side, Integer> connectorsMap, String path, List<InhabitantsType> inhabitants) {
        super(connectorsMap, path);
        this.flipped=false;
        this.inhabitants = inhabitants;
    }

    /**
     * Gets the list of inhabitants currently in the cabin.
     * @return list of inhabitants
     */
    @Override
    public List<InhabitantsType> getInhabitants(){
        return inhabitants;
    }

    /**
     * Removes an inhabitant from the cabin.
     * @throws Exception if the cabin is empty
     */
    @Override
    public void removeAnAstroDude() throws Exception{
        if(!inhabitants.isEmpty()){
            inhabitants.removeFirst();
        }else{
            throw new Exception("The cabin is empty");
        }

    }

    /**
     * Adds an inhabitant to the cabin following occupancy rules.
     * Normal astronauts can only be with other normal astronauts (max 2).
     * Aliens occupy 2 spaces and cannot coexist with astronauts.
     * @param inhabitant the type of inhabitant to add
     * @throws Exception if the cabin is full or the inhabitant cannot be added due to compatibility rules
     */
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

    /**
     * Sets the inhabitants list for this cabin.
     * @param inhabitants the new list of inhabitants
     */
    @Override
    public void setInhabitants(List<InhabitantsType> inhabitants){
        this.inhabitants = inhabitants;
    }
}
