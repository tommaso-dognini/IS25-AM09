package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Cards.*;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Meteor;
import it.polimi.ingsw.is25am09.Cards.CardsObject.PenaltyLine;
import it.polimi.ingsw.is25am09.Cards.CardsObject.WarZoneLine;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.ShipComponents.Side;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class GeneralCardStateTest {

    Game game;
    Deck deck1;
    Deck deck2;
    List<Card> cardsList1 = new ArrayList<>();
    List<Card> cardsList2 = new ArrayList<>();
    Card abandonedShipCard;
    Card abandonedStationCard;
    Card epidemyCard;
    Card meteorShowerCard;
    Card openSpaceCard;
    Card piratesCard;
    Card planetsCard;
    Card slaversCard;
    Card smugglersCard;
    Card starDustCard;
    Card warZoneCard;

    // ---variables---
    Map<ResourceType, Integer> map4 = new HashMap();
    List<Meteor> meteors = new ArrayList<>();
    Meteor met1;
    Meteor met2;
    Meteor met3;
    List<Shot> shots = new ArrayList<>();
    Shot shot1;
    Shot shot2;
    Shot shot3;
    Map<ResourceType, Integer> rewardMap = new HashMap<>();
    WarZoneLine[] warZoneLines = new WarZoneLine[] {
            WarZoneLine.LESSCREWMAN,
            WarZoneLine.LESSENGINEPOWER,
            WarZoneLine.LESSFIREPOWER,
            WarZoneLine.LESSFIREPOWER
    };
    PenaltyLine[] penaltyLines = new PenaltyLine[] {
            PenaltyLine.DAYLOSS,
            PenaltyLine.CREWLOSS,
            PenaltyLine.RESOURCESLOSS,
            PenaltyLine.SHOT
    };
    int[] penaltyValues = new int[] {5, 2, 3, 0};
    // ---End variables---

    Dice dice;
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
        this.game = new Game();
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
        this.shipComponent = new ShipComponent(connectorsMap);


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

        // ---variables---
        map4.put(ResourceType.RED, 3);
        map4.put(ResourceType.BLUE, 3);
        map4.put(ResourceType.GREEN, 1);
        map4.put(ResourceType.YELLOW, 1);

        met1 = new Meteor(0, Side.NORTH);
        // ...new meteors...
        meteors.add(met1);

        shot1 = new Shot(0, Side.NORTH);
        // ...new shots...
        shots.add(shot1);

        rewardMap.put(ResourceType.BLUE, 0);
        rewardMap.put(ResourceType.RED, 0);
        rewardMap.put(ResourceType.GREEN, 0);
        rewardMap.put(ResourceType.YELLOW, 0);
        // ---End variables---

        game.setState(game.getStatesMap().get("DRAWING"));
        abandonedShipCard = new AbandonedShipCard("AbandonedShip", 2, true, game, 2, 3, 3);
        abandonedStationCard = new AbandonedStationCard("AbandonedStation", 2, true, game, 2, 3, map4);
        epidemyCard = new EpidemyCard("Epidemy", 2, true, game, 1);
        meteorShowerCard = new MeteorShowerCard("MeteorShower", 3, false, game, 2, meteors);
        openSpaceCard = new OpenSpaceCard("OpenSpace", 2, true, game, 1);
        piratesCard = new PiratesCard("Pirates", 3, false, game, 2, 5, 6, shots);
        planetsCard = new PlanetsCard("Planets", 2, true, game, 1);
        slaversCard = new SlaversCard("Slavers", 3, false, game, 2, 5, 6, 1);
        smugglersCard = new SmugglersCard("Smugglers", 2, true, game, 1, 5, 4, rewardMap);
        starDustCard = new StarDustCard("StarDust", 2, true, game, 1);
        warZoneCard = new WarZoneCard("WarZone", 2, true, game, 1,
                warZoneLines, penaltyLines, penaltyValues, shots);

        cardsList1.add(abandonedShipCard);
        cardsList1.add(abandonedStationCard);
        cardsList1.add(epidemyCard);
        cardsList2.add(meteorShowerCard);
        cardsList1.add(openSpaceCard);
        cardsList2.add(piratesCard);
        cardsList1.add(planetsCard);
        cardsList2.add(slaversCard);
        cardsList2.add(smugglersCard);
        cardsList2.add(starDustCard);
        cardsList1.add(warZoneCard);
        this.deck1 = new Deck(cardsList1, game);
        this.deck2 = new Deck(cardsList2, game);

        game.setState(game.getStatesMap().get("TURN"));

    }

    @Test
    void testFirstDeck() {


    }

    @Test
    void testSecondDeck() {


    }




}