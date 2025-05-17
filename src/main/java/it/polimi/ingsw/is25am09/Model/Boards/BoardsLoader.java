package it.polimi.ingsw.is25am09.Model.Boards;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

/**
 * Utility class for loading board configurations from JSON files.
 * Provides static methods to load ShipBoard and FlightBoard configurations.
 */
public class BoardsLoader {

    /**
     * Loads a ShipBoard configuration from a JSON file.
     *
     * @param filePath Path to the JSON configuration file
     * @param player The player who will own the ship board
     * @return A new ShipBoard instance configured according to the JSON file
     * @throws IOException If an I/O error occurs while reading the file
     * @throws IllegalArgumentException If the JSON file is missing required sections or has invalid format
     */
    public static ShipBoard loadShipBoard(String filePath, Player player) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(filePath));

        JsonNode boardsNode = root.get("boards");
        if (boardsNode == null) {
            throw new IllegalArgumentException("The JSON file does not contain a 'boards' section");
        }

        JsonNode boardData = boardsNode.isArray() ? boardsNode.get(0) : boardsNode;
        JsonNode shipBoardArray = boardData.get("ShipBoard");
        if (shipBoardArray == null || !shipBoardArray.isArray() || shipBoardArray.size() == 0) {
            throw new IllegalArgumentException("The JSON file does not contain a 'ShipBoard' section");
        }

        JsonNode shipBoardNode = shipBoardArray.get(0);
        String name = shipBoardNode.get("name").asText();
        int level = Integer.parseInt(shipBoardNode.get("level").asText());

        JsonNode dimensions = shipBoardNode.get("dimensions");
        String path = shipBoardNode.get("img").asText();
        int width = dimensions.get("width").asInt();
        int height = dimensions.get("height").asInt();

        JsonNode cellsOffSet = shipBoardNode.get("cellsOffSet");
        int xOffset = cellsOffSet.get("x").asInt();
        int yOffset = cellsOffSet.get("y").asInt();

        ShipComponent[][] grid = new ShipComponent[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                grid[i][j] = null;
            }
        }

        Boolean[][] usableGrid = new Boolean[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                usableGrid[i][j] = true;
            }
        }

        JsonNode notUsableGridCoordinates = shipBoardNode.get("notUsableGridCoordinates");
        JsonNode xCoordinates = notUsableGridCoordinates.get("x");
        JsonNode yCoordinates = notUsableGridCoordinates.get("y");

        if (xCoordinates.size() != yCoordinates.size()) {
            throw new IllegalArgumentException("The dimensions of the x and y arrays do not match.");
        }

        for (int i = 0; i < xCoordinates.size(); i++) {
            int globalX = xCoordinates.get(i).asInt();
            int globalY = yCoordinates.get(i).asInt();

            // Calculate local coordinates in the matrix by subtracting the offset
            int localX = globalX - xOffset;
            int localY = globalY - yOffset;

            // If the local coordinates are within the grid, mark the cell as not usable
            if (localX >= 0 && localX < width && localY >= 0 && localY < height) {
                usableGrid[localY][localX] = false;
            }
        }

        return new ShipBoard(player, width, height, xOffset, yOffset, grid, usableGrid, path);
    }

    /**
     * Loads a FlightBoard configuration from a JSON file.
     *
     * @param filePath Path to the JSON configuration file
     * @param game The game instance associated with the flight board
     * @return A new FlightBoard instance configured according to the JSON file
     * @throws IOException If an I/O error occurs while reading the file
     * @throws IllegalArgumentException If the JSON file is missing required sections or has invalid format
     */
    public static FlightBoard loadFlightBoard(String filePath, Game game) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(filePath));


        JsonNode boardsNode = root.get("boards");
        if (boardsNode == null) {
            throw new IllegalArgumentException("The JSON file does not contain a 'boards' section");
        }

        JsonNode boardData = boardsNode.isArray() ? boardsNode.get(0) : boardsNode;
        JsonNode flightBoardArray = boardData.get("FlighBoard");
        if (flightBoardArray == null || !flightBoardArray.isArray() || flightBoardArray.size() == 0) {
            throw new IllegalArgumentException("The JSON file does not contain a 'FlighBoard' section");
        }

        JsonNode flightBoardNode = flightBoardArray.get(0);
        String name = flightBoardNode.get("name").asText();
        int level = Integer.parseInt(flightBoardNode.get("level").asText());
        String path = flightBoardNode.get("img").asText();
        int numHourGlassPositions = flightBoardNode.get("numHourGlassPositions").asInt();

        List<Integer> startingPositions = new ArrayList<>();
        for (JsonNode posNode : flightBoardNode.get("startingPositions")) {
            startingPositions.add(posNode.asInt());
        }

        int positionsPerLap = flightBoardNode.get("positionsPerLap").asInt();

        return new FlightBoard(positionsPerLap, numHourGlassPositions, startingPositions, game, path);
    }
}