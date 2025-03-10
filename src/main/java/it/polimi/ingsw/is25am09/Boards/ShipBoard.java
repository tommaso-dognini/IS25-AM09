package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;
import java.util.ArrayList;
import java.util.List;


// NOTE
// 1) getnumberslushcomponent inutile? forse per conteggio finale serve che ritorni una lista di tutti i componenti nella pila
// 2) quelli segnati come DA FARE ce da capire se servono
// 3) mancano le eccezioni




public class ShipBoard {
    private Player owner;
    private ShipComponent[][] grid; // 7x5
    private final Boolean[][] usableGrid; // 7x5
    private int totalBattery;
    private final List<ShipComponent> slushPile;
    private final List<ShipComponent> bookedComponents;
    private Boolean assemblingTerminated;
    private Boolean noConstructionErrors;
    //dimensions of the board
    private final int xCellsOfSet;
    private final int yCellsOfSet;
    private final int width;
    private final int height;

    // Constructors
    public ShipBoard(int width, int height, int xCellsOfSet, int yCellsOfSet, ShipComponent[][] grid, Boolean[][] usableGrid) {
        this.owner = null;
        this.totalBattery = 0;
        this.slushPile = new ArrayList<ShipComponent>();
        this.bookedComponents = new ArrayList<ShipComponent>();
        this.assemblingTerminated = false;
        this.noConstructionErrors = true;
        this.width = width;
        this.height = height;
        this.xCellsOfSet = xCellsOfSet;
        this.yCellsOfSet = yCellsOfSet;
        this.grid = grid;
        this.usableGrid = usableGrid;
    }
    public ShipBoard(Player owner, int width, int height, int xCellsOfSet, int yCellsOfSet, ShipComponent[][] grid, Boolean[][] usableGrid) {
        this.owner = owner;
        this.totalBattery = 0;
        this.slushPile = new ArrayList<ShipComponent>();
        this.bookedComponents = new ArrayList<ShipComponent>();
        this.assemblingTerminated = false;
        this.noConstructionErrors = true;
        this.width = width;
        this.height = height;
        this.xCellsOfSet = xCellsOfSet;
        this.yCellsOfSet = yCellsOfSet;
        this.grid = grid;
        this.usableGrid = usableGrid;
    }

    // adds a component to the slush pile
    public void addComponentToSlushPile(ShipComponent component) {
        this.slushPile.add(component);
    }

    // returns the number of components in the slush pile
    public int getNumberOfSlushComponents() {
        return this.slushPile.size();
    }

    // DA FARE
    public void setInhabitants(int number) {

    }

    // DA FARE
    public List<InhabitantsType> getTotalInahbitants() {

    }

    // getter e setter per totalBattery
    public void setTotalBattery(int totalBattery) {
        this.totalBattery = totalBattery;
    }
    public int getTotalBattery() {
        return this.totalBattery;
    }

    // getter e setter per owner
    public void setOwner(Player owner) {
        this.owner = owner;
    }
    public Player getOwner() {
        return this.owner;
    }

    // removes the component from the ship
    public void removeComponent(int x, int y) throws Exception {
        if (grid[x - xCellsOfSet][y - yCellsOfSet] != null){
            grid[x - xCellsOfSet][y - yCellsOfSet] = null;
        }else{
            //raise component not found exception
            throw new Exception("Component not found - Cell already empty");
        }
    }

    // removes the component from the ship
    public void removeComponent(ShipComponent component) throws Exception {
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (grid[i][j] == component) {
                        grid[i][j] = null;
                        return;
                    }
                }
            }
        } catch (Exception e) {
            //raise component not found exception
            throw new Exception("Component not found");
        }
    }

    public int[] getComponentCoordinates(ShipComponent component) throws Exception {
        int[] coordinates = new int[2];
        try{
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (grid[i][j] == component) {
                        coordinates[0] = i + xCellsOfSet;
                        coordinates[1] = j + yCellsOfSet;
                        return coordinates;
                    }
                }
            }
        } catch (Exception e) {
            //raise component not found exception
            throw new Exception("Component not found");
        }
        return null;
    }

    // returns a boolean value indicating whether the component is linked to others or not
    // DA FARE
    public boolean isLinked(int x, int y) throws Exception {

        int xCoordinate = x - xCellsOfSet;
        int yCoordinate = y - yCellsOfSet;
        List<ShipComponent> neighbours = getNeighbours(xCoordinate, yCoordinate);

        if (grid[xCoordinate][yCoordinate] == null) {
            throw new Exception("Component not found - Cell is empty");
            return false;
        }

        // if it doesn't have neighbours, it's not linked
        if (neighbours.isEmpty()) {
            return false;
        }
        // if it has neighbours, check if they are linked
        for (int i=0; i<neighbours.size(); i++) {
            if (neighbours.get(i) != null) {
                if (neighbours.get(i).getConnectedComponents().contains(grid[xCoordinate][yCoordinate])) {
                    // devo controllare anche se i vicini sono scollegati!!
                    return true;
                }
            }
        }

    }

    // utility method to get neighbours of a component
    private List<ShipComponent> getNeighbours(int x, int y) {
        List<ShipComponent> neighbours = new ArrayList<ShipComponent>();
        if (x > 0) {
            neighbours.add(grid[x-1][y]);
        }
        if (x < width-1) {
            neighbours.add(grid[x+1][y]);
        }
        if (y > 0) {
            neighbours.add(grid[x][y-1]);
        }
        if (y < height-1) {
            neighbours.add(grid[x][y+1]);
        }
        return neighbours;
    }
    

}
