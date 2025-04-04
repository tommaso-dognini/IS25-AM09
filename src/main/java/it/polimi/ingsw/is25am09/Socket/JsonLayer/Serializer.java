package it.polimi.ingsw.is25am09.Socket.JsonLayer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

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

public class Serializer {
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

    public GameMessage createActionMessage(String action, Player player, Map<String, Object> parameters) {
        GameMessage message = new GameMessage();
        message.setMessageType(MessageType.ACTION);
        message.setAction(action);
        message.setPlayerName(player.getName());
        message.setParameters(parameters);
        message.setMessageId(generateMessageId());
        return message;
    }

    public GameMessage createResponseMessage(String originalMessageId, boolean success, String message, Object result) {
        GameMessage responseMessage = new GameMessage();
        responseMessage.setMessageType(MessageType.RESPONSE);
        responseMessage.setSuccess(success);
        responseMessage.setMessage(message);
        responseMessage.setResult(result);
        responseMessage.setOriginalMessageId(originalMessageId);
        responseMessage.setMessageId(generateMessageId());
        return responseMessage;
    }

    public GameMessage createErrorMessage(String originalMessageId, String errorCode, String message) {
        GameMessage errorMessage = new GameMessage();
        errorMessage.setMessageType(MessageType.ERROR);
        errorMessage.setSuccess(false);
        errorMessage.setErrorCode(errorCode);
        errorMessage.setMessage(message);
        errorMessage.setOriginalMessageId(originalMessageId);
        errorMessage.setMessageId(generateMessageId());
        return errorMessage;
    }

    // funziona come un observer, mando tutti gli update con un oggetto (da modellare in futuro)
    public GameMessage createUpdateMessage(Object gameState) {
        GameMessage updateMessage = new GameMessage();
        updateMessage.setMessageType(MessageType.UPDATE);
        updateMessage.setGameState(gameState);
        updateMessage.setMessageId(generateMessageId());
        return updateMessage;
    }

    private String generateMessageId() {
        return java.util.UUID.randomUUID().toString();
    }

    // Metodi per creare messaggi specifici per le azioni del gioco

    public GameMessage createQuitGameMessage(Player player) {
        return createActionMessage("quitGame", player, new HashMap<>());
    }

    public GameMessage createAddPlayerMessage(String name) {
        GameMessage message = new GameMessage();
        message.setMessageType(MessageType.ACTION);
        message.setAction("addPlayer");
        message.setPlayerName(name);
        message.setMessageId(generateMessageId());
        return message;
    }

    public GameMessage createStartGameMessage() {
        GameMessage message = new GameMessage();
        message.setMessageType(MessageType.ACTION);
        message.setAction("startGame");
        message.setMessageId(generateMessageId());
        return message;
    }

    public GameMessage createSetBookedComponentMessage(Player player) {
        return createActionMessage("setBookedComponent", player, new HashMap<>());
    }

    public GameMessage createPickComponentMessage(Player player) {
        return createActionMessage("pickComponent", player, new HashMap<>());
    }

    public GameMessage createPickComponentMessage(Player player, int gridX, int gridY) {
        Map<String, Object> params = new HashMap<>();
        params.put("gridX", gridX);
        params.put("gridY", gridY);
        return createActionMessage("pickComponent", player, params);
    }

    public GameMessage createPickComponentFromShipBoardMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("pickComponentFromShipBoard", player, params);
    }

    public GameMessage createPickComponentFromBookedComponentsMessage(Player player, int index) {
        Map<String, Object> params = new HashMap<>();
        params.put("index", index);
        return createActionMessage("pickComponentFromBookedComponents", player, params);
    }

    public GameMessage createPlaceComponentMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("placeComponent", player, params);
    }

    public GameMessage createThrowComponentMessage(Player player) {
        return createActionMessage("throwComponent", player, new HashMap<>());
    }

    public GameMessage createThrowComponentMessage(Player player, int gridX, int gridY) {
        Map<String, Object> params = new HashMap<>();
        params.put("gridX", gridX);
        params.put("gridY", gridY);
        return createActionMessage("throwComponent", player, params);
    }

    public GameMessage createRotateComponentMessage(Player player, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("clockwise", clockwise);
        return createActionMessage("rotateComponent", player, params);
    }

    public GameMessage createRotateComponentMessage(Player player, int nTimes, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("nTimes", nTimes);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateComponent", player, params);
    }

    public GameMessage createRotateComponentMessage(Player player, int x, int y, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateComponent", player, params);
    }

    public GameMessage createRotateComponentMessage(Player player, int x, int y, int nTimes, boolean clockwise) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("nTimes", nTimes);
        params.put("clockwise", clockwise);
        return createActionMessage("rotateComponent", player, params);
    }

    public GameMessage createCheckCardPileMessage(Player player, int index) {
        Map<String, Object> params = new HashMap<>();
        params.put("index", index);
        return createActionMessage("checkCardPile", player, params);
    }

    public GameMessage createMoveHourglassMessage(Player player) {
        return createActionMessage("moveHourglass", player, new HashMap<>());
    }

    public GameMessage createFinishAssemblingMessage(Player player, int position) {
        Map<String, Object> params = new HashMap<>();
        params.put("position", position);
        return createActionMessage("finishAssembling", player, params);
    }

    public GameMessage createFinishAssemblingMessage() {
        GameMessage message = new GameMessage();
        message.setMessageType(MessageType.ACTION);
        message.setAction("finishAssembling");
        message.setMessageId(generateMessageId());
        return message;
    }

    public GameMessage createStartCheckingMessage(Player player) {
        return createActionMessage("startChecking", player, new HashMap<>());
    }

    public GameMessage createRemoveComponentMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeComponent", player, params);
    }

    public GameMessage createEndCheckingMessage(Player player) {
        return createActionMessage("endChecking", player, new HashMap<>());
    }

    public GameMessage createPlaceInhabitantMessage(Player player, InhabitantsType inhabitantType, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("inhabitantType", inhabitantType.name());
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("placeInhabitant", player, params);
    }

    public GameMessage createFinishPlacingInhabitantsMessage(Player player) {
        return createActionMessage("finishPlacingInhabitants", player, new HashMap<>());
    }

    public GameMessage createGetFirstCardMessage(Player player) {
        return createActionMessage("getFirstCard", player, new HashMap<>());
    }

    public GameMessage createAcceptEnginePowerMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("acceptEnginePower", player, params);
    }

    public GameMessage createDeclineEnginePowerMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("declineEnginePower", player, params);
    }

    public GameMessage createDeclineFirePowerMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("declineFirePower", player, params);
    }

    public GameMessage createAcceptFirePowerMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("acceptFirePower", player, params);
    }

    public GameMessage createAcceptPaymentAndRewardMessage(Player player) {
        return createActionMessage("acceptPaymentAndReward", player, new HashMap<>());
    }

    public GameMessage createRemoveAstroMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeAstro", player, params);
    }

    public GameMessage createDeclineMessage(Player player) {
        return createActionMessage("decline", player, new HashMap<>());
    }

    public GameMessage createAcceptMessage(Player player) {
        return createActionMessage("accept", player, new HashMap<>());
    }

    public GameMessage createStopEffectMessage(Player player) {
        return createActionMessage("stopEffect", player, new HashMap<>());
    }

    public GameMessage createRemoveResourcesMessage(Player player, int x, int y, ResourceType resourceType, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("resourceType", resourceType.name());
        params.put("quantity", quantity);
        return createActionMessage("removeResources", player, params);
    }

    public GameMessage createAddResourcesMessage(Player player, int x, int y, ResourceType resourceType, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("resourceType", resourceType.name());
        params.put("quantity", quantity);
        return createActionMessage("addResources", player, params);
    }

    public GameMessage createChoosePlanetMessage(Player player, int planetIndex) {
        Map<String, Object> params = new HashMap<>();
        params.put("planetIndex", planetIndex);
        return createActionMessage("choosePlanet", player, params);
    }

    public GameMessage createRemoveBatteryFromComponentMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeBatteryFromComponent", player, params);
    }

    public GameMessage createRemoveRareMessage(Player player, int x, int y, int quantity) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        params.put("quantity", quantity);
        return createActionMessage("removeRare", player, params);
    }

    public GameMessage createRollShotDiceMessage(Player player) {
        Dice dice = new  Dice("dado", "dado", 6);
        Map<String, Object> params = new HashMap<>();
        params.put("dice", dice);
        return createActionMessage("rollShotDice", player, params);
    }

    public GameMessage createDeclineShieldMessage(Player player) {
        return createActionMessage("declineShield", player, new HashMap<>());
    }

    public GameMessage createActivateShieldMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("activateShield", player, params);
    }

    public GameMessage createRollMeteorDiceMessage(Player player) {
        Dice dice = new  Dice("dado", "dado", 6);
        Map<String, Object> params = new HashMap<>();
        params.put("dice", dice);
        return createActionMessage("rollMeteorDice", player, params);
    }

    public GameMessage createActivateDoubleCannonMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("activateDoubleCannon", player, params);
    }

    public GameMessage createDeclineDoubleCannonMessage(Player player) {
        return createActionMessage("declineDoubleCannon", player, new HashMap<>());
    }

    public GameMessage createAcceptRewardMessage(Player player) {
        return createActionMessage("acceptReward", player, new HashMap<>());
    }

    public GameMessage createDeclineRewardMessage(Player player) {
        return createActionMessage("declineReward", player, new HashMap<>());
    }

    public GameMessage createRemoveAnInhabitantMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeAnInhabitant", player, params);
    }

    public GameMessage createApplyEffectMessage(Player player) {
        return createActionMessage("applyEffect", player, new HashMap<>());
    }

    public GameMessage createRemoveBatteryMessage(Player player, int x, int y) {
        Map<String, Object> params = new HashMap<>();
        params.put("x", x);
        params.put("y", y);
        return createActionMessage("removeBattery", player, params);
    }

    public GameMessage createChooseBestShipMessage(Player player, Player playerWithBestShip) {
        Map<String, Object> params = new HashMap<>();
        params.put("playerWithBestShip", playerWithBestShip.getName());
        return createActionMessage("chooseBestShip", player, params);
    }

    public GameMessage createAcceptEnginePowerMessage(Player player) {
        return createActionMessage("acceptEnginePower", player, new HashMap<>());
    }

    public GameMessage createDeclineEnginePowerMessage(Player player) {
        return createActionMessage("declineEnginePower", player, new HashMap<>());
    }

    public GameMessage createDeclineFirePowerMessage(Player player) {
        return createActionMessage("declineFirePower", player, new HashMap<>());
    }

    public GameMessage createAcceptFirePowerMessage(Player player) {
        return createActionMessage("acceptFirePower", player, new HashMap<>());
    }
}