package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Command processor.
 */
public class CommandProcessor {
    private final Serializer serializer;
    private String playerName;

    // Mappa dei comandi supportati e la loro sintassi
    private final Map<String, String> commandSyntax;

    /**
     * Instantiates a new Command processor.
     */
    public CommandProcessor() {
        this.serializer = new Serializer();
        this.commandSyntax = initCommandSyntax();
    }

    /**
     * Sets player name.
     *
     * @param playerName the player name
     */
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    /**
     * Get player name string.
     *
     * @return the string
     */
    public String getPlayerName(){
        return playerName;
    }

    private Map<String, String> initCommandSyntax() {
        Map<String, String> syntax = new HashMap<>();
        syntax.put("addplayer", "addPlayer <playerName>");
        syntax.put("startgame", "startGame");
        syntax.put("quitgame", "quitGame");
        syntax.put("leavegame", "leaveGame");
        syntax.put("continuegame", "continueGame");
        syntax.put("setbookedcomponent", "setBookedComponent");
        syntax.put("pickcomponent", "pickComponent");
        syntax.put("pickcomponentfromshipboard", "pickComponentFromShipBoard <x> <y>");
        syntax.put("pickcomponentfrombookedcomponents", "pickComponentFromBookedComponents <index>");
        syntax.put("pickflippedcomponent", "pickFlippedComponent <x> <y>");
        syntax.put("placecomponent", "placeComponent <x> <y>");
        syntax.put("throwcomponent", "throwComponent");
        syntax.put("throwcomponentincoordinates", "throwComponentInCoordinates <x> <y>");
        syntax.put("rotatehandlingcomponent", "rotateHandlingComponent <clockwise>");
        syntax.put("rotatehandlingcomponentntimes", "rotateHandlingComponentNTimes <nTimes> <clockwise>");
        syntax.put("rotateshipboardcomponent", "rotateShipBoardComponent <x> <y> <clockwise>");
        syntax.put("rotateshipboardcomponentntimes", "rotateShipBoardComponentNTimes <x> <y> <nTimes> <clockwise>");
        syntax.put("checkcardpile", "checkCardPile <index>");
        syntax.put("movehourglass", "moveHourGlass");
        syntax.put("finishassembling", "finishAssembling <position>");
        syntax.put("removecomponent", "removeComponent <x> <y>");
        syntax.put("placeinhabitant", "placeInhabitant <inhabitantType> <x> <y>");
        syntax.put("finishplacinginhabitants", "finishPlacingInhabitants");
        syntax.put("getfirstcard", "getFirstCard");
        syntax.put("acceptenginepower", "acceptEnginePower [<x> <y>]");
        syntax.put("declineenginepower", "declineEnginePower [<x> <y>]");
        syntax.put("declinefirepower", "declineFirePower [<x> <y>]");
        syntax.put("acceptfirepower", "acceptFirePower [<x> <y>]");
        syntax.put("acceptpaymentandreward", "acceptPaymentAndReward");
        syntax.put("removeastro", "removeAstro <x> <y>");
        syntax.put("decline", "decline");
        syntax.put("accept", "accept");
        syntax.put("stopeffect", "stopEffect");
        syntax.put("removeresources", "removeResources <x> <y> <resourceType> <quantity>");
        syntax.put("addresources", "addResources <x> <y> <resourceType> <quantity>");
        syntax.put("chooseplanet", "choosePlanet <planetIndex>");
        syntax.put("removebatteryfromcomponent", "removeBatteryFromComponent <x> <y>");
        syntax.put("removerare", "removeRare <x> <y> <quantity>");
        syntax.put("rollshotdice", "rollShotDice");
        syntax.put("declineshield", "declineShield");
        syntax.put("activateshield", "activateShield <x> <y>");
        syntax.put("rollmeteordice", "rollMeteorDice");
        syntax.put("activatedoublecannon", "activateDoubleCannon <x> <y>");
        syntax.put("declinedoublecannon", "declineDoubleCannon");
        syntax.put("acceptreward", "acceptReward");
        syntax.put("declinereward", "declineReward");
        syntax.put("removeaninhabitant", "removeAnInhabitant <x> <y>");
        syntax.put("applyeffect", "applyEffect");
        syntax.put("removebattery", "removeBattery <x> <y>");
        syntax.put("choosebestShip", "chooseBestShip <playerWithBestShip>");

        syntax.put("skipAssembling", "skipAssembling");
        return syntax;
    }

