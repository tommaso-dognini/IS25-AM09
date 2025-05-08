package it.polimi.ingsw.is25am09.Client;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.Serializer;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe che si occupa di processare i comandi testuali
 * e convertirli in oggetti GameMessage appropriati.
 * Utilizza gli stessi nomi e parametri definiti nella CommandFactory.
 */
public class CommandProcessor {
    private final Serializer serializer;
    private String playerName;

    // Mappa dei comandi supportati e la loro sintassi
    private final Map<String, String> commandSyntax;

    public CommandProcessor() {
        this.serializer = new Serializer();
        this.commandSyntax = initCommandSyntax();
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getPlayerName(){
        return playerName;
    }

    /**
     * Inizializza la mappa dei comandi supportati con la relativa sintassi
     */
    private Map<String, String> initCommandSyntax() {
        Map<String, String> syntax = new HashMap<>();
        syntax.put("addplayer", "addPlayer <playerName>");
        syntax.put("startgame", "startGame");
        syntax.put("quitgame", "quitGame");
        syntax.put("setbookedcomponent", "setBookedComponent");
        syntax.put("pickcomponent", "pickComponent <gridX> <gridY>");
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
        syntax.put("startchecking", "startChecking");
        syntax.put("removecomponent", "removeComponent <x> <y>");
        syntax.put("endchecking", "endChecking");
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
        return syntax;
    }

    public GameMessage createAddPlayerMessage(String playerName) {
        return serializer.createAddPlayerMessage(playerName);
    }

    public GameMessage createQuitGameMessage(String playerName) {
        return serializer.createQuitGameMessage(playerName);
    }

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
                    if (tokens.length >= 2) {
                        message = serializer.createAddPlayerMessage(tokens[1]);
                    } else {
                        message = serializer.createAddPlayerMessage(playerName);
                    }
                    break;
                case "startgame":
                    message = serializer.createStartGameMessage();
                    break;
                case "quitgame":
                    message = serializer.createQuitGameMessage(playerName);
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
                        message = serializer.createFinishAssemblingMessage();
                    }
                    break;
                case "startchecking":
                    message = serializer.createStartCheckingMessage(playerName);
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
                case "endchecking":
                    message = serializer.createEndCheckingMessage(playerName);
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

    public Map<String, String> getCommandSyntax() {
        return new HashMap<>(commandSyntax);
    }
}