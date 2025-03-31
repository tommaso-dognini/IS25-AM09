package it.polimi.ingsw.is25am09.PhysicalComponents;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;

public class DiceTest extends Dice {

    public DiceTest(String name, String description, int numberOfFaces) {
        super(name, description, numberOfFaces);
    }

    @Override
    public int rollTheDice(){
        return 4;
    }

}
