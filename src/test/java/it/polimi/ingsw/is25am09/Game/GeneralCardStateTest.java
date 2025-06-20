//package it.polimi.ingsw.is25am09.Game;
//
//import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
//import it.polimi.ingsw.is25am09.Model.Cards.*;
//import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
//import it.polimi.ingsw.is25am09.Model.Game.Game;
//import it.polimi.ingsw.is25am09.Model.Player.Player;
//import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
//import it.polimi.ingsw.is25am09.PhysicalComponents.DiceTest;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import static org.junit.jupiter.api.Assertions.*;
//
//class GeneralCardStateTest {
//
//    Game game;
//    Deck deck1;
//    Deck deck2;
//    List<Card> cardsList1 = new ArrayList<>();
//    List<Card> cardsList2 = new ArrayList<>();
//    Card abandonedShipCard;
//    Card abandonedStationCard;
//    Card epidemyCard;
//    Card meteorShowerCard;
//    Card openSpaceCard;
//    Card piratesCard;
//    Card planetsCard;
//    Card slaversCard;
//    Card smugglersCard;
//    Card starDustCard;
//    Card warZoneCard;
//    Map<Planet, Player> planetsMap;
//    Planet planet1;
//    Planet planet2;
//
//    // ---variables---
//    Map<ResourceType, Integer> map4 = new HashMap();
//    List<Meteor> meteors = new ArrayList<>();
//    Meteor met1;
//    Meteor met2;
//    Meteor met3;
//    List<Shot> shots = new ArrayList<>();
//    Shot shot1;
//    Shot shot2;
//    Shot shot3;
//    Map<ResourceType, Integer> rewardMap = new HashMap<>();
//    WarZoneLine[] warZoneLines = new WarZoneLine[] {
//            WarZoneLine.LESSCREWMAN,
//            WarZoneLine.LESSENGINEPOWER,
//            WarZoneLine.LESSFIREPOWER,
//    };
//    PenaltyLine[] penaltyLines = new PenaltyLine[] {
//            PenaltyLine.RESOURCESLOSS,
//            PenaltyLine.CREWLOSS,
//            PenaltyLine.SHOT
//    };
//    int[] penaltyValues = new int[] {5, 1, 3};
//    // ---End variables---
//
//    DiceTest dice;
//    Player player1;
//    ShipBoard shipBoard1;
//    Player player2;
//    ShipBoard shipBoard2;
//    Player player3;
//    ShipBoard shipBoard3;
//    Player player4;
//    ShipBoard shipBoard4;
//    Card currentCard;
//    Map<Side, Integer> connectorsMap;
//    ShipComponent shipComponent;
//    int width = 7;
//    int height = 5;
//    int xOffset = 4;
//    int yOffset = 5;
//
//    @BeforeEach
//    void setUp() {
//        this.game = new Game("", null, 2);
//        this.game.setState(this.game.getStatesMap().get("WAITING"));
//        {
//            try {
//                this.game.addPlayer("Tommaso");
//                this.game.addPlayer("Riccardo");
//                this.game.addPlayer("Mattia");
//                this.game.addPlayer("Filippo");
//
//                player1 = this.game.getPlayers().get(0);
//                player2 = this.game.getPlayers().get(1);
//                player3 = this.game.getPlayers().get(2);
//                player4 = this.game.getPlayers().get(3);
//            } catch (Exception e) {
//                System.out.println(e);
//            }
//        }
//        try {
//            this.game.getFlightBoard().initRocketPositions(player1.getRocket());
//            this.game.getFlightBoard().initRocketPositions(player2.getRocket());
//            this.game.getFlightBoard().initRocketPositions(player3.getRocket());
//            this.game.getFlightBoard().initRocketPositions(player4.getRocket());
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        // create some components
//        this.connectorsMap = new HashMap<>();
//        this.connectorsMap.put(Side.NORTH, 3);
//        this.connectorsMap.put(Side.WEST, 3);
//        this.connectorsMap.put(Side.SOUTH, 3);
//        this.connectorsMap.put(Side.EAST, 3);
//        this.shipComponent = new ShipComponent(connectorsMap, "", false);
//
//
//        this.shipBoard1 = player1.getShipBoard();
//
//        // create the shipboard
//        try {
//            for (int i = 0; i < width; i++) {
//                for (int j = 0; j < height; j++) {
//                    if (shipBoard1.isUsableCoordinates(xOffset + i, yOffset + j)) {
//                        shipBoard1.placeComponent(shipComponent, xOffset + i, yOffset + j);
//                        assertEquals(shipComponent, shipBoard1.getComponent(xOffset + i, yOffset + j));
//                    }
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//
//        this.shipBoard4 = player4.getShipBoard();
//
//        // create the shipboard
//        try {
//            for (int i = 0; i < width; i++) {
//                for (int j = 0; j < height; j++) {
//                    if (shipBoard4.isUsableCoordinates(xOffset + i, yOffset + j)) {
//                        shipBoard4.placeComponent(shipComponent, xOffset + i, yOffset + j);
//                        assertEquals(shipComponent, shipBoard4.getComponent(xOffset + i, yOffset + j));
//                    }
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//
//        this.shipBoard2 = player2.getShipBoard();
//
//        // create the shipboard
//        try {
//            for (int i = 0; i < width; i++) {
//                for (int j = 0; j < height; j++) {
//                    if (shipBoard2.isUsableCoordinates(xOffset + i, yOffset + j)) {
//                        shipBoard2.placeComponent(shipComponent, xOffset + i, yOffset + j);
//                        assertEquals(shipComponent, shipBoard2.getComponent(xOffset + i, yOffset + j));
//                    }
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//
//        this.shipBoard3 = player3.getShipBoard();
//
//        // create the shipboard
//        try {
//            for (int i = 0; i < width; i++) {
//                for (int j = 0; j < height; j++) {
//                    if (shipBoard3.isUsableCoordinates(xOffset + i, yOffset + j)) {
//                        shipBoard3.placeComponent(shipComponent, xOffset + i, yOffset + j);
//                        assertEquals(shipComponent, shipBoard3.getComponent(xOffset + i, yOffset + j));
//                    }
//                }
//            }
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        // ---variables---
//        map4.put(ResourceType.RED, 3);
//        map4.put(ResourceType.BLUE, 3);
//        map4.put(ResourceType.GREEN, 1);
//        map4.put(ResourceType.YELLOW, 1);
//
//        met1 = new Meteor(0, Side.NORTH);
//        met2 = new Meteor(1, Side.EAST);
//        // ...new meteors...
//        meteors.add(met1);
//        meteors.add(met2);
//
//        shot1 = new Shot(0, Side.NORTH);
//        shot2 = new Shot(0, Side.NORTH);
//        // ...new shots...
//        shots.add(shot1);
//        shots.add(shot2);
//
//        rewardMap.put(ResourceType.BLUE, 0);
//        rewardMap.put(ResourceType.RED, 0);
//        rewardMap.put(ResourceType.GREEN, 0);
//        rewardMap.put(ResourceType.YELLOW, 0);
//        // ---End variables---
//
//        game.setState(game.getStatesMap().get("DRAWING"));
//        abandonedShipCard = new AbandonedShipCard("AbandonedShip", 2, true, game, 2, "",3, 3);
//        abandonedStationCard = new AbandonedStationCard("AbandonedStation", 2, true, game, 2, "",2, map4);
//        epidemyCard = new EpidemyCard("Epidemy", 2, true, game, 1, "");
//        meteorShowerCard = new MeteorShowerCard("MeteorShower", 3, false, game, 2, "",meteors);
//        openSpaceCard = new OpenSpaceCard("OpenSpace", 2, true, game, 1, "");
//        piratesCard = new PiratesCard("Pirates", 3, false, game, 2, "",5, 6, shots);
//        planetsCard = new PlanetsCard("Planets", 2, true, game, 1, "");
//        slaversCard = new SlaversCard("Slavers", 2, false, game, 2, "",5, 0, 1);
//        smugglersCard = new SmugglersCard("Smugglers", 2, true, game, 1, "",5, 1, rewardMap);
//        starDustCard = new StarDustCard("StarDust", 2, true, game, 1, "");
//        warZoneCard = new WarZoneCard("WarZone", 2, true, game, 1,"",
//                warZoneLines, penaltyLines, penaltyValues, shots);
//
//        planetsMap = new HashMap<>();
//        planet1 = new Planet(new HashMap<>());
//        planet2 = new Planet(new HashMap<>());
//        planetsMap.put(planet1, null);
//        planetsMap.put(planet2, null);
//        planetsCard.setPlanetsMap(planetsMap);
//
//        cardsList1.add(abandonedShipCard);
//        cardsList1.add(abandonedStationCard);
//        cardsList1.add(epidemyCard);
//        cardsList2.add(meteorShowerCard);
//        cardsList1.add(openSpaceCard);
//        cardsList2.add(piratesCard);
//        cardsList1.add(planetsCard);
//        cardsList2.add(slaversCard);
//        cardsList2.add(smugglersCard);
//        cardsList2.add(starDustCard);
//        cardsList1.add(warZoneCard);
//        this.deck1 = new Deck(cardsList1, game);
//        this.deck2 = new Deck(cardsList2, game);
//
//    }
//
//    @Test
//    void testFirstDeck() {
//        this.game.setDeck(deck1);
//
//        // configurazioni shipboard che userò nel test
//
//
//        // COMPONENTS
//
//
//        // player4
//        List<InhabitantsType> list1_player4 = new ArrayList<>();
//        ShipComponent cabin1_player4 = new CabinComponent(connectorsMap,"", false, list1_player4);
//        try {
//            cabin1_player4.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player4.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        List<InhabitantsType> list2_player4 = new ArrayList<>();
//        ShipComponent cabin2_player4 = new CabinComponent(connectorsMap, "", false, list2_player4);
//        try {
//            cabin2_player4.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin2_player4.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent engine1_player4 = new EngineComponent(connectorsMap, "", false);
//
//        ShipComponent battery_player4 = new EnergyHolderComponent(connectorsMap, "", false,20, 20);
//        battery_player4.fillBattery();
//
//        ShipComponent cannon_player4 = new DoubleCannonComponent(connectorsMap, "", false);
//        cannon_player4.setPointing(Side.EAST);
//
//
//        // player3
//        List<InhabitantsType> list1_player3 = new ArrayList<>();
//        ShipComponent cabin1_player3 = new CabinComponent(connectorsMap, "", false,list1_player3);
//        try {
//            cabin1_player3.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player3.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        List<InhabitantsType> list2_player3 = new ArrayList<>();
//        ShipComponent cabin2_player3 = new CabinComponent(connectorsMap,"", false, list2_player3);
//        try {
//            cabin2_player3.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin2_player3.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent engine1_player3 = new EngineComponent(connectorsMap,"", false);
//
//        ShipComponent battery_player3 = new EnergyHolderComponent(connectorsMap, "", false,20, 20);
//        battery_player3.fillBattery();
//
//        Map<ResourceType, Integer> map1_player3 = new HashMap<>();
//        ShipComponent hold_player3 = new SpecialHoldComponent(connectorsMap, "", false,20, map1_player3);
//
//        try {
//            hold_player3.addResources(ResourceType.YELLOW, 5);
//            hold_player3.addResources(ResourceType.RED, 1);
//            hold_player3.addResources(ResourceType.GREEN, 4);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//
//        // player2
//        ShipComponent engine1_player2 = new EngineComponent(connectorsMap, "", false);
//        ShipComponent engine2_player2 = new DoubleEngineComponent(connectorsMap, "", false);
//
//        ShipComponent battery_player2 = new EnergyHolderComponent(connectorsMap, "", false,20, 20);
//        battery_player2.fillBattery();
//
//        List<InhabitantsType> list1_player2 = new ArrayList<>();
//        ShipComponent cabin1_player2 = new CabinComponent(connectorsMap,"", false, list1_player2);
//        try {
//            cabin1_player2.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player2.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent cannon_player2 = new CannonComponent(connectorsMap,"", false);
//        cannon_player2.setPointing(Side.EAST);
//
//
//        // player1
//        ShipComponent engine1_player1 = new EngineComponent(connectorsMap,"", false);
//        ShipComponent engine2_player1 = new DoubleEngineComponent(connectorsMap,"", false);
//
//        ShipComponent battery_player1 = new EnergyHolderComponent(connectorsMap,"", false, 20, 20);
//        battery_player1.fillBattery();
//
//        List<InhabitantsType> list1_player1 = new ArrayList<>();
//        ShipComponent cabin1_player1 = new CabinComponent(connectorsMap, "", false,list1_player1);
//        try {
//            cabin1_player1.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player1.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent cannon_player1 = new CannonComponent(connectorsMap,"", false);
//        cannon_player1.setPointing(Side.NORTH);
//
//
//        // PLACE/REMOVE
//
//
//        try {
//            // remove 4
//            shipBoard4.removeComponent(4,7);
//            shipBoard4.removeComponent(8, 8);
//            shipBoard4.removeComponent(8, 9);
//            shipBoard4.removeComponent(8,7);
//            shipBoard4.removeComponent(9,8);
//
//            // place 4
//            shipBoard4.placeComponent(battery_player4, 4, 7);
//            shipBoard4.placeComponent(cabin1_player4, 8, 8);
//            shipBoard4.placeComponent(cabin2_player4, 8, 9);
//            shipBoard4.placeComponent(engine1_player4, 8, 7);
//            shipBoard4.placeComponent(cannon_player4, 9, 8);
//
//            // remove 3
//            shipBoard3.removeComponent(4,7);
//            shipBoard3.removeComponent(8, 8);
//            shipBoard3.removeComponent(8, 9);
//            shipBoard3.removeComponent(8,7);
//            shipBoard3.removeComponent(9,8);
//
//            // place 3
//            shipBoard3.placeComponent(battery_player3, 4, 7);
//            shipBoard3.placeComponent(cabin1_player3, 8, 8);
//            shipBoard3.placeComponent(cabin2_player3, 8, 9);
//            shipBoard3.placeComponent(engine1_player3, 8, 7);
//            shipBoard3.placeComponent(hold_player3, 9, 8);
//
//            // remove 2
//            shipBoard2.removeComponent(4,7);
//            shipBoard2.removeComponent(8,7);
//            shipBoard2.removeComponent(8, 6);
//            shipBoard2.removeComponent(8, 8);
//            shipBoard2.removeComponent(9,8);
//
//            // place 2
//            shipBoard2.placeComponent(battery_player2, 4, 7);
//            shipBoard2.placeComponent(engine1_player2, 8, 7);
//            shipBoard2.placeComponent(engine2_player2, 8, 6);
//            shipBoard2.placeComponent(cabin1_player2, 8, 8);
//            shipBoard2.placeComponent(cannon_player2, 9, 8);
//
//            // remove 1
//            shipBoard1.removeComponent(4,7);
//            shipBoard1.removeComponent(8,7);
//            shipBoard1.removeComponent(8,6);
//            shipBoard1.removeComponent(8, 8);
//            shipBoard1.removeComponent(9,8);
//
//            // place 1
//            shipBoard1.placeComponent(battery_player1, 4, 7);
//            shipBoard1.placeComponent(engine1_player1, 8, 7);
//            shipBoard1.placeComponent(engine2_player1, 8, 6);
//            shipBoard1.placeComponent(cabin1_player1, 8, 8);
//            shipBoard1.placeComponent(cannon_player1, 9, 8);
//
//        } catch (Exception e)
//        {
//            System.out.println(e);
//        }
//
//
//
//        // ---------- INIZIO ----------
//
//
//
//        // setto il current player poiché è la prima carta, il current player è il player 4
//        this.game.setCurrentPlayer(player4);
//
//        // setto lo stato a drawing per iniziare
//        this.game.setState(this.game.getStatesMap().get("DRAWING"));
//
//        // pesco la prima carta
//        this.game.getFirstCard(player4);
//        assertEquals("AbandonedShip", this.game.getCurrentCard().getName());
//
//        // prima carta: abandonedShipCard
//        // simulo che il primo giocatore rifiuti e che il secondo accetti e scambi qualche risorsa
//        try {
//            this.game.getCurrentCard().decline(this.game.getCurrentPlayer());
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // il currentplayer dovrebbe essere il 3, che accetta
//        assertEquals(player3, this.game.getCurrentPlayer());
//        try {
//            this.game.getCurrentCard().acceptPaymentAndReward(this.game.getCurrentPlayer());
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // rimuove l'equipaggio necessario
//        try {
//            this.game.getCurrentCard().removeAstro(8,8,player3);
//            this.game.getCurrentCard().removeAstro(8,8,player3);
//            this.game.getCurrentCard().removeAstro(8,9,player3);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // NUOVE POSIZIONI:
//        // Tommaso: 1
//        // Riccardo: 2
//        // Mattia: 4 -> 24 (-1)
//        // Filippo: 7
//
//        // passa in automatico alla nuova carta da pescare, il leader è comunque il player4
//
//        this.game.getFirstCard(player4); // se non è il player da errore
//        assertEquals("AbandonedStation", this.game.getCurrentCard().getName());
//
//        // Il funzionamento nel check turn è come quella precedente. Il player 4 accetta questa volta
//
//        try {
//            this.game.getCurrentCard().accept(player4);
//
//            // chiamo subito stop effect, ho già testato lo scarico di risorse interno alla carta
//            this.game.getCurrentCard().stopEffect(player4);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // NUOVE POSIZIONI:
//        // Tommaso: 1
//        // Riccardo: 2
//        // Mattia: 24 (-1)
//        // Filippo: 7 -> 5
//
//        // il leader rimane comunque filippo
//        this.game.getFirstCard(player4); // se non è il player da errore
//        assertEquals("Epidemy", this.game.getCurrentCard().getName());
//
//        // In questa carta solo il player 4 viene penalizzato perché ha due cabine interconnesse.
//        // Il player3 li aveva usati prima.
//
//        // la carta esegue il suo flusso in automatico per tutti
//
//        assertEquals(1, player4.getShipBoard().getComponent(8, 8).getInhabitants().size());
//        assertEquals(1, player4.getShipBoard().getComponent(8, 9).getInhabitants().size());
//
//        // NUOVE POSIZIONI:
//        // Tommaso: 1
//        // Riccardo: 2
//        // Mattia: 24 (-1)
//        // Filippo: 5
//
//        // il leader rimane Filippo
//        this.game.getFirstCard(player4); // se non è il player da errore
//        assertEquals("OpenSpace", this.game.getCurrentCard().getName());
//
//        // Prima devo scegliere quali motori doppi attivare, poi il flusso avviene in automatico.
//        // Presuppongo che il player1 abbia un motore doppio e lo attivi, mentre il player 2 non lo attivi
//        // Hanno tutti potenza 1 tranne il player 2 che ha potenza 3
//
//        // il player 4 non ha motori doppi, l'avanzamento avviene in automatico
//
//        // il player 2 ha un motore doppio, manda la decline
//        try {
//            this.game.getCurrentCard().declineEnginePower(8,6, player2);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // il player 1 ha un motore doppio, manda la accept e la rimozione della batteria
//        try {
//            this.game.getCurrentCard().acceptEnginePower(8,6, player1);
//            this.game.getCurrentCard().removeBattery(4,7, player1);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // Qui dovrebbe eseguire il player3, cioè Mattia, in modo analogo al player4
//
//        // NUOVE POSIZIONI:
//        // Tommaso: 1 -> 5
//        // Riccardo: 2 -> 4
//        // Mattia: 24 (-1) -> 1
//        // Filippo: 5 -> 6
//
//        // controllo le posizioni e che il player1 abbia rimosso la batteria
//        assertEquals(19, player1.getShipBoard().getTotalBattery());
//        try {
//            assertEquals(5, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
//            assertEquals(4, this.game.getFlightBoard().getRocketPosition(player2.getRocket()));
//            assertEquals(1, this.game.getFlightBoard().getRocketPosition(player3.getRocket()));
//            assertEquals(6, this.game.getFlightBoard().getRocketPosition(player4.getRocket()));
//
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//
//        // Il leader rimane filippo
//        this.game.getFirstCard(player4); // se non è il player da errore
//        assertEquals("Planets", this.game.getCurrentCard().getName());
//
//        // Il player 4 atterra sul secondo pianeta
//        // non gestisco lo scambio di risorse poiché già testato
//        // il controllo del current player è interno alla carta
//        try {
//            this.game.getCurrentCard().choosePlanet(player4, 1);
//            this.game.getCurrentCard().stopEffect(player4);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // il player1 prova ad atterrare sul secondo, ma è già occupato, rifiuta
//        try {
//            this.game.getCurrentCard().choosePlanet(player1, 1);
//        } catch (Exception e) {
//            assertTrue(true);
//            System.out.println(e);
//        }
//
//        try {
//            this.game.getCurrentCard().decline(player1);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // anche il player 2 rifiuta
//
//        try {
//            this.game.getCurrentCard().decline(player2);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // il player3 atterra sul primo pianeta
//
//        try {
//            this.game.getCurrentCard().choosePlanet(player3, 0);
//            this.game.getCurrentCard().stopEffect(player3);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // NUOVE POSIZIONI:
//        // Tommaso: 5
//        // Riccardo: 4
//        // Mattia: 1 -> 23 (-1)
//        // Filippo: 6 -> 2
//
//        // Il nuovo leader è diventato Tommaso
//
//        try {
//            assertEquals(5, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
//            assertEquals(4, this.game.getFlightBoard().getRocketPosition(player2.getRocket()));
//            assertEquals(23, this.game.getFlightBoard().getRocketPosition(player3.getRocket()));
//            assertEquals(2, this.game.getFlightBoard().getRocketPosition(player4.getRocket()));
//
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        this.game.getFirstCard(player1); // se non è il player da errore
//        assertEquals("WarZone", this.game.getCurrentCard().getName());
//
//        // Queste sono le penalità della carta
//
////        WarZoneLine[] warZoneLines = new WarZoneLine[] {
////                WarZoneLine.LESSCREWMAN,
////                WarZoneLine.LESSENGINEPOWER,
////                WarZoneLine.LESSFIREPOWER,
////        };
////        PenaltyLine[] penaltyLines = new PenaltyLine[] {
////                PenaltyLine.RESOURCESLOSS,
////                PenaltyLine.CREWLOSS,
////                PenaltyLine.SHOT
////        };
////        int[] penaltyValues = new int[] {5, 2, 2};
//
//        // Lesscrewman: Mattia (player 3), ha 1 membro. Deve rimuovere 5 risorse
//        // LessEnginePower: da calcolare, da togliere 2 astronauti
//        // LessFirePower: da calcolare, da subire 2 colpi
//
//        // la prima penalità viene applicata in automatico, è solo da scegliere il componente da cui togliere
//        // le risorse
//
//        try {
//            this.game.getCurrentCard().removeResources(9, 8, ResourceType.RED, 1, player3);
//            this.game.getCurrentCard().removeResources(9, 8, ResourceType.YELLOW, 2, player3);
//            this.game.getCurrentCard().removeResources(9, 8, ResourceType.GREEN, 2, player3);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // Ora passa alla prossima penalità, va direttamente in activate
//
//        //Tommaso attiva il motore doppio
//
//        try {
//            this.game.getCurrentCard().acceptEnginePower(8, 6, player1);
//            this.game.getCurrentCard().removeBattery(4,7, player1);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // Riccardo ha un motore doppio, lo attiva
//        try {
//            this.game.getCurrentCard().acceptEnginePower(8, 6, player2);
//            this.game.getCurrentCard().removeBattery(4,7, player2);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // Filippo non ne ha, calcolato in automatico
//
//        // Mattia non ne ha, calcolato in automatico
//
//        // La penalità spetta a Filippo, più avanti nella FlightBoard
//
//        // Devo selezionare le cabine da cui togliere gli abitanti
//        try {
//            this.game.getCurrentCard().removeAstro(8,8,player4);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // Finito con la seconda penalità si passa alla terza
//
//        // Tommaso non ne ha -> potenza = 1
//
//        // Riccardo non ne ha -> potenza = 0.5
//
//        // Filippo fa la accept -> potenza = 1
//        try {
//            this.game.getCurrentCard().declineFirePower(9,8, player4);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // Mattia non ne ha -> potenza = 0
//
//        // Mattia perde e deve tirare due volte i dadi
//
//        dice = new DiceTest("dado", "dado", 6);
//
//        try {
//            this.game.getCurrentCard().rollShotDice(player3, dice);
//            this.game.getCurrentCard().rollShotDice(player3, dice);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // Subisce i colpi (non simulo lo shield poiché testato nella carta)
//
//        try {
//            this.game.getCurrentCard().applyEffect(player3);
//        } catch (Exception e) {
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        try {
//            this.game.getCurrentCard().applyEffect(player3);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//            throw new RuntimeException(e);
//        }
//
//        // Tutto è finito,
//        this.game.getFirstCard(player1); // se non è il player da errore
//        assertEquals(this.game.getStatesMap().get("REWARD"), this.game.getState());
//
//        // Non faccio assert per controllare se ha rimosso poiché appare scritto da terminale.
//        // Inoltre avevo già testato il funzionamento all'interno del test della carta
//    }
//
//    @Test
//    void testSecondDeck() {
//
//        this.game.setDeck(deck2);
//        dice = new DiceTest("dado", "dado", 6);
//
//        //-------------------------------------------SETTINGS-----------------------------------------------------------
//
//
//        // player4
//        List<InhabitantsType> list1_player4 = new ArrayList<>();
//        ShipComponent cabin1_player4 = new CabinComponent(connectorsMap, "", false,list1_player4);
//        try {
//            cabin1_player4.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player4.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        List<InhabitantsType> list2_player4 = new ArrayList<>();
//        ShipComponent cabin2_player4 = new CabinComponent(connectorsMap, "", false,list2_player4);
//        try {
//            cabin2_player4.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin2_player4.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent engine1_player4 = new EngineComponent(connectorsMap,"", false);
//
//        ShipComponent battery_player4 = new EnergyHolderComponent(connectorsMap, "", false,20, 20);
//        battery_player4.fillBattery();
//
//        ShipComponent cannon_player4 = new DoubleCannonComponent(connectorsMap,"", false);
//        cannon_player4.setPointing(Side.EAST);
//
//        ShipComponent shield_player4 = new ShieldComponent(connectorsMap, "", false,Side.NORTH);
//
//
//
//
//        // player3
//        List<InhabitantsType> list1_player3 = new ArrayList<>();
//        ShipComponent cabin1_player3 = new CabinComponent(connectorsMap, "", false,list1_player3);
//        try {
//            cabin1_player3.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player3.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent engine1_player3 = new EngineComponent(connectorsMap,"", false);
//
//        ShipComponent battery_player3 = new EnergyHolderComponent(connectorsMap, "", false,20, 20);
//        battery_player3.fillBattery();
//
//
//        Map<ResourceType, Integer> map1_player3 = new HashMap<>();
//        ShipComponent hold_player3 = new SpecialHoldComponent(connectorsMap, "", false,20, map1_player3);
//        ShipComponent cannon_player3 = new DoubleCannonComponent(connectorsMap,"", false);
//        cannon_player3.setPointing(Side.EAST);
//        ShipComponent shield_player3 = new ShieldComponent(connectorsMap,"", false, Side.NORTH);
//
//
//        try {
//            hold_player3.addResources(ResourceType.YELLOW, 5);
//            hold_player3.addResources(ResourceType.RED, 1);
//            hold_player3.addResources(ResourceType.GREEN, 4);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//
//        // player2
//        ShipComponent engine1_player2 = new EngineComponent(connectorsMap,"", false);
//        ShipComponent engine2_player2 = new DoubleEngineComponent(connectorsMap,"", false);
//
//        ShipComponent battery_player2 = new EnergyHolderComponent(connectorsMap, "", false,20, 20);
//        battery_player2.fillBattery();
//
//        List<InhabitantsType> list1_player2 = new ArrayList<>();
//        ShipComponent cabin1_player2 = new CabinComponent(connectorsMap,"", false, list1_player2);
//        try {
//            cabin1_player2.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player2.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent cannon_player2 = new DoubleCannonComponent(connectorsMap,"", false);
//        cannon_player2.setPointing(Side.EAST);
//        ShipComponent shield_player2 = new ShieldComponent(connectorsMap,"", false, Side.NORTH);
//
//
//
//        // player1
//        ShipComponent engine1_player1 = new EngineComponent(connectorsMap, "", false);
//        ShipComponent engine2_player1 = new DoubleEngineComponent(connectorsMap, "", false);
//
//        ShipComponent battery_player1 = new EnergyHolderComponent(connectorsMap, "", false,20, 20);
//        battery_player1.fillBattery();
//
//        List<InhabitantsType> list1_player1 = new ArrayList<>();
//        ShipComponent cabin1_player1 = new CabinComponent(connectorsMap, "", false,list1_player1);
//        try {
//            cabin1_player1.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin1_player1.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        ShipComponent cannon_player1 = new DoubleCannonComponent(connectorsMap,"", false);
//        cannon_player1.setPointing(Side.EAST);
//        ShipComponent shield_player1 = new ShieldComponent(connectorsMap, "", false,Side.NORTH);
//
//
//        // PLACE & REMOVE
//
//
//        try {
//            // remove 4
//            shipBoard4.removeComponent(4,7);
//            shipBoard4.removeComponent(8, 8);
//            shipBoard4.removeComponent(8, 9);
//            shipBoard4.removeComponent(8,7);
//            shipBoard4.removeComponent(9,8);
//            shipBoard4.removeComponent(8, 6);
//
//            // place 4
//            shipBoard4.placeComponent(battery_player4, 4, 7);
//            shipBoard4.placeComponent(cabin1_player4, 8, 8);
//            shipBoard4.placeComponent(cabin2_player4, 8, 9);
//            shipBoard4.placeComponent(engine1_player4, 8, 7);
//            shipBoard4.placeComponent(cannon_player4, 9, 8);
//            shipBoard4.placeComponent(shield_player4, 8, 6);
//
//            // remove 3
//            shipBoard3.removeComponent(4,7);
//            shipBoard3.removeComponent(8, 8);
//            shipBoard3.removeComponent(8, 9);
//            shipBoard3.removeComponent(8,7);
//            shipBoard3.removeComponent(9,8);
//            shipBoard3.removeComponent(8, 6);
//
//
//            // place 3
//            shipBoard3.placeComponent(battery_player3, 4, 7);
//            shipBoard3.placeComponent(cabin1_player3, 8, 8);
//            shipBoard3.placeComponent(hold_player3, 8, 9);
//            shipBoard3.placeComponent(engine1_player3, 8, 7);
//            shipBoard3.placeComponent(cannon_player3, 9, 8);
//            shipBoard3.placeComponent(shield_player3, 8, 6);
//
//
//            // remove 2
//            shipBoard2.removeComponent(4,7);
//            shipBoard2.removeComponent(8,7);
//            shipBoard2.removeComponent(8, 6);
//            shipBoard2.removeComponent(8, 8);
//            shipBoard2.removeComponent(9,8);
//            shipBoard2.removeComponent(9, 7);
//
//
//            // place 2
//            shipBoard2.placeComponent(battery_player2, 4, 7);
//            shipBoard2.placeComponent(engine1_player2, 8, 7);
//            shipBoard2.placeComponent(engine2_player2, 8, 6);
//            shipBoard2.placeComponent(cabin1_player2, 8, 8);
//            shipBoard2.placeComponent(cannon_player2, 9, 8);
//            shipBoard2.placeComponent(shield_player2, 9, 7);
//
//
//            // remove 1
//            shipBoard1.removeComponent(4,7);
//            shipBoard1.removeComponent(8,7);
//            shipBoard1.removeComponent(8,6);
//            shipBoard1.removeComponent(8, 8);
//            shipBoard1.removeComponent(9,8);
//            shipBoard1.removeComponent(9, 7);
//
//
//            // place 1
//            shipBoard1.placeComponent(battery_player1, 4, 7);
//            shipBoard1.placeComponent(engine1_player1, 8, 7);
//            shipBoard1.placeComponent(engine2_player1, 8, 6);
//            shipBoard1.placeComponent(cabin1_player1, 8, 8);
//            shipBoard1.placeComponent(cannon_player1, 9, 8);
//            shipBoard1.placeComponent(shield_player1, 9, 7);
//
//
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//
//
//        //---------------------------------------------SIMULAZIONE CARTE------------------------------------------------
//
//        // PARO TUTTI I COLPI, ALTRIMENTI POTREI PERDERE COMPONENTI CHE UTILIZZO POI NELLA SIMULAZIONE DELLE CARTE SUCCESSIVE
//
//        // TESTO SOLO IL FLUSSO DI GIOCO, NON IL FUNZIONAMENTO INTERNO DELLE CARTE (GIA' TESTATO)
//
//        this.game.setCurrentPlayer(player4);
//        this.game.setState(this.game.getStatesMap().get("DRAWING"));
//
//        // INITIAL ROCKET POSITIONS: PLAYER4:7, PLAYER3:4, PLAYER2:2, PLAYER1:1
//
//        // FIRST CARD: meteorShowerCard
//        this.game.getFirstCard(player4);
//        assertEquals("MeteorShower", this.game.getCurrentCard().getName());
//
//        try { // as many times as the number of meteors
//            meteorShowerCard.rollMeteorDice(player4, dice);
//            meteorShowerCard.rollMeteorDice(player4, dice);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        try {
//            meteorShowerCard.applyEffect(player4);
//            meteorShowerCard.activateShield(player4, 8, 6);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        try {
//            meteorShowerCard.removeBattery(4, 7, player4);
//            assertEquals(19, player4.getShipBoard().getTotalBattery());
//
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        try {
//            meteorShowerCard.applyEffect(player4);
//            meteorShowerCard.activateDoubleCannon(player4, 9, 8);
//            meteorShowerCard.removeBattery(4, 7, player4);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // player3's turn
//        try {
//            meteorShowerCard.applyEffect(player3);
//            meteorShowerCard.activateShield(player3, 8, 6);
//            meteorShowerCard.removeBattery(4, 7, player3);
//            meteorShowerCard.applyEffect(player3);
//            meteorShowerCard.activateDoubleCannon(player3, 9, 8);
//            meteorShowerCard.removeBattery(4, 7, player3);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // player2's turn
//        try {
//            meteorShowerCard.applyEffect(player2);
//            meteorShowerCard.activateShield(player2, 9, 7);
//            meteorShowerCard.removeBattery(4, 7, player2);
//            meteorShowerCard.applyEffect(player2);
//            meteorShowerCard.activateDoubleCannon(player2, 9, 8);
//            meteorShowerCard.removeBattery(4, 7, player2);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // player1's turn
//        try {
//            meteorShowerCard.applyEffect(player1);
//            meteorShowerCard.activateShield(player1, 9, 7);
//            meteorShowerCard.removeBattery(4, 7, player1);
//            meteorShowerCard.applyEffect(player1);
//            meteorShowerCard.activateDoubleCannon(player1, 9, 8);
//            meteorShowerCard.removeBattery(4, 7, player1);
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//
//        // SECOND CARD: piratesCard
//
//        // ROCKET POSITIONS: PLAYER4:7, PLAYER3:4, PLAYER2:2, PLAYER1:1
//        this.game.getFirstCard(player4);
//        assertEquals("Pirates", this.game.getCurrentCard().getName());
//
//        // tutti i player hanno cannoni doppi
//        try {
//            this.game.getCurrentCard().acceptFirePower(9, 8, player4);
//            this.game.getCurrentCard().removeBattery(4,7, player4);
//
//            this.game.getCurrentCard().declineFirePower(9, 8, player3);
//
//            this.game.getCurrentCard().declineFirePower(9, 8, player2);
//
//            this.game.getCurrentCard().declineFirePower(9, 8, player1);
//
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // tutti i player perdono a causa di mancanza di potenza di fuoco
//
//        // player4's turn
//        try { // il primo player perdente lancia i dadi
//            this.game.getCurrentCard().rollShotDice(player4, dice);
//            this.game.getCurrentCard().rollShotDice(player4, dice);
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        // solo small shot (tutti bloccabili)
//        try {
//            this.game.getCurrentCard().applyEffect(player4);
//            this.game.getCurrentCard().activateShield(player4, 8, 6);
//            this.game.getCurrentCard().removeBattery(4,7, player4);
//            this.game.getCurrentCard().applyEffect(player4);
//            this.game.getCurrentCard().activateShield(player4, 8, 6);
//            this.game.getCurrentCard().removeBattery(4,7, player4);
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        // player3's turn
//        try {
//            this.game.getCurrentCard().applyEffect(player3);
//            this.game.getCurrentCard().activateShield(player3, 8, 6);
//            this.game.getCurrentCard().removeBattery(4,7, player3);
//            this.game.getCurrentCard().applyEffect(player3);
//            this.game.getCurrentCard().activateShield(player3, 8, 6);
//            this.game.getCurrentCard().removeBattery(4,7, player3);
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        // player2's turn
//        try {
//            this.game.getCurrentCard().applyEffect(player2);
//            this.game.getCurrentCard().activateShield(player2, 9, 7);
//            this.game.getCurrentCard().removeBattery(4,7, player2);
//            this.game.getCurrentCard().applyEffect(player2);
//            this.game.getCurrentCard().activateShield(player2, 9, 7);
//            this.game.getCurrentCard().removeBattery(4,7, player2);
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        // player1's turn
//        try {
//            this.game.getCurrentCard().applyEffect(player1);
//            this.game.getCurrentCard().activateShield(player1, 9, 7);
//            this.game.getCurrentCard().removeBattery(4,7, player1);
//            this.game.getCurrentCard().applyEffect(player1);
//            this.game.getCurrentCard().activateShield(player1, 9, 7);
//            this.game.getCurrentCard().removeBattery(4,7, player1);
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//
//        // THIRD CARD: slaversCard
//
//        // ROCKET POSITIONS: PLAYER4:7, PLAYER3:4, PLAYER2:2, PLAYER1:1
//        this.game.getFirstCard(player4);
//        assertEquals("Slavers", this.game.getCurrentCard().getName());
//
//        // controllo le posizioni dei player
//        try {
//            assertEquals(7, this.game.getFlightBoard().getRocketPosition(player4.getRocket()));
//            assertEquals(4, this.game.getFlightBoard().getRocketPosition(player3.getRocket()));
//            assertEquals(2, this.game.getFlightBoard().getRocketPosition(player2.getRocket()));
//            assertEquals(1, this.game.getFlightBoard().getRocketPosition(player1.getRocket()));
//
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // tutti i player hanno cannoni doppi
//        try { // Slavers ha potenza di fuoco pari a 0, quindi perde contro player4
//            this.game.getCurrentCard().acceptFirePower(9, 8, player4);
//            this.game.getCurrentCard().removeBattery(4,7, player4);
//            this.game.getCurrentCard().acceptReward(player4);
//            assertEquals(5, this.game.getFlightBoard().getRocketPosition(player4.getRocket())); // 7 - 2 (dayToUse of Slavers)
//
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//
//        // FOURTH CARD: smugglersCard
//
//        // ROCKET POSITIONS: PLAYER4:5, PLAYER3:4, PLAYER2:2, PLAYER1:1
//        this.game.getFirstCard(player4);
//        assertEquals("Smugglers", this.game.getCurrentCard().getName());
//
//        // faccio pareggiare tutti i player con il nemico (potenza di fuoco nemico = 1, potenza di fuoco di un DoubleCannon che punta a EST = 1)
//        // tutti i player hanno cannoni doppi
//        try {
//            this.game.getCurrentCard().acceptFirePower(9, 8,player4);
//            this.game.getCurrentCard().removeBattery(4,7, player4);
//
//            this.game.getCurrentCard().acceptFirePower(9, 8, player3);
//            this.game.getCurrentCard().removeBattery(4,7, player3);
//
//            this.game.getCurrentCard().acceptFirePower(9, 8, player2);
//            this.game.getCurrentCard().removeBattery(4,7, player2);
//
//            this.game.getCurrentCard().acceptFirePower(9, 8, player1);
//            this.game.getCurrentCard().removeBattery(4,7, player1);
//
//        } catch (Exception e) {
//            System.out.println(e);
//            assertTrue(false);
//        }
//
//        // la carta finisce perchè pareggia con tutti i player
//
//
//
//        // FIFTH CARD: starDustCard
//
//
//
//    }
//
//
//
//
//}