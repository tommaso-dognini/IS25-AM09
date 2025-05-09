//package it.polimi.ingsw.is25am09.Game;
//
//import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
//import it.polimi.ingsw.is25am09.Model.Cards.*;
//import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
//import it.polimi.ingsw.is25am09.Model.Game.Game;
//import it.polimi.ingsw.is25am09.Model.Game.PersistenceUtils;
//import it.polimi.ingsw.is25am09.Model.Player.Player;
//import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
//import it.polimi.ingsw.is25am09.PhysicalComponents.DiceTest;
//
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.io.TempDir;
//
//import java.io.File;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class GamePersistenceTest {
//
//    @TempDir
//    Path tempDir;
//
//    private Game game;
//    private Deck deck;
//    private List<Card> cardsList = new ArrayList<>();
//    private Card abandonedShipCard;
//    private Card epidemyCard;
//    private Card openSpaceCard;
//    private Card planetsCard;
//    private Card warZoneCard;
//    private Map<Planet, Player> planetsMap;
//    private Planet planet1;
//    private Planet planet2;
//    private Map<ResourceType, Integer> map4 = new HashMap<>();
//    private Map<ResourceType, Integer> rewardMap = new HashMap<>();
//    private WarZoneLine[] warZoneLines = new WarZoneLine[] {
//            WarZoneLine.LESSCREWMAN,
//            WarZoneLine.LESSENGINEPOWER,
//            WarZoneLine.LESSFIREPOWER,
//    };
//    private PenaltyLine[] penaltyLines = new PenaltyLine[] {
//            PenaltyLine.RESOURCESLOSS,
//            PenaltyLine.CREWLOSS,
//            PenaltyLine.SHOT
//    };
//    private int[] penaltyValues = new int[] {5, 1, 3};
//    private List<Shot> shots = new ArrayList<>();
//    private Shot shot1;
//    private Shot shot2;
//
//    private Player player1;
//    private ShipBoard shipBoard1;
//    private Player player2;
//    private ShipBoard shipBoard2;
//    private Map<Side, Integer> connectorsMap;
//    private ShipComponent shipComponent;
//    private int width = 7;
//    private int height = 5;
//    private int xOffset = 4;
//    private int yOffset = 5;
//    private String savedFilePath;
//
//    @BeforeEach
//    void setUp() {
//        // Set temporary save directory
//        System.setProperty("save.directory", tempDir.toString());
//
//        this.game = new Game();
//        this.game.setState(this.game.getStatesMap().get("WAITING"));
//
//        try {
//            this.game.addPlayer("Alice");
//            this.game.addPlayer("Bob");
//
//            player1 = this.game.getPlayers().get(0);
//            player2 = this.game.getPlayers().get(1);
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        try {
//            this.game.getFlightBoard().initRocketPositions(player1.getRocket());
//            this.game.getFlightBoard().initRocketPositions(player2.getRocket());
//        } catch (Exception e) {
//            System.out.println(e);
//        }
//
//        // Create ship components
//        this.connectorsMap = new HashMap<>();
//        this.connectorsMap.put(Side.NORTH, 3);
//        this.connectorsMap.put(Side.WEST, 3);
//        this.connectorsMap.put(Side.SOUTH, 3);
//        this.connectorsMap.put(Side.EAST, 3);
//        this.shipComponent = new ShipComponent(connectorsMap);
//
//        // Setup shipboards
//        this.shipBoard1 = player1.getShipBoard();
//        this.shipBoard2 = player2.getShipBoard();
//
//        try {
//            // Place components on player1's board
//            for (int i = 0; i < width; i++) {
//                for (int j = 0; j < height; j++) {
//                    if (shipBoard1.isUsableCoordinates(xOffset + i, yOffset + j)) {
//                        shipBoard1.placeComponent(shipComponent, xOffset + i, yOffset + j);
//                        assertEquals(shipComponent, shipBoard1.getComponent(xOffset + i, yOffset + j));
//                    }
//                }
//            }
//
//            // Place components on player2's board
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
//        // Setup cards
//        map4.put(ResourceType.RED, 3);
//        map4.put(ResourceType.BLUE, 3);
//        map4.put(ResourceType.GREEN, 1);
//        map4.put(ResourceType.YELLOW, 1);
//
//        rewardMap.put(ResourceType.BLUE, 0);
//        rewardMap.put(ResourceType.RED, 0);
//        rewardMap.put(ResourceType.GREEN, 0);
//        rewardMap.put(ResourceType.YELLOW, 0);
//
//        shot1 = new Shot(0, Side.NORTH);
//        shot2 = new Shot(0, Side.EAST);
//        shots.add(shot1);
//        shots.add(shot2);
//
//        abandonedShipCard = new AbandonedShipCard("AbandonedShip", 2, true, game, 2, 3, 3);
//        epidemyCard = new EpidemyCard("Epidemy", 2, true, game, 1);
//        openSpaceCard = new OpenSpaceCard("OpenSpace", 2, true, game, 1);
//        planetsCard = new PlanetsCard("Planets", 2, true, game, 1);
//        warZoneCard = new WarZoneCard("WarZone", 2, true, game, 1,
//                warZoneLines, penaltyLines, penaltyValues, shots);
//
//        planetsMap = new HashMap<>();
//        planet1 = new Planet(new HashMap<>());
//        planet2 = new Planet(new HashMap<>());
//        planetsMap.put(planet1, null);
//        planetsMap.put(planet2, null);
//        planetsCard.setPlanetsMap(planetsMap);
//
//        cardsList.add(abandonedShipCard);
//        cardsList.add(epidemyCard);
//        cardsList.add(openSpaceCard);
//        cardsList.add(planetsCard);
//        cardsList.add(warZoneCard);
//
//        this.deck = new Deck(cardsList, game);
//        this.game.setDeck(deck);
//    }
//
////    @AfterEach
////    void cleanUp() {
////        // Clean up saved files
////        if (savedFilePath != null) {
////            try {
////                Files.deleteIfExists(Paths.get(savedFilePath));
////            } catch (Exception e) {
////                System.out.println("Failed to delete test file: " + e.getMessage());
////            }
////        }
////    }
//
//    @Test
//    void testPersistenceBasicSaveLoad() {
//        // Save game state
//        savedFilePath = game.saveGameState("test_basic_save");
//        assertNotNull(savedFilePath, "Save file should be created");
//        assertTrue(Files.exists(Paths.get(savedFilePath)), "Save file should exist");
//
//        // Load game state
//        boolean loadSuccess = game.loadGameState(savedFilePath);
//        assertTrue(loadSuccess, "Game state should load successfully");
//    }
//
//    @Test
//    void testPersistencePlayerAttributes() {
//        // Set some player attributes
//        player1.setNumCosmicCredits(10);
//        player2.setNumCosmicCredits(15);
//
//        // Save game state
//        savedFilePath = game.saveGameState("test_player_attrs");
//
//        // Modify player attributes
//        player1.setNumCosmicCredits(5);
//        player2.setNumCosmicCredits(7);
//
//        // Load game state
//        game.loadGameState(savedFilePath);
//
//        // Verify attributes are restored
//        assertEquals(10, player1.getNumCosmicCredits(), "Player1's cosmic credits should be restored");
//        assertEquals(15, player2.getNumCosmicCredits(), "Player2's cosmic credits should be restored");
//    }
//
//    @Test
//    void testPersistenceGameState() {
//        // Initial state is WAITING
//        assertEquals("WAITING", game.getState().getClass().getSimpleName());
//
//        // Change state to ASSEMBLING
//        game.setState(game.getStatesMap().get("ASSEMBLING"));
//
//        // Save game state
//        savedFilePath = game.saveGameState("test_game_state");
//
//        // Change state to DRAWING
//        game.setState(game.getStatesMap().get("DRAWING"));
//        assertEquals("DRAWING", game.getState().getClass().getSimpleName());
//
//        // Load game state
//        game.loadGameState(savedFilePath);
//
//        // Verify state is restored
//        assertEquals("ASSEMBLING", game.getState().getClass().getSimpleName(), "Game state should be restored to ASSEMBLING");
//    }
//
//    @Test
//    void testPersistenceCurrentCard() {
//        // Set current card
//        game.setCurrentCard(abandonedShipCard);
//
//        // Save game state
//        savedFilePath = game.saveGameState("test_current_card");
//
//        // Change current card
//        game.setCurrentCard(epidemyCard);
//        assertEquals("Epidemy", game.getCurrentCard().getName());
//
//        // Load game state
//        game.loadGameState(savedFilePath);
//
//        // Verify current card is restored
//        assertEquals("AbandonedShip", game.getCurrentCard().getName(), "Current card should be restored");
//    }
//
//    @Test
//    void testPersistenceShipComponents() {
//        // Create special components
//        ShipComponent battery = new EnergyHolderComponent(connectorsMap, 20, 20);
//        battery.fillBattery();
//
//        List<InhabitantsType> cabinInhabitants = new ArrayList<>();
//        ShipComponent cabin = new CabinComponent(connectorsMap, cabinInhabitants);
//        try {
//            cabin.addAnAstroDude(InhabitantsType.NORMAL);
//            cabin.addAnAstroDude(InhabitantsType.NORMAL);
//        } catch (Exception e) {
//            fail("Failed to add inhabitants: " + e.getMessage());
//        }
//
//        // Place components on player1's board
//        try {
//            shipBoard1.removeComponent(xOffset, yOffset);
//            shipBoard1.removeComponent(xOffset + 1, yOffset);
//
//            shipBoard1.placeComponent(battery, xOffset, yOffset);
//            shipBoard1.placeComponent(cabin, xOffset + 1, yOffset);
//
//            assertEquals(20, ((EnergyHolderComponent)shipBoard1.getComponent(xOffset, yOffset)).getNumOfBatteries());
//            assertEquals(2, shipBoard1.getComponent(xOffset + 1, yOffset).getInhabitants().size());
//        } catch (Exception e) {
//            fail("Failed to place components: " + e.getMessage());
//        }
//
//        // Save game state
//        savedFilePath = game.saveGameState("test_ship_components");
//
//        // Modify components
//        try {
//            ((EnergyHolderComponent)shipBoard1.getComponent(xOffset, yOffset)).useBattery();
//            shipBoard1.getComponent(xOffset + 1, yOffset).removeAnAstroDude();
//
//            assertEquals(19, ((EnergyHolderComponent)shipBoard1.getComponent(xOffset, yOffset)).getNumOfBatteries());
//            assertEquals(1, shipBoard1.getComponent(xOffset + 1, yOffset).getInhabitants().size());
//        } catch (Exception e) {
//            fail("Failed to modify components: " + e.getMessage());
//        }
//
//        // Load game state
//        game.loadGameState(savedFilePath);
//
//        // Verify components are restored
//        try {
//            assertEquals(20, ((EnergyHolderComponent)shipBoard1.getComponent(xOffset, yOffset)).getNumOfBatteries(),
//                    "Battery level should be restored");
//            assertEquals(2, shipBoard1.getComponent(xOffset + 1, yOffset).getInhabitants().size(),
//                    "Cabin inhabitants should be restored");
//        } catch (Exception e) {
//            fail("Failed to verify components: " + e.getMessage());
//        }
//    }
//
//    @Test
//    void testPersistenceFlightBoardPositions() {
//        try {
//            // Set initial positions
//            game.getFlightBoard().moveRocket(player1.getRocket(), 5);
//            game.getFlightBoard().moveRocket(player2.getRocket(), 10);
//
//            // Save game state
//            savedFilePath = game.saveGameState("test_flight_positions");
//
//            // Change positions
//            game.getFlightBoard().moveRocket(player1.getRocket(), 3);
//            game.getFlightBoard().moveRocket(player2.getRocket(), 2);
//
//            assertEquals(8, game.getFlightBoard().getRocketPosition(player1.getRocket()));
//            assertEquals(12, game.getFlightBoard().getRocketPosition(player2.getRocket()));
//
//            // Load game state
//            game.loadGameState(savedFilePath);
//
//            // Verify positions are restored
//            assertEquals(5, game.getFlightBoard().getRocketPosition(player1.getRocket()),
//                    "Player1's rocket position should be restored");
//            assertEquals(10, game.getFlightBoard().getRocketPosition(player2.getRocket()),
//                    "Player2's rocket position should be restored");
//        } catch (Exception e) {
//            fail("Flight board position test failed: " + e.getMessage());
//        }
//    }
//
//    @Test
//    void testPersistenceWithGameplaySequence() {
//        // Setup the game for a full scenario test
//        game.setState(game.getStatesMap().get("DRAWING"));
//        game.setCurrentPlayer(player1);
//
//        // Get first card and apply its effect
//        game.getFirstCard(player1);
//        assertEquals("AbandonedShip", game.getCurrentCard().getName());
//
//        try {
//            // Player1 accepts the card's reward
//            game.getCurrentCard().acceptPaymentAndReward(player1);
//            assertEquals(3, player1.getNumCosmicCredits());
//
//            // Save state in the middle of gameplay
//            savedFilePath = game.saveGameState("test_gameplay_sequence");
//
//            // Continue gameplay - player2 declines
//            game.getCurrentCard().decline(player2);
//
//            // Get next card
//            game.getFirstCard(player1);
//            assertEquals("Epidemy", game.getCurrentCard().getName());
//
//            // Load saved state
//            game.loadGameState(savedFilePath);
//
//            // Verify we're back at the previous state
//            assertEquals("AbandonedShip", game.getCurrentCard().getName());
//            assertEquals(3, player1.getNumCosmicCredits());
//            assertEquals(player2, game.getCurrentPlayer());
//
//            // Confirm we can continue gameplay from the loaded state
//            game.getCurrentCard().decline(player2);
//
//            // Check that the game processes correctly after loading
//            game.getFirstCard(player1);
//            assertEquals("Epidemy", game.getCurrentCard().getName());
//        } catch (Exception e) {
//            fail("Gameplay sequence test failed: " + e.getMessage());
//        }
//    }
//
//    @Test
//    void testAutomaticSaveOnStateChange() {
//        // Enable auto-save with smaller frequency for testing
//        // This would normally be set in Game constructor
//        try {
//            // Use reflection to set the private field
//            java.lang.reflect.Field autosaveFrequencyField = Game.class.getDeclaredField("autosaveFrequency");
//            autosaveFrequencyField.setAccessible(true);
//            autosaveFrequencyField.set(game, 1); // Set to save after each action
//        } catch (Exception e) {
//            fail("Failed to set autosaveFrequency: " + e.getMessage());
//        }
//
//        // Count initial saves
//        String[] initialSaves = game.listSaveFiles();
//        int initialSaveCount = initialSaves.length;
//
//        // Trigger state change to cause auto-save
//        game.setState(game.getStatesMap().get("ASSEMBLING"));
//
//        // Check if a new save was created
//        String[] newSaves = game.listSaveFiles();
//        assertTrue(newSaves.length > initialSaveCount, "A new save file should be created on state change");
//    }
//
//    @Test
//    void testRecoveryFromError() {
//        // Setup initial game state
//        player1.setNumCosmicCredits(25);
//        game.setState(game.getStatesMap().get("ASSEMBLING"));
//
//        // Save state
//        savedFilePath = game.saveGameState("test_error_recovery");
//
//        // Simulate error by changing state and attributes
//        player1.setNumCosmicCredits(0);
//        game.setState(game.getStatesMap().get("DRAWING"));
//
//        // Attempt recovery
//        boolean recovered = game.recoverFromError();
//
//        // Verify recovery worked
//        assertTrue(recovered, "Recovery should succeed");
//        assertEquals(25, player1.getNumCosmicCredits(), "Player credits should be restored");
//        assertEquals("ASSEMBLING", game.getState().getClass().getSimpleName(), "Game state should be restored");
//    }
//
//    @Test
//    void testNewestSaveFile() {
//        // Create multiple save files
//        game.saveGameState("test_save_1");
//
//        // Small delay to ensure different timestamps
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//
//        String secondSave = game.saveGameState("test_save_2");
//
//        // Get newest save
//        String newestSave = game.getNewestSaveFile();
//
//        // Verify the newest save is returned
//        assertEquals(secondSave, newestSave, "Should return the most recent save file");
//    }
//
//    @Test
//    void testSaveDirExistence() {
//        // Verify save directory exists
//        Path saveDir = Paths.get(PersistenceUtils.getDefaultSaveDirectory());
//        assertTrue(Files.exists(saveDir), "Save directory should exist");
//    }
//
//    @Test
//    void testSaveFileNaming() {
//        // Check if save files follow the correct naming convention
//        String fileName = game.saveGameState("test_naming");
//        assertTrue(fileName.contains("gamestate_"), "Filename should start with gamestate_");
//        assertTrue(fileName.contains("test_naming"), "Filename should contain the state name");
//        assertTrue(fileName.endsWith(".json"), "Filename should end with .json");
//    }
//}