package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


// NOTE
// Implementare usable grid come una classe shipBoard come iterable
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
        this.slushPile = new ArrayList<ShipComponent>();
        this.bookedComponents = new ArrayList<ShipComponent>();
        this.assemblingTerminated = false;
        this.noConstructionErrors = true;
        this.width = width;
        this.totalBattery = 0;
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


    // returns a map with key = InhabitantsType and value = number of inhabitants of that type
    public Map<InhabitantsType, Integer> getTotalInhabitants() {
        Map <InhabitantsType, Integer> inhabitantsMap = new HashMap<InhabitantsType, Integer>();
        inhabitantsMap.put(InhabitantsType.NORMAL, 0);
        inhabitantsMap.put(InhabitantsType.PURPLE_ALIEN, 0);
        inhabitantsMap.put(InhabitantsType.BROWN_ALIEN, 0);

        List<ShipComponent> cabins =  getAllComponents(ShipComponentType.CABIN);
        for (ShipComponent cabin : cabins) {
            if (!cabin.getInhabitants().isEmpty()){
                for (InhabitantsType inhabitant : cabin.getInhabitants()) {
                    if (inhabitant == InhabitantsType.NORMAL) {
                        inhabitantsMap.put(InhabitantsType.NORMAL, inhabitantsMap.get(InhabitantsType.NORMAL) + 1);
                    } else if (inhabitant == InhabitantsType.PURPLE_ALIEN) {
                        inhabitantsMap.put(InhabitantsType.PURPLE_ALIEN, inhabitantsMap.get(InhabitantsType.PURPLE_ALIEN) + 1);
                    } else if (inhabitant == InhabitantsType.BROWN_ALIEN) {
                        inhabitantsMap.put(InhabitantsType.BROWN_ALIEN, inhabitantsMap.get(InhabitantsType.BROWN_ALIEN) + 1);
                    }
                }
            }
        }
        return inhabitantsMap;
    }

    // Returns the total number of inhabitants
    public int getNumTotalInhabitants(){
        Map<InhabitantsType, Integer> inhabitantsMap = getTotalInhabitants();
        return inhabitantsMap.get(InhabitantsType.NORMAL) + inhabitantsMap.get(InhabitantsType.PURPLE_ALIEN) + inhabitantsMap.get(InhabitantsType.BROWN_ALIEN);
    }

    // getter e setter per totalBattery
    public void setTotalBattery() {
        for (ShipComponent component : getAllComponents(ShipComponentType.ENERGY_HOLDER)) {
            totalBattery += component.getNumOfBatteries();
        }
    }

    public void removeBattery() {
        this.totalBattery -= 1;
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
            // verificare con mattia
            grid[x - xCellsOfSet][y - yCellsOfSet].setCoordinates(0,0);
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
                        // verificare con mattia
                        grid[i][j].setCoordinates(0,0);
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

    // Returns a list of all the ShipComponent that are connected to the component in the given coordinates
    // ATTENTION: x and y here are as the user sees them. They are not the same as the coordinates in the grid (because of the x and y ofset)
    public List<ShipComponent> getConnectedComponents(int x, int y) throws Exception {
        int xCoordinate = x - xCellsOfSet;
        int yCoordinate = y - yCellsOfSet;
        List<ShipComponent> neighbours = getNeighbours(xCoordinate, yCoordinate);
        List<ShipComponent> connectedComponents = new ArrayList<ShipComponent>();

        // check if the cell is empty
        if (grid[xCoordinate][yCoordinate] == null) {
            throw new Exception("Component not found - Cell is empty");
        }

        // if it doesn't have neighbours, it's not linked
        if (neighbours.isEmpty()) {
           return connectedComponents; // is empty
        }

        // if it has neighbours, check if they are linked
        // first I need the connectors on every side of the component
        int north = grid[xCoordinate][yCoordinate].getConnectors(Side.NORTH);
        int east = grid[xCoordinate][yCoordinate].getConnectors(Side.EAST);
        int south = grid[xCoordinate][yCoordinate].getConnectors(Side.SOUTH);
        int west = grid[xCoordinate][yCoordinate].getConnectors(Side.WEST);

        // so for each neighbour, check all the connectors on that side
        for (ShipComponent neighbour : neighbours) {
            int[] neighbourCoordinates = getComponentCoordinates(neighbour);
            // set offset
            neighbourCoordinates[0] = neighbourCoordinates[0] - xCellsOfSet;
            neighbourCoordinates[1] = neighbourCoordinates[1] - yCellsOfSet;

            // then I need the connectors on every side of the  neighbour component
            int neighbourNorth = grid[xCoordinate][yCoordinate].getConnectors(Side.NORTH);
            int neighbourEast = grid[xCoordinate][yCoordinate].getConnectors(Side.EAST);
            int neighbourSouth = grid[xCoordinate][yCoordinate].getConnectors(Side.SOUTH);
            int neighbourWest = grid[xCoordinate][yCoordinate].getConnectors(Side.WEST);

            // depending on the side, check the connectors
            if (neighbourCoordinates[0]==xCoordinate+1){
                if(east == 3){
                    if(neighbourWest > 0){
                        connectedComponents.add(neighbour);
                    }
                } else if (east == 2) {
                    if(neighbourWest == 2 || neighbourWest == 3){
                        connectedComponents.add(neighbour);
                    }
                } else if (east == 1) {
                    if(neighbourWest == 1 || neighbourWest == 3){
                        connectedComponents.add(neighbour);
                    }
                }
            }else if (neighbourCoordinates[0]==xCoordinate-1){
                if(west == 3){
                    if(neighbourEast > 0){
                        connectedComponents.add(neighbour);
                    }
                } else if (west == 2) {
                    if(neighbourEast == 2 || neighbourEast == 3){
                        connectedComponents.add(neighbour);
                    }
                } else if (west == 1) {
                    if(neighbourEast == 1 || neighbourEast == 3){
                        connectedComponents.add(neighbour);
                    }
                }
            }else if (neighbourCoordinates[1]==yCoordinate+1){
                if(north == 3){
                    if(neighbourSouth > 0){
                        connectedComponents.add(neighbour);
                    }
                } else if (north == 2) {
                    if(neighbourSouth == 2 || neighbourSouth == 3){
                        connectedComponents.add(neighbour);
                    }
                } else if (north == 1) {
                    if(neighbourSouth == 1 || neighbourSouth == 3){
                        connectedComponents.add(neighbour);
                    }
                }
            }else if (neighbourCoordinates[1]==yCoordinate-1){
                if(south == 3){
                    if(neighbourNorth > 0){
                        connectedComponents.add(neighbour);
                    }
                } else if (south == 2) {
                    if(neighbourNorth == 2 || neighbourNorth == 3){
                        connectedComponents.add(neighbour);
                    }
                } else if (south == 1) {
                    if(neighbourNorth == 1 || neighbourNorth == 3){
                        connectedComponents.add(neighbour);
                    }
                }
            }
        }
        return connectedComponents;
    }

    // Returns a boolean value indicating whether the component is linked to others or not
    public boolean isLinked(int x, int y) throws Exception {
        return getConnectedComponents(x, y).size() > 0;
    }

    // utility method to get neighbours of a component
    private List<ShipComponent> getNeighbours(int x, int y) {
        List<ShipComponent> neighbours = new ArrayList<ShipComponent>();
        if (x > 0) {
            // west
            neighbours.add(grid[x-1][y]);
        }
        if (x < width-1) {
            // east
            neighbours.add(grid[x+1][y]);
        }
        if (y > 0) {
            //south
            neighbours.add(grid[x][y-1]);
        }
        if (y < height-1) {
            //north
            neighbours.add(grid[x][y+1]);
        }
        return neighbours;
    }


    // Returns a boolean value indicating whether coordinates given are in usable grid
    // if one of the coordinates is negative, it checks the entire row or column
    public boolean isValidCoordinates(int x, int y) {
        if (x > width + xCellsOfSet || y > height + yCellsOfSet || x < xCellsOfSet  || y < yCellsOfSet) {
            return false;
        }
        if (x > 0 && y > 0) {
            return usableGrid[x - xCellsOfSet][y - yCellsOfSet];
        }
        if (x < 0 && y > 0) {
            //check the entire row y
            for (int i = 0; i < width; i++) {
                if (usableGrid[i][y - yCellsOfSet] == true) {
                    return true;
                }
            }
            return false;
        }
        if (x > 0 && y < 0) {
            //check the entire column x
            for (int i = 0; i < height; i++) {
                if (usableGrid[x - xCellsOfSet][i] == true) {
                    return true;
                }
            }
            return false;
        }
        //if x and y are negative, return false (something is wrong)
        return false;
    }

    // Returns a boolean value indicating whether coordinates given are in usable grid and are not occupied
    // if one of the coordinates is negative, it checks the entire row or column
    public boolean isUsableCoordinates (int x, int y) {
        if (isValidCoordinates(x,y)){
            // check if cell is empty
            if (x > 0 && y > 0) {
                if (grid[x - xCellsOfSet][y - yCellsOfSet] == null){
                    return true;
                }
                return false;
            }
            // check if row is empty
            if (x < 0 && y > 0) {
                for (int i = 0; i < width; i++) {
                    if (grid[i][y - yCellsOfSet] != null) {
                        return false;
                    }
                }
                return true;
            }
            // check if column is empty
            if (x > 0 && y < 0) {
                for (int i = 0; i < height; i++) {
                    if (grid[x -xCellsOfSet][i] != null) {
                        return false;
                    }
                }
                return true;
            }
        }
        // if not valid -> not usable
        return false;
    }

    // Returns the ShipComponent at the given coordinates
    public ShipComponent getComponent(int x, int y) {
        return grid[x - xCellsOfSet][y - yCellsOfSet];
    }

    // Sets the ShipComponent at the given coordinates
    public void setComponent(int x, int y, ShipComponent component) throws Exception {
        // checks if the cell is usable (empty)
        if (!isUsableCoordinates(x, y)) {
            // raise exception
            throw new Exception("Cell is not usable");
        } else{
            grid[x - xCellsOfSet][y - yCellsOfSet] = component;
            component.setCoordinates(x,y);
        }
    }

    // Returns a list of all the coordinates of the components of the given type
    public List<int[]> getAllCoordinates(ShipComponentType componentType){
        List<int[]> coordinates = new ArrayList<int[]>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (grid[i][j].getType() == componentType) {
                    int[] coordinate = new int[2];
                    coordinate[0] = i + xCellsOfSet;
                    coordinate[1] = j + yCellsOfSet;
                    coordinates.add(coordinate);
                }
            }
        }
        return coordinates;
    }

    // Returns a list of all the components of the given type
    public List<ShipComponent> getAllComponents (ShipComponentType componentType){
        List<ShipComponent> components = new ArrayList<ShipComponent>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (grid[i][j].getType() == componentType) {
                    components.add(grid[i][j]);
                }
            }
        }
        return components;
    }

    // Removes the first component in the given row considering the side from which the attack is coming
    public void removeComponentAtRow(int row , Side side) throws Exception {
        // determine the side
        if (side == Side.WEST){
            // check if the row is empty and remove the first component found
            for (int i = 0; i < width; i++) {
                if (grid[i][row+yCellsOfSet] != null) {
                    // remove the component
                    // verificare con mattia
                    grid[i][row+yCellsOfSet].setCoordinates(0,0);
                    grid[i][row+yCellsOfSet] = null;
                    return;
                }
            }
            throw new Exception("Row is empty");

        } else if (side == Side.EAST){
            // check if the row is empty and remove the first component found
            for (int i = width-1; i >= 0; i--) {
                if (grid[i][row+yCellsOfSet] != null) {
                    // remove the component
                    // verificare con mattia
                    grid[i][row+yCellsOfSet].setCoordinates(0,0);
                    grid[i][row+yCellsOfSet] = null;
                    return;
                }
            }
            throw new Exception("Row is empty");

        } else{
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    // Removes the first component in the given column considering the side from which the attack is coming
    public void removeComponentAtColumn(int column , Side side) throws Exception {
        // determine the side
        if (side == Side.SOUTH){
            // check if the row is empty and remove the first component found
            for (int i = 0; i < height; i++) {
                if (grid[column+xCellsOfSet][i] != null) {
                    // remove the component
                    // verificare con mattia
                    grid[column+xCellsOfSet][i].setCoordinates(0,0);
                    grid[column+xCellsOfSet][i] = null;
                    return;
                }
            }
            throw new Exception("Column is empty");

        } else if (side == Side.NORTH){
            // check if the row is empty and remove the first component found
            for (int i = height-1; i >= 0; i--) {
                if (grid[column+xCellsOfSet][i] != null) {
                    // remove the component
                    // verificare con mattia
                    grid[column+xCellsOfSet][i].setCoordinates(0,0);
                    grid[column+xCellsOfSet][i] = null;
                    return;
                }
            }
            throw new Exception("Column is empty");

        } else{
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    // Returns all the components in the row given the selected row and side
    public List<ShipComponent> getAllComponentsAtRow(int row, Side side) throws Exception {
        List<ShipComponent> componentRow= new ArrayList<ShipComponent>();
        // determine the side
        if (side == Side.WEST){
            // add all the row components to the componentColumn
            for (int i = 0; i < width; i++) {
                if (grid[i][row+yCellsOfSet] != null) {
                    componentRow.add(grid[i][row+yCellsOfSet]);
                }
            }
            return componentRow;
        } else if (side == Side.EAST){
            // add all the row components to the componentColumn
            for (int i = width-1; i >= 0; i--) {
                if (grid[i][row+yCellsOfSet] != null) {
                    componentRow.add(grid[i][row+yCellsOfSet]);
                }
            }
            return componentRow;
        } else{
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    // Returns all the components in the column given the selected column and side
    public List<ShipComponent> getAllComponentsAtColumn(int column, Side side) throws Exception {
        List<ShipComponent> componentColumn= new ArrayList<ShipComponent>();
        // determine the side
        if (side == Side.SOUTH){
            // add all the column components to the componentColumn
            for (int i = 0; i < height; i++) {
                if (grid[column+xCellsOfSet][i] != null) {
                    componentColumn.add(grid[column+xCellsOfSet][i]);
                }
            }
            return componentColumn;
        } else if (side == Side.NORTH){
            // add all the column components to the componentColumn
            for (int i = height-1; i >= 0; i--) {
                if (grid[column+xCellsOfSet][i] != null) {
                    componentColumn.add(grid[column+xCellsOfSet][i]);
                }
            }
            return componentColumn;
        } else{
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    // Returns a List of CabinComponents that are connected to each others
    public List<List<CabinComponent>> getConnectedCabins() throws Exception {
        List<List<CabinComponent>> listOfConnectedCabins = new ArrayList<List<CabinComponent>>();

        List<CabinComponent> connectedCabins = new ArrayList<CabinComponent>();
        List<ShipComponent> cabins =  getAllComponents(ShipComponentType.CABIN);
        List<ShipComponent> tempComponents;

        for (ShipComponent cabin : cabins) {
            try {
                tempComponents = getConnectedComponents(cabin.getCoordinates()[0], cabin.getCoordinates()[1]);
            } catch (Exception e) {
                throw new Exception(e); // component not found exception
            }
            for (ShipComponent tempCabin : tempComponents) {
                if (tempCabin.getType() == ShipComponentType.CABIN && tempCabin != cabin) {
                    connectedCabins.add((CabinComponent) tempCabin);
                }
            }
            if (!connectedCabins.isEmpty()) {
                listOfConnectedCabins.add(connectedCabins);
            }
        }
        return listOfConnectedCabins;
    }

    // Returns the number of exposed connectors
    // can be optimized: in the list of empty cell should not go empty cell sorrounded by other empty cells.
    public int getExposedConnectors(){
        int exposedConnectors = 0;
        List<int[]> emptyCells = new ArrayList<int[]>();
        List<int[]> perimeter = new ArrayList<int[]>();

        // check every component
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                // if the cell is empty, add it to the list of empty cells
                if(grid[i][j]==null){
                    int[] coordinates = new int[2];
                    coordinates[0] = i;
                    coordinates[1] = j;
                    emptyCells.add(coordinates);
                }
                // if the cell is on the perimeter add it to the perimeter list
                if(i==0 || i==width-1 || j==0 || j==height-1){
                    int[] coordinates = new int[2];
                    coordinates[0] = i;
                    coordinates[1] = j;
                    perimeter.add(coordinates);
                }
            }
        }
        //Exposed connectors can be on the perimeter or in the empty cells
        //Check the perimeter
        for(int[] coordinates : perimeter){
            if(coordinates[0]==0){
                if(grid[coordinates[0]][coordinates[1]].getConnectors(Side.WEST) > 0){
                    exposedConnectors++;
                }
            } else if (coordinates[0]==width-1) {
                if(grid[coordinates[0]][coordinates[1]].getConnectors(Side.EAST) > 0){
                    exposedConnectors++;
                }
            } else if (coordinates[1]==0) {
                if(grid[coordinates[0]][coordinates[1]].getConnectors(Side.SOUTH) > 0){
                    exposedConnectors++;
                }
            }else if (coordinates[1]==height-1) {
                if(grid[coordinates[0]][coordinates[1]].getConnectors(Side.NORTH) > 0){
                    exposedConnectors++;
                }
            }
        }
        //Check empty cells
        for (int[] coordinates : emptyCells){
            if(getComponent(coordinates[0]+1,coordinates[1])!=null){
                if(getComponent(coordinates[0]+1,coordinates[1]).getConnectors(Side.WEST)>0){
                    exposedConnectors++;
                }
            } else if (getComponent(coordinates[0]-1,coordinates[1])!=null) {
                if(getComponent(coordinates[0]+1,coordinates[1]).getConnectors(Side.EAST)>0){
                    exposedConnectors++;
                }
            }else if (getComponent(coordinates[0],coordinates[1]+1)!=null) {
                if(getComponent(coordinates[0]+1,coordinates[1]).getConnectors(Side.SOUTH)>0){
                    exposedConnectors++;
                }
            }else if (getComponent(coordinates[0]+1,coordinates[1]-1)!=null) {
                if(getComponent(coordinates[0]+1,coordinates[1]).getConnectors(Side.NORTH)>0){
                    exposedConnectors++;
                }
            }
        }
        return exposedConnectors;
    }

    // getter and setter for bookedComponents
    public List<ShipComponent> getBookedComponents() {
        return bookedComponents;
    }
    public void setBookedComponents(ShipComponent component) {
        this.bookedComponents.add(component);
    }

    // removes the given component from the bookedComponents list
    public void useBookedComponent(ShipComponent component) {
        this.bookedComponents.remove(component);
    }

    // Returns a map with ShipComponent as keys and an array of boolean indicating which of the rules the component is violating
    // RULES:
    // 1) Single connectors can go wih single or triple connectors
    // 2) Double connectors can go with double or triple connectors
    // 3) Connectors near to a plain side
    // 4) Engine should point south
    // 5) Engine should not have a south component
    // 6) Cannons should not have a close component in the fire direction
    // 7) Isolated parts of the should not exists

    public Map<ShipComponent,Boolean[]> checkShipStructure() {
        // DA FARE§
        return null;
    }

    public void ShowSuggestion(){
        // DA FARE
    }


    // getter and setter for noConstructionErrors
    public void setNoConstructionErrors(Boolean noConstructionErrors) {
        this.noConstructionErrors = noConstructionErrors;
    }
    public Boolean getNoConstructionErrors() {
        return noConstructionErrors;
    }

    // getter and setter for assemblingTerminated
    public Boolean getAssemblingTerminated() {
        return assemblingTerminated;
    }
    public void setAssemblingTerminated(Boolean assemblingTerminated) {
        this.assemblingTerminated = assemblingTerminated;
    }
}
