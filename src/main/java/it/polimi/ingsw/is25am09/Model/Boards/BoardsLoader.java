package it.polimi.ingsw.is25am09.Model.Boards;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The type Boards loader.
 */
public class BoardsLoader {

    /**
     * Load ship board ship board.
     *
     * @param filePath the file path
     * @param player   the player
     * @return the ship board
     * @throws IOException the io exception
     */
    public static ShipBoard loadShipBoard(String filePath, Player player) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(BoardsLoader.class.getResourceAsStream(filePath));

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
     * Load flight board flight board.
     *
     * @param filePath the file path
     * @param game     the game
     * @return the flight board
     * @throws IOException the io exception
     */
    public static FlightBoard loadFlightBoard(String filePath, Game game) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(BoardsLoader.class.getResourceAsStream(filePath));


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