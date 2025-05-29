package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client.ClientSerializerInterface;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server.ServerSerializerInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * The type Serializer.
 */
public class Serializer implements ServerSerializerInterface, ClientSerializerInterface {
    private final ObjectMapper objectMapper;

    /**
     * Instantiates a new Serializer.
     */
    public Serializer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public String serializeMessage(GameMessage message) throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }

    public GameMessage deserializeMessage(String json) throws IOException {
        return objectMapper.readValue(json, GameMessage.class);
    }

    /**
     * Create action message game message.
     *
     * @param action     the action
     * @param playerName the player name
     * @param parameters the parameters
     * @return the game message
     */
    public GameMessage createActionMessage(String action, String playerName, Map<String, Object> parameters) {
        GameMessage message = new GameMessage();
        message.setAction(action);
        message.setPlayerName(playerName);
        message.setParameters(parameters);
        message.setMessageId(generateMessageId());
        return message;
    }

    private String generateMessageId() {
        return java.util.UUID.randomUUID().toString();
    }

    /**
     * Create add player message game message.
     *
     * @param playerName the player name
     * @param gameId     the game id
     * @return the game message
     */
    public GameMessage createAddPlayerMessage(String playerName, String gameId) {
        Map<String, Object> params = new HashMap<>();
        params.put("gameId", gameId);
        System.out.println("Creating addPlayer message for player: " + playerName + " in game: " + gameId);
        return createActionMessage("addPlayer", playerName, params);
    }

    /**
     * Create start game message game message.
     *
     * @param playerName the player name
     * @return the game message
     */
    public GameMessage createStartGameMessage(String playerName) {
        GameMessage message = new GameMessage();
        message.setAction("startGame");
        message.setPlayerName(playerName);
        message.setMessageId(generateMessageId());
        return message;
    }

    // Metodi per creare messaggi specifici per le azioni del gioco

    /**
     * Create quit game message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createQuitGameMessage(String player) {
        return createActionMessage("quitGame", player, new HashMap<>());
    }

    /**
     * Create leave game message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createLeaveGameMessage(String player) {
        return createActionMessage("leaveGame", player, new HashMap<>());
    }

    /**
     * Create set booked component message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createSetBookedComponentMessage(String player) {
        return createActionMessage("setBookedComponent", player, new HashMap<>());
    }

    /**
     * Create pick component message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createPickComponentMessage(String player) {
        return createActionMessage("pickComponent", player, new HashMap<>());
    }

    /**
     * Create pick component message game message.
     *
     * @param player the player
     * @param gridX  the grid x
     * @param gridY  the grid y
     * @return the game message
     */
    public GameMessage createPickComponentMessage(String player, int gridX, int gridY) {
        Map<String, Object> params = new HashMap<>();
        params.put("gridX", gridX);
        params.put("gridY", gridY);
        return createActionMessage("pickComponent", player, params);
    }

    /**
     * Create pick component from ship board message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createPickComponentFromShipBoardMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("pickComponentFromShipBoard", player, params);
    }

    /**
     * Create pick component from booked components message game message.
     *
     * @param player the player
     * @param index  the index
     * @return the game message
     */
    public GameMessage createPickComponentFromBookedComponentsMessage(String player, int index) {
        Map<String, Object> params = new HashMap<>();
        params.put("index", index);
        return createActionMessage("pickComponentFromBookedComponents", player, params);
    }

    /**
     * Create pick flipped component message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createPickFlippedComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("pickFlippedComponent", player, params);
    }

    /**
     * Create place component message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createPlaceComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("placeComponent", player, params);
    }

    /**
     * Create throw component message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createThrowComponentMessage(String player) {
        return createActionMessage("throwComponent", player, new HashMap<>());
    }

    /**
     * Create throw component message game message.
     *
     * @param player the player
     * @param gridX  the grid x
     * @param gridY  the grid y
     * @return the game message
     */
    public GameMessage createThrowComponentMessage(String player, int gridX, int gridY) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", gridX);
        params.put("y", gridY);
        return createActionMessage("throwComponentInCoordinates", player, params);
    }

    /**
     * Create rotate handling component message game message.
     *
     * @param player    the player
     * @param clockwise the clockwise
     * @return the game message
     */
    public GameMessage createRotateHandlingComponentMessage(String player, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("clockwise", clockwise);
        return createActionMessage("rotateHandlingComponent", player, params);
    }

    /**
     * Create rotate handling component n times message game message.
     *
     * @param player    the player
     * @param nTimes    the n times
     * @param clockwise the clockwise
     * @return the game message
     */
    public GameMessage createRotateHandlingComponentNTimesMessage(String player, int nTimes, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("nTimes", nTimes);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateHandlingComponentNTimes", player, params);
    }

    /**
     * Create rotate ship board component message game message.
     *
     * @param player    the player
     * @param x         the x
     * @param y         the y
     * @param clockwise the clockwise
     * @return the game message
     */
    public GameMessage createRotateShipBoardComponentMessage(String player, int x, int y, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateShipBoardComponent", player, params);
    }

    /**
     * Create rotate ship board component n times component message game message.
     *
     * @param player    the player
     * @param x         the x
     * @param y         the y
     * @param nTimes    the n times
     * @param clockwise the clockwise
     * @return the game message
     */
    public GameMessage createRotateShipBoardComponentNTimesComponentMessage(String player, int x, int y, int nTimes, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("nTimes", nTimes);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateShipBoardComponentNTimes", player, params);
    }

    /**
     * Create check card pile message game message.
     *
     * @param player the player
     * @param index  the index
     * @return the game message
     */
    public GameMessage createCheckCardPileMessage(String player, int index) {
        Map<String, Object> params = new HashMap<>();
        params.put("index", index);
        return createActionMessage("checkCardPile", player, params);
    }

    /**
     * Create move hourglass message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createMoveHourglassMessage(String player) {
        return createActionMessage("moveHourGlass", player, new HashMap<>());
    }

    /**
     * Create finish assembling message game message.
     *
     * @param player   the player
     * @param position the position
     * @return the game message
     */
    public GameMessage createFinishAssemblingMessage(String player, int position) {
        Map<String, Object> params = new HashMap<>();
        params.put("position", position);
        return createActionMessage("finishAssembling", player, params);
    }

    /**
     * Create finish assembling message game message.
     *
     * @return the game message
     */
    public GameMessage createFinishAssemblingMessage() {
        GameMessage message = new GameMessage();
        message.setAction("finishAssembling");
        message.setMessageId(generateMessageId());
        return message;
    }

    /**
     * Create start checking message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createStartCheckingMessage(String player) {
        return createActionMessage("startChecking", player, new HashMap<>());
    }

    /**
     * Create continue game message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createContinueGameMessage(String player) {
        return createActionMessage("continueGame", player, new HashMap<>());
    }

    /**
     * Create remove component message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createRemoveComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeComponent", player, params);
    }

    /**
     * Create end checking message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createEndCheckingMessage(String player) {
        return createActionMessage("endChecking", player, new HashMap<>());
    }

    /**
     * Create place inhabitant message game message.
     *
     * @param player         the player
     * @param inhabitantType the inhabitant type
     * @param x              the x
     * @param y              the y
     * @return the game message
     */
    public GameMessage createPlaceInhabitantMessage(String player, InhabitantsType inhabitantType, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("inhabitantType", inhabitantType.name());
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("placeInhabitant", player, params);
    }

    /**
     * Create finish placing inhabitants message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createFinishPlacingInhabitantsMessage(String player) {
        return createActionMessage("finishPlacingInhabitants", player, new HashMap<>());
    }

    /**
     * Create get first card message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createGetFirstCardMessage(String player) {
        return createActionMessage("getFirstCard", player, new HashMap<>());
    }

    /**
     * Create accept engine power message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createAcceptEnginePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("acceptEnginePower", player, params);
    }

    /**
     * Create decline engine power message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createDeclineEnginePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("declineEnginePower", player, params);
    }

    /**
     * Create skip assembling message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createSkipAssemblingMessage(String player) {
        return createActionMessage("skipAssembling", player, new HashMap<>());
    }

    /**
     * Create decline fire power message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createDeclineFirePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("declineFirePower", player, params);
    }

    /**
     * Create accept fire power message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createAcceptFirePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("acceptFirePower", player, params);
    }

    /**
     * Create accept payment and reward message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createAcceptPaymentAndRewardMessage(String player) {
        return createActionMessage("acceptPaymentAndReward", player, new HashMap<>());
    }

    /**
     * Create remove astro message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createRemoveAstroMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeAstro", player, params);
    }

    /**
     * Create decline message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createDeclineMessage(String player) {
        return createActionMessage("decline", player, new HashMap<>());
    }

    /**
     * Create accept message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createAcceptMessage(String player) {
        return createActionMessage("accept", player, new HashMap<>());
    }

    /**
     * Create stop effect message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createStopEffectMessage(String player) {
        return createActionMessage("stopEffect", player, new HashMap<>());
    }

    /**
     * Create remove resources message game message.
     *
     * @param player       the player
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @return the game message
     */
    public GameMessage createRemoveResourcesMessage(String player, int x, int y, ResourceType resourceType, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("resourceType", resourceType.name());
        params.put("quantity", quantity);
        return createActionMessage("removeResources", player, params);
    }

    /**
     * Create add resources message game message.
     *
     * @param player       the player
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @return the game message
     */
    public GameMessage createAddResourcesMessage(String player, int x, int y, ResourceType resourceType, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("resourceType", resourceType.name());
        params.put("quantity", quantity);
        return createActionMessage("addResources", player, params);
    }

    /**
     * Create choose planet message game message.
     *
     * @param player      the player
     * @param planetIndex the planet index
     * @return the game message
     */
    public GameMessage createChoosePlanetMessage(String player, int planetIndex) {
        Map<String, Object> params = new HashMap<>();
        params.put("planetIndex", planetIndex);
        return createActionMessage("choosePlanet", player, params);
    }

    /**
     * Create remove battery from component message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createRemoveBatteryFromComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeBatteryFromComponent", player, params);
    }

    /**
     * Create remove rare message game message.
     *
     * @param player   the player
     * @param x        the x
     * @param y        the y
     * @param quantity the quantity
     * @return the game message
     */
    public GameMessage createRemoveRareMessage(String player, int x, int y, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("quantity", quantity);
        return createActionMessage("removeRare", player, params);
    }

    /**
     * Create roll shot dice message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createRollShotDiceMessage(String player) {
        Dice dice = new  Dice("dado", "dado", 6);
        Map<String, Object> params = new HashMap<>();
        params.put("dice", dice);
        return createActionMessage("rollShotDice", player, params);
    }

    /**
     * Create decline shield message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createDeclineShieldMessage(String player) {
        return createActionMessage("declineShield", player, new HashMap<>());
    }

    /**
     * Create activate shield message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createActivateShieldMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("activateShield", player, params);
    }

    /**
     * Create roll meteor dice message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createRollMeteorDiceMessage(String player) {
        Dice dice = new  Dice("dado", "dado", 6);
        Map<String, Object> params = new HashMap<>();
        params.put("dice", dice);
        return createActionMessage("rollMeteorDice", player, params);
    }

    /**
     * Create activate double cannon message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createActivateDoubleCannonMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("activateDoubleCannon", player, params);
    }

    /**
     * Create decline double cannon message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createDeclineDoubleCannonMessage(String player) {
        return createActionMessage("declineDoubleCannon", player, new HashMap<>());
    }

    /**
     * Create accept reward message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createAcceptRewardMessage(String player) {
        return createActionMessage("acceptReward", player, new HashMap<>());
    }

    /**
     * Create decline reward message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createDeclineRewardMessage(String player) {
        return createActionMessage("declineReward", player, new HashMap<>());
    }

    /**
     * Create remove an inhabitant message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createRemoveAnInhabitantMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeAnInhabitant", player, params);
    }

    /**
     * Create apply effect message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createApplyEffectMessage(String player) {
        return createActionMessage("applyEffect", player, new HashMap<>());
    }

    /**
     * Create remove battery message game message.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @return the game message
     */
    public GameMessage createRemoveBatteryMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeBattery", player, params);
    }

    /**
     * Create choose best ship message game message.
     *
     * @param player             the player
     * @param playerWithBestShip the player with best ship
     * @return the game message
     */
    public GameMessage createChooseBestShipMessage(String player, String playerWithBestShip) {
        Map<String, Object> params = new HashMap<>();
        params.put("playerWithBestShip", playerWithBestShip);
        return createActionMessage("chooseBestShip", player, params);
    }

    /**
     * Create accept engine power message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createAcceptEnginePowerMessage(String player) {
        return createActionMessage("acceptEnginePower", player, new HashMap<>());
    }

    /**
     * Create decline engine power message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createDeclineEnginePowerMessage(String player) {
        return createActionMessage("declineEnginePower", player, new HashMap<>());
    }

    /**
     * Create decline fire power message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createDeclineFirePowerMessage(String player) {
        return createActionMessage("declineFirePower", player, new HashMap<>());
    }

    /**
     * Create accept fire power message game message.
     *
     * @param player the player
     * @return the game message
     */
    public GameMessage createAcceptFirePowerMessage(String player) {
        return createActionMessage("acceptFirePower", player, new HashMap<>());
    }

    /**
     * Create list games message game message.
     *
     * @return the game message
     */
    public GameMessage createListGamesMessage() {
        return new GameMessage("listGames", null);
    }

    /**
     * Create create game message game message.
     *
     * @param gameId the game id
     * @return the game message
     */
    public GameMessage createCreateGameMessage(String gameId) {
        return new GameMessage("createGame", gameId);
    }

    /**
     * Create join game message game message.
     *
     * @param gameId the game id
     * @return the game message
     */
    public GameMessage createJoinGameMessage(String gameId) {
        return new GameMessage("joinGame", gameId);
    }


    // PER OBSERVER
    // il resto del procedimento è analogo: creo prima il comando e poi lo serializzo, appena arriva al client
    // lo deserializzo e aggiorno i valori

    /**
     * Serialize state update message string.
     *
     * @param message the message
     * @return the string
     * @throws JsonProcessingException the json processing exception
     */
    public String serializeStateUpdateMessage(StateUpdateMessage message) throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }

    /**
     * Deserialize state update message state update message.
     *
     * @param json the json
     * @return the state update message
     * @throws IOException the io exception
     */
    public StateUpdateMessage deserializeStateUpdateMessage(String json) throws IOException {
        return objectMapper.readValue(json, StateUpdateMessage.class);
    }

    /**
     * Serialize game update message string.
     *
     * @param message the message
     * @return the string
     * @throws JsonProcessingException the json processing exception
     */
    public String serializeGameUpdateMessage(GameUpdateMessage message) throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }

    /**
     * Deserialize game update message game update message.
     *
     * @param json the json
     * @return the game update message
     * @throws IOException the io exception
     */
    public GameUpdateMessage deserializeGameUpdateMessage(String json) throws IOException {
        return objectMapper.readValue(json, GameUpdateMessage.class);
    }
}