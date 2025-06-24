package it.polimi.ingsw.is25am09.Controller;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameMessage;
import it.polimi.ingsw.is25am09.Controller.Commands.*;
import it.polimi.ingsw.is25am09.Model.GameInterface;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.io.Serializable;
import java.util.Map;

/**
 * The type Command factory.
 */
public class CommandFactory implements Serializable {
    /**
     * Create command command.
     *
     * @param message    the message
     * @param game       the game
     * @param controller the controller
     * @return the command
     */
    public static Command createCommand(GameMessage message, GameInterface game, GameController controller ) {
        String action = message.getAction();
        Player player = getPlayerByName(game, message.getPlayerName());
        int x;
        int y;
        ResourceType resource;
        int quantity;
        Player player2;
        boolean isClockwise;

        // in ogni comando salvo il messaggio a cui corrisponde:
        // se mando la risposta uso quello, se uso observer non lo utilizzo
        String id = message.getMessageId();

        switch (action){
            case "accept":
                return new AcceptCommand(game, player, id);

            case "acceptEnginePower":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new AcceptEnginePowerCommand(game, player, id, x, y);

            case "acceptFirePower":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new AcceptFirePowerCommand(game, player, id, x, y);

            case "acceptPaymentAndReward":
                return new AcceptPaymentAndRewardCommand(game, player, id);

            case "acceptReward":
                return new AcceptRewardCommand(game, player, id);

            case "activateDoubleCannon":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new ActivateDoubleCannonCommand(game, player, id, x, y);

            case "activateShield":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new ActivateShieldCommand(game, player, id, x, y);

            case "addPlayer":
                return new JoinCommand(game, message.getPlayerName(), id);

            case "addResources":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                resource = ResourceType.valueOf(message.getStringParameter("resourceType"));
                quantity = message.getIntParameter("quantity");
                return new AddResourcesCommand(game, player, id, x, y, resource, quantity);

            case "applyEffect":
                return new ApplyEffectCommand(game, player, id);

            case "checkCardPile":
                x = message.getIntParameter("index");
                return new CheckCardPileCommand(game, player, id, x);

            case "chooseBestShip":
                player2 = getPlayerByName(game, message.getStringParameter("playerWithBestShip"));
                return new ChooseBestShipCommand(game, player, id, player2);

            case "choosePlanet":
                x = message.getIntParameter("planetIndex");
                return new ChoosePlanetCommand(game, player, id, x);

            case "decline":
                return new DeclineCommand(game, player, id);

            case "declineDoubleCannon":
                return new DeclineDoubleCannonCommand(game, player, id);

            case "declineEnginePower":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new DeclineEnginePowerCommand(game, player, id, x, y);

            case "declineFirePower":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new DeclineFirePowerCommand(game, player, id, x, y);

            case "declineReward":
                return new DeclineRewardCommand(game, player, id);

            case "declineShield":
                return new DeclineShieldCommand(game, player, id);

            case "finishAssembling":
                x = message.getIntParameter("position");
                return new FinishAssemblingCommand(game, player, id, x, controller);

            case "finishPlacingInhabitants":
                return new FinishPlacingInhabitantsCommand(game, player, id);

            case "getFirstCard":
                return new GetFirstCardCommand(game, player, id);

            case "join":
                return new JoinCommand(game, message.getPlayerName(), id);

            case "moveHourGlass":
                return new MoveHourGlassCommand(game, player, id);

            case "pickComponent":
                return new PickComponentCommand(game, player, id);

            case "pickComponentFromBookedComponents":
                x = message.getIntParameter("index");
                return new PickComponentFromBookedComponentsCommand(game, player, id, x);

            case "pickComponentFromShipBoard":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new PickComponentFromShipBoardCommand(game, player, id, x, y);

            case "pickFlippedComponent":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new PickFlippedComponentCommand(game, player, id, x, y);

            case "placeComponent":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new PlaceComponentCommand(game, player, id, x, y);

            case "placeInhabitant":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                InhabitantsType inhabitantType = InhabitantsType.valueOf(message.getStringParameter("inhabitantType"));
                return new PlaceInhabitantCommand(game, player, id, inhabitantType, x, y);

            case "quitGame":
                return new QuitGameCommand(game, player, id);

            case "removeAnInhabitant":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new RemoveAnInhabitantCommand(game, player, id, x, y);

            case "removeAstro":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new RemoveAstroCommand(game, player, id, x, y);

            case "removeBattery":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new RemoveBatteryCommand(game, player, id, x, y);

            case "removeBatteryFromComponent":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new RemoveBatteryFromComponentCommand(game, player, id, x, y);

            case "removeComponent":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new RemoveComponentCommand(game, player, id, x, y);

            case "removeRare":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                quantity = message.getIntParameter("quantity");
                return new RemoveRareCommand(game, player, id, x, y, quantity);

            case "removeResources":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                resource = ResourceType.valueOf(message.getStringParameter("resourceType"));
                quantity = message.getIntParameter("quantity");
                return new RemoveResourcesCommand(game, player, id, x, y, resource, quantity);

            case "rollMeteorDice":
                // Gestione del parametro dice che potrebbe essere Map o Dice
                Object meteorDiceObj = message.getParameters().get("dice");
                Dice meteorDice;
                if (meteorDiceObj instanceof Dice) {
                    meteorDice = (Dice) meteorDiceObj;
                } else if (meteorDiceObj instanceof Map) {
                    // Estrai i valori dalla mappa
                    Map<String, Object> diceMap = (Map<String, Object>) meteorDiceObj;
                    String name = diceMap.containsKey("name") ? (String) diceMap.get("name") : "dado";
                    String description = diceMap.containsKey("description") ? (String) diceMap.get("description") : "dado";

                    // Estrai il valore sides con conversione sicura se è un Number
                    int sides = 6; // valore di default
                    if (diceMap.containsKey("sides")) {
                        Object sidesObj = diceMap.get("sides");
                        if (sidesObj instanceof Number) {
                            sides = ((Number) sidesObj).intValue();
                        } else if (sidesObj instanceof String) {
                            try {
                                sides = Integer.parseInt((String) sidesObj);
                            } catch (NumberFormatException e) {
                                // Usa il valore predefinito se non riesce a convertire
                            }
                        }
                    }

                    // Crea un nuovo oggetto Dice con i valori estratti
                    meteorDice = new Dice(name, description, sides);
                } else {
                    // Se il parametro non è presente o è null, crea un dado predefinito
                    meteorDice = new Dice("dado", "dado", 6);
                }
                return new RollMeteorDiceCommand(game, player, id, meteorDice);

            case "rollShotDice":
                // Gestione del parametro dice che potrebbe essere Map o Dice
                Object shotDiceObj = message.getParameters().get("dice");
                Dice shotDice;
                if (shotDiceObj instanceof Dice) {
                    shotDice = (Dice) shotDiceObj;
                } else if (shotDiceObj instanceof Map) {
                    // Estrai i valori dalla mappa
                    Map<String, Object> diceMap = (Map<String, Object>) shotDiceObj;
                    String name = diceMap.containsKey("name") ? (String) diceMap.get("name") : "dado";
                    String description = diceMap.containsKey("description") ? (String) diceMap.get("description") : "dado";

                    // Estrai il valore sides con conversione sicura se è un Number
                    int sides = 6; // valore di default
                    if (diceMap.containsKey("sides")) {
                        Object sidesObj = diceMap.get("sides");
                        if (sidesObj instanceof Number) {
                            sides = ((Number) sidesObj).intValue();
                        } else if (sidesObj instanceof String) {
                            try {
                                sides = Integer.parseInt((String) sidesObj);
                            } catch (NumberFormatException e) {
                                // Usa il valore predefinito se non riesce a convertire
                            }
                        }
                    }

                    // Crea un nuovo oggetto Dice con i valori estratti
                    shotDice = new Dice(name, description, sides);
                } else {
                    // Se il parametro non è presente o è null, crea un dado predefinito
                    shotDice = new Dice("dado", "dado", 6);
                }
                return new RollShotDiceCommand(game, player, id, shotDice);

            case "rotateHandlingComponent":
                isClockwise = message.getBooleanParameter("clockwise");
                return new RotateHandlingComponentCommand(game, player, id, isClockwise);

            case "rotateHandlingComponentNTimes":
                isClockwise = message.getBooleanParameter("clockwise");
                quantity = message.getIntParameter("nTimes");
                return new RotateHandlingComponentNTimesCommand(game, player, id, quantity, isClockwise);

            case "rotateShipBoardComponent":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                isClockwise = message.getBooleanParameter("clockwise");
                return new RotateShipBoardComponentCommand(game, player, id, x, y, isClockwise);

            case "rotateShipBoardComponentNTimes":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                isClockwise = message.getBooleanParameter("clockwise");
                quantity = message.getIntParameter("nTimes");
                return new RotateShipBoardComponentNTimesCommand(game, player, id, x, y, quantity, isClockwise);

            case "setBookedComponent":
                return new SetBookedComponentCommand(game, player, id);

            case "startGame":
                return new StartGameCommand(game, player, id);

            case "stopEffect":
                return new StopEffectCommand(game, player, id);

            case "throwComponent":
                return new ThrowComponentCommand(game, player, id);

            case "throwComponentInCoordinates":
                x = message.getIntParameter("x");
                y = message.getIntParameter("y");
                return new ThrowComponentInCoordinatesCommand(game, player, id, x, y);
            case "leaveGame":
                return new LeaveGameCommand(game, player, id);
            case "continueGame":
                return new ContinueGameCommand(game, player, id);
            case "skipAssembling":
                return new SkipAssemblingCommand(game, player, id);
            default:
                System.out.println("Azione non riconosciuta: " + action);
                return null;
        }
    }


    private static Player getPlayerByName(GameInterface game, String playerName) {
        return game.getPlayerByName(playerName);
    }
}