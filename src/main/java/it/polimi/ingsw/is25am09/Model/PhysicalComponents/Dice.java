package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

/**
 * Represents a dice in the game.
 * This class extends PhysicalComponent and provides functionality for rolling a dice with a specified number of faces.
 */
public class Dice extends PhysicalComponent{
    /** The number of faces on the dice */
    private final int numberOfFaces;
    private boolean check = false;

    /**
     * Constructs a new Dice with a specified name, description, and number of faces.
     *
     * @param name          the name of the dice
     * @param description   the description of the dice
     * @param numberOfFaces the number of faces on the dice
     */
    public Dice(String name, String description, int numberOfFaces) {
        super(name, description);
        this.numberOfFaces = numberOfFaces;
    }

    /**
     * Simulates rolling the dice and returns a random integer between 1 and the number of faces.
     *
     * @return a random integer between 1 and the number of faces, inclusive
     */
    public int rollTheDice() {
        return (int) (Math.random() * numberOfFaces) + 1;
    }
}