package it.polimi.ingsw.is25am09.Model.ShipComponents;

public enum InhabitantsType{
    NORMAL,
    PURPLE_ALIEN,
    BROWN_ALIEN;

    public int getSpaceOccupied(){
        switch(this){
            case NORMAL: return 1;
            default: return 2;
        }
    }
}
