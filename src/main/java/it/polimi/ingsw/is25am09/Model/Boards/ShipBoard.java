package it.polimi.ingsw.is25am09.Model.Boards;

import com.fasterxml.jackson.annotation.JsonBackReference;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;

import java.util.*;

/**
 * Represents a ship board in the game.
 * Implementation note: Consider implementing usable grid as a shipBoard class with iterable functionality.
 */
public class ShipBoard {
    @JsonBackReference("player-shipboard")
    private Player owner;
    private ShipComponent[][] grid; // 7x5
    private final Boolean[][] usableGrid; // 7x5
    private int totalBattery;
    private final List<ShipComponent> slushPile;
    private final List<ShipComponent> bookedComponents;
    private Boolean assemblingTerminated;
    private Boolean noConstructionErrors;
    private String imagePath;

    /** Dimensions of the board */
    private final int xCellsOfSet;
    private final int yCellsOfSet;
    private final int height;
    private final int width;

    /**
     * Constructor for a ship board without an owner.
     *
     * @param height height of the board
     * @param width width of the board
     * @param xCellsOfSet X-coordinate offset
     * @param yCellsOfSet Y-coordinate offset
     * @param grid The component grid
     * @param usableGrid The grid indicating which cells are usable
     */
    public ShipBoard(int width, int height, int xCellsOfSet, int yCellsOfSet, ShipComponent[][] grid, Boolean[][] usableGrid, String path) {
        this.owner = null;
        this.totalBattery = 0;
        this.slushPile = new ArrayList<ShipComponent>();
        this.bookedComponents = new ArrayList<ShipComponent>();
        this.assemblingTerminated = false;
        this.noConstructionErrors = true;
        this.height = height;
        this.width = width;
        this.xCellsOfSet = xCellsOfSet;
        this.yCellsOfSet = yCellsOfSet;
        this.grid = grid;
        this.usableGrid = usableGrid;
        this.imagePath = path;
    }

    /**
     * Constructor for a ship board with an owner.
     *
     * @param owner Owner of the ship board
     * @param height height of the board
     * @param width width of the board
     * @param xCellsOfSet X-coordinate offset
     * @param yCellsOfSet Y-coordinate offset
     * @param grid The component grid
     * @param usableGrid The grid indicating which cells are usable
     */
    public ShipBoard(Player owner, int width, int height, int xCellsOfSet, int yCellsOfSet, ShipComponent[][] grid, Boolean[][] usableGrid, String path) {
        this.owner = owner;
        this.slushPile = new ArrayList<ShipComponent>();
        this.bookedComponents = new ArrayList<ShipComponent>();
        this.assemblingTerminated = false;
        this.noConstructionErrors = true;
        this.height = height;
        this.totalBattery = 0;
        this.width = width;
        this.xCellsOfSet = xCellsOfSet;
        this.yCellsOfSet = yCellsOfSet;
        this.grid = grid;
        this.usableGrid = usableGrid;
        this.imagePath = path;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public int getXCellsOfSet() {
        return xCellsOfSet;
    }

    public int getYCellsOfSet() {
        return yCellsOfSet;
    }

    /**
     * Places a component on the ship board at the specified coordinates.
     *
     * @param component The component to place
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If the component is null or the coordinates are not usable
     */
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

    /**
     * Adds a component to the slush pile.
     *
     * @param component The component to add
     * @throws Exception If the component is null
     */
    public void addComponentToSlushPile(ShipComponent component) throws Exception {
        if (component == null){
            throw new Exception("Empty cell cannot be added to the slush pile");
        }
        this.slushPile.add(component);
    }

    /**
     * Returns the number of components in the slush pile.
     *
     * @return The number of components in the slush pile
     */
    public int getNumberOfSlushComponents() {
        return this.slushPile.size();
    }

    /**
     * Returns a map with InhabitantsType as keys and the number of inhabitants of that type as values.
     *
     * @return Map of inhabitant types and their counts
     */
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

    /**
     * Returns the total number of inhabitants.
     *
     * @return The total number of inhabitants across all types
     */
    public int getNumTotalInhabitants(){
        Map<InhabitantsType, Integer> inhabitantsMap = getTotalInhabitants();
        return inhabitantsMap.get(InhabitantsType.NORMAL) + inhabitantsMap.get(InhabitantsType.PURPLE_ALIEN) + inhabitantsMap.get(InhabitantsType.BROWN_ALIEN);
    }

    /**
     * Sets the total battery value by calculating from all energy holder components.
     */
    public void setTotalBattery() {
        for (ShipComponent component : getAllComponents(ShipComponentType.ENERGY_HOLDER)) {
            totalBattery += component.getNumOfBatteries();
        }
    }

    /**
     * Decreases the total battery count by 1.
     */
    public void removeBattery() {
        this.totalBattery -= 1;
    }

    /**
     * Gets the total battery value by calculating from all energy holder components.
     *
     * @return The total battery value
     */
    public int getTotalBattery() {
        List<ShipComponent> components = getAllComponents(ShipComponentType.ENERGY_HOLDER);
        int total = 0;
        for (ShipComponent component : components) {
            total += component.getNumOfBatteries();
        }
        return total;
    }

    /**
     * Sets the owner of the ship board.
     *
     * @param owner The player who owns this ship board
     */
    public void setOwner(Player owner) {
        this.owner = owner;
    }

    /**
     * Gets the owner of the ship board.
     *
     * @return The player who owns this ship board
     */
    public Player getOwner() {
        return this.owner;
    }

    /**
     * Checks if aliens need to be removed when a vital support is removed.
     * Coordinates are given WITHOUT OFFSET.
     *
     * @param x The x-coordinate without offset
     * @param y The y-coordinate without offset
     */
    private void checkAlien(int x, int y){
        // check if the component is a vital support
        ShipComponent component = this.getComponent(x +xCellsOfSet , y+yCellsOfSet);
        if (component.getType() == ShipComponentType.VITAL_SUPPORT){
            List<ShipComponent> cabins = null;
            try {
                cabins = getConnectedComponents(x+xCellsOfSet, y+yCellsOfSet);
            } catch (Exception e) {
                // TODO: perche' sono runtime???
                throw new RuntimeException(e);
            }

            // For all interconnected cabins
            for (ShipComponent cabin : cabins) {
                boolean delete = false;

                // If it's a cabin with only one inhabitant
                if (cabin.getType() == ShipComponentType.CABIN && cabin.getInhabitants().size() == 1){
                    List<InhabitantsType> inhabitants = cabin.getInhabitants();

                    // If there is an alien of the same color as the cabin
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

                        // Check if attached to other vital supports of the same color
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

                // Remove the alien if necessary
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

    /**
     * Removes a component from the ship at the specified coordinates.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If the component is not found or the cell is already empty
     */
    public void removeComponent(int x, int y) throws Exception {
        if (grid[y - yCellsOfSet][x - xCellsOfSet] != null){
            try{
                this.checkAlien(x - xCellsOfSet, y - yCellsOfSet);
            } catch (Exception e) {
                throw new Exception(e);
            }

            // remove
            addComponentToSlushPile(grid[y - yCellsOfSet][x - xCellsOfSet]);
            grid[y - yCellsOfSet][x - xCellsOfSet] = null;
        }else{
            //raise component not found exception
            throw new Exception("Component not found - Cell already empty");
        }
    }

    /**
     * Removes a specific component from the ship.
     *
     * @param component The component to remove
     * @throws Exception If the component is not found
     */
    public void removeComponent(ShipComponent component) throws Exception {
        try {
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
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

    /**
     * Gets the coordinates of a specific component.
     *
     * @param component The component to locate
     * @return An array containing the x and y coordinates
     * @throws Exception If the component is not found
     */
    public int[] getComponentCoordinates(ShipComponent component) throws Exception {
        int[] coordinates = new int[2];
        try{
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    if (grid[i][j] == component) {
                        coordinates[0] = j + xCellsOfSet;
                        coordinates[1] = i + yCellsOfSet;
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

    /**
     * Returns a list of all ShipComponents that are connected to the component at the given coordinates.
     * ATTENTION: x and y here are as the user sees them. They include offset.
     *
     * @param x The x-coordinate (with offset)
     * @param y The y-coordinate (with offset)
     * @return List of connected components
     * @throws Exception If the component is not found or the cell is empty
     */
    public List<ShipComponent> getConnectedComponents(int x, int y) throws Exception {
        int xCoordinate = x - xCellsOfSet;
        int yCoordinate = y - yCellsOfSet;

        // check if the cell is empty
        if (grid[yCoordinate][xCoordinate] == null) {
            throw new Exception("Component not found - Cell is empty");
        }
        List<ShipComponent> neighbours = getNeighbours(xCoordinate, yCoordinate);
        List<ShipComponent> connectedComponents = new ArrayList<ShipComponent>();

        // if it doesn't have neighbours, it's not linked
        if (neighbours.isEmpty()) {
            return connectedComponents; // is empty
        }

        // if it has neighbours, check if they are linked
        // first I need the connectors on every side of the component
        int north = grid[yCoordinate][xCoordinate].getConnectors(Side.NORTH);
        int east = grid[yCoordinate][xCoordinate].getConnectors(Side.EAST);
        int south = grid[yCoordinate][xCoordinate].getConnectors(Side.SOUTH);
        int west = grid[yCoordinate][xCoordinate].getConnectors(Side.WEST);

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
            int neighbourNorth = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.NORTH);
            int neighbourEast = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.EAST);
            int neighbourSouth = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.SOUTH);
            int neighbourWest = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.WEST);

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
            }else if (neighbourCoordinates[1]==yCoordinate+1){ // below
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
            }else if (neighbourCoordinates[1]==yCoordinate-1){ // above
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
            }
        }
        return connectedComponents;
    }

    /**
     * Checks if the component at the given coordinates is linked to other components.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @return True if the component is linked to at least one other component
     * @throws Exception If the component is not found
     */
    public boolean isLinked(int x, int y) throws Exception {
        return getConnectedComponents(x, y).size() > 0;
    }

    /**
     * Gets a list of neighboring components to the component at the specified coordinates.
     *
     * @param x The x-coordinate (without offset)
     * @param y The y-coordinate (without offset)
     * @return List of neighboring components
     */
    private List<ShipComponent> getNeighbours(int x, int y) {
        List<ShipComponent> neighbours = new ArrayList<ShipComponent>();
        if (x > 0) {
            // west
            if (grid[y][x - 1] != null) {
                neighbours.add(grid[y][x - 1]);
            }
        }
        if (x < width-1) {
            // east
            if (grid[y][x + 1] != null) {
                neighbours.add(grid[y][x+1]);
            }
        }
        if (y > 0) {
            //south
            if (grid[y - 1][x] != null) {
                neighbours.add(grid[y - 1][x]);
            }
        }
        if (y < height-1) {
            //north
            if (grid[y + 1][x] != null) {
                neighbours.add(grid[y + 1][x]);
            }
        }
        return neighbours;
    }

    /**
     * Checks if coordinates are valid (in the usable grid).
     * If one of the coordinates is negative, checks the entire row or column.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @return True if the coordinates are valid
     */
    public boolean isValidCoordinates(int x, int y) {
        if (x >= width + xCellsOfSet || y >= height + yCellsOfSet || ( x >= 0 && x < xCellsOfSet)  || ( y >= 0 && y < yCellsOfSet)) {
            return false;
        }
        if (x > 0 && y > 0) {
            return usableGrid[y - yCellsOfSet][x - xCellsOfSet];
        }
        if (x < 0 && y > 0) {
            //check the entire row y
            for (int i = 0; i < width; i++) {
                if (usableGrid[y - yCellsOfSet][i] == true) {
                    return true;
                }
            }
            return false;
        }
        if (x > 0 && y < 0) {
            //check the entire column x
            for (int i = 0; i < height; i++) {
                if (usableGrid[i][x - xCellsOfSet] == true) {
                    return true;
                }
            }
            return false;
        }
        //if x and y are negative, return false (something is wrong)
        return false;
    }

    /**
     * Checks if coordinates are usable (in the usable grid and not occupied).
     * If one of the coordinates is negative, checks the entire row or column.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @return True if the coordinates are usable
     */
    public boolean isUsableCoordinates (int x, int y) {
        if (isValidCoordinates(x,y)){
            // check if cell is empty
            if (x > 0 && y > 0) {
                if (grid[y - yCellsOfSet][x - xCellsOfSet] == null){
                    return true;
                }
                return false;
            }
            // check if row is empty
            if (x < 0 && y > 0) {
                for (int i = 0; i < width; i++) {
                    if (grid[y - yCellsOfSet][i] != null) {
                        return false;
                    }
                }
                return true;
            }
            // check if column is empty
            if (x > 0 && y < 0) {
                for (int i = 0; i < height; i++) {
                    if (grid[i][x -xCellsOfSet] != null) {
                        return false;
                    }
                }
                return true;
            }
        }
        // if not valid -> not usable
        return false;
    }

    /**
     * Gets the component at the specified coordinates.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @return The component at the specified coordinates, or null if none exists
     */
    public ShipComponent getComponent(int x, int y){
        if (x >= width + xCellsOfSet || y >= height + yCellsOfSet || x < xCellsOfSet || y < yCellsOfSet) {
            return null;
        }
        return grid[y - yCellsOfSet][x - xCellsOfSet];
    }

    /**
     * Sets a component at the specified coordinates.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param component The component to set
     * @throws Exception If the cell is not usable
     */
    public void setComponent(int x, int y, ShipComponent component) throws Exception {
        // checks if the cell is usable (empty)
        if (!isUsableCoordinates(x, y)) {
            // raise exception
            throw new Exception("Cell is not usable");
        } else{
            grid[y - yCellsOfSet][x - xCellsOfSet] = component;
        }
    }

    /**
     * Gets a list of coordinates for all components of the specified type.
     *
     * @param componentType The type of components to find
     * @return List of coordinate arrays for all matching components
     */
    public List<int[]> getAllCoordinates(ShipComponentType componentType){
        List<int[]> coordinates = new ArrayList<>();
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (!this.isUsableCoordinates(j + this.xCellsOfSet, i + this.yCellsOfSet)) {
                    if (getComponent(j + this.xCellsOfSet, i + this.yCellsOfSet) != null) {
                        if (grid[i][j].getType() == componentType) {
                            int[] coordinate = new int[2];
                            coordinate[0] = j + xCellsOfSet;
                            coordinate[1] = i + yCellsOfSet;
                            coordinates.add(coordinate);
                        }
                    }
                }
            }
        }
        return coordinates;
    }

    /**
     * Gets a list of all components of the specified type.
     *
     * @param componentType The type of components to find
     * @return List of all matching components
     */
    public List<ShipComponent> getAllComponents (ShipComponentType componentType){
        List<ShipComponent> components = new ArrayList<>();
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (!this.isUsableCoordinates(j + this.xCellsOfSet, i + this.yCellsOfSet)) {
                    if (getComponent(j + this.xCellsOfSet, i + this.yCellsOfSet) != null){
                        if (grid[i][j].getType() == componentType) {
                            components.add(grid[i][j]);
                        }
                    }
                }
            }
        }
        return components;
    }

    /**
     * Removes the first component in the given row based on the attack direction.
     *
     * @param row The row to attack
     * @param side The side from which the attack is coming
     * @throws Exception If the row is empty or the side is incompatible
     */
    public void removeComponentAtRow(int row , Side side) throws Exception {
        // determine the side
        if (side == Side.WEST){
            // check if the row is empty and remove the first component found
            for (int i = 0; i < width; i++) {
                if (grid[row-yCellsOfSet][i] != null) {
                    try {
                        this.checkAlien(i, row-yCellsOfSet);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }

                    // remove the component
                    addComponentToSlushPile(grid[row-yCellsOfSet][i]);
                    grid[row-yCellsOfSet][i] = null;
                    return;
                }
            }
            throw new Exception("Row is empty");

        } else if (side == Side.EAST){
            // check if the row is empty and remove the first component found
            for (int i = width-1; i >= 0; i--) {
                if (grid[row-yCellsOfSet][i] != null) {
                    try {
                        this.checkAlien(i, row-yCellsOfSet);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }

                    // remove the component
                    addComponentToSlushPile(grid[row-yCellsOfSet][i]);
                    grid[row-yCellsOfSet][i] = null;
                    return;
                }
            }
            throw new Exception("Row is empty");

        } else{
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    /**
     * Removes the first component in the given column considering the side from which the attack is coming.
     *
     * @param column The column to attack
     * @param side The side from which the attack is coming (NORTH or SOUTH)
     * @throws Exception If the column is empty or the side is incompatible
     */
    public void removeComponentAtColumn(int column, Side side) throws Exception {
        // determine the side
        if (side == Side.SOUTH) {
            // check if the column is empty and remove the first component found
            for (int i = height-1 ; i >= 0; i--) {
                if (grid[i][column-xCellsOfSet] != null) {
                    try {
                        this.checkAlien(column-xCellsOfSet, i);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }

                    // remove the component
                    addComponentToSlushPile(grid[i][column-xCellsOfSet]);
                    grid[i][column-xCellsOfSet] = null;
                    return;
                }
            }
            throw new Exception("Column is empty");

        } else if (side == Side.NORTH) {
            // check if the column is empty and remove the first component found
            for (int i = 0; i < height; i++) {
                if (grid[i][column-xCellsOfSet] != null) {
                    try {
                        this.checkAlien(column-xCellsOfSet, i);
                    } catch (Exception e) {
                        throw new Exception(e);
                    }
                    // remove the component
                    addComponentToSlushPile(grid[i][column-xCellsOfSet]);
                    grid[i][column-xCellsOfSet] = null;
                    return;
                }
            }
            throw new Exception("Column is empty");

        } else {
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    /**
     * Gets all components in the specified row based on the attack direction.
     *
     * @param row The row to get components from
     * @param side The side from which to start (WEST or EAST)
     * @return List of components in the row
     * @throws Exception If the side is incompatible
     */
    public List<ShipComponent> getAllComponentsAtRow(int row, Side side) throws Exception {
        List<ShipComponent> componentRow = new ArrayList<ShipComponent>();
        // determine the side
        if (side == Side.WEST) {
            // add all the row components to the componentColumn
            for (int i = 0; i < width; i++) {
                if (grid[row-yCellsOfSet][i] != null) {
                    componentRow.add(grid[row-yCellsOfSet][i]);
                }
            }
            return componentRow;
        } else if (side == Side.EAST) {
            // add all the row components to the componentColumn
            for (int i = width-1; i >= 0; i--) {
                if (grid[row-yCellsOfSet][i] != null) {
                    componentRow.add(grid[row-yCellsOfSet][i]);
                }
            }
            return componentRow;
        } else {
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    /**
     * Gets all components in the specified column based on the attack direction.
     *
     * @param column The column to get components from
     * @param side The side from which to start (NORTH or SOUTH)
     * @return List of components in the column
     * @throws Exception If the side is incompatible
     */
    public List<ShipComponent> getAllComponentsAtColumn(int column, Side side) throws Exception {
        List<ShipComponent> componentColumn = new ArrayList<ShipComponent>();
        // determine the side
        if (side == Side.SOUTH) {
            // add all the column components to the componentColumn
            for (int i = height-1; i >= 0; i--) {
                if (grid[i][column-xCellsOfSet] != null) {
                    componentColumn.add(grid[i][column-xCellsOfSet]);
                }
            }
            return componentColumn;
        } else if (side == Side.NORTH) {
            // add all the column components to the componentColumn
            for (int i = 0; i < height; i++) {
                if (grid[i][column-xCellsOfSet] != null) {
                    componentColumn.add(grid[i][column-xCellsOfSet]);
                }
            }
            return componentColumn;
        } else {
            // raise incompatible side exception
            throw new Exception("Incompatible side");
        }
    }

    /**
     * Returns a list of lists of cabin components that are connected to each other.
     *
     * @return A list of lists of connected cabin components
     * @throws Exception If a component cannot be found
     */
    public List<List<CabinComponent>> getConnectedCabins() throws Exception {
        List<List<CabinComponent>> listOfConnectedCabins = new ArrayList<List<CabinComponent>>();

        List<CabinComponent> connectedCabins = new ArrayList<CabinComponent>();
        List<ShipComponent> cabins = getAllComponents(ShipComponentType.CABIN);
        List<ShipComponent> tempComponents;
        int[] coordinates;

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

    /**
     * Calculates the number of exposed connectors on the ship.
     * Note: Could be optimized - empty cells surrounded by other empty cells should not be counted.
     *
     * @return The number of exposed connectors
     */
    public int getExposedConnectors() {
        int exposedConnectors = 0;
        List<int[]> emptyCells = new ArrayList<>();
        List<int[]> perimeter = new ArrayList<>();

        // check every component
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                // if the cell is empty, add it to the list of empty cells
                if (grid[i][j] == null) {
                    int[] coordinates = new int[2];
                    coordinates[0] = j;
                    coordinates[1] = i;
                    emptyCells.add(coordinates);
                }
                // if the cell is on the perimeter (and not null) add it to the perimeter list
                else if (i == 0 || i == height-1 || j == 0 || j == width-1) {
                    int[] coordinates = new int[2];
                    coordinates[0] = j;
                    coordinates[1] = i;
                    perimeter.add(coordinates);
                }
            }
        }
        // Exposed connectors can be on the perimeter or in the empty cells
        // Check the perimeter
        List<Integer> exposedConn = new ArrayList<>();
        for (int[] coordinates : perimeter) {
            if (coordinates[0] == 0) {
                if (grid[coordinates[1]][coordinates[0]].getConnectors(Side.WEST) > 0) {
                    exposedConn.add(coordinates[0]+xCellsOfSet);
                    exposedConn.add(coordinates[1]+yCellsOfSet);
                    exposedConnectors++;
                }
            }else if (coordinates[0] == width-1) {
                if (grid[coordinates[1]][coordinates[0]].getConnectors(Side.EAST) > 0) {
                    exposedConn.add(coordinates[0]+xCellsOfSet);
                    exposedConn.add(coordinates[1]+yCellsOfSet);
                    exposedConnectors++;
                }
            }else if (coordinates[1] == 0) {
                if (grid[coordinates[1]][coordinates[0]].getConnectors(Side.NORTH) > 0) {
                    exposedConn.add(coordinates[0]+xCellsOfSet);
                    exposedConn.add(coordinates[1]+yCellsOfSet);
                    exposedConnectors++;
                }
            }else if (coordinates[1] == height-1) {
                if (grid[coordinates[1]][coordinates[0]].getConnectors(Side.SOUTH) > 0) {
                    exposedConn.add(coordinates[0]+xCellsOfSet);
                    exposedConn.add(coordinates[1]+yCellsOfSet);
                    exposedConnectors++;
                }
            }
        }
        // Check empty cells
        for (int[] coordinates : emptyCells) {
            coordinates[0] = coordinates[0] + xCellsOfSet;
            coordinates[1] = coordinates[1] + yCellsOfSet;
            if (coordinates[0]<width-1+xCellsOfSet && getComponent(coordinates[0]+1, coordinates[1]) != null) {
                if (getComponent(coordinates[0]+1, coordinates[1]).getConnectors(Side.WEST) > 0) {
                    exposedConn.add(coordinates[0]);
                    exposedConn.add(coordinates[1]);
                    exposedConnectors++;
                }
            }
            if (coordinates[0]>xCellsOfSet && getComponent(coordinates[0]-1, coordinates[1]) != null) {
                if (getComponent(coordinates[0]-1, coordinates[1]).getConnectors(Side.EAST) > 0) {
                    exposedConn.add(coordinates[0]);
                    exposedConn.add(coordinates[1]);
                    exposedConnectors++;
                }
            }
            if (coordinates[1]<height-1+yCellsOfSet && getComponent(coordinates[0], coordinates[1]+1) != null) {
                if (getComponent(coordinates[0], coordinates[1]+1).getConnectors(Side.NORTH) > 0) {
                    exposedConn.add(coordinates[0]);
                    exposedConn.add(coordinates[1]);
                    exposedConnectors++;
                }
            }
            if (coordinates[0]>yCellsOfSet && getComponent(coordinates[0], coordinates[1]-1) != null) {
                if (getComponent(coordinates[0], coordinates[1]-1).getConnectors(Side.SOUTH) > 0) {
                    exposedConn.add(coordinates[0]);
                    exposedConn.add(coordinates[1]);
                    exposedConnectors++;
                }
            }
        }
        return exposedConnectors;
    }

    /**
     * Gets the list of booked components.
     *
     * @return List of booked components
     */
    public List<ShipComponent> getBookedComponents() {
        return bookedComponents;
    }

    /**
     * Adds a component to the list of booked components.
     *
     * @param component The component to book
     */
    public void setBookedComponents(ShipComponent component) {
        this.bookedComponents.add(component);
    }

    /**
     * Removes a component from the list of booked components.
     *
     * @param component The component to remove
     */
    public void useBookedComponent(ShipComponent component) {
        this.bookedComponents.remove(component);
    }

    /**
     * Checks the ship structure against the construction rules and returns any violations.
     * Rules:
     * 1) Single connectors can go with single or triple connectors
     * 2) Double connectors can go with double or triple connectors
     * 3) Connectors near to a plain side
     * 4) Engine should point south
     * 5) Engine should not have a south component
     * 6) Cannons should not have a close component in the fire direction
     * 7) Isolated parts of the ship should not exist
     *
     * @return Map with rule numbers as keys and lists of coordinates of violating components as values
     */
    public Map<Integer, List<int[]>> checkShipStructure() {
        Map<Integer, List<int[]>> errors = new HashMap<Integer, List<int[]>>();

        errors.put(1, null);
        errors.put(2, null);
        errors.put(3, null);
        errors.put(4, null);
        errors.put(5, null);
        errors.put(6, null);
        errors.put(7, null);

        Boolean[] checkConnectors;
        int[] temp1 = new int[2];
        int[] temp2 = new int[2];
        int[] temp3 = new int[2];
        int[] temp4 = new int[2];
        int[] temp5 = new int[2];
        int[] temp6 = new int[2];
        List<int[]> tempList;

        // loop over all the components and check rules 1,2,3,4,5,6
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                // check if the cell is empty
                if (grid[i][j] != null) {
                    // check connectors RULE 1 TO 3
                    try {
                        checkConnectors = checkConnectors(j, i);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    if (!checkConnectors[0]) {
                        temp1[0] = j + xCellsOfSet;
                        temp1[1] = i + yCellsOfSet;
                        if(errors.get(1)==null) {
                            tempList = new ArrayList<int[]>();
                        }else{
                            tempList = errors.get(1);
                        }
                        tempList.add(temp1);
                        errors.put(1, tempList);

                    }
                    if (!checkConnectors[1]) {
                        temp2[0] = j + xCellsOfSet;
                        temp2[1] = i + yCellsOfSet;
                        if(errors.get(2)==null) {
                            tempList = new ArrayList<int[]>();
                        }else{
                            tempList = errors.get(2);
                        }
                        tempList.add(temp2);
                        errors.put(2, tempList);

                    }
                    if (!checkConnectors[2]) {
                        temp3[0] = j + xCellsOfSet;
                        temp3[1] = i + yCellsOfSet;
                        if(errors.get(3)==null) {
                            tempList = new ArrayList<int[]>();
                        }else{
                            tempList = errors.get(3);
                        }
                        tempList.add(temp3);
                        errors.put(3, tempList);

                    }

                    // check if it is an engine for RULE 4 and 5
                    if (grid[i][j].getType() == ShipComponentType.ENGINE) {
                        // check engine direction RULE 4
                        if (!checkEngineDirection(j, i)) {
                            temp4[0] = j + xCellsOfSet;
                            temp4[1] = i + yCellsOfSet;
                            if(errors.get(4)==null) {
                                tempList = new ArrayList<int[]>();
                            }else{
                                tempList = errors.get(4);
                            }
                            tempList.add(temp4);
                            errors.put(4, tempList);
                        }

                        // check engine connection RULE 5
                        if (!checkEngineConnection(j, i)) {
                            temp5[0] = j+xCellsOfSet;
                            temp5[1] = i+yCellsOfSet;
                            if(errors.get(5)==null) {
                                tempList = new ArrayList<int[]>();
                            }else{
                                tempList = errors.get(5);
                            }
                            tempList.add(temp5);
                            errors.put(5, tempList);
                        }
                    }

                    // check if it is a cannon for RULE 6
                    if (grid[i][j].getType() == ShipComponentType.CANNON) {
                        // check cannons RULE 6
                        if (!checkCannons(j, i)) {
                            temp6[0] = j+xCellsOfSet;
                            temp6[1] = i+yCellsOfSet;
                            if(errors.get(6)==null) {
                                tempList = new ArrayList<int[]>();
                            }else{
                                tempList = errors.get(6);
                            }
                            tempList.add(temp6);
                            errors.put(6, tempList);
                        }
                    }
                }
            }
        }

        // check isolated parts RULE 7
        if (!checkIsolatedParts()) {
            // Set as cell [-height,-width] --> indicates the entire ship
            int[] temp7 = new int[2];
            temp7[0] = -width;
            temp7[1] = -height;
            if(errors.get(7)==null) {
                tempList = new ArrayList<int[]>();
            }else{
                tempList = errors.get(7);
            }
            tempList.add(temp7);
            errors.put(7, tempList);

        }
        if (errors.isEmpty() || errors.size() == 0) {
            this.noConstructionErrors = true;
        }
        return errors;
    }

    /**
     * Checks if the connectors of a component follow rules 1-3.
     * Coordinates are given WITHOUT the offset.
     *
     * @param x The x-coordinate without offset
     * @param y The y-coordinate without offset
     * @return Array of booleans indicating whether rules 1-3 are satisfied
     * @throws Exception If an error occurs during component or neighbor checking
     */
    private Boolean[] checkConnectors(int x, int y) throws Exception {
        ShipComponent component = getComponent(x+xCellsOfSet, y+yCellsOfSet);
        Boolean[] okRules = new Boolean[3];
        okRules[0] = true;
        okRules[1] = true;
        okRules[2] = true;

        int north = component.getConnectors(Side.NORTH);
        int east = component.getConnectors(Side.EAST);
        int south = component.getConnectors(Side.SOUTH);
        int west = component.getConnectors(Side.WEST);

        List<ShipComponent> neighbours = getNeighbours(x, y);

        // for each neighbour, check all the connectors
        for (ShipComponent neighbour : neighbours) {
            // if the neighbour is empty cell, skip
            if (neighbour == null) {
                continue;
            }
            // get the coordinates of the neighbour
            int[] neighbourCoordinates;
            try {
                neighbourCoordinates = getComponentCoordinates(neighbour);
                neighbourCoordinates[0] = neighbourCoordinates[0] - xCellsOfSet;
                neighbourCoordinates[1] = neighbourCoordinates[1] - yCellsOfSet;
            } catch (Exception e) {
                throw new Exception(e);
            }
            // then I need the connectors on every side of the neighbour component
            int neighbourNorth = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.NORTH);
            int neighbourEast = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.EAST);
            int neighbourSouth = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.SOUTH);
            int neighbourWest = grid[neighbourCoordinates[1]][neighbourCoordinates[0]].getConnectors(Side.WEST);

            // depending on the side, check ALL the connectors
            if (neighbourCoordinates[0] == x+1) {
                if (east == 3) {
                    if (neighbourWest == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (east == 2) {
                    if (neighbourWest == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourWest == 1) {
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (east == 1) {
                    if (neighbourWest == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourWest == 2) {
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (east == 0) {
                    if (neighbourWest > 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            } else if (neighbourCoordinates[0] == x-1) {
                if (west == 3) {
                    if (neighbourEast == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (west == 2) {
                    if (neighbourEast == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourEast == 1) {
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (west == 1) {
                    if (neighbourEast == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourEast == 2) {
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (west == 0) {
                    if (neighbourEast > 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            } else if (neighbourCoordinates[1] == y+1) {// below
                if (south == 3) {
                    if (neighbourNorth == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (south == 2) {
                    if (neighbourNorth == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourNorth == 1) {
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (south == 1) {
                    if (neighbourNorth == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourNorth == 2) {
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (south == 0) {
                    if (neighbourNorth > 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            } else if (neighbourCoordinates[1] == y-1) { // above
                if (north == 3) {
                    if (neighbourSouth == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                } else if (north == 2) {
                    if (neighbourSouth == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourSouth == 1) {
                        // violation of RULE 2
                        okRules[1] = false;
                    }
                } else if (north == 1) {
                    if (neighbourSouth == 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    } else if (neighbourSouth == 2) {
                        // violation of RULE 1
                        okRules[0] = false;
                    }
                } else if (north == 0) {
                    if (neighbourSouth > 0) {
                        // violation of RULE 3
                        okRules[2] = false;
                    }
                }
            }
        }
        return okRules;
    }

    /**
     * Checks if an engine component follows rule 4 (pointing south).
     * Coordinates are given WITHOUT the offset.
     *
     * @param x The x-coordinate without offset
     * @param y The y-coordinate without offset
     * @return True if the engine is pointing south, false otherwise
     */
    private boolean checkEngineDirection(int x, int y) {
        // already checked if it is an engine
        if (grid[y][x].getPointing() != Side.SOUTH) {
            // RULE 4 violation return not okey
            return false;
        }
        return true;
    }

    /**
     * Checks if an engine component follows rule 5 (no component to the south).
     * Coordinates are given WITHOUT the offset.
     *
     * @param x The x-coordinate without offset
     * @param y The y-coordinate without offset
     * @return True if there is no component to the south of the engine, false otherwise
     */
    private boolean checkEngineConnection(int x, int y) {
        // already checked if it is an engine
        // already checked pointing direction = south
        Side pointing = grid[y][x].getPointing();
        if (pointing == Side.SOUTH) {
            if (y<height-1 && grid[y+1][x] != null) {
                // RULE 5 violation return not okey
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a cannon component follows rule 6 (no component in the firing direction).
     * Coordinates are given WITHOUT the offset.
     *
     * @param x The x-coordinate without offset
     * @param y The y-coordinate without offset
     * @return True if there are no components in the firing direction, false otherwise
     */
    private boolean checkCannons(int x, int y) {
        // already checked if it is a cannon
        Side pointing = grid[y][x].getPointing();
        if (pointing == Side.SOUTH) {
            if(y!=height-1) { // not last row
                for (int i = y+1; i < height; i++) {
                    if (grid[i][x] != null) {
                        // RULE 6 violation return not okey
                        return false;
                    }
                }
            }
        } else if (pointing == Side.NORTH) {
            if(y!=0){//not the first row
                for (int i = y-1; i >= 0; i--) {
                    if (grid[i][x] != null) {
                        // RULE 6 violation return not okey
                        return false;
                    }
                }
            }
        } else if (pointing == Side.WEST) {
            if(x!=0){//not first column
                for (int i = x-1; i >= 0; i--) {
                    if (grid[y][i] != null) {
                        // RULE 6 violation return not okey
                        return false;
                    }
                }
            }
        } else if (pointing == Side.EAST) {
            if(x!=width-1){//not last column
                for (int i = x+1; i < width; i++) {
                    if (grid[y][i] != null) {
                        // RULE 6 violation return not okey
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Checks if the ship follows rule 7 (no isolated parts).
     *
     * @return True if there are no isolated parts, false otherwise
     */
    private boolean checkIsolatedParts() {
        int num = 0;
        List<ShipComponent> connected = new ArrayList<ShipComponent>();
        Boolean done = false;
        List<ShipComponent> allComponents = new ArrayList<ShipComponent>();
        // get all the components
        // get the first not empty cell
        // get all the connected components
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (grid[i][j] != null) {
                    // get all the components
                    allComponents.add(grid[i][j]);
                    if (!done) {
                        try {
                            // get the all the connected components to the first not null;
                            done = true;
                            connected = getAllConnectedComponents(j, i);
                        } catch (Exception e) {
                            done = false;
                        }
                    }
                }
            }
        }

        for (ShipComponent c : allComponents) {
            if (connected==null || !connected.contains(c)) {
                // there are isolated parts
                // not okey
                return false;
            }
        }
        //okey
        return true;
    }

    /**
     * Returns a list of all components reachable from the given coordinates.
     * NOTE: coordinates should be given WITHOUT the offset.
     *
     * @param x The x-coordinate without offset
     * @param y The y-coordinate without offset
     * @return List of all connected components
     * @throws Exception If the starting cell is empty
     */
    public List<ShipComponent> getAllConnectedComponents(int x, int y) throws Exception {
        ShipComponent start = getComponent(x + xCellsOfSet, y + yCellsOfSet);
        int tempx;
        int tempy;
        if (start == null) {
            tempx = x+xCellsOfSet;
            tempy = y+yCellsOfSet;
            throw new Exception("The cell (" + tempx + "," + tempy + ") is empty!");
        }
        // Use a Set to avoid cycles and repeated visits
        Set<ShipComponent> visited = new HashSet<>();
        List<ShipComponent> result = new ArrayList<>();
        dfs(start, visited, result);
        return result;
    }

    /**
     * Performs a depth-first search traversal to find all connected components.
     *
     * @param comp The component to start from
     * @param visited Set of already visited components
     * @param result List to store the resulting connected components
     * @throws Exception If an error occurs during component coordinate retrieval
     */
    private void dfs(ShipComponent comp, Set<ShipComponent> visited, List<ShipComponent> result) throws Exception {
        if (comp == null || visited.contains(comp)) {
            return;
        }
        visited.add(comp);
        result.add(comp);
        // Get the coordinates of the component from the user's perspective (with offset)
        int[] coords = getComponentCoordinates(comp);
        // Get the components connected to this component
        List<ShipComponent> neighbours = getConnectedComponents(coords[0], coords[1]);
        for (ShipComponent neighbour : neighbours) {
            dfs(neighbour, visited, result);
        }
    }

    /**
     * Given the coordinates of a component, removes all other components that are not linked to it.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception If an error occurs during component retrieval or removal
     */
    public void chooseIsolatedPart(int x, int y) throws Exception {
        List<ShipComponent> connectedComponents = new ArrayList<ShipComponent>();
        try {
            connectedComponents = getAllConnectedComponents(x - xCellsOfSet, y - yCellsOfSet);
        } catch (Exception e) {
            throw new Exception(e);
        }
        // remove all the other components that are not linked
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (!connectedComponents.contains(grid[i][j]) && grid[i][j] != null) {
                    addComponentToSlushPile(grid[i][j]);
                    grid[i][j] = null;
                }
            }
        }
    }

    /**
     * Shows suggestions for fixing rule violations.
     * Note: This is a temporary implementation with console output.
     * The view implementation is to be defined.
     *
     * @param errors Map of rule violations with rule numbers as keys and lists of coordinates as values
     */
    public void showSuggestions(Map<Integer, List<int[]>> errors) {
        // TO BE DEFINED HOW THE VIEW WILL DISPLAY THIS. FOR NOW USING PRINTF
        for (Map.Entry<Integer, List<int[]>> entry : errors.entrySet()) {
            Integer key = entry.getKey();
            List<int[]> value = entry.getValue();
            System.out.println("Violation of Rule: " + key);

            for (int[] coordinates : value) {
                System.out.println("Component at coordinates: " + coordinates[0] + " " + coordinates[1]);
            }
        }
    }

    /**
     * Sets whether the ship has construction errors.
     *
     * @param noConstructionErrors True if the ship has no construction errors, false otherwise
     */
    public void setNoConstructionErrors(Boolean noConstructionErrors) {
        this.noConstructionErrors = noConstructionErrors;
    }

    /**
     * Gets whether the ship has construction errors.
     *
     * @return True if the ship has no construction errors, false otherwise
     */
    public Boolean getNoConstructionErrors() {
        return noConstructionErrors;
    }

    /**
     * Gets whether the ship assembly has been terminated.
     *
     * @return True if assembly is terminated, false otherwise
     */
    public Boolean getAssemblingTerminated() {
        return assemblingTerminated;
    }

    /**
     * Sets whether the ship assembly has been terminated.
     *
     * @param assemblingTerminated True if assembly is terminated, false otherwise
     */
    public void setAssemblingTerminated(Boolean assemblingTerminated) {
        this.assemblingTerminated = assemblingTerminated;
    }

    /**
     * Gets a map of all resources stored in hold components on the ship.
     *
     * @return Map of resource types and their total quantities
     */
    public Map<ResourceType, Integer> getTotalResourcesMap() {
        Map<ResourceType, Integer> resourcesMap = new HashMap<>();
        Map<ResourceType, Integer> temMap;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (grid[i][j] != null &&  grid[i][j].getType() == ShipComponentType.HOLD)  {
                    temMap = grid[i][j].getResourceMap();
                    if (temMap != null && !temMap.isEmpty()) {
                        for (ResourceType resourceType : temMap.keySet()) {
                            if (resourcesMap!=null && !resourcesMap.isEmpty() && resourcesMap.containsKey(resourceType)) {
                                resourcesMap.put(resourceType, resourcesMap.get(resourceType) + temMap.get(resourceType));
                            } else {
                                resourcesMap.put(resourceType, temMap.get(resourceType));
                            }
                        }
                    }
                }
            }
        }
        return resourcesMap;
    }

    /**
     * Gets the image path for the ship board.
     *
     * @return The image path
     */
    public String getImagePath() {
        return imagePath;
    }
}
