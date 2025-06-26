package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

/**
 * The type Dice.
 */
public class Dice extends PhysicalComponent{
    private final int numberOfFaces;
    private boolean check = false;

    /**
     * Instantiates a new Dice.
     *
     * @param name          the name
     * @param description   the description
     * @param numberOfFaces the number of faces
     */
    public Dice(String name, String description, int numberOfFaces) {
        super(name, description);
        this.numberOfFaces = numberOfFaces;
    }

    /**
     * Roll the dice int.
     *
     * @return the int
     */
    public int rollTheDice() {
        return (int) (Math.random() * numberOfFaces) + 1;
    }
}