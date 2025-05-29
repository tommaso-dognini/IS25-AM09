package it.polimi.ingsw.is25am09.Model.ShipComponents;

/**
 * The enum Inhabitants type.
 */
public enum InhabitantsType{
    /**
     * Normal inhabitants type.
     */
    NORMAL,
    /**
     * Purple alien inhabitants type.
     */
    PURPLE_ALIEN,
    /**
     * Brown alien inhabitants type.
     */
    BROWN_ALIEN;

    /**
     * Get space occupied int.
     *
     * @return the int
     */
    public int getSpaceOccupied(){
        switch(this){
            case NORMAL: return 1;
            default: return 2;
        }
    }
}
