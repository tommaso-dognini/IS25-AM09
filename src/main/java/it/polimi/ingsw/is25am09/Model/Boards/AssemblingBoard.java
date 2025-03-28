package it.polimi.ingsw.is25am09.Model.Boards;

import java.util.*;

import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

/**
 * Represents the assembling board in the game.
 * This board manages components available for assembly, including
 * flipped components visible on the grid and unflipped components
 * waiting to be revealed.
 */
public class AssemblingBoard {
    private FlightBoard flightBoard;
    private ShipComponent[][] flippedGrid;
    private List<ShipComponent> unflippedComponents;

    /**
     * Constructor for the AssemblingBoard.
     * Initializes the board with a flight board reference and a list of unflipped components,
     * then shuffles the components.
     *
     * @param flightBoard The flight board associated with this assembling board
     * @param unflippedComponents List of components that are not yet flipped
     */
    public AssemblingBoard(FlightBoard flightBoard, List<ShipComponent> unflippedComponents){
        this.flightBoard=flightBoard;
        this.unflippedComponents=unflippedComponents;
        this.flippedGrid = new ShipComponent[13][12];
        shuffle();
    }

    /**
     * Shuffles the unflipped components and randomly rotates each component.
     * Each component is rotated 0-2 times to the left.
     */
    public void shuffle(){
        Collections.shuffle(unflippedComponents);
        unflippedComponents.forEach(x->{
            for(int i=0; i<Math.random()*3; i++){
                x.leftRotate();
            }
        });
    }

    /**
     * Gets the flight board associated with this assembling board.
     *
     * @return The flight board
     */
    public FlightBoard getFlightBoard(){
        return this.flightBoard;
    }

    /**
     * Gets the list of unflipped components.
     *
     * @return List of unflipped components
     */
    public List<ShipComponent> getUnflippedComponents(){
        return this.unflippedComponents;
    }

    /**
     * Gets the grid of flipped components.
     *
     * @return 2D array of flipped components
     */
    public ShipComponent[][] getFlippedGrid(){
        return this.flippedGrid;
    }

    /**
     * Counts the number of components in the flipped grid.
     *
     * @return The number of components in the flipped grid
     */
    public int getFlippedGridSize(){
        int somma=0;
        for(int i=0; i<flippedGrid.length; i++){
            for(ShipComponent component : flippedGrid[i]){
                if(component!=null) somma++;
            }
        }
        return somma;
    }

    /**
     * Removes a random component from the unflipped list, flips it, and returns it.
     *
     * @return The removed and flipped component
     * @throws Exception If there are no more components to flip
     */
    public ShipComponent removeComponent() throws Exception {
        if (unflippedComponents.isEmpty()) {
            throw new Exception("No more components to flip");
        } else {
            int index = (int) (Math.random() * (unflippedComponents.size() - 1));
            unflippedComponents.get(index).flip();
            return unflippedComponents.remove(index);
        }
    }

    /**
     * Picks a component from the specified coordinates on the flipped grid.
     * If there is no component at the specified coordinates, calls removeComponent()
     * to flip a new one.
     *
     * @param x X-coordinate on the flipped grid
     * @param y Y-coordinate on the flipped grid
     * @return The picked component
     * @throws Exception If coordinates are invalid or no more components are available
     */
    public ShipComponent pickComponent(int x, int y) throws Exception {
        if (x<0 || y<0 || x > 12 || y > 11){
            throw new Exception("Invalid coordinates");
        }
        else if (flippedGrid[x][y] == null) {
            return removeComponent();
        } else {
            ShipComponent component = flippedGrid[x][y];
            flippedGrid[x][y] = null;
            return component;
        }
    }

    /**
     * Places a component at the specified coordinates on the flipped grid.
     *
     * @param component The component to place
     * @param x X-coordinate on the flipped grid
     * @param y Y-coordinate on the flipped grid
     * @throws Exception If there is already a component at the specified coordinates
     */
    public void placeComponent(ShipComponent component, int x, int y) throws Exception {
        if (flippedGrid[x][y] != null) {
            throw new Exception("There is already a component in this position");
        } else {
            flippedGrid[x][y] = component;
        }
    }

    /**
     * Places a component on the first available position in the flipped grid.
     * Scans the grid left-to-right, top-to-bottom to find an empty space.
     *
     * @param component The component to place
     * @throws Exception If the grid is full and no position is available
     */
    public void placeComponent(ShipComponent component) throws Exception {
        Exception ex=null;
        for(int i=0; i< 13; i++){
            for(int j=0; j< 12; j++) {
                try {
                    placeComponent(component,i,j);
                } catch (Exception e) {ex=e;}
                if(ex==null) return;
                ex=null;
            }
        }
    }
}