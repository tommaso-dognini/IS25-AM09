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
        abandonedStationCard = new AbandonedStationCard("AbandonedStation", 2, true, game, 2, 2, map4);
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
        this.game.setDeck(deck1);

        // configurazioni shipboard che userò nel test


        // COMPONENTS


        // player4
        List<InhabitantsType> list1_player4 = new ArrayList<>();
        ShipComponent cabin1_player4 = new CabinComponent(connectorsMap, list1_player4);
        try {
            cabin1_player4.addAnAstroDude(InhabitantsType.NORMAL);
            cabin1_player4.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        List<InhabitantsType> list2_player4 = new ArrayList<>();
        ShipComponent cabin2_player4 = new CabinComponent(connectorsMap, list2_player4);
        try {
            cabin2_player4.addAnAstroDude(InhabitantsType.NORMAL);
            cabin2_player4.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ShipComponent engine1_player4 = new EngineComponent(connectorsMap);

        ShipComponent battery_player4 = new EnergyHolderComponent(connectorsMap, 20, 20);
        battery_player4.fillBattery();

        // player3
        List<InhabitantsType> list1_player3 = new ArrayList<>();
        ShipComponent cabin1_player3 = new CabinComponent(connectorsMap, list1_player3);
        try {
            cabin1_player3.addAnAstroDude(InhabitantsType.NORMAL);
            cabin1_player3.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        List<InhabitantsType> list2_player3 = new ArrayList<>();
        ShipComponent cabin2_player3 = new CabinComponent(connectorsMap, list2_player3);
        try {
            cabin2_player3.addAnAstroDude(InhabitantsType.NORMAL);
            cabin2_player3.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ShipComponent engine1_player3 = new EngineComponent(connectorsMap);

        ShipComponent battery_player3 = new EnergyHolderComponent(connectorsMap, 20, 20);
        battery_player3.fillBattery();


        // player2
        ShipComponent engine1_player2 = new EngineComponent(connectorsMap);
        ShipComponent engine2_player2 = new DoubleEngineComponent(connectorsMap);

        ShipComponent battery_player2 = new EnergyHolderComponent(connectorsMap, 20, 20);
        battery_player2.fillBattery();

        List<InhabitantsType> list1_player2 = new ArrayList<>();
        ShipComponent cabin1_player2 = new CabinComponent(connectorsMap, list1_player2);
        try {
            cabin1_player2.addAnAstroDude(InhabitantsType.NORMAL);
            cabin1_player2.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        // player1
        ShipComponent engine1_player1 = new EngineComponent(connectorsMap);
        ShipComponent engine2_player1 = new DoubleEngineComponent(connectorsMap);

        ShipComponent battery_player1 = new EnergyHolderComponent(connectorsMap, 20, 20);
        battery_player1.fillBattery();

        List<InhabitantsType> list1_player1 = new ArrayList<>();
        ShipComponent cabin1_player1 = new CabinComponent(connectorsMap, list1_player1);
        try {
            cabin1_player1.addAnAstroDude(InhabitantsType.NORMAL);
            cabin1_player1.addAnAstroDude(InhabitantsType.NORMAL);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        // PLACE/REMOVE


        try {
            // remove 4
            shipBoard4.removeComponent(4,7);
            shipBoard4.removeComponent(8, 8);
            shipBoard4.removeComponent(8, 9);
            shipBoard4.removeComponent(8,7);

            // place 4
            shipBoard4.placeComponent(battery_player4, 4, 7);
            shipBoard4.placeComponent(cabin1_player4, 8, 8);
            shipBoard4.placeComponent(cabin2_player4, 8, 9);
            shipBoard4.placeComponent(engine1_player4, 8, 7);

            // remove 3
            shipBoard3.removeComponent(4,7);
            shipBoard3.removeComponent(8, 8);
            shipBoard3.removeComponent(8, 9);
            shipBoard3.removeComponent(8,7);

            // place 3
            shipBoard3.placeComponent(battery_player3, 4, 7);
            shipBoard3.placeComponent(cabin1_player3, 8, 8);
            shipBoard3.placeComponent(cabin2_player3, 8, 9);
            shipBoard3.placeComponent(engine1_player3, 8, 7);

            // remove 2
            shipBoard2.removeComponent(4,7);
            shipBoard2.removeComponent(8,7);
            shipBoard2.removeComponent(8, 6);
            shipBoard2.removeComponent(8, 8);

            // place 2
            shipBoard2.placeComponent(battery_player2, 4, 7);
            shipBoard2.placeComponent(engine1_player2, 8, 7);
            shipBoard2.placeComponent(engine2_player2, 8, 6);
            shipBoard2.placeComponent(cabin1_player2, 8, 8);

            // remove 1
            shipBoard1.removeComponent(4,7);
            shipBoard1.removeComponent(8,7);
            shipBoard1.removeComponent(8,6);
            shipBoard1.removeComponent(8, 8);

            // place 1
            shipBoard1.placeComponent(battery_player1, 4, 7);
            shipBoard1.placeComponent(engine1_player1, 8, 7);
            shipBoard1.placeComponent(engine2_player1, 8, 6);
            shipBoard1.placeComponent(cabin1_player1, 8, 8);

        } catch (Exception e)
        {
            System.out.println(e);
        }



        // ---------- INIZIO ----------



        // setto il current player poiché è la prima carta, il current player è il player 4
        this.game.setCurrentPlayer(player4);

        // setto lo stato a drawing per iniziare
        this.game.setState(this.game.getStatesMap().get("DRAWING"));

        // pesco la prima carta
        this.game.getFirstCard(player4);
        assertEquals("AbandonedShip", this.game.getCurrentCard().getName());

        // prima carta: abandonedShipCard
        // simulo che il primo giocatore rifiuti e che il secondo accetti e scambi qualche risorsa
        try {
            this.game.getCurrentCard().decline(this.game.getCurrentPlayer());
        } catch (Exception e) {
            assertTrue(false);
            throw new RuntimeException(e);
        }

        // il currentplayer dovrebbe essere il 3, che accetta
        assertEquals(player3, this.game.getCurrentPlayer());
        try {
            this.game.getCurrentCard().acceptPaymentAndReward(this.game.getCurrentPlayer());
        } catch (Exception e) {
            assertTrue(false);
            throw new RuntimeException(e);
        }

        // rimuove l'equipaggio necessario
        try {
            this.game.getCurrentCard().removeAstro(8,8);
            this.game.getCurrentCard().removeAstro(8,8);
            this.game.getCurrentCard().removeAstro(8,9);
        } catch (Exception e) {
            assertTrue(false);
            throw new RuntimeException(e);
        }

        // NUOVE POSIZIONI:
        // Tommaso: 1
        // Riccardo: 2
        // Mattia: 4 -> 24 (-1)
        // Filippo: 7

        // passa in automatico alla nuova carta da pescare, il leader è comunque il player4

        this.game.getFirstCard(player4); // se non è il player da errore
        assertEquals("AbandonedStation", this.game.getCurrentCard().getName());

        // Il funzionamento nel check turn è come quella precedente. Il player 4 accetta questa volta

        try {
            this.game.getCurrentCard().accept(player4);

            // chiamo subito stop effect, ho già testato lo scarico di risorse interno alla carta
            this.game.getCurrentCard().stopEffect(player4);
        } catch (Exception e) {
            assertTrue(false);
            throw new RuntimeException(e);
        }

        // NUOVE POSIZIONI:
        // Tommaso: 1
        // Riccardo: 2
        // Mattia: 24 (-1)
        // Filippo: 7 -> 5

        // il leader rimane comunque filippo
        this.game.getFirstCard(player4); // se non è il player da errore
        assertEquals("Epidemy", this.game.getCurrentCard().getName());

        // In questa carta solo il player 4 viene penalizzato perché ha due cabine interconnesse.
        // Il player3 li aveva usati prima.

        // la carta esegue il suo flusso in automatico per tutti

        assertEquals(1, player4.getShipBoard().getComponent(8, 8).getInhabitants().size());
        assertEquals(1, player4.getShipBoard().getComponent(8, 9).getInhabitants().size());

        // NUOVE POSIZIONI:
        // Tommaso: 1
        // Riccardo: 2
        // Mattia: 24 (-1)
        // Filippo: 5

        // il leader rimane Filippo
        this.game.getFirstCard(player4); // se non è il player da errore
        assertEquals("OpenSpace", this.game.getCurrentCard().getName());

        // Prima devo scegliere quali motori doppi attivare, poi il flusso avviene in automatico.
        // Presuppongo che il player1 abbia un motore doppio e lo attivi, mentre il player 2 non lo attivi
        // Hanno tutti potenza 1 tranne i player 2 che ha potenza 3

        // il player 4 non ha motori doppi, l'avanzamento avviene in automatico

        // il player 2 ha un motore doppio, manda la decline
        try {
            this.game.getCurrentCard().declineEnginePower(8,6);
        } catch (Exception e) {
            assertTrue(false);
            throw new RuntimeException(e);
        }

        // il player 1 ha un motore doppio, manda la accept e la rimozione della batteria
        try {
            this.game.getCurrentCard().acceptEnginePower(8,6);
            this.game.getCurrentCard().removeBattery(4,7, player1);
        } catch (Exception e) {
            assertTrue(false);
            throw new RuntimeException(e);
        }

        // Qui dovrebbe eseguire il player3, cioè Mattia, in modo analogo al player4

        // NUOVE POSIZIONI:
        // Tommaso: 1 -> 5
        // Riccardo: 2 -> 4
        // Mattia: 24 (-1) -> 1
        // Filippo: 5 -> 6

        // controllo le posizioni e che il player1 abbia rimosso la batteria
        assertEquals(19, player1.getShipBoard().getTotalBattery());
        try {
            assertEquals(5, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
            assertEquals(4, this.game.getFlightBoard().getRocketPosition(player2.getRocket()));
            assertEquals(1, this.game.getFlightBoard().getRocketPosition(player3.getRocket()));
            assertEquals(6, this.game.getFlightBoard().getRocketPosition(player4.getRocket()));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        // Il leader rimane filippo
        this.game.getFirstCard(player4); // se non è il player da errore
        assertEquals("Planets", this.game.getCurrentCard().getName());


    }

    @Test
    void testSecondDeck() {


    }




}