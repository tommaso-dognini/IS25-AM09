package it.polimi.ingsw.is25am09.PhysicalComponents;

public enum InhabitantsType{
    NORMAL,
    PURPLE_ALIEN,
    BROWN_ALIEN;

    public int getSpaceOccupied(){
       if (this == NORMAL)
           return 1;
       else
           return 2;
    }

    public int getAbilityBonus(){
        if (this == PURPLE_ALIEN || this == BROWN_ALIEN)
            return 2;
        else
            return 0;
    }

}