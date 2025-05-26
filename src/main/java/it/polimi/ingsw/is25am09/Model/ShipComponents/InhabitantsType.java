package it.polimi.ingsw.is25am09.Model.ShipComponents;

/**
 * Enumeration representing the types of inhabitants that can occupy ship cabins.
 * Different types have different space requirements and compatibility rules.
 */
public enum InhabitantsType{
    /** Normal human astronaut - takes 1 space, can coexist with other normal astronauts */
    NORMAL,
    /** Purple alien - takes 2 spaces, cannot coexist with other inhabitants */
    PURPLE_ALIEN,
    /** Brown alien - takes 2 spaces, cannot coexist with other inhabitants */
    BROWN_ALIEN;

    /**
     * Gets the amount of space this inhabitant type occupies in a cabin.
     * @return 1 for normal astronauts, 2 for aliens
     */
    public int getSpaceOccupied(){
        switch(this){
            case NORMAL: return 1;
            default: return 2;
        }
    }
}
