package it.polimi.ingsw.is25am09.Controller;

import com.fasterxml.jackson.databind.JsonNode;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Socket.JsonLayer.GameMessage;

public class CommandFactory {

    public static Command createCommand(GameMessage message, GameInterface game) {
        String action = message.getAction();
        String playerName = message.getPlayerName();

        // Ottieni il giocatore dal nome (questo dipende dall'implementazione specifica)
        Player player = getPlayerByName(game, playerName);

        // È meglio usare switch che supporta le stringhe
        switch (action) {
            case "quitGame":
                return new QuitGameCommand(game, player);

            case "addPlayer":
                return new AddPlayerCommand(game, message.getPlayerName());

            case "startGame":
                return new StartGameCommand(game);

            case "setBookedComponent":
                return new SetBookedComponentCommand(game, player);

            case "pickComponent":
                // Controlla se ci sono parametri per le coordinate
                if (message.getParameters().containsKey("gridX") && message.getParameters().containsKey("gridY")) {
                    int gridX = message.getIntParameter("gridX");
                    int gridY = message.getIntParameter("gridY");
                    return new PickComponentCommand(game, player, gridX, gridY);
                } else {
                    return new PickComponentCommand(game, player);
                }

            case "pickComponentFromShipBoard":
                int x = message.getIntParameter("x");
                int y = message.getIntParameter("y");
                return new PickComponentFromShipBoardCommand(game, player, x, y);

            case "pickComponentFromBookedComponents":
                int index = message.getIntParameter("index");
                return new PickComponentFromBookedComponentsCommand(game, player, index);

            case "placeComponent":
                int placeX = message.getIntParameter("x");
                int placeY = message.getIntParameter("y");
                return new PlaceComponentCommand(game, player, placeX, placeY);

            case "throwComponent":
                if (message.getParameters().containsKey("gridX") && message.getParameters().containsKey("gridY")) {
                    int throwX = message.getIntParameter("gridX");
                    int throwY = message.getIntParameter("gridY");
                    return new ThrowComponentCommand(game, player, throwX, throwY);
                } else {
                    return new ThrowComponentCommand(game, player);
                }

            case "rotateComponent":
                boolean clockwise = message.getBooleanParameter("clockwise");

                // Gestire tutte le diverse varianti di rotateComponent
                if (message.getParameters().containsKey("x") && message.getParameters().containsKey("y")) {
                    int rotX = message.getIntParameter("x");
                    int rotY = message.getIntParameter("y");

                    if (message.getParameters().containsKey("nTimes")) {
                        int nTimes = message.getIntParameter("nTimes");
                        return new RotateComponentCommand(game, player, rotX, rotY, nTimes, clockwise);
                    } else {
                        return new RotateComponentCommand(game, player, rotX, rotY, clockwise);
                    }
                } else if (message.getParameters().containsKey("nTimes")) {
                    int nTimes = message.getIntParameter("nTimes");
                    return new RotateComponentCommand(game, player, nTimes, clockwise);
                } else {
                    return new RotateComponentCommand(game, player, clockwise);
                }

            case "checkCardPile":
                int pileIndex = message.getIntParameter("index");
                return new CheckCardPileCommand(game, player, pileIndex);

            case "moveHourglass":
                return new MoveHourglassCommand(game, player);

            case "finishAssembling":
                if (message.getParameters().containsKey("position")) {
                    int position = message.getIntParameter("position");
                    return new FinishAssemblingCommand(game, player, position);
                } else {
                    return new FinishAssemblingCommand(game);
                }

            case "startChecking":
                return new StartCheckingCommand(game, player);

            case "removeComponent":
                int removeX = message.getIntParameter("x");
                int removeY = message.getIntParameter("y");
                return new RemoveComponentCommand(game, player, removeX, removeY);

            case "endChecking":
                return new EndCheckingCommand(game, player);

            case "placeInhabitant":
                int placeInhabitantX = message.getIntParameter("x");
                int placeInhabitantY = message.getIntParameter("y");
                String inhabitantTypeStr = message.getStringParameter("inhabitantType");
                InhabitantsType inhabitantType = InhabitantsType.valueOf(inhabitantTypeStr);
                return new PlaceInhabitantCommand(game, player, inhabitantType, placeInhabitantX, placeInhabitantY);

            case "finishPlacingInhabitants":
                return new FinishPlacingInhabitantsCommand(game, player);

            case "getFirstCard":
                return new GetFirstCardCommand(game, player);

            // Aggiungi altri case per le rimanenti azioni...

            default:
                System.out.println("Azione non riconosciuta: " + action);
                return null;
        }
    }

    // Metodo helper per ottenere il Player dal nome (dovresti implementarlo in base alla tua struttura)
    private static Player getPlayerByName(GameInterface game, String playerName) {
        // Implementa questo metodo in base alla tua struttura del gioco
        // Potrebbe essere che Game abbia già un metodo getPlayerByName o simile
        // Per esempio: return ((Game)game).getPlayerByName(playerName);

        // Placeholder temporaneo:
        return null; // Sostituisci con implementazione reale
    }
}