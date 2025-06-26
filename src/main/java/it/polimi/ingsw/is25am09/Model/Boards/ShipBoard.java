package it.polimi.ingsw.is25am09.Model.Boards;

import com.fasterxml.jackson.annotation.JsonBackReference;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;

import java.util.*;

/**
 * The type Ship board.
 */
public class ShipBoard implements java.io.Serializable {
    @JsonBackReference("player-shipboard")
    private Player owner;
    private ShipComponent[][] grid; // 7x5
    private final Boolean[][] usableGrid; // 7x5
    private final List<ShipComponent> slushPile;
    private final List<ShipComponent> bookedComponents;
    private Boolean assemblingTerminated;
    private Boolean noConstructionErrors;
    private String imagePath;

    private final int xCellsOfSet;
    private final int yCellsOfSet;
    private final int height;
    private final int width;

    /**
     * Instantiates a new Ship board.
     *
     * @param width       the width
     * @param height      the height
     * @param xCellsOfSet the x cells of set
     * @param yCellsOfSet the y cells of set
     * @param grid        the grid
     * @param usableGrid  the usable grid
     * @param path        the path
     */
    public ShipBoard(int width, int height, int xCellsOfSet, int yCellsOfSet, ShipComponent[][] grid, Boolean[][] usableGrid, String path) {
        this.owner = null;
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
     * Instantiates a new Ship board.
     *
     * @param owner       the owner
     * @param width       the width
     * @param height      the height
     * @param xCellsOfSet the x cells of set
     * @param yCellsOfSet the y cells of set
     * @param grid        the grid
     * @param usableGrid  the usable grid
     * @param path        the path
     */
    public ShipBoard(Player owner, int width, int height, int xCellsOfSet, int yCellsOfSet, ShipComponent[][] grid, Boolean[][] usableGrid, String path) {
        this.owner = owner;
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
     * Gets height.
     *
     * @return the height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Gets width.
     *
     * @return the width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets x cells of set.
     *
     * @return the x cells of set
     */
    public int getXCellsOfSet() {
        return xCellsOfSet;
    }

    /**
     * Gets y cells of set.
     *
     * @return the y cells of set
     */
    public int getYCellsOfSet() {
        return yCellsOfSet;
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
     * Gets player.
     *
     * @return the player
     */
    public Player getPlayer() {
        return owner;
    }

    /**
     * Add component to slush pile.
     *
     * @param component the component
     * @throws Exception the exception
     */
    public void addComponentToSlushPile(ShipComponent component) throws Exception {
        if (component == null){
            throw new Exception("Empty cell cannot be added to the slush pile");
        }
        this.slushPile.add(component);
    }

    /**
     * Gets number of slush components.
     *
     * @return the number of slush components
     */
    public int getNumberOfSlushComponents() {
        return this.slushPile.size();
    }

    /**
     * Gets total inhabitants.
     *
     * @return the total inhabitants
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
     * Get num total inhabitants int.
     *
     * @return the int
     */
    public int getNumTotalInhabitants(){
        Map<InhabitantsType, Integer> inhabitantsMap = getTotalInhabitants();
        return inhabitantsMap.get(InhabitantsType.NORMAL) + inhabitantsMap.get(InhabitantsType.PURPLE_ALIEN) + inhabitantsMap.get(InhabitantsType.BROWN_ALIEN);
    }

    /**
     * Remove battery.
     */
    public void removeBattery() {

    }

    /**
     * Gets total battery.
     *
     * @return the total battery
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
     * Gets owner.
     *
     * @return the owner
     */
    public Player getOwner() {
        return this.owner;
    }

    private void checkAlien(int x, int y) throws Exception {
        // check if the component is a vital support
        ShipComponent component = this.getComponent(x +xCellsOfSet , y+yCellsOfSet);
        if (component.getType() == ShipComponentType.VITAL_SUPPORT){
            List<ShipComponent> cabins = null;
            try {
                cabins = getConnectedComponents(x+xCellsOfSet, y+yCellsOfSet);
            } catch (Exception e) {
                throw new Exception(e);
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
     * Remove component.
     *
     * @param x the x
     * @param y the y
     * @throws Exception the exception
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

    private void removeIsolated() throws Exception
    {
        ShipComponent centralCabin = null;
        List<ShipComponent> cabins = getAllComponents(ShipComponentType.CABIN);
        for (ShipComponent c : cabins) {
            if (c!=null && c.getColor() != null) {
                centralCabin = c;
                break;
            }
        }

        if (centralCabin != null) {
            // Se c'è una cabina centrale, mantieni la parte che la contiene
            int coord[] = getComponentCoordinates(centralCabin);
            chooseIsolatedPart(coord[0], coord[1]);
        } else {
            // Se non c'è cabina centrale, mantieni la parte più grande (rimuovi quelle più piccole)
            keepLargestIsolatedPart();
        }
    }

    /**
     * Trova tutte le parti isolate della nave e mantiene solo quella con il punteggio più alto,
     * rimuovendo tutte le altre parti. Il punteggio è calcolato come:
     * abitanti + merci + batterie + numero di componenti
     *
     * IMPORTANTE: Privilegia sempre le parti che contengono almeno un abitante.
     * Solo se nessuna parte ha abitanti, considera tutte le parti.
     */
    private void keepLargestIsolatedPart() throws Exception {
        // Trova tutte le parti isolate
        List<List<ShipComponent>> isolatedParts = findAllIsolatedParts();

        if (isolatedParts.size() <= 1) {
            // Non ci sono parti isolate, non fare nulla
            return;
        }

        // Separa le parti con abitanti da quelle senza
        List<List<ShipComponent>> partsWithInhabitants = new ArrayList<>();
        List<List<ShipComponent>> partsWithoutInhabitants = new ArrayList<>();

        for (List<ShipComponent> part : isolatedParts) {
            if (hasInhabitants(part)) {
                partsWithInhabitants.add(part);
            } else {
                partsWithoutInhabitants.add(part);
            }
        }

        List<ShipComponent> bestPart = null;

        // Se ci sono parti con abitanti, scegli tra quelle
        if (!partsWithInhabitants.isEmpty()) {
            int maxScore = -1;
            for (List<ShipComponent> part : partsWithInhabitants) {
                int score = calculatePartScore(part);
                if (score > maxScore) {
                    maxScore = score;
                    bestPart = part;
                }
            }
        } else {
            // Se nessuna parte ha abitanti, scegli quella con il punteggio più alto tra tutte
            int maxScore = -1;
            for (List<ShipComponent> part : partsWithoutInhabitants) {
                int score = calculatePartScore(part);
                if (score > maxScore) {
                    maxScore = score;
                    bestPart = part;
                }
            }
        }

        // Rimuovi tutte le parti tranne quella scelta
        if (bestPart != null) {
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    if (grid[i][j] != null && !bestPart.contains(grid[i][j])) {
                        addComponentToSlushPile(grid[i][j]);
                        grid[i][j] = null;
                    }
                }
            }
        }
    }

    /**
     * Verifica se una parte contiene almeno un abitante.
     *
     * @param part La lista di componenti della parte
     * @return true se la parte contiene almeno un abitante, false altrimenti
     */
    private boolean hasInhabitants(List<ShipComponent> part) {
        for (ShipComponent component : part) {
            if (component.getType() == ShipComponentType.CABIN) {
                if (component.getInhabitants() != null && !component.getInhabitants().isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Calcola il punteggio di una parte isolata.
     * Punteggio = abitanti + merci + batterie + numero di componenti
     *
     * @param part La lista di componenti della parte isolata
     * @return Il punteggio totale della parte
     */
    private int calculatePartScore(List<ShipComponent> part) {
        int score = 0;

        // Conta il numero di componenti (ognuno vale 1)
        score += part.size();

        // Conta gli abitanti (ognuno vale 1)
        for (ShipComponent component : part) {
            if (component.getType() == ShipComponentType.CABIN) {
                if (component.getInhabitants() != null) {
                    score += component.getInhabitants().size();
                }
            }
        }

        // Conta le batterie (ognuna vale 1)
        for (ShipComponent component : part) {
            if (component.getType() == ShipComponentType.ENERGY_HOLDER) {
                score += component.getNumOfBatteries();
            }
        }

        // Conta le merci/risorse (ognuna vale 1)
        for (ShipComponent component : part) {
            if (component.getType() == ShipComponentType.HOLD) {
                Map<ResourceType, Integer> resources = component.getResourceMap();
                if (resources != null && !resources.isEmpty()) {
                    for (Integer quantity : resources.values()) {
                        score += quantity;
                    }
                }
            }
        }

        return score;
    }

    /**
     * Trova tutte le parti isolate della nave.
     *
     * @return Una lista di liste, dove ogni lista interna contiene i componenti di una parte isolata
     */
    private List<List<ShipComponent>> findAllIsolatedParts() throws Exception {
        List<List<ShipComponent>> parts = new ArrayList<>();
        Set<ShipComponent> visited = new HashSet<>();

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (grid[i][j] != null && !visited.contains(grid[i][j])) {
                    List<ShipComponent> part = getAllConnectedComponents(j, i);
                    parts.add(part);
                    visited.addAll(part);
                }
            }
        }

        return parts;
    }

    /**
     * Remove component.
     *
     * @param component the component
     * @throws Exception the exception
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
     * Get component coordinates int [ ].
     *
     * @param component the component
     * @return the int [ ]
     * @throws Exception the exception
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
     * Gets connected components.
     *
     * @param x the x
     * @param y the y
     * @return the connected components
     * @throws Exception the exception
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
     * Is linked boolean.
     *
     * @param x the x
     * @param y the y
     * @return the boolean
     * @throws Exception the exception
     */
    public boolean isLinked(int x, int y) throws Exception {
        return getConnectedComponents(x, y).size() > 0;
    }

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
     * Is valid coordinates boolean.
     *
     * @param x the x
     * @param y the y
     * @return the boolean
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
     * Is usable coordinates boolean.
     *
     * @param x the x
     * @param y the y
     * @return the boolean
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
     * Get component ship component.
     *
     * @param x the x
     * @param y the y
     * @return the ship component
     */
    public ShipComponent getComponent(int x, int y){
        if (x >= width + xCellsOfSet || y >= height + yCellsOfSet || x < xCellsOfSet || y < yCellsOfSet) {
            return null;
        }
        return grid[y - yCellsOfSet][x - xCellsOfSet];
    }

    /**
     * Sets component.
     *
     * @param x         the x
     * @param y         the y
     * @param component the component
     * @throws Exception the exception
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
     * Get all coordinates list.
     *
     * @param componentType the component type
     * @return the list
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
     * Get all components list.
     *
     * @param componentType the component type
     * @return the list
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
     * Remove component at row.
     *
     * @param row  the row
     * @param side the side
     * @throws Exception the exception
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
                    removeIsolated();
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
                    removeIsolated();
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
     * Remove component at column.
     *
     * @param column the column
     * @param side   the side
     * @throws Exception the exception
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
                    removeIsolated();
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
                    removeIsolated();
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
     * Gets all components at row.
     *
     * @param row  the row
     * @param side the side
     * @return the all components at row
     * @throws Exception the exception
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
     * Gets all components at column.
     *
     * @param column the column
     * @param side   the side
     * @return the all components at column
     * @throws Exception the exception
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
     * Gets connected cabins.
     *
     * @return the connected cabins
     * @throws Exception the exception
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
     * Gets exposed connectors.
     *
     * @return the exposed connectors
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
     * Gets booked components.
     *
     * @return the booked components
     */
    public List<ShipComponent> getBookedComponents() {
        return bookedComponents;
    }

    /**
     * Sets booked components.
     *
     * @param component the component
     */
    public void setBookedComponents(ShipComponent component) {
        this.bookedComponents.add(component);
    }

    /**
     * Use booked component.
     *
     * @param component the component
     */
    public void useBookedComponent(ShipComponent component) {
        this.bookedComponents.remove(component);
    }

    /**
     * Check ship structure map.
     *
     * @return the map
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
                        int[] temp = new int[]{j + xCellsOfSet, i + yCellsOfSet};
                        if(errors.get(1)==null) {
                            tempList = new ArrayList<int[]>();
                        }else{
                            tempList = errors.get(1);
                        }
                        tempList.add(temp);
                        errors.put(1, tempList);

                    }
                    if (!checkConnectors[1]) {
                        int[] temp = new int[]{j + xCellsOfSet, i + yCellsOfSet};
                        if(errors.get(2)==null) {
                            tempList = new ArrayList<int[]>();
                        }else{
                            tempList = errors.get(2);
                        }
                        tempList.add(temp);
                        errors.put(2, tempList);

                    }
                    if (!checkConnectors[2]) {
                        int[] temp = new int[]{j + xCellsOfSet, i + yCellsOfSet};
                        if(errors.get(3)==null) {
                            tempList = new ArrayList<int[]>();
                        }else{
                            tempList = errors.get(3);
                        }
                        tempList.add(temp);
                        errors.put(3, tempList);

                    }

                    // check if it is an engine for RULE 4 and 5
                    if (grid[i][j].getType() == ShipComponentType.ENGINE) {
                        // check engine direction RULE 4
                        if (!checkEngineDirection(j, i)) {
                            int[] temp = new int[]{j + xCellsOfSet, i + yCellsOfSet};
                            if(errors.get(4)==null) {
                                tempList = new ArrayList<int[]>();
                            }else{
                                tempList = errors.get(4);
                            }
                            tempList.add(temp);
                            errors.put(4, tempList);
                        }

                        // check engine connection RULE 5
                        if (!checkEngineConnection(j, i)) {
                            int[] temp = new int[]{j + xCellsOfSet, i + yCellsOfSet};
                            if(errors.get(5)==null) {
                                tempList = new ArrayList<int[]>();
                            }else{
                                tempList = errors.get(5);
                            }
                            tempList.add(temp);
                            errors.put(5, tempList);
                        }
                    }

                    // check if it is a cannon for RULE 6
                    if (grid[i][j].getType() == ShipComponentType.CANNON) {
                        // check cannons RULE 6
                        if (!checkCannons(j, i)) {
                            int[] temp = new int[]{j + xCellsOfSet, i + yCellsOfSet};
                            if(errors.get(6)==null) {
                                tempList = new ArrayList<int[]>();
                            }else{
                                tempList = errors.get(6);
                            }
                            tempList.add(temp);
                            errors.put(6, tempList);
                        }
                    }
                }
            }
        }

        // check isolated parts RULE 7
        if (!checkIsolatedParts()) {
            // Set as cell [-height,-width] --> indicates the entire ship
            int[] temp = new int[]{-width, -height};
            if(errors.get(7)==null) {
                tempList = new ArrayList<int[]>();
            }else{
                tempList = errors.get(7);
            }
            tempList.add(temp);
            errors.put(7, tempList);

        }
        if (errors.isEmpty() || errors.size() == 0) {
            this.noConstructionErrors = true;
        }
        return errors;
    }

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

    private boolean checkEngineDirection(int x, int y) {
        // already checked if it is an engine
        if (grid[y][x].getPointing() != Side.SOUTH) {
            // RULE 4 violation return not okey
            return false;
        }
        return true;
    }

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
     * Gets all connected components.
     *
     * @param x the x
     * @param y the y
     * @return the all connected components
     * @throws Exception the exception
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
     * Choose isolated part.
     *
     * @param x the x
     * @param y the y
     * @throws Exception the exception
     */
    public void chooseIsolatedPart(int x, int y) throws Exception {
        List<ShipComponent> connectedComponents;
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

//    public void showSuggestions(Map<Integer, List<int[]>> errors) {
//        // TO BE DEFINED HOW THE VIEW WILL DISPLAY THIS. FOR NOW USING PRINTF
//        for (Map.Entry<Integer, List<int[]>> entry : errors.entrySet()) {
//            Integer key = entry.getKey();
//            List<int[]> value = entry.getValue();
//            System.out.println("Violation of Rule: " + key);
//
//            for (int[] coordinates : value) {
//                System.out.println("Component at coordinates: " + coordinates[0] + " " + coordinates[1]);
//            }
//        }
//    }
//
//    public void setNoConstructionErrors(Boolean noConstructionErrors) {
//        this.noConstructionErrors = noConstructionErrors;
//    }

    /**
     * Gets no construction errors.
     *
     * @return the no construction errors
     */
    public Boolean getNoConstructionErrors() {
        return noConstructionErrors;
    }

    /**
     * Gets assembling terminated.
     *
     * @return the assembling terminated
     */
    public Boolean getAssemblingTerminated() {
        return assemblingTerminated;
    }

    /**
     * Gets total resources map.
     *
     * @return the total resources map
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
}
