package it.polimi.ingsw.is25am09.Model.Game;


import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.WarZoneLine;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The type Check turn state.
 */
public class CheckTurnState implements State {
    private final Game game;

    /**
     * Instantiates a new Check turn state.
     *
     * @param game the game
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
        throw new Exception("Invalid action!");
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

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkTurn() throws Exception {
        List<Player> playersToRemove = new ArrayList<>();

        // Identifica quali giocatori devono essere rimossi
        System.out.println("Check turn in progress...");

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
        if (this.game.getPlayers().isEmpty()) {
            this.game.setState(this.game.getStatesMap().get("REWARD"));
            return;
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

        System.out.println("check turn: " + this.game.getPlayerRankingBeforeDrawing());

        switch (currentCard.getName())
        {
            // Funziona come un or, fanno entrambi la stessa cosa
            case "AbandonedShip":
            case "AbandonedStation":
                if(currentCard.getUsed())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    if (this.game.getGameLevel() == 2)
                    {
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                    }
                    else
                    {
                        this.game.setState(this.game.getStatesMap().get("DRAWING"));
                    }
                }
                else
                {
                    if (this.game.getPlayerRankingBeforeDrawing().isEmpty()) {
                        this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                        if (this.game.getGameLevel() == 2)
                        {
                            this.game.setState(this.game.getStatesMap().get("LEAVE"));
                        }
                        else
                        {
                            this.game.setState(this.game.getStatesMap().get("DRAWING"));
                        }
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
                if (this.game.getGameLevel() == 2)
                {
                    this.game.setState(this.game.getStatesMap().get("LEAVE"));
                }
                else
                {
                    this.game.setState(this.game.getStatesMap().get("DRAWING"));
                }
                 
                break;

            case "MeteorShower":
                if(this.game.getPlayerRankingBeforeDrawing().isEmpty())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    if (this.game.getGameLevel() == 2)
                    {
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                    }
                    else
                    {
                        this.game.setState(this.game.getStatesMap().get("DRAWING"));
                    }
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
                    if (this.game.getGameLevel() == 2)
                    {
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                    }
                    else
                    {
                        this.game.setState(this.game.getStatesMap().get("DRAWING"));
                    }
                     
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
                        if (this.game.getGameLevel() == 2)
                        {
                            this.game.setState(this.game.getStatesMap().get("LEAVE"));
                        }
                        else
                        {
                            this.game.setState(this.game.getStatesMap().get("DRAWING"));
                        }
                         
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
                    System.out.println("check turn (card finish): " + this.game.getPlayerRankingBeforeDrawing());
                    if (this.game.getGameLevel() == 2)
                    {
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                    }
                    else
                    {
                        this.game.setState(this.game.getStatesMap().get("DRAWING"));
                    }
                     
                }
                else
                {
                    this.game.setCurrentPlayer(this.game.getPlayerRankingBeforeDrawing().getFirst());
                    this.game.getPlayerRankingBeforeDrawing().removeFirst();
                    this.game.setState(this.game.getStatesMap().get("TURN"));
                    System.out.println("check turn (before apply): " + this.game.getPlayerRankingBeforeDrawing());
                    this.game.getCurrentCard().applyEffectCard();
                }
                break;

            case "Slavers":
            case "Smugglers":
                if(currentCard.getDefeated() || this.game.getPlayerRankingBeforeDrawing().isEmpty())
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    if (this.game.getGameLevel() == 2)
                    {
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                    }
                    else
                    {
                        this.game.setState(this.game.getStatesMap().get("DRAWING"));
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

            case "WarZone":
                if (this.game.getCurrentCard().getPenaltyLine() == 3)
                {
                    this.game.setCurrentPlayer(this.game.getFlightBoard().getFirstRocket().getPlayer());
                    if (this.game.getGameLevel() == 2)
                    {
                        this.game.setState(this.game.getStatesMap().get("LEAVE"));
                    }
                    else
                    {
                        this.game.setState(this.game.getStatesMap().get("DRAWING"));
                    }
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

    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}