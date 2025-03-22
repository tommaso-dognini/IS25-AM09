package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;

import javax.naming.PartialResultException;
import java.util.*;
import java.util.stream.Collectors;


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

    //
    public void placeComponent(ShipComponent component, int x, int y) throws Exception {
        if (component == null){
            throw new Exception("Empty cell cannot be added to the ship");
        }
        if (isUsableCoordinates(x, y)) {
            setComponent(x, y, component);
        } else {
            throw new Exception("Coordinates are not usable");
        }
    }


    // adds a component to the slush pile
    public void addComponentToSlushPile(ShipComponent component) throws Exception {
        if (component == null){
            throw new Exception("Empty cell cannot be added to the slush pile");
        }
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
        List<ShipComponent> components = getAllComponents(ShipComponentType.ENERGY_HOLDER);
        int total = 0;
        for (ShipComponent component : components) {
            total += component.getNumOfBatteries();
        }
        return total;
    }

    // getter e setter per owner
    public void setOwner(Player owner) {
        this.owner = owner;
    }
    public Player getOwner() {
        return this.owner;
    }

    // coordinates are given WITHOUT OFFSET
    private void checkAlien(int x, int y){
        // check if the component is a vital support
        ShipComponent component = this.getComponent(x +xCellsOfSet , y+yCellsOfSet);
        if (component.getType() == ShipComponentType.VITAL_SUPPORT){
            List<ShipComponent> cabins = null;
            try {
                cabins = getConnectedComponents(x+xCellsOfSet, y+yCellsOfSet);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // per tutte le cabine interconnesse
            for (ShipComponent cabin : cabins) {
                boolean delete = false;

                // se è una cabina con un abitante soltanto
                if (cabin.getType() == ShipComponentType.CABIN && cabin.getInhabitants().size() == 1){
                    List<InhabitantsType> inhabitants = cabin.getInhabitants();

                    // se c'è un alieno dello stesso colore della cabina
                    if ((inhabitants.getFirst() == InhabitantsType.BROWN_ALIEN &&
                            component.getVitalColor() == AlienType.BROWN) ||
                            ( inhabitants.getFirst() == InhabitantsType.PURPLE_ALIEN &&
                                    component.getVitalColor() == AlienType.PURPLE))
                    {
                        delete = true;
                        int[] coord = null;
                        try {
                            coord = getComponentCoordinates(cabin);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                        List<ShipComponent> connected = null;
                        try {
                            connected = getConnectedComponents(coord[0], coord[1]);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }

                        // controllo se sono attaccate ad altri supporti vitali dello stesso colore
                        for (ShipComponent connectedComponent : connected) {
                            if (connectedComponent != component) {
                                if ((inhabitants.getFirst() == InhabitantsType.BROWN_ALIEN &&
                                        connectedComponent.getVitalColor() == AlienType.BROWN) ||
                                        (inhabitants.getFirst() == InhabitantsType.PURPLE_ALIEN &&
                                                connectedComponent.getVitalColor() == AlienType.PURPLE)) {
                                    delete = false;
                                }
                            }
                        }
                    }
                }

                // remove the alien
                if (delete){
                    try {
                        cabin.removeAnAstroDude();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

    // removes the component from the ship
    public void removeComponent(int x, int y) throws Exception {
        if (grid[x - xCellsOfSet][y - yCellsOfSet] != null){
            try{
                this.checkAlien(x -xCellsOfSet, y-yCellsOfSet);
            } catch (Exception e) {
                throw new Exception(e);
            }

            // remove
            addComponentToSlushPile(grid[x - xCellsOfSet][y - yCellsOfSet]);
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
                        try {
                            int[] coord = this.getComponentCoordinates(component);
                            this.checkAlien(coord[0] - xCellsOfSet, coord[1] - yCellsOfSet);
                        } catch (Exception e) {
                            throw new Exception(e);
                        }

                        // remove
                        addComponentToSlushPile(grid[i][j]);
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
            if (neighbour == null)
            {
                continue;
            }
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
            if (grid[x - 1][y] != null) {
                neighbours.add(grid[x - 1][y]);
            }
        }
        if (x < width-1) {
            // east
            if (grid[x + 1][y] != null) {
                neighbours.add(grid[x+1][y]);
            }
        }
        if (y > 0) {
            //south
            if (grid[x][y - 1] != null) {
                neighbours.add(grid[x][y - 1]);
            }
        }
        if (y < height-1) {
            //north
            if (grid[x][y + 1] != null) {
                neighbours.add(grid[x][y + 1]);
            }
        }
        return neighbours;
    }


    // Returns a boolean value indicating whether coordinates given are in usable grid
    // if one of the coordinates is negative, it checks the entire row or column
    public boolean isValidCoordinates(int x, int y) {
        if (x > width + xCellsOfSet || y > height + yCellsOfSet || ( x >= 0 && x < xCellsOfSet)  || ( y >= 0 && y < yCellsOfSet)) {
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
    public ShipComponent getComponent(int x, int y){
        if (x >= width + xCellsOfSet || y >= height + yCellsOfSet || x < xCellsOfSet || y < yCellsOfSet) {
            return null;
        }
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
        }
    }

    // Returns a list of all the coordinates of the components of the given type
    public List<int[]> getAllCoordinates(ShipComponentType componentType){
        List<int[]> coordinates = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (!this.isUsableCoordinates(i + this.xCellsOfSet, j + this.yCellsOfSet)) {
                    if (getComponent(i + this.xCellsOfSet, j + this.yCellsOfSet) != null) {
                        if (grid[i][j].getType() == componentType) {
                            int[] coordinate = new int[2];
                            coordinate[0] = i + xCellsOfSet;
                            coordinate[1] = j + yCellsOfSet;
                            coordinates.add(coordinate);
                        }
                    }
                }
            }
        }
        return coordinates;
    }

    // Returns a list of all the components of the given type
    public List<ShipComponent> getAllComponents (ShipComponentType componentType){
        List<ShipComponent> components = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (!this.isUsableCoordinates(i + this.xCellsOfSet, j + this.yCellsOfSet)) {
                   if (getComponent(i + this.xCellsOfSet, j + this.yCellsOfSet) != null){
                       if (grid[i][j].getType() == componentType) {
                           components.add(grid[i][j]);
                       }
                   }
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
                if (grid[i][row-yCellsOfSet] != null) {
                    try {
                        this.checkAlien(i, row-yCellsOfSet);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }

                    // remove the component
                    addComponentToSlushPile(grid[i][row-yCellsOfSet]);
                    grid[i][row-yCellsOfSet] = null;
                    return;
                }
            }
            throw new Exception("Row is empty");

        } else if (side == Side.EAST){
            // check if the row is empty and remove the first component found
            for (int i = width-1; i >= 0; i--) {
                if (grid[i][row-yCellsOfSet] != null) {
                    try {
                        this.checkAlien(i, row-yCellsOfSet);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }

                    // remove the component
                    addComponentToSlushPile(grid[i][row-yCellsOfSet]);
                    grid[i][row-yCellsOfSet] = null;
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
                if (grid[column-xCellsOfSet][i] != null) {
                    try {
                        this.checkAlien(column-xCellsOfSet, i);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }

                    // remove the component
                    addComponentToSlushPile(grid[column-xCellsOfSet][i]);
                    grid[column-xCellsOfSet][i] = null;
                    return;
                }
            }
            throw new Exception("Column is empty");

        } else if (side == Side.NORTH){
            // check if the row is empty and remove the first component found
            for (int i = height-1; i >= 0; i--) {
                if (grid[column-xCellsOfSet][i] != null) {
                    try {
                        this.checkAlien(column-xCellsOfSet, i);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }
                    // remove the component
                    addComponentToSlushPile(grid[column-xCellsOfSet][i]);
                    grid[column-xCellsOfSet][i] = null;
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
                if (grid[i][row-yCellsOfSet] != null) {
                    componentRow.add(grid[i][row-yCellsOfSet]);
                }
            }
            return componentRow;
        } else if (side == Side.EAST){
            // add all the row components to the componentColumn
            for (int i = width-1; i >= 0; i--) {
                if (grid[i][row-yCellsOfSet] != null) {
                    componentRow.add(grid[i][row-yCellsOfSet]);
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
                if (grid[column-xCellsOfSet][i] != null) {
                    componentColumn.add(grid[column-xCellsOfSet][i]);
                }
            }
            return componentColumn;
        } else if (side == Side.NORTH){
            // add all the column components to the componentColumn
            for (int i = height-1; i >= 0; i--) {
                if (grid[column-xCellsOfSet][i] != null) {
                    componentColumn.add(grid[column-xCellsOfSet][i]);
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
        int [] coordinates;

        for (ShipComponent cabin : cabins) {
            try {
                coordinates = getComponentCoordinates(cabin);
                tempComponents = getConnectedComponents(coordinates[0], coordinates[1]);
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
        List<int[]> emptyCells = new ArrayList<>();
        List<int[]> perimeter = new ArrayList<>();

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
                else if(i==0 || i==width-1 || j==0 || j==height-1){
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

    public Map<Integer, List<int[]>> checkShipStructure() {
        Map<Integer, List<int[]>> errors = new HashMap<Integer, List<int[]>>();

        Boolean[] checkConnectors;
        int [] temp = new int[2];
        List<int[]> tempList;

        // loop over all the components adn check rules 1,2,3,4,5,6
        for(int i=0;i<width;i++){
            for(int j=0;j<height;j++){
                // check if the cell is empty
                if(grid[i][j]!=null){

                    // check connectors RULE 1 TO 3
                    try {
                        checkConnectors = checkConnectors(i,j);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    if(!checkConnectors[0]){
                        temp[0]=i+xCellsOfSet;
                        temp[1]=j+yCellsOfSet;
                        tempList = errors.get(1);
                        tempList.add(temp);
                        errors.put(1,tempList);
                    }
                    if(!checkConnectors[1]){
                        temp[0]=i+xCellsOfSet;
                        temp[1]=j+yCellsOfSet;
                        tempList = errors.get(2);
                        tempList.add(temp);
                        errors.put(2,tempList);
                    }
                    if(!checkConnectors[2]){
                        temp[0]=i+xCellsOfSet;
                        temp[1]=j+yCellsOfSet;
                        tempList = errors.get(3);
                        tempList.add(temp);
                        errors.put(3,tempList);
                    }

                    //check if it is an engine for RULE 4 and 5
                    if (grid[i][j].getType() == ShipComponentType.ENGINE) {
                        // check engine direction RULE 4
                        if(!checkEngineDirection(i,j)){
                            temp[0]=i+xCellsOfSet;
                            temp[1]=j+yCellsOfSet;
                            tempList = errors.get(4);
                            tempList.add(temp);
                            errors.put(4,tempList);
                        }

                        // check engine connection RULE 5
                        if(!checkEngineConnection(i,j)){
                            temp[0]=i+xCellsOfSet;
                            temp[1]=j+yCellsOfSet;
                            tempList = errors.get(5);
                            tempList.add(temp);
                            errors.put(5,tempList);
                        }
                    }

                    // check if it is a cannon for RULE 6
                    if (grid[i][j].getType() == ShipComponentType.CANNON) {
                        // check cannons RULE 6
                        if(!checkCannons(i,j)){
                            temp[0]=i+xCellsOfSet;
                            temp[1]=j+yCellsOfSet;
                            tempList = errors.get(6);
                            tempList.add(temp);
                            errors.put(6,tempList);
                        }
                    }
                }
            }
        }

        // check isolated parts RULE 7
        if(!checkIsolatedParts()){
            // Set as cell [-width,-height] --> indicates the entire ship
            temp[0]=-width;
            temp[1]=-height;
            tempList = errors.get(7);
            tempList.add(temp);
            errors.put(7,tempList);
        }
        if(errors.isEmpty() || errors.size()==0){
            this.noConstructionErrors = true;
        }
        return errors;
    }

    // RULE 1 and 2 and 3
    // coordinates are given WHITOUT the offset
    private Boolean[] checkConnectors(int x, int y) throws Exception {
        ShipComponent component = getComponent(x,y);
        Boolean[] okRules = new Boolean[3];

        int north = component.getConnectors(Side.NORTH);
        int east = component.getConnectors(Side.EAST);
        int south = component.getConnectors(Side.SOUTH);
        int west = component.getConnectors(Side.WEST);

        List<ShipComponent> neighbours = getNeighbours(x,y);

        //for each neighbour, check all the connectors
        for (ShipComponent neighbour : neighbours) {
            // if the neighbour is empty cell, skip
            if (neighbour == null) {
                continue;
            }
            // get the coordinates of the neighbour
            int[] neighbourCoordinates;
            try {
                 neighbourCoordinates = getComponentCoordinates(neighbour);
            } catch (Exception e) {
                throw new Exception(e);
            }
            // then I need the connectors on every side of the  neighbour component
            int neighbourNorth = grid[x][y].getConnectors(Side.NORTH);
            int neighbourEast = grid[x][y].getConnectors(Side.EAST);
            int neighbourSouth = grid[x][y].getConnectors(Side.SOUTH);
            int neighbourWest = grid[x][y].getConnectors(Side.WEST);

            // depending on the side, check ALL the connectors
            if (neighbourCoordinates[0]==x+1){
                if(east == 3){
                    if(neighbourWest == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (east == 2) {
                    if(neighbourWest == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourWest == 1){
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (east == 1) {
                    if(neighbourWest == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourWest == 2){
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (east == 0) {
                    if(neighbourWest > 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            }else if (neighbourCoordinates[0]==x-1){
                if(west == 3){
                    if(neighbourEast == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (west == 2) {
                    if(neighbourEast == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourEast == 1){
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (west == 1) {
                    if(neighbourEast == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourEast == 2){
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (west == 0) {
                    if(neighbourEast > 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            }else if (neighbourCoordinates[1]==y+1){
                if(north == 3){
                    if(neighbourSouth == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (north == 2) {
                    if(neighbourSouth == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourSouth == 1){
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (north == 1) {
                    if(neighbourSouth == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourSouth == 2){
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (north == 0) {
                    if(neighbourSouth > 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            }else if (neighbourCoordinates[1]==y-1){
                if(south == 3){
                    if(neighbourNorth == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (south == 2) {
                    if(neighbourNorth == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourNorth == 1){
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (south == 1) {
                    if(neighbourNorth == 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourNorth == 2){
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (south == 0) {
                    if(neighbourNorth > 0){
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            }
        }
        return okRules;
    }
    // RULE 4
    // coordinates are given WHITOUT the offset
    private boolean checkEngineDirection(int x, int y){
        // already checked if it is an engine
        if(grid[x][y].getPointing() != Side.SOUTH){
            //RULE 4 violation return not okey
            return false;
        }
        return true;
    }
    // RULE 5
    // coordinates are given WHITOUT the offset
    private boolean checkEngineConnection(int x, int y){
        // already checked if it is an engine
        // already checked pointing direction = south
        Side pointing = grid[x][y].getPointing();
        if(pointing == Side.SOUTH){
            if(grid[x][y-1]!=null){
                //RULE 5 violation return not okey
                return false;
            }
        }
        return true;
    }
    // RULE 6
    // coordinates are given WHITOUT the offset
    private boolean checkCannons(int x, int y){
        // already checked if it is a cannon
        Side pointing = grid[x][y].getPointing();
        if(pointing == Side.SOUTH){
            for (int i = y-1; i > 0; i--) {
                if(grid[x][i]!=null){
                    //RULE 6 violation return not okey
                    return false;
                }
            }
        } else if(pointing == Side.NORTH){
            for (int i = y+1; i < height; i++) {
                if(grid[x][i]!=null){
                    //RULE 6 violation return not okey
                    return false;
                }
            }
        } else if(pointing == Side.WEST){
            for (int i = x-1; i > 0; i--) {
                if(grid[i][y]!=null){
                    //RULE 6 violation return not okey
                    return false;
                }
            }
        }else if(pointing == Side.EAST){
            for (int i = x+1; i < width; i++) {
                if(grid[i][y]!=null){
                    //RULE 6 violation return not okey
                    return false;
                }
            }
        }
        return true;
    }

    // RULE 7
    private boolean checkIsolatedParts(){
        int num =0;
        int connected = 0;
        Boolean done = false;
        // get the first not empty cell
        // get all the connected components
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if(grid[i][j]!=null){
                    // count the number of components
                    num ++;
                    if(!done){
                        try {
                            // get the number of connected components to the first not null;
                            done = true;
                            connected = getAllConnectedComponents(i,j).size();
                        } catch (Exception e) {
                            done = false;
                            continue;
                        }
                    }
                }
            }
        }
        // if the number of components is different from the number of connected components
        // there are isolated parts
        if(num!=connected){
            // not okey
            return false;
        }
        //okey
        return true;
    }

    // Returns a list of all the reachable components from the given coordinates
    // NOTE that the coordinates give should WITHOUT the offset
    private List<ShipComponent> getAllConnectedComponents(int x, int y) throws Exception {
        ShipComponent start = getComponent(x +xCellsOfSet, y+yCellsOfSet);
        if(start == null) {
            throw new Exception("The cell (" + x +xCellsOfSet + ", " + y+yCellsOfSet + ") is empty!");
        }
        // Usare un Set per evitare cicli e visite ripetute
        Set<ShipComponent> visited = new HashSet<>();
        List<ShipComponent> result = new ArrayList<>();
        dfs(start, visited, result);
        return result;
    }

    private void dfs(ShipComponent comp, Set<ShipComponent> visited, List<ShipComponent> result) throws Exception {
        if(comp == null || visited.contains(comp)) {
            return;
        }
        visited.add(comp);
        result.add(comp);
        // Otteniamo le coordinate del componente dal punto di vista dell'utente (con offset)
        int[] coords = getComponentCoordinates(comp);
        // Recuperiamo i componenti collegati a questo componente
        List<ShipComponent> neighbours = getConnectedComponents(coords[0], coords[1]);
        for (ShipComponent neighbour : neighbours) {
            dfs(neighbour, visited, result);
        }
    }

    // Given the coordinates of a component, it removes all the other components that are not linked to it
    public void chooseIsolatedPart(int x, int y) throws Exception {
        List<ShipComponent> connectedComponents = new ArrayList<ShipComponent>();
        try {
            connectedComponents = getAllConnectedComponents(x-xCellsOfSet, y-yCellsOfSet);
        } catch (Exception e) {
            throw new Exception(e);
        }
        // remove all the other components that are not linked
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (!connectedComponents.contains(grid[i][j])) {
                    addComponentToSlushPile(grid[i][j]);
                    grid[i][j] = null;
                }
            }
        }
    }

    public void ShowSuggestion(Map<Integer,List<int[]>> errors){
        // DA DEFINIRE COME LA VIEW MOSTRA LE COSE. PER ORA METTO PRINTF
        for (Map.Entry<Integer, List<int[]>> entry : errors.entrySet()) {
            Integer key = entry.getKey();
            List<int[]> value = entry.getValue();
            System.out.println("Violation of Rule: " + key);
            for (int[] coordinates : value) {
                System.out.println("Component at coordinates: " + coordinates[0] + " " + coordinates[1]);
            }
        }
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

    public Map<ResourceType, Integer> getTotalResourcesMap() {
        Map<ResourceType, Integer> resourcesMap = new HashMap<>();
        Map<ResourceType, Integer> temMap;
        for (int i=0; i<width; i++) {
            for (int j=0; j<height; j++) {
                if (grid[i][j] != null && grid[i][j].getType() == ShipComponentType.HOLD) {
                    temMap = grid[i][j].getResourceMap();
                    if (temMap != null && !temMap.isEmpty()) {
                        for (ResourceType resourceType : temMap.keySet()) {
                            if(resourcesMap.containsKey(resourceType)){
                                resourcesMap.put(resourceType, resourcesMap.get(resourceType) + temMap.get(resourceType));
                            }else {
                                resourcesMap.put(resourceType, temMap.get(resourceType));
                            }
                        }
                    }
                }
            }
        }
        return resourcesMap;
    }
}
