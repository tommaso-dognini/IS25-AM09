package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Game.State;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

public class InhabitantsPlacingStateTest {
    Game game;
    Player player1;
    ShipBoard shipBoard1;
    Player player2;
    ShipBoard shipBoard2;
    Player player3;
    ShipBoard shipBoard3;
    Player player4;
    ShipBoard shipBoard4;
    Card currentCard;
    Map<Side, Integer> connectorsMap;
    ShipComponent shipComponent;
    int width = 7;
    int height = 5;
    int xOffset = 4;
    int yOffset = 5;
    State currentState;

    @BeforeEach
    void setUp() {
        this.game = new Game("", null, 2);
        this.game.setState(this.game.getStatesMap().get("WAITING"));
        {
            try {
                this.game.addPlayer("Tommaso");
                this.game.addPlayer("Riccardo");
                this.game.addPlayer("Mattia");
                this.game.addPlayer("Filippo");

                player1 = this.game.getPlayers().get(0);
                player2 = this.game.getPlayers().get(1);
                player3 = this.game.getPlayers().get(2);
                player4 = this.game.getPlayers().get(3);
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        try {
            this.game.getFlightBoard().initRocketPositions(player1.getRocket());
            this.game.getFlightBoard().initRocketPositions(player2.getRocket());
            this.game.getFlightBoard().initRocketPositions(player3.getRocket());
            this.game.getFlightBoard().initRocketPositions(player4.getRocket());
        } catch (Exception e) {
            System.out.println(e);
        }

        // create some components
        this.connectorsMap = new HashMap<>();
        this.connectorsMap.put(Side.NORTH, 3);
        this.connectorsMap.put(Side.WEST, 3);
        this.connectorsMap.put(Side.SOUTH, 3);
        this.connectorsMap.put(Side.EAST, 3);
        this.shipComponent = new ShipComponent(connectorsMap, "", false);


        this.shipBoard1 = player1.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard1.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard1.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard1.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }


        this.shipBoard4 = player4.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard4.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard4.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard4.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }


        this.shipBoard2 = player2.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard2.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard2.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard2.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }


        this.shipBoard3 = player3.getShipBoard();

        // create the shipboard
        try {
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    if (shipBoard3.isUsableCoordinates(xOffset + i, yOffset + j)) {
                        shipBoard3.placeComponent(shipComponent, xOffset + i, yOffset + j);
                        assertEquals(shipComponent, shipBoard3.getComponent(xOffset + i, yOffset + j));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        finally {
            game.setState(game.getStatesMap().get("INHABITANTS_PLACING"));
            currentState = game.getState();
        }
    }

    @Test
    void shouldPlaceInhabitants() {
        List<InhabitantsType> l1 = new ArrayList<>();
        ShipComponent cabin1 = new CabinComponent(connectorsMap,"", false, l1);
        List<InhabitantsType> l2 = new ArrayList<>();
        ShipComponent cabin2 = new CabinComponent(connectorsMap,"", false, l2);
        List<InhabitantsType> l3 = new ArrayList<>();
        ShipComponent cabin3 = new CabinComponent(connectorsMap,"", false, l3);
        List<InhabitantsType> l4 = new ArrayList<>();
        ShipComponent cabin4 = new CabinComponent(connectorsMap,"", false, l4);
        List<InhabitantsType> l5 = new ArrayList<>();
        ShipComponent cabin5 = new CabinComponent(connectorsMap, "", false,l5);
        List<InhabitantsType> l6 = new ArrayList<>();
        ShipComponent cabin6 = new CabinComponent(connectorsMap,"", false, l6);
        List<InhabitantsType> l7 = new ArrayList<>();
        ShipComponent cabin7 = new CabinComponent(connectorsMap,"", false, l7);
        List<InhabitantsType> l8 = new ArrayList<>();
        ShipComponent cabin8 = new CabinComponent(connectorsMap, "", false,l8);

        ShipComponent vital1 = new VitalSupportComponent(connectorsMap, "", false,AlienType.BROWN);
        ShipComponent vital2 = new VitalSupportComponent(connectorsMap, "", false,AlienType.PURPLE);
        ShipComponent vital3 = new VitalSupportComponent(connectorsMap,"", false, AlienType.BROWN);

        try {
            shipBoard1.removeComponent(8,7);
            shipBoard1.removeComponent(8,8);
            shipBoard2.removeComponent(8,8);
            shipBoard2.removeComponent(8,9);
            shipBoard3.removeComponent(8,5);
            shipBoard3.removeComponent(8,6);
            shipBoard4.removeComponent(8,6);
            shipBoard4.removeComponent(8,7);
            shipBoard1.placeComponent(cabin1, 8, 7);
            shipBoard1.placeComponent(cabin2, 8, 8);
            shipBoard2.placeComponent(cabin3, 8, 8);
            shipBoard2.placeComponent(cabin4, 8, 9);
            shipBoard3.placeComponent(cabin5, 8, 5);
            shipBoard3.placeComponent(cabin6, 8, 6);
            shipBoard4.placeComponent(cabin7, 8, 6);
            shipBoard4.placeComponent(cabin8, 8, 7);

            shipBoard1.removeComponent(8,9);
            shipBoard1.removeComponent(8,6);
            shipBoard1.removeComponent(7,8);
            shipBoard1.placeComponent(vital2, 8, 9);
            shipBoard1.placeComponent(vital1, 8, 6);
            shipBoard1.placeComponent(vital3, 7, 8);

            // In 8,8 posso mettere entrambi i colori, in 8,7 solo brown

        } catch (Exception e) {
            System.out.println(e);
        }
        this.game.setState(this.game.getStatesMap().get("INHABITANTS_PLACING"));

        // casella non valida
        try {
            this.game.placeInhabitant(player1, InhabitantsType.NORMAL, 9, 9);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // non vital support
        try {
            this.game.placeInhabitant(player1, InhabitantsType.PURPLE_ALIEN, 8, 7);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // ok
        try {
            this.game.placeInhabitant(player1, InhabitantsType.BROWN_ALIEN, 8, 7);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        // alieno di quel colore già presente
        try {
            this.game.placeInhabitant(player1, InhabitantsType.BROWN_ALIEN, 8, 8);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // ok
        try {
            this.game.placeInhabitant(player1, InhabitantsType.PURPLE_ALIEN, 8, 8);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        // cella già piena
        try {
            this.game.placeInhabitant(player1, InhabitantsType.PURPLE_ALIEN, 8, 8);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // solo player 1 ha finito, errore
        try {
            this.game.finishPlacingInhabitants(player3);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // player 2 e 3 finiscono
        try {
            this.game.placeInhabitant(player2, InhabitantsType.NORMAL, 8, 8);
            this.game.placeInhabitant(player2, InhabitantsType.NORMAL, 8, 9);
            this.game.placeInhabitant(player3, InhabitantsType.NORMAL, 8, 5);
            this.game.placeInhabitant(player3, InhabitantsType.NORMAL, 8, 6);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        // celle già piene
        try {
            this.game.placeInhabitant(player2, InhabitantsType.NORMAL, 8, 8);
            this.game.placeInhabitant(player2, InhabitantsType.NORMAL, 8, 9);
            this.game.placeInhabitant(player3, InhabitantsType.NORMAL, 8, 5);
            this.game.placeInhabitant(player3, InhabitantsType.NORMAL, 8, 6);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // Non tutti hanno finito, manca player 4. Errore
        try {
            this.game.finishPlacingInhabitants(player3);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // player 4 finisce
        try {
            this.game.placeInhabitant(player4, InhabitantsType.NORMAL, 8, 6);
            this.game.placeInhabitant(player4, InhabitantsType.NORMAL, 8, 7);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        // celle già piene
        try {
            this.game.placeInhabitant(player4, InhabitantsType.NORMAL, 8, 6);
            this.game.placeInhabitant(player4, InhabitantsType.NORMAL, 8, 7);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        // tutti finiscono

        try {
            this.game.finishPlacingInhabitants(player3);
        } catch (Exception e) {
            assertTrue(false);
            System.out.println(e);
        }

        // comando già dato, sono in drawing
        try {
            this.game.finishPlacingInhabitants(player2);
        } catch (Exception e) {
            assertTrue(true);
            System.out.println(e);
        }

        assertEquals(this.game.getState(), this.game.getStatesMap().get("LEAVE"));

    }

    @Test
    void startGame() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.startGame());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void addPlayer(){
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.addPlayer("maradona"));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void leaveGame() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.leaveGame(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void continueGame() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.continueGame(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void setBookedComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.setBookedComponent(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void placeComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.placeComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void pickComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponent(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void throwComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.throwComponent(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testThrowComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.throwComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testPickComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void pickComponentFromShipBoard() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponentFromShipBoard(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void pickComponentFromBookedComponents() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.pickComponentFromBookedComponents(player1, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void rotateComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, 0, 0, 1, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testRotateComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, 0, 0, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testRotateComponent1() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testRotateComponent2() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rotateComponent(player1, 2, true));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void checkCardPile() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.checkCardPile(player1, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void moveHourglass() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.moveHourglass(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void finishAssembling() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.finishAssembling());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void testFinishAssembling() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.finishAssembling(player1, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void startChecking() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.startChecking());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void endChecking() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.endChecking());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void getFirstCard() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.getFirstCard(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void acceptEnginePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptEnginePower(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void declineEnginePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineEnginePower(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void declineFirePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineFirePower(0,0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    public void acceptFirePower() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptFirePower(0,0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void acceptPaymentAndReward() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptPaymentAndReward(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeAstro() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeAstro(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void decline() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.decline(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void accept() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.accept(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void stopEffect() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.stopEffect(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeResources() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeResources(0, 0, null, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void addResources() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.addResources(0, 0, null, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void choosePlanet() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.choosePlanet(player1, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeBatteryFromComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeBatteryFromComponent(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeRare() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeRare(0, 0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void rollShotDice() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rollShotDice(player1, null));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void declineShield() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineShield(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void activateShield() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.activateShield(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void rollMeteorDice() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.rollMeteorDice(player1, null));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void activateDoubleCannon() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.activateDoubleCannon(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void declineDoubleCannon() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineDoubleCannon(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void acceptReward() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.acceptReward(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void declineReward() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.declineReward(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeAnInhabitant() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeAnInhabitant(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void removeBattery() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeBattery(0, 0, player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void checkTurn() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.checkTurn());
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void chooseBestShip() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.chooseBestShip(player1, player2));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void applyEffect() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.applyEffect(player1));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }
}
