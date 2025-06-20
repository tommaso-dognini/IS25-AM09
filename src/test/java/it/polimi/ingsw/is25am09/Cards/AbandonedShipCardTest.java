package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.AbandonedShipCard;
import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AbandonedShipCardTest {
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


    @BeforeEach
    void setUp() {
        this.game = new Game("", null, 2);
        {
            try {
                this.player1 = new Player("Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
                this.player2 = new Player("Riccardo",game, RocketColor.RED,game.getFlightBoard());
                this.player3 = new Player("Mattia",game, RocketColor.GREEN,game.getFlightBoard());
                this.player4 = new Player("Filippo",game, RocketColor.YELLOW,game.getFlightBoard());
            } catch (Exception e) {
                throw new RuntimeException(e);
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

        currentCard = new AbandonedShipCard("AbandonedShip", 2, true, this.game, 2, "", 3, 3);
        this.game.setCurrentCard(currentCard);
        this.game.setState(this.game.getStatesMap().get("TURN"));


        // create some components
        this.connectorsMap = new HashMap<>();
        this.connectorsMap.put(Side.NORTH, 1);
        this.connectorsMap.put(Side.WEST, 0);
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
    }

    @Test
    void shouldAllExceptDecline() {
        this.game.setInternalState(0);
        this.game.setCurrentPlayer(player1);
        List<InhabitantsType> in2 = new ArrayList<>();
        List<InhabitantsType> in3 = new ArrayList<>();
        ShipComponent shipComponent2 = new CabinComponent(connectorsMap, "", true, in2);
        ShipComponent shipComponent3 = new CabinComponent(connectorsMap, "", true, in3);

        try {
            // testato anche con meno abitanti di quelli necessari e funziona
            shipBoard1.removeComponent(7,8);
            shipBoard1.removeComponent(8,9);
            shipBoard1.placeComponent(shipComponent2, 7,8);
            shipBoard1.placeComponent(shipComponent3, 8,9);
            shipComponent2.addAnAstroDude(InhabitantsType.NORMAL);
            shipComponent2.addAnAstroDude(InhabitantsType.NORMAL);
            shipComponent3.addAnAstroDude(InhabitantsType.BROWN_ALIEN);
        } catch (Exception e) {
            System.out.println(e);
        }

        try {
            this.currentCard.acceptPaymentAndReward(player2);
        } catch (Exception e) {
            assertEquals("The selected player cannot perform the requested action", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.acceptPaymentAndReward(player1);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertEquals(2, this.game.getInternalState());

        try {
            this.currentCard.removeAstro(7,7, player1);
            this.currentCard.removeAstro(7,8, player1);
            this.currentCard.removeAstro(8, 9, player1);
        } catch (Exception e) {
            assertEquals("The selected component is not a cabin", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.removeAstro(7,8, player1);
            this.currentCard.removeAstro(7,8,player1 );
            this.currentCard.removeAstro(7, 8, player1);
        } catch (Exception e) {
            assertEquals("The selected cabin has no crew members", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.removeAstro(8,9, player1);
            this.currentCard.removeAstro(7,9, player1);
            this.currentCard.removeAstro(7,8, player1);
        } catch (Exception e) {
            assertEquals("Invalid action", e.getMessage());
            System.out.println(e);
        }

        assertEquals(3, player1.getNumCosmicCredits());

        try {
            assertEquals(5, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Test
    void shouldDecline(){
        this.game.setInternalState(0);
        this.game.setCurrentPlayer(player1);
        try {
            this.currentCard.decline(player2);
        } catch (Exception e) {
            assertEquals("The selected player cannot perform the requested action", e.getMessage());
            System.out.println(e);
        }

        try {
            this.currentCard.decline(player1);
        } catch (Exception e) {
            System.out.println(e);
        }

        assertEquals(0, this.game.getInternalState());
    }
}