    /**
     * Create add player message game message.
     *
     * @param playerName the player name
     * @param gameId     the game id
     * @return the game message
     */
    public GameMessage createAddPlayerMessage(String playerName, String gameId) {
        return serializer.createAddPlayerMessage(playerName, gameId);
    }

    /**
     * Create quit game message game message.
     *
     * @param playerName the player name
     * @return the game message
     */
    public GameMessage createQuitGameMessage(String playerName) {
        return serializer.createQuitGameMessage(playerName);
    }

    /**
     * Create leave game message game message.
     *
     * @param playerName the player name
     * @return the game message
     */
    public GameMessage createLeaveGameMessage(String playerName) {
        return serializer.createLeaveGameMessage(playerName);
    }

    /**
     * Parse command game message.
     *
     * @param input the input
     * @return the game message
     */
    public GameMessage parseCommand(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        if (playerName == null) {
            System.err.println("Player name must be set before parsing commands");
            return null;
        }

        String[] tokens = input.split("\\s+");
        if (tokens.length == 0) return null;

        String command = tokens[0].toLowerCase();

        try {
            GameMessage message = null;

            switch (command) {
                case "addplayer":
                    if (tokens.length == 2) {
                        message = serializer.createAddPlayerMessage(playerName, tokens[1]);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "startgame":
                    message = serializer.createStartGameMessage(playerName);
                    break;
                case "quitgame":
                    message = serializer.createQuitGameMessage(playerName);
                    break;
                case "leavegame":
                    message = serializer.createLeaveGameMessage(playerName);
                    break;
                case "continuegame":
                    message = serializer.createContinueGameMessage(playerName);
                    break;
                case "setbookedcomponent":
                    message = serializer.createSetBookedComponentMessage(playerName);
                    break;
                case "pickcomponent":
                    message = serializer.createPickComponentMessage(playerName);
                    break;
                case "pickcomponentfromshipboard":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createPickComponentFromShipBoardMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "pickcomponentfrombookedcomponents":
                    if (tokens.length >= 2) {
                        int index = Integer.parseInt(tokens[1]);
                        message = serializer.createPickComponentFromBookedComponentsMessage(playerName, index);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "pickflippedcomponent":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createPickFlippedComponentMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "placecomponent":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createPlaceComponentMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "throwcomponent":
                    message = serializer.createThrowComponentMessage(playerName);
                    break;
                case "throwcomponentincoordinates":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createThrowComponentMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "rotatehandlingcomponent":
                    if (tokens.length >= 2) {
                        boolean clockwise = tokens[1].equalsIgnoreCase("true") || tokens[1].equalsIgnoreCase("clockwise");
                        message = serializer.createRotateHandlingComponentMessage(playerName, clockwise);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "rotatehandlingcomponentntimes":
                    if (tokens.length >= 3) {
                        int nTimes = Integer.parseInt(tokens[1]);
                        boolean clockwise = tokens[2].equalsIgnoreCase("true") || tokens[2].equalsIgnoreCase("clockwise");
                        message = serializer.createRotateHandlingComponentNTimesMessage(playerName, nTimes, clockwise);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "rotateshipboardcomponent":
                    if (tokens.length >= 4) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        boolean clockwise = tokens[3].equalsIgnoreCase("true") || tokens[3].equalsIgnoreCase("clockwise");
                        message = serializer.createRotateShipBoardComponentMessage(playerName, x, y, clockwise);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "rotateshipboardcomponentntimes":
                    if (tokens.length >= 5) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        int nTimes = Integer.parseInt(tokens[3]);
                        boolean clockwise = tokens[4].equalsIgnoreCase("true") || tokens[4].equalsIgnoreCase("clockwise");
                        message = serializer.createRotateShipBoardComponentNTimesComponentMessage(playerName, x, y, nTimes, clockwise);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "checkcardpile":
                    if (tokens.length >= 2) {
                        int index = Integer.parseInt(tokens[1]);
                        message = serializer.createCheckCardPileMessage(playerName, index);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "movehourglass":
                    message = serializer.createMoveHourglassMessage(playerName);
                    break;
                case "finishassembling":
                    if (tokens.length >= 2) {
                        int position = Integer.parseInt(tokens[1]);
                        message = serializer.createFinishAssemblingMessage(playerName, position);
                    } else {
                        printUsage(command);
                    }
                    break;
                case "removecomponent":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createRemoveComponentMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "placeinhabitant":
                    if (tokens.length >= 4) {
                        InhabitantsType type = InhabitantsType.valueOf(tokens[1].toUpperCase());
                        int x = Integer.parseInt(tokens[2]);
                        int y = Integer.parseInt(tokens[3]);
                        message = serializer.createPlaceInhabitantMessage(playerName, type, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "finishplacinginhabitants":
                    message = serializer.createFinishPlacingInhabitantsMessage(playerName);
                    break;
                case "getfirstcard":
                    message = serializer.createGetFirstCardMessage(playerName);
                    break;
                case "acceptenginepower":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createAcceptEnginePowerMessage(playerName, x, y);
                    } else {
                        message = serializer.createAcceptEnginePowerMessage(playerName);
                    }
                    break;
                case "declineenginepower":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createDeclineEnginePowerMessage(playerName, x, y);
                    } else {
                        message = serializer.createDeclineEnginePowerMessage(playerName);
                    }
                    break;
                case "declinefirepower":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createDeclineFirePowerMessage(playerName, x, y);
                    } else {
                        message = serializer.createDeclineFirePowerMessage(playerName);
                    }
                    break;
                case "acceptfirepower":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createAcceptFirePowerMessage(playerName, x, y);
                    } else {
                        message = serializer.createAcceptFirePowerMessage(playerName);
                    }
                    break;
                case "acceptpaymentandreward":
                    message = serializer.createAcceptPaymentAndRewardMessage(playerName);
                    break;
                case "removeastro":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createRemoveAstroMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "decline":
                    message = serializer.createDeclineMessage(playerName);
                    break;
                case "accept":
                    message = serializer.createAcceptMessage(playerName);
                    break;
                case "stopeffect":
                    message = serializer.createStopEffectMessage(playerName);
                    break;
                case "removeresources":
                    if (tokens.length >= 5) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        ResourceType resourceType = ResourceType.valueOf(tokens[3].toUpperCase());
                        int quantity = Integer.parseInt(tokens[4]);
                        message = serializer.createRemoveResourcesMessage(playerName, x, y, resourceType, quantity);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "addresources":
                    if (tokens.length >= 5) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        ResourceType resourceType = ResourceType.valueOf(tokens[3].toUpperCase());
                        int quantity = Integer.parseInt(tokens[4]);
                        message = serializer.createAddResourcesMessage(playerName, x, y, resourceType, quantity);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "chooseplanet":
                    if (tokens.length >= 2) {
                        int planetIndex = Integer.parseInt(tokens[1]);
                        message = serializer.createChoosePlanetMessage(playerName, planetIndex);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "removebatteryfromcomponent":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createRemoveBatteryFromComponentMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "removerare":
                    if (tokens.length >= 4) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        int quantity = Integer.parseInt(tokens[3]);
                        message = serializer.createRemoveRareMessage(playerName, x, y, quantity);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "rollshotdice":
                    message = serializer.createRollShotDiceMessage(playerName);
                    break;
                case "declineshield":
                    message = serializer.createDeclineShieldMessage(playerName);
                    break;
                case "activateshield":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createActivateShieldMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "rollmeteordice":
                    message = serializer.createRollMeteorDiceMessage(playerName);
                    break;
                case "activatedoublecannon":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createActivateDoubleCannonMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "declinedoublecannon":
                    message = serializer.createDeclineDoubleCannonMessage(playerName);
                    break;
                case "acceptreward":
                    message = serializer.createAcceptRewardMessage(playerName);
                    break;
                case "declinereward":
                    message = serializer.createDeclineRewardMessage(playerName);
                    break;
                case "removeaninhabitant":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createRemoveAnInhabitantMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "applyeffect":
                    message = serializer.createApplyEffectMessage(playerName);
                    break;
                case "removebattery":
                    if (tokens.length >= 3) {
                        int x = Integer.parseInt(tokens[1]);
                        int y = Integer.parseInt(tokens[2]);
                        message = serializer.createRemoveBatteryMessage(playerName, x, y);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "choosebestship":
                    if (tokens.length >= 2) {
                        String playerWithBestShip = tokens[1];
                        message = serializer.createChooseBestShipMessage(playerName, playerWithBestShip);
                    } else {
                        printUsage(command);
                        return null;
                    }
                    break;
                case "skipassembling":
                    message = serializer.createSkipAssemblingMessage(playerName);
                    break;
                default:
                    System.out.println("Unknown command: " + command);
                    return null;
            }

            return message;
        } catch (Exception e) {
            System.err.println("Error processing command: " + e.getMessage());
            return null;
        }
    }

    private void printUsage(String command) {
        String syntax = commandSyntax.get(command.toLowerCase());
        if (syntax != null) {
            System.out.println("Usage: " + syntax);
        } else {
            System.out.println("Unknown command: " + command);
        }
    }

    /**
     * Gets command syntax.
     *
     * @return the command syntax
     */
    public Map<String, String> getCommandSyntax() {
        return new HashMap<>(commandSyntax);
    }


    /**
     * Create message game message.
     *
     * @param action     the action
     * @param playerName the player name
     * @param params     the params
     * @return the game message
     */
    public GameMessage createMessage(String action, String playerName, Object... params) {
        if (action == null || action.trim().isEmpty()) {
            return null;
        }

        try {
            // Normalizza l'azione per il confronto case-insensitive
            String normalizedAction = action.toLowerCase();

            switch (normalizedAction) {
                case "addplayer":
                    if (params.length >= 1) {
                        return serializer.createAddPlayerMessage(playerName, (String) params[0]);
                    }
                    break;

                case "startgame":
                    return serializer.createStartGameMessage(playerName);

                case "quitgame":
                    return serializer.createQuitGameMessage(playerName);

                case "leavegame":
                    return serializer.createLeaveGameMessage(playerName);

                case "continuegame":
                    return serializer.createContinueGameMessage(playerName);

                case "setbookedcomponent":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createSetBookedComponentMessage(playerName);
                    } else {
                        return serializer.createSetBookedComponentMessage(playerName);
                    }

                case "pickcomponent":
                    return serializer.createPickComponentMessage(playerName);

                case "pickcomponentfromshipboard":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createPickComponentFromShipBoardMessage(playerName, x, y);
                    }
                    break;

                case "pickcomponentfrombookedcomponents":
                    if (params.length >= 1) {
                        int index = toInt(params[0]);
                        return serializer.createPickComponentFromBookedComponentsMessage(playerName, index);
                    }
                    break;

                case "pickflippedcomponent":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createPickFlippedComponentMessage(playerName, x, y);
                    }
                    break;

                case "placecomponent":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createPlaceComponentMessage(playerName, x, y);
                    }
                    break;

                case "throwcomponent":
                    return serializer.createThrowComponentMessage(playerName);

                case "throwcomponentincoordinates":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createThrowComponentMessage(playerName, x, y);
                    }
                    break;

                case "rotatehandlingcomponent":
                    boolean clockwise = params.length >= 1 && toBool(params[0]);
                    return serializer.createRotateHandlingComponentMessage(playerName, clockwise);

                case "rotatehandlingcomponentntimes":
                    if (params.length >= 2) {
                        int nTimes = toInt(params[0]);
                        boolean clockwiseNTimes = toBool(params[1]);
                        return serializer.createRotateHandlingComponentNTimesMessage(playerName, nTimes, clockwiseNTimes);
                    }
                    break;

                case "rotateshipboardcomponent":
                    if (params.length >= 3) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        boolean clockwiseShip = toBool(params[2]);
                        return serializer.createRotateShipBoardComponentMessage(playerName, x, y, clockwiseShip);
                    }
                    break;

                case "rotateshipboardcomponentntimes":
                    if (params.length >= 4) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        int nTimes = toInt(params[2]);
                        boolean clockwiseShipNTimes = toBool(params[3]);
                        return serializer.createRotateShipBoardComponentNTimesComponentMessage(playerName, x, y, nTimes, clockwiseShipNTimes);
                    }
                    break;

                case "checkcardpile":
                    if (params.length >= 1) {
                        int index = toInt(params[0]);
                        return serializer.createCheckCardPileMessage(playerName, index);
                    }
                    break;

                case "movehourglass":
                    return serializer.createMoveHourglassMessage(playerName);

                case "finishassembling":
                    if (params.length >= 1) {
                        int position = toInt(params[0]);
                        return serializer.createFinishAssemblingMessage(playerName, position);
                    }
                    break;

                case "removecomponent":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createRemoveComponentMessage(playerName, x, y);
                    }
                    break;

                case "placeinhabitant":
                    if (params.length >= 3) {
                        InhabitantsType type = toInhabitantType(params[0]);
                        int x = toInt(params[1]);
                        int y = toInt(params[2]);
                        return serializer.createPlaceInhabitantMessage(playerName, type, x, y);
                    }
                    break;

                case "finishplacinginhabitants":
                    return serializer.createFinishPlacingInhabitantsMessage(playerName);

                case "getfirstcard":
                    return serializer.createGetFirstCardMessage(playerName);

                case "acceptenginepower":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createAcceptEnginePowerMessage(playerName, x, y);
                    } else {
                        return serializer.createAcceptEnginePowerMessage(playerName);
                    }

                case "declineenginepower":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createDeclineEnginePowerMessage(playerName, x, y);
                    } else {
                        return serializer.createDeclineEnginePowerMessage(playerName);
                    }

                case "declinefirepower":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createDeclineFirePowerMessage(playerName, x, y);
                    } else {
                        return serializer.createDeclineFirePowerMessage(playerName);
                    }

                case "acceptfirepower":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createAcceptFirePowerMessage(playerName, x, y);
                    } else {
                        return serializer.createAcceptFirePowerMessage(playerName);
                    }

                case "acceptpaymentandreward":
                    return serializer.createAcceptPaymentAndRewardMessage(playerName);

                case "removeastro":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createRemoveAstroMessage(playerName, x, y);
                    }
                    break;

                case "decline":
                    return serializer.createDeclineMessage(playerName);

                case "accept":
                    return serializer.createAcceptMessage(playerName);

                case "stopeffect":
                    return serializer.createStopEffectMessage(playerName);

                case "removeresources":
                    if (params.length >= 4) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        ResourceType resourceType = toResourceType(params[2]);
                        int quantity = toInt(params[3]);
                        return serializer.createRemoveResourcesMessage(playerName, x, y, resourceType, quantity);
                    }
                    break;

                case "addresources":
                    if (params.length >= 4) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        ResourceType resourceType = toResourceType(params[2]);
                        int quantity = toInt(params[3]);
                        return serializer.createAddResourcesMessage(playerName, x, y, resourceType, quantity);
                    }
                    break;

                case "chooseplanet":
                    if (params.length >= 1) {
                        int planetIndex = toInt(params[0]);
                        return serializer.createChoosePlanetMessage(playerName, planetIndex);
                    }
                    break;

                case "removebatteryfromcomponent":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createRemoveBatteryFromComponentMessage(playerName, x, y);
                    }
                    break;

                case "removerare":
                    if (params.length >= 3) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        int quantity = toInt(params[2]);
                        return serializer.createRemoveRareMessage(playerName, x, y, quantity);
                    }
                    break;

                case "rollshotdice":
                    return serializer.createRollShotDiceMessage(playerName);

                case "declineshield":
                    return serializer.createDeclineShieldMessage(playerName);

                case "activateshield":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createActivateShieldMessage(playerName, x, y);
                    }
                    break;

                case "rollmeteordice":
                    return serializer.createRollMeteorDiceMessage(playerName);

                case "activatedoublecannon":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createActivateDoubleCannonMessage(playerName, x, y);
                    }
                    break;

                case "declinedoublecannon":
                    return serializer.createDeclineDoubleCannonMessage(playerName);

                case "acceptreward":
                    return serializer.createAcceptRewardMessage(playerName);

                case "declinereward":
                    return serializer.createDeclineRewardMessage(playerName);

                case "removeaninhabitant":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createRemoveAnInhabitantMessage(playerName, x, y);
                    }
                    break;

                case "applyeffect":
                    return serializer.createApplyEffectMessage(playerName);

                case "removebattery":
                    if (params.length >= 2) {
                        int x = toInt(params[0]);
                        int y = toInt(params[1]);
                        return serializer.createRemoveBatteryMessage(playerName, x, y);
                    }
                    break;

                case "choosebestship":
                    if (params.length >= 1 && params[0] instanceof String) {
                        String playerWithBestShip = (String) params[0];
                        return serializer.createChooseBestShipMessage(playerName, playerWithBestShip);
                    }
                    break;
                case "skipassembling":
                    return serializer.createSkipAssemblingMessage(playerName);
                default:
                    System.out.println("Unknown action: " + action);
                    return null;
            }

            // Se arriviamo qui, significa che qualche parametro obbligatorio manca
            System.out.println("Missing required parameters for action: " + action);
            return null;

        } catch (Exception e) {
            System.err.println("Error creating message for action " + action + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private int toInt(Object obj) {
        if (obj instanceof Integer) {
            return (Integer) obj;
        } else if (obj instanceof Number) {
            return ((Number) obj).intValue();
        } else if (obj instanceof String) {
            return Integer.parseInt((String) obj);
        }
        throw new IllegalArgumentException("Cannot convert to int: " + obj);
    }

    private boolean toBool(Object obj) {
        if (obj instanceof Boolean) {
            return (Boolean) obj;
        } else if (obj instanceof String) {
            String str = (String) obj;
            return str.equalsIgnoreCase("true") || str.equalsIgnoreCase("clockwise");
        }
        throw new IllegalArgumentException("Cannot convert to boolean: " + obj);
    }

    private ResourceType toResourceType(Object obj) {
        if (obj instanceof ResourceType) {
            return (ResourceType) obj;
        } else if (obj instanceof String) {
            return ResourceType.valueOf(((String) obj).toUpperCase());
        }
        throw new IllegalArgumentException("Cannot convert to ResourceType: " + obj);
    }

    private InhabitantsType toInhabitantType(Object obj) {
        if (obj instanceof InhabitantsType) {
            return (InhabitantsType) obj;
        } else if (obj instanceof String) {
            return InhabitantsType.valueOf(((String) obj).toUpperCase());
        }
        throw new IllegalArgumentException("Cannot convert to InhabitantsType: " + obj);
    }

}