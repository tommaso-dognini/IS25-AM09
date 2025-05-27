package it.polimi.ingsw.is25am09.Model.Game;


import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.WarZoneLine;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponentType;
import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The {@code CheckTurnState} class represents the state of the game in which the system determines
 * which player's turn is next and transitions to the appropriate state based on the current card and game conditions.
 * <p>
 * This state is responsible for:
 * <ul>
 *   <li>Checking if any players should be removed from the game (e.g., no crew, dubbed rocket).</li>
 *   <li>Updating the current player and game state according to the effect of the current card.</li>
 *   <li>Handling the transition logic for all card types, including special cases for each card.</li>
 *   <li>Rejecting all actions not valid during this phase by throwing exceptions.</li>
 * </ul>
 * <p>
 * The class implements the {@link State} interface and delegates game logic to the {@link Game} instance provided at construction.
 *
 * @see State
 * @see Game
 * @see it.polimi.ingsw.is25am09.Model.Cards.Card
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public class CheckTurnState implements State {
    private final Game game;

    /**
     * Constructor for the CheckTurnState.
     *
     * @param game The game associated with this state
     */
    public CheckTurnState(Game game) {
        this.game = game;
    }

    // IN EVERY STATE
    @Override
    public void quitGame(Player player) throws Exception{
        this.game.gameQuitGame(player);
    }

    @Override
    public void leaveGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
    }

    @Override
    public void continueGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    // WAITING
    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalide action!");
    }

    // ----------------------------------------------------
    // NOT IMPLEMENTED
    @Override
    public void setBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts payment and reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting payment and reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an astronaut from the board at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the astronaut
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines an action.
     * Not valid in this state.
     *
     * @param player The player declining the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts an action.
     * Not valid in this state.
     *
     * @param player The player accepting the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Stops an effect for a player.
     * Not valid in this state.
     *
     * @param player The player stopping the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to remove
     * @param quantity The quantity of resources to remove
     * @param player The player removing the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Adds resources to a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to add
     * @param quantity The quantity of resources to add
     * @param player The player adding the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Chooses a planet for a player.
     * Not valid in this state.
     *
     * @param player The player choosing the planet
     * @param planetIndex The index of the chosen planet
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes rare resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param quantity The quantity of rare resources to remove
     * @param player The player removing the rare resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a shot dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a shield.
     * Not valid in this state.
     *
     * @param player The player declining the shield
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a shield for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the shield
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a meteor dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a double cannon for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the double cannon
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a double cannon.
     * Not valid in this state.
     *
     * @param player The player declining the double cannon
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts a reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines a reward for a player.
     * Not valid in this state.
     *
     * @param player The player declining the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an inhabitant from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player removing the inhabitant
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Checks the current game state and determines which player's turn is next.
     * This is an automatic process that:
     * - Checks if any player should leave the game (no humans, dubbed rocket, or no engines)
     * - Determines the next state based on the current card
     * - Sets the current player for the next turn
     *
     * Each card type has different behavior for turn progression:
     * - AbandonedShip/AbandonedStation: If used, go to LEAVE; otherwise next player gets a TURN
     * - Epidemy/StarDust: Go directly to LEAVE state
     * - MeteorShower: Either go to LEAVE or give next player a TURN with internal state 1
     * - OpenSpace: Either go to LEAVE or set next player to ACTIVATE state for engine power
     * - Pirates: Complex logic for defeated players or setting ACTIVATE state for fire power
     * - Planets: Either go to LEAVE or give next player a TURN
     * - Slavers/Smugglers: Either go to LEAVE or set ACTIVATE state for fire power
     * - WarZone: Different behavior based on penalty line type
     *
     * @throws Exception If the card is not recognized or penalty type is invalid
     */
    @Override
    public void checkTurn() throws Exception {
        List<Player> playersToRemove = new ArrayList<>();

// Identifica quali giocatori devono essere rimossi
        for (Player player : game.getPlayers()) {
            if (player.getShipBoard().getTotalInhabitants().get(InhabitantsType.NORMAL) == 0 ||
                    player.getRocket().isDubbed()) {
                playersToRemove.add(player);
            }
        }

        System.out.println("Player attuali: " + game.getPlayers().stream().map(x -> x.getName()).toList());

// Rimuovi i giocatori dopo aver completato l'iterazione
        for (Player player : playersToRemove) {
            System.out.println("Rimuovo il giocatore: " + player.getName());
            List<String> playersName = this.game.getPlayers().stream().map(Player::getName).collect(Collectors.toList());
            playersName.remove(player.getName());
            GameUpdateMessage update = this.game.createUpdateWithBuilder(
                    "PLAYERS_UPDATE",
                    "Players in game updated successfully",
                    true,  // non broadcast, solo al giocatore specifico
                    null,
                    message -> {
                        message.addModelUpdate("players", playersName);
                    }
            );
            this.game.sendModelUpdate(update);
            this.game.getPlayerRankingBeforeDrawing().remove(player);
            this.game.gameLeaveGame(player);
        }
        System.out.println("Player dopo rimozione: " + game.getPlayers().stream().map(x -> x.getName()).toList());
        Card currentCard = game.getCurrentCard();

        GameUpdateMessage update = this.game.createUpdateWithBuilder(
                "POSITIONS_UPDATE",
                "Positions update successfully",
                true,  // non broadcast, solo al giocatore specifico
                null,
                message -> {
                    message.addModelUpdate("flightboard_position", this.game.getFlightBoard().getRocketsPositions());
                }
        );

        this.game.sendModelUpdate(update);


        switch (currentCard.getName())
        {
            // Funziona come un or, fanno entrambi la stessa cosa
            case "AbandonedShip":
            case "AbandonedStation":
                if(currentCard.getUsed())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    this.game.setState(this.game.getStatesMap().get("LEAVE"));
                     
                }
                else
                {
                    if (this.game.getPlayerRankingBeforeDrawing().isEmpty()) {
                        this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                    } else {
                        this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                        this.game.getPlayerRankingBeforeDrawing().removeFirst();
                        this.game.setState(this.game.getStatesMap().get("TURN"));
                        this.game.getCurrentCard().applyEffectCard();
                    }
                }
                break;

            case "Epidemy":
            case "StarDust":
                this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                this.game.setState(this.game.getStatesMap().get("LEAVE"));
                 
                break;

            case "MeteorShower":
                if(this.game.getPlayerRankingBeforeDrawing().isEmpty())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    this.game.setState(this.game.getStatesMap().get("LEAVE"));
                }
                else {
                    this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                    this.game.getPlayerRankingBeforeDrawing().removeFirst();
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                    this.game.setInternalState(1);
                     
                    this.game.getCurrentCard().applyEffectCard();
                }
                break;

            case "OpenSpace":
                if(this.game.getPlayerRankingBeforeDrawing().isEmpty())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    this.game.setState(this.game.getStatesMap().get("LEAVE"));
                     
                }
                else
                {
                    this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                    this.game.getPlayerRankingBeforeDrawing().removeFirst();
                    this.game.setState(this.game.getStatesMap().get("ACTIVATE"));
                     
                    this.game.getCurrentCard().enginePower(this.game.getCurrentPlayer());
                }
                break;

            case "Pirates":
                if(currentCard.getDefeated() || this.game.getPlayerRankingBeforeDrawing().isEmpty())
                {
                    if(currentCard.getDefeatedPlayersForGame().isEmpty())
                    {
                        this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                         
                    }
                    else
                    {
                        this.game.setCurrentPlayer(currentCard.getDefeatedPlayersForGame().getFirst());
                        currentCard.getDefeatedPlayersForGame().removeFirst();
                        this.game.setState(this.game.getStatesMap().get("TURN"));
                        if (this.game.getCurrentPlayer() == currentCard.getFirstDefeated())
                        {
                            this.game.setInternalState(1);
                        }
                        else
                        {
                            this.game.setInternalState(2);
                        }
                         
                    }
                }
                else
                {
                    this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                    this.game.getPlayerRankingBeforeDrawing().removeFirst();
                    this.game.setState(this.game.getStatesMap().get("ACTIVATE"));
                     
                    this.game.getCurrentCard().firePower(this.game.getCurrentPlayer());
                }
                break;

            case "Planets":
                if(this.game.getPlayerRankingBeforeDrawing().isEmpty())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    this.game.setState(this.game.getStatesMap().get("LEAVE"));
                     
                }
                else
                {
                    this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                    this.game.getPlayerRankingBeforeDrawing().removeFirst();
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                     
                    this.game.getCurrentCard().applyEffectCard();
                }
                break;

            case "Slavers":
            case "Smugglers":
                if(currentCard.getDefeated() || this.game.getPlayerRankingBeforeDrawing().isEmpty())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    this.game.setState(this.game.getStatesMap().get("LEAVE"));
                     
                }
                else
                {
                    this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                    this.game.getPlayerRankingBeforeDrawing().removeFirst();
                    this.game.setState(this.game.getStatesMap().get("ACTIVATE"));
                     
                    this.game.getCurrentCard().firePower(this.game.getCurrentPlayer());
                }
                break;

            case "WarZone":
                if (this.game.getCurrentCard().getPenaltyLine() == 3)
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    this.game.setState(this.game.getStatesMap().get("LEAVE"));
                     
                }
                else {
                    // get the current penalty
                    Card current = this.game.getCurrentCard();
                    int penaltyLine = current.getPenaltyLine();
                    WarZoneLine type = current.getWarZoneLines()[penaltyLine];

                    if(type == WarZoneLine.LESSCREWMAN)
                    {
                        this.game.setState(this.game.getStatesMap().get("TURN"));
                         
                        current.applyEffectCard();

                    }
                    else if (type == WarZoneLine.LESSENGINEPOWER)
                    {
                        this.game.setState(this.game.getStatesMap().get("ACTIVATE"));
                         
                        this.game.getCurrentCard().enginePower(this.game.getCurrentPlayer());
                    }
                    else if (type == WarZoneLine.LESSFIREPOWER)
                    {
                        this.game.setState(this.game.getStatesMap().get("ACTIVATE"));
                         
                        this.game.getCurrentCard().firePower(this.game.getCurrentPlayer());
                    }
                    else
                    {
                        throw new Exception("Invalid type of penalty");
                    }
                }
                break;

            default:
                throw new Exception("Card not recognized");
        }
    }

    /**
     * Chooses the player with the best ship.
     * Not valid in this state.
     *
     * @param player The player making the choice
     * @param playerWithBestShip The player considered to have the best ship
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Applies an effect for a player.
     * Not valid in this state.
     *
     * @param player The player applying the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}