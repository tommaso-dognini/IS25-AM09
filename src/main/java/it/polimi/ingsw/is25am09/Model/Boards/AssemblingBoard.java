package it.polimi.ingsw.is25am09.Model.Boards;

import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * The type Assembling board.
 */
public class AssemblingBoard implements Serializable {
    private FlightBoard flightBoard;
    private ShipComponent[][] flippedGrid;
    private List<ShipComponent> unflippedComponents;

    /**
     * Instantiates a new Assembling board.
     *
     * @param flightBoard         the flight board
     * @param unflippedComponents the unflipped components
     */
    public AssemblingBoard(FlightBoard flightBoard, List<ShipComponent> unflippedComponents){
        this.flightBoard=flightBoard;
        this.unflippedComponents=unflippedComponents;
        this.flippedGrid = new ShipComponent[13][12];
        shuffle();
    }

    private void shuffle(){
        Collections.shuffle(unflippedComponents);
        unflippedComponents.forEach(x->{
            for(int i=0; i<Math.random()*3; i++){
                x.leftRotate();
            }
        });
    }

    /**
     * Get flight board flight board.
     *
     * @return the flight board
     */
    public FlightBoard getFlightBoard(){
        return this.flightBoard;
    }

    /**
     * Get unflipped components list.
     *
     * @return the list
     */
    public List<ShipComponent> getUnflippedComponents(){
        return this.unflippedComponents;
    }

    /**
     * Get flipped grid ship component [ ] [ ].
     *
     * @return the ship component [ ] [ ]
     */
    public ShipComponent[][] getFlippedGrid(){
        return this.flippedGrid;
    }

    /**
     * Get flipped grid size int.
     *
     * @return the int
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
     * Remove component ship component.
     *
     * @return the ship component
     * @throws Exception the exception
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
     * Pick component ship component.
     *
     * @param x the x
     * @param y the y
     * @return the ship component
     * @throws Exception the exception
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
     * Place component.
     *
     * @param component the component
     * @param x         the x
     * @param y         the y
     * @throws Exception the exception
     */
    public void placeComponent(ShipComponent component, int x, int y) throws Exception {
        if (flippedGrid[x][y] != null) {
            throw new Exception("There is already a component in this position");
        } else {
            flippedGrid[x][y] = component;
        }
    }

    /**
     * Place component.
     *
     * @param component the component
     * @throws Exception the exception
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