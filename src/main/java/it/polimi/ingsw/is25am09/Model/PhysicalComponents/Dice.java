package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

public class Dice extends PhysicalComponent{
    private final int numberOfFaces;

    public Dice(String name, String description, int numberOfFaces) {
        super(name, description);
        this.numberOfFaces = numberOfFaces;
    }

    /*public int rollTheDice(){
        return (int) (Math.random() * numberOfFaces) + 1;
    }
    */


    // only for testing purposes
    public int rollTheDice(){
        return 4;
    }

}
