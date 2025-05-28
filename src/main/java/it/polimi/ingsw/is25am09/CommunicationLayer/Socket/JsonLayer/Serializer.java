package it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Client.ClientSerializerInterface;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.Server.ServerSerializerInterface;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 FUNZIONAMENTO:

     - LATO CLIENT:
         1. Prima si crea il messaggio usando uno dei metodi create:
            GameMessage message = serializer.createPickComponentMessage(player, 2, 3);

         2. Poi si serializza per ottenere il JSON da inviare:
            String jsonString = serializer.serializeMessage(message);

         3. Ora si può inviare jsonString attraverso la rete

     - LATO SERVER:
         1. Ricevi il JSON dalla rete (jsonReceived)

         2. Si deserializza per ottenere l'oggetto GameMessage
            GameMessage receivedMessage = serializer.deserializeMessage(jsonReceived);

         3. Ora si può lavorare con l'oggetto Java

         4. Se si deve inviare una risposta, si crea un nuovo messaggio di risposta (o di errore o di update)
            GameMessage responseMessage = serializer.createResponseMessage(receivedMessage.getMessageId(), true, "Success", null);
 */

public class Serializer implements ServerSerializerInterface, ClientSerializerInterface {
    private final ObjectMapper objectMapper;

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

    public GameMessage createAddPlayerMessage(String playerName, String gameId) {
        Map<String, Object> params = new HashMap<>();
        params.put("gameId", gameId);
        System.out.println("Creating addPlayer message for player: " + playerName + " in game: " + gameId);
        return createActionMessage("addPlayer", playerName, params);
    }

    public GameMessage createStartGameMessage(String playerName) {
        GameMessage message = new GameMessage();
        message.setAction("startGame");
        message.setPlayerName(playerName);
        message.setMessageId(generateMessageId());
        return message;
    }

    // Metodi per creare messaggi specifici per le azioni del gioco

    public GameMessage createQuitGameMessage(String player) {
        return createActionMessage("quitGame", player, new HashMap<>());
    }

    public GameMessage createLeaveGameMessage(String player) {
        return createActionMessage("leaveGame", player, new HashMap<>());
    }

    public GameMessage createSetBookedComponentMessage(String player) {
        return createActionMessage("setBookedComponent", player, new HashMap<>());
    }

    public GameMessage createPickComponentMessage(String player) {
        return createActionMessage("pickComponent", player, new HashMap<>());
    }

    public GameMessage createPickComponentMessage(String player, int gridX, int gridY) {
        Map<String, Object> params = new HashMap<>();
        params.put("gridX", gridX);
        params.put("gridY", gridY);
        return createActionMessage("pickComponent", player, params);
    }

    public GameMessage createPickComponentFromShipBoardMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("pickComponentFromShipBoard", player, params);
    }

    public GameMessage createPickComponentFromBookedComponentsMessage(String player, int index) {
        Map<String, Object> params = new HashMap<>();
        params.put("index", index);
        return createActionMessage("pickComponentFromBookedComponents", player, params);
    }

    public GameMessage createPickFlippedComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("pickFlippedComponent", player, params);
    }

    public GameMessage createPlaceComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("placeComponent", player, params);
    }

    public GameMessage createThrowComponentMessage(String player) {
        return createActionMessage("throwComponent", player, new HashMap<>());
    }

    public GameMessage createThrowComponentMessage(String player, int gridX, int gridY) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", gridX);
        params.put("y", gridY);
        return createActionMessage("throwComponentInCoordinates", player, params);
    }

    public GameMessage createRotateHandlingComponentMessage(String player, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("clockwise", clockwise);
        return createActionMessage("rotateHandlingComponent", player, params);
    }

    public GameMessage createRotateHandlingComponentNTimesMessage(String player, int nTimes, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("nTimes", nTimes);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateHandlingComponentNTimes", player, params);
    }

    public GameMessage createRotateShipBoardComponentMessage(String player, int x, int y, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateShipBoardComponent", player, params);
    }

    public GameMessage createRotateShipBoardComponentNTimesComponentMessage(String player, int x, int y, int nTimes, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("nTimes", nTimes);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateShipBoardComponentNTimes", player, params);
    }

    public GameMessage createCheckCardPileMessage(String player, int index) {
        Map<String, Object> params = new HashMap<>();
        params.put("index", index);
        return createActionMessage("checkCardPile", player, params);
    }

    public GameMessage createMoveHourglassMessage(String player) {
        return createActionMessage("moveHourGlass", player, new HashMap<>());
    }

    public GameMessage createFinishAssemblingMessage(String player, int position) {
        Map<String, Object> params = new HashMap<>();
        params.put("position", position);
        return createActionMessage("finishAssembling", player, params);
    }

    public GameMessage createFinishAssemblingMessage() {
        GameMessage message = new GameMessage();
        message.setAction("finishAssembling");
        message.setMessageId(generateMessageId());
        return message;
    }

    public GameMessage createStartCheckingMessage(String player) {
        return createActionMessage("startChecking", player, new HashMap<>());
    }

    public GameMessage createContinueGameMessage(String player) {
        return createActionMessage("continueGame", player, new HashMap<>());
    }

    public GameMessage createRemoveComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeComponent", player, params);
    }

    public GameMessage createEndCheckingMessage(String player) {
        return createActionMessage("endChecking", player, new HashMap<>());
    }

    public GameMessage createPlaceInhabitantMessage(String player, InhabitantsType inhabitantType, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("inhabitantType", inhabitantType.name());
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("placeInhabitant", player, params);
    }

    public GameMessage createFinishPlacingInhabitantsMessage(String player) {
        return createActionMessage("finishPlacingInhabitants", player, new HashMap<>());
    }

    public GameMessage createGetFirstCardMessage(String player) {
        return createActionMessage("getFirstCard", player, new HashMap<>());
    }

    public GameMessage createAcceptEnginePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("acceptEnginePower", player, params);
    }

    public GameMessage createDeclineEnginePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("declineEnginePower", player, params);
    }

    public GameMessage createSkipAssemblingMessage(String player) {
        return createActionMessage("skipAssembling", player, new HashMap<>());
    }

    public GameMessage createDeclineFirePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("declineFirePower", player, params);
    }

    public GameMessage createAcceptFirePowerMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("acceptFirePower", player, params);
    }

    public GameMessage createAcceptPaymentAndRewardMessage(String player) {
        return createActionMessage("acceptPaymentAndReward", player, new HashMap<>());
    }

    public GameMessage createRemoveAstroMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeAstro", player, params);
    }

    public GameMessage createDeclineMessage(String player) {
        return createActionMessage("decline", player, new HashMap<>());
    }

    public GameMessage createAcceptMessage(String player) {
        return createActionMessage("accept", player, new HashMap<>());
    }

    public GameMessage createStopEffectMessage(String player) {
        return createActionMessage("stopEffect", player, new HashMap<>());
    }

    public GameMessage createRemoveResourcesMessage(String player, int x, int y, ResourceType resourceType, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("resourceType", resourceType.name());
        params.put("quantity", quantity);
        return createActionMessage("removeResources", player, params);
    }

    public GameMessage createAddResourcesMessage(String player, int x, int y, ResourceType resourceType, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("resourceType", resourceType.name());
        params.put("quantity", quantity);
        return createActionMessage("addResources", player, params);
    }

    public GameMessage createChoosePlanetMessage(String player, int planetIndex) {
        Map<String, Object> params = new HashMap<>();
        params.put("planetIndex", planetIndex);
        return createActionMessage("choosePlanet", player, params);
    }

    public GameMessage createRemoveBatteryFromComponentMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeBatteryFromComponent", player, params);
    }

    public GameMessage createRemoveRareMessage(String player, int x, int y, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("quantity", quantity);
        return createActionMessage("removeRare", player, params);
    }

    public GameMessage createRollShotDiceMessage(String player) {
        Dice dice = new  Dice("dado", "dado", 6);
        Map<String, Object> params = new HashMap<>();
        params.put("dice", dice);
        return createActionMessage("rollShotDice", player, params);
    }

    public GameMessage createDeclineShieldMessage(String player) {
        return createActionMessage("declineShield", player, new HashMap<>());
    }

    public GameMessage createActivateShieldMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("activateShield", player, params);
    }

    public GameMessage createRollMeteorDiceMessage(String player) {
        Dice dice = new  Dice("dado", "dado", 6);
        Map<String, Object> params = new HashMap<>();
        params.put("dice", dice);
        return createActionMessage("rollMeteorDice", player, params);
    }

    public GameMessage createActivateDoubleCannonMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("activateDoubleCannon", player, params);
    }

    public GameMessage createDeclineDoubleCannonMessage(String player) {
        return createActionMessage("declineDoubleCannon", player, new HashMap<>());
    }

    public GameMessage createAcceptRewardMessage(String player) {
        return createActionMessage("acceptReward", player, new HashMap<>());
    }

    public GameMessage createDeclineRewardMessage(String player) {
        return createActionMessage("declineReward", player, new HashMap<>());
    }

    public GameMessage createRemoveAnInhabitantMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeAnInhabitant", player, params);
    }

    public GameMessage createApplyEffectMessage(String player) {
        return createActionMessage("applyEffect", player, new HashMap<>());
    }

    public GameMessage createRemoveBatteryMessage(String player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeBattery", player, params);
    }

    public GameMessage createChooseBestShipMessage(String player, String playerWithBestShip) {
        Map<String, Object> params = new HashMap<>();
        params.put("playerWithBestShip", playerWithBestShip);
        return createActionMessage("chooseBestShip", player, params);
    }

    public GameMessage createAcceptEnginePowerMessage(String player) {
        return createActionMessage("acceptEnginePower", player, new HashMap<>());
    }

    public GameMessage createDeclineEnginePowerMessage(String player) {
        return createActionMessage("declineEnginePower", player, new HashMap<>());
    }

    public GameMessage createDeclineFirePowerMessage(String player) {
        return createActionMessage("declineFirePower", player, new HashMap<>());
    }

    public GameMessage createAcceptFirePowerMessage(String player) {
        return createActionMessage("acceptFirePower", player, new HashMap<>());
    }

    public GameMessage createListGamesMessage() {
        return new GameMessage("listGames", null);
    }

    public GameMessage createCreateGameMessage(String gameId) {
        return new GameMessage("createGame", gameId);
    }

    public GameMessage createJoinGameMessage(String gameId) {
        return new GameMessage("joinGame", gameId);
    }


    // PER OBSERVER
    // il resto del procedimento è analogo: creo prima il comando e poi lo serializzo, appena arriva al client
    // lo deserializzo e aggiorno i valori

    public String serializeStateUpdateMessage(StateUpdateMessage message) throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }

    public StateUpdateMessage deserializeStateUpdateMessage(String json) throws IOException {
        return objectMapper.readValue(json, StateUpdateMessage.class);
    }

    public String serializeGameUpdateMessage(GameUpdateMessage message) throws JsonProcessingException {
        return objectMapper.writeValueAsString(message);
    }

    public GameUpdateMessage deserializeGameUpdateMessage(String json) throws IOException {
        return objectMapper.readValue(json, GameUpdateMessage.class);
    }
}