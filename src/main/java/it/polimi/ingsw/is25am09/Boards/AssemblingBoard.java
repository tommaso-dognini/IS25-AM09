package it.polimi.ingsw.is25am09.Boards;

import java.util.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;

public class AssemblingBoard {
    private FlightBoard flightBoard;
    private ShipComponent[][] flippedGrid;
    private List<ShipComponent> unflippedComponents;

    public AssemblingBoard(FlightBoard flightBoard, List<ShipComponent> unflippedComponents){
        this.flightBoard=flightBoard;
        this.unflippedComponents=unflippedComponents;
        this.flippedGrid = new ShipComponent[13][12];
        shuffleComponents();
    }

    public void shuffleComponents(){
        for(int i=0; i<13; i++){
            for(int j=0; j<12; j++){
                int randomX = (int) (Math.random() * 12);
                int randomY = (int) (Math.random() * 11);
                ShipComponent temp = flippedGrid[i][j];
                flippedGrid[i][j] = flippedGrid[randomX][randomY];
                flippedGrid[randomX][randomY] = temp;
            }
        }
    }

    public FlightBoard getFlightBoard(){
        return this.flightBoard;
    }

    public List<ShipComponent> getUnflippedComponents(){
        return this.unflippedComponents;
    }

    public ShipComponent[][] getFlippedGrid(){
        return this.flippedGrid;
    }

    public int getFlippedGridSize(){
        int somma=0;
        for(int i=0; i<flippedGrid.length; i++){
            somma += flippedGrid[i].length;
        }
        return somma;
    }

    public ShipComponent removeComponent() throws Exception {
        if (unflippedComponents.isEmpty()) {
            throw new Exception("No more components to flip");
        } else {
            int index = (int) (Math.random() * (unflippedComponents.size() - 1));
            unflippedComponents.get(index).flip();
            return unflippedComponents.remove(index);
        }
    }

    public ShipComponent pickComponent(int x, int y) throws Exception {
        if (x<0 || y<0 || x > 12 || y > 11){
            throw new Exception("Invalid coordinates");
        }
        else if (flippedGrid[x][y] == null) {
            throw new Exception("There is no component in this position");
        } else {
            ShipComponent component = flippedGrid[x][y];
            flippedGrid[x][y] = null;
            return component;
        }
    }

    public void placeComponent(ShipComponent component, int x, int y) throws Exception {
        if (flippedGrid[x][y] != null) {
            throw new Exception("There is already a component in this position");
        } else {
            flippedGrid[x][y] = component;
        }
    }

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
