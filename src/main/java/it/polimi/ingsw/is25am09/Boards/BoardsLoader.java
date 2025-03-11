package it.polimi.ingsw.is25am09.Boards;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;

public class BoardsLoader {

    public static ShipBoard loadShipBoard(String filePath, Player player) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(filePath));

        JsonNode boardsNode = root.get("boards");
        if (boardsNode == null) {
            throw new IllegalArgumentException("Il file JSON non contiene la sezione 'boards'");
        }

        JsonNode boardData = boardsNode.isArray() ? boardsNode.get(0) : boardsNode;
        JsonNode shipBoardArray = boardData.get("ShipBoard");
        if (shipBoardArray == null || !shipBoardArray.isArray() || shipBoardArray.size() == 0) {
            throw new IllegalArgumentException("Il file JSON non contiene la sezione 'ShipBoard'");
        }

        JsonNode shipBoardNode = shipBoardArray.get(0);
        String name = shipBoardNode.get("name").asText();
        int level = Integer.parseInt(shipBoardNode.get("level").asText());

        JsonNode dimensions = shipBoardNode.get("dimensions");
        int width = dimensions.get("width").asInt();
        int height = dimensions.get("height").asInt();

        JsonNode cellsOffSet = shipBoardNode.get("cellsOffSet");
        int xOffset = cellsOffSet.get("x").asInt();
        int yOffset = cellsOffSet.get("y").asInt();

        ShipComponent[][] grid = new ShipComponent[height][width];
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                grid[row][col] = null;
            }
        }

        Boolean[][] usableGrid = new Boolean[height][width];
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                usableGrid[row][col] = true;
            }
        }

        JsonNode notUsableGridCoordinates = shipBoardNode.get("notUsableGridCoordinates");
        JsonNode xCoordinates = notUsableGridCoordinates.get("x");
        JsonNode yCoordinates = notUsableGridCoordinates.get("y");

        if (xCoordinates.size() != yCoordinates.size()) {
            throw new IllegalArgumentException("Le dimensioni degli array x e y non coincidono.");
        }

        for (int i = 0; i < xCoordinates.size(); i++) {
            int globalX = xCoordinates.get(i).asInt();
            int globalY = yCoordinates.get(i).asInt();

            // Calcola le coordinate locali nella matrice sottraendo l'offset
            int localX = globalX - xOffset;
            int localY = globalY - yOffset;

            // Se le coordinate locali sono all'interno della griglia, marca la cella come non utilizzabile
            if (localX >= 0 && localX < width && localY >= 0 && localY < height) {
                usableGrid[localY][localX] = false;
            }
        }

        return new ShipBoard(player, width, height, xOffset, yOffset, grid, usableGrid);
    }

    public static FlightBoard loadFlightBoard(String filePath, Game game) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(filePath));


        JsonNode boardsNode = root.get("boards");
        if (boardsNode == null) {
            throw new IllegalArgumentException("Il file JSON non contiene la sezione 'boards'");
        }

        JsonNode boardData = boardsNode.isArray() ? boardsNode.get(0) : boardsNode;
        JsonNode flightBoardArray = boardData.get("FlighBoard");
        if (flightBoardArray == null || !flightBoardArray.isArray() || flightBoardArray.size() == 0) {
            throw new IllegalArgumentException("Il file JSON non contiene la sezione 'FlighBoard'");
        }

        JsonNode flightBoardNode = flightBoardArray.get(0);
        String name = flightBoardNode.get("name").asText();
        int level = Integer.parseInt(flightBoardNode.get("level").asText());
        int numHourGlassPositions = flightBoardNode.get("numHourGlassPositions").asInt();

        List<Integer> startingPositions = new ArrayList<>();
        for (JsonNode posNode : flightBoardNode.get("startingPositions")) {
            startingPositions.add(posNode.asInt());
        }

        int positionsPerLap = flightBoardNode.get("positionsPerLap").asInt();

        return new FlightBoard(positionsPerLap, numHourGlassPositions, startingPositions, game);
    }
}
