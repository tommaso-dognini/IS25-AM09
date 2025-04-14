package it.polimi.ingsw.is25am09.Model.Game;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import it.polimi.ingsw.is25am09.Model.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Model.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Cards.*;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.*;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * GamePersistenceManager gestisce il salvataggio e il caricamento dello stato del gioco.
 * Utilizza DTO (Data Transfer Objects) per rappresentare lo stato del gioco.
 */
public class GamePersistenceManager {
    private final Game game;
    private final Gson gson;
    private final String saveDirectory;

    /**
     * Costruttore per GamePersistenceManager.
     *
     * @param game L'istanza del gioco per cui gestire la persistenza
     * @param saveDirectory La directory in cui salvare gli stati del gioco
     */
    public GamePersistenceManager(Game game, String saveDirectory) {
        this.game = game;
        this.saveDirectory = saveDirectory;

        // Crea la directory se non esiste
        try {
            Files.createDirectories(Paths.get(saveDirectory));
        } catch (IOException e) {
            System.err.println("Errore nella creazione della directory di salvataggio: " + e.getMessage());
        }

        // Configura Gson per la serializzazione
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .create();
    }

    /**
     * Salva lo stato corrente del gioco in un file.
     *
     * @param stateName Un nome descrittivo per lo stato corrente
     * @return Il percorso del file di stato salvato
     */
    public String saveGameState(String stateName) {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = saveDirectory + File.separator + "gamestate_" + stateName + "_" + timestamp + ".json";

        try (FileWriter writer = new FileWriter(filename)) {
            // Crea un GameStateDTO
            GameStateDTO gameState = createGameStateDTO(stateName, now);

            // Serializza in JSON
            gson.toJson(gameState, writer);
            System.out.println("Stato del gioco salvato in: " + filename);
            return filename;
        } catch (IOException e) {
            System.err.println("Errore nel salvataggio dello stato del gioco: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Carica uno stato del gioco da un file.
     *
     * @param filename Il file da cui caricare lo stato del gioco
     * @return true se il caricamento è riuscito, false altrimenti
     */
    public boolean loadGameState(String filename) {
        try (FileReader reader = new FileReader(filename)) {
            // Deserializza da JSON
            GameStateDTO gameState = gson.fromJson(reader, GameStateDTO.class);

            if (gameState == null) {
                System.err.println("Errore: GameStateDTO è null dopo la deserializzazione");
                return false;
            }

            // Applica lo stato caricato al gioco
            applyGameStateDTO(gameState);
            System.out.println("Stato del gioco caricato da: " + filename);
            return true;
        } catch (IOException e) {
            System.err.println("Errore nel caricamento dello stato del gioco: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Errore nell'applicazione dello stato del gioco: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Elenca tutti gli stati di gioco salvati nella directory di salvataggio.
     *
     * @return Array di nomi di file di stato salvati
     */
    public String[] listSavedGameStates() {
        try {
            File dir = new File(saveDirectory);
            return dir.list((d, name) -> name.startsWith("gamestate_") && name.endsWith(".json"));
        } catch (Exception e) {
            System.err.println("Errore nell'elenco degli stati di gioco salvati: " + e.getMessage());
            return new String[0];
        }
    }

    /**
     * Ottiene lo stato di gioco salvato più recente.
     *
     * @return Il percorso dello stato di gioco salvato più recente, o null se non esiste
     */
    public String getNewestSaveFile() {
        String[] saves = listSavedGameStates();
        if (saves.length == 0) return null;

        Arrays.sort(saves, Comparator.reverseOrder());
        return saveDirectory + File.separator + saves[0];
    }

    /**
     * Crea un DTO per l'intero stato del gioco.
     */
    private GameStateDTO createGameStateDTO(String stateName, LocalDateTime timestamp) {
        GameStateDTO dto = new GameStateDTO();
        dto.stateName = stateName;
        dto.timestamp = timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // Salva lo stato del gioco
        if (game.getState() != null) {
            dto.gameState = game.getState().getClass().getSimpleName().replace("State", "");
        }
        dto.internalState = game.getInternalState();
        dto.gameLevel = game.getGameLevel();

        // Salva il giocatore corrente
        if (game.getCurrentPlayer() != null) {
            dto.currentPlayerName = game.getCurrentPlayer().getName();
        }

        // Salva la carta corrente
        if (game.getCurrentCard() != null) {
            dto.currentCardName = game.getCurrentCard().getName();
        }

        // Salva il mazzo
        dto.deckDTO = createDeckDTO(game.getDeck());

        // Salva i mazzi di pile
        dto.pileDeckDTOs = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            try {
                dto.pileDeckDTOs.add(createPileDeckDTO(game.getPileDeck(i)));
            } catch (Exception e) {
                System.err.println("Errore nel salvataggio del mazzo di pile " + i + ": " + e.getMessage());
            }
        }

        // Salva la tabella di volo
        dto.flightBoardDTO = createFlightBoardDTO(game.getFlightBoard());

        // Salva la tabella di assemblaggio
        dto.assemblingBoardDTO = createAssemblingBoardDTO(game.getAssemblingBoard());

        // Salva i giocatori
        dto.playersDTO = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            dto.playersDTO.add(createPlayerDTO(player));
        }

        // Salva tutti i giocatori (inclusi quelli che hanno lasciato)
        dto.allPlayersDTO = new ArrayList<>();
        for (Player player : game.getAllPlayers()) {
            dto.allPlayersDTO.add(createPlayerDTO(player));
        }

        // Salva la classifica dei giocatori prima del disegno
        dto.playerRankingBeforeDrawingNames = new ArrayList<>();
        for (Player player : game.getPlayerRankingBeforeDrawing()) {
            dto.playerRankingBeforeDrawingNames.add(player.getName());
        }

        // Salva le risorse disponibili
        dto.availableResourceMap = new HashMap<>(game.getAvailableResources());

        // Salva i componenti flippati e non flippati
        dto.flippedComponentsDTO = new ArrayList<>();
        if (game.flippedComponents != null) {
            for (ShipComponent component : game.flippedComponents) {
                dto.flippedComponentsDTO.add(createShipComponentDTO(component));
            }
        }

        dto.unFlippedComponentsDTO = new ArrayList<>();
        if (game.unFlippedComponents != null) {
            for (ShipComponent component : game.unFlippedComponents) {
                dto.unFlippedComponentsDTO.add(createShipComponentDTO(component));
            }
        }

        // Salva i componenti gestiti
        dto.handledComponentsMap = new HashMap<>();
        if (game.handledComponents != null) {
            for (Map.Entry<Player, ShipComponent> entry : game.handledComponents.entrySet()) {
                dto.handledComponentsMap.put(entry.getKey().getName(), createShipComponentDTO(entry.getValue()));
            }
        }

        return dto;
    }

    /**
     * Crea un DTO per il mazzo.
     */
    private DeckDTO createDeckDTO(Deck deck) {
        DeckDTO dto = new DeckDTO();

        dto.cardDTOs = new ArrayList<>();
        for (Card card : deck.getCards()) {
            dto.cardDTOs.add(createCardDTO(card));
        }

        return dto;
    }

    /**
     * Crea un DTO per un mazzo di pile.
     */
    private PileDeckDTO createPileDeckDTO(PileDeck pileDeck) {
        PileDeckDTO dto = new PileDeckDTO();

        dto.cardDTOs = new ArrayList<>();
        for (Card card : pileDeck.getCards()) {
            dto.cardDTOs.add(createCardDTO(card));
        }

        return dto;
    }

    /**
     * Crea un DTO per una carta.
     */
    private CardDTO createCardDTO(Card card) {
        CardDTO dto = new CardDTO();

        dto.name = card.getName();
        dto.dayToUse = card.getDayToUse();
        dto.usableOnce = card.getUsableOnce();
        dto.used = card.getUsed();
        dto.level = card.getLevel();

        // Salva i giocatori che hanno usato la carta
        dto.usedByPlayerNames = new ArrayList<>();
        if (card.getUsedBy() != null) {
            for (Player player : card.getUsedBy()) {
                dto.usedByPlayerNames.add(player.getName());
            }
        }

        // Gestione delle sottoclassi di Card
        if (card instanceof PlanetsCard) {
            PlanetsCard planetsCard = (PlanetsCard) card;
            dto.cardType = "PlanetsCard";

            // Salva la mappa dei pianeti
            dto.planetsMap = new HashMap<>();
            for (Map.Entry<Planet, Player> entry : planetsCard.getPlanetsMap().entrySet()) {
                PlanetDTO planetDTO = createPlanetDTO(entry.getKey());
                String playerName = entry.getValue() != null ? entry.getValue().getName() : null;
                dto.planetsMap.put(planetDTO, playerName);
            }
        } else if (card instanceof AbandonedStationCard) {
            AbandonedStationCard abandonedStationCard = (AbandonedStationCard) card;
            dto.cardType = "AbandonedStationCard";

            dto.crewNumberNeeded = abandonedStationCard.getCrewNumberNeeded();
            dto.resources = new HashMap<>();
            for (ResourceType resourceType : ResourceType.values()) {
                dto.resources.put(resourceType, abandonedStationCard.getResourceQuantity(resourceType));
            }
        } else if (card instanceof AbandonedShipCard) {
            AbandonedShipCard abandonedShipCard = (AbandonedShipCard) card;
            dto.cardType = "AbandonedShipCard";

            dto.priceInCrew = abandonedShipCard.getPriceInCrew();
            dto.numCosmicCredits = abandonedShipCard.getNumCosmicCredits();
        } else if (card instanceof SmugglersCard) {
            SmugglersCard smugglersCard = (SmugglersCard) card;
            dto.cardType = "SmugglersCard";

            dto.penaltyPoints = smugglersCard.getPenaltyPoints();
            dto.firepower = smugglersCard.getFirepower();
            dto.defeated = smugglersCard.getDefeated();
            dto.reward = smugglersCard.getReward();
        } else if (card instanceof MeteorShowerCard) {
            MeteorShowerCard meteorShowerCard = (MeteorShowerCard) card;
            dto.cardType = "MeteorShowerCard";

            dto.meteorDTOs = new ArrayList<>();
            for (Meteor meteor : meteorShowerCard.getMeteorsList()) {
                dto.meteorDTOs.add(createMeteorDTO(meteor));
            }
        } else if (card instanceof WarZoneCard) {
            WarZoneCard warZoneCard = (WarZoneCard) card;
            dto.cardType = "WarZoneCard";

            dto.warZoneLines = warZoneCard.getWarZoneLines();
            dto.penaltyLines = warZoneCard.getPenaltyLines();
            dto.penaltyValues = warZoneCard.getPenaltyValues();

            dto.shotDTOs = new ArrayList<>();
            for (Shot shot : warZoneCard.getShotsList()) {
                dto.shotDTOs.add(createShotDTO(shot));
            }
        } else if (card instanceof PiratesCard) {
            PiratesCard piratesCard = (PiratesCard) card;
            dto.cardType = "PiratesCard";

            dto.shotDTOs = new ArrayList<>();
            for (Shot shot : piratesCard.getShotsList()) {
                dto.shotDTOs.add(createShotDTO(shot));
            }

            dto.defeatedPlayerNames = new ArrayList<>();
            for (Player player : piratesCard.getDefeatedPlayers()) {
                dto.defeatedPlayerNames.add(player.getName());
            }
        } else if (card instanceof SlaversCard) {
            SlaversCard slaversCard = (SlaversCard) card;
            dto.cardType = "SlaversCard";

            dto.crewNumberToRemove = slaversCard.getCrewNumberToRemove();
        } else if (card instanceof EpidemyCard) {
            dto.cardType = "EpidemyCard";
        } else if (card instanceof OpenSpaceCard) {
            dto.cardType = "OpenSpaceCard";
        } else if (card instanceof StarDustCard) {
            dto.cardType = "StarDustCard";
        }

        return dto;
    }

    /**
     * Crea un DTO per un pianeta.
     */
    private PlanetDTO createPlanetDTO(Planet planet) {
        PlanetDTO dto = new PlanetDTO();

        dto.resources = new HashMap<>();
        for (Map.Entry<ResourceType, Integer> entry : planet.getResourceMap().entrySet()) {
            dto.resources.put(entry.getKey(), entry.getValue());
        }

        return dto;
    }

    /**
     * Crea un DTO per un meteorite.
     */
    private MeteorDTO createMeteorDTO(Meteor meteor) {
        MeteorDTO dto = new MeteorDTO();

        dto.size = meteor.getSize();
        dto.side = meteor.getSide();

        return dto;
    }

    /**
     * Crea un DTO per uno sparo.
     */
    private ShotDTO createShotDTO(Shot shot) {
        ShotDTO dto = new ShotDTO();

        dto.size = shot.getSize();
        dto.side = shot.getSide();

        return dto;
    }

    /**
     * Crea un DTO per la tabella di volo.
     */
    private FlightBoardDTO createFlightBoardDTO(FlightBoard flightBoard) {
        FlightBoardDTO dto = new FlightBoardDTO();

        dto.positionPerLap = flightBoard.getPositionPerLap();
        dto.hourGlassPosition = flightBoard.getHourGlassPosition();
        dto.numHourGlassPositions = flightBoard.getNumHourGlassPositions();

        // Salva le posizioni dei razzi
        dto.rocketPositions = new HashMap<>();
        for (Rocket rocket : flightBoard.getRockets()) {
            try {
                dto.rocketPositions.put(rocket.getPlayer().getName(), flightBoard.getRocketPosition(rocket));
            } catch (Exception e) {
                System.err.println("Errore nel salvataggio della posizione del razzo: " + e.getMessage());
            }
        }

        // Salva le posizioni iniziali
        dto.startingPositions = flightBoard.getStartingPositions();

        // Salva la clessidra
        if (flightBoard.getHourGlass() != null) {
            dto.hourGlassDTO = createHourGlassDTO(flightBoard.getHourGlass());
        }

        // Salva le ricompense
        dto.rewardForWinners = flightBoard.getRewardForWinners();
        dto.rewardForBestShip = flightBoard.getRewardForBestShip();
        dto.rewardForResources = flightBoard.getRewardForResources();

        return dto;
    }

    /**
     * Crea un DTO per la clessidra.
     */
    private HourGlassDTO createHourGlassDTO(HourGlass hourGlass) {
        HourGlassDTO dto = new HourGlassDTO();

        dto.name = hourGlass.getName();
        dto.description = hourGlass.getDescription();
        dto.timeLimit = hourGlass.getTimeLimit();
        dto.timePassed = hourGlass.getTimePassed();
        dto.expired = hourGlass.isExpired();

        return dto;
    }

    /**
     * Crea un DTO per la tabella di assemblaggio.
     */
    private AssemblingBoardDTO createAssemblingBoardDTO(AssemblingBoard assemblingBoard) {
        AssemblingBoardDTO dto = new AssemblingBoardDTO();

        // Salva i componenti sulla griglia
        dto.componentsGrid = new ArrayList<>();
        for (int x = 0; x < assemblingBoard.getWidth(); x++) {
            for (int y = 0; y < assemblingBoard.getHeight(); y++) {
                if (assemblingBoard.isValidCoordinates(x, y) && assemblingBoard.getComponent(x, y) != null) {
                    ShipComponentDTO compDTO = createShipComponentDTO(assemblingBoard.getComponent(x, y));
                    compDTO.x = x;
                    compDTO.y = y;
                    dto.componentsGrid.add(compDTO);
                }
            }
        }

        return dto;
    }

    /**
     * Crea un DTO per un giocatore.
     */
    private PlayerDTO createPlayerDTO(Player player) {
        PlayerDTO dto = new PlayerDTO();

        dto.name = player.getName();
        dto.numCosmicCredits = player.getNumCosmicCredits();

        // Salva la plancia della nave
        dto.shipBoardDTO = createShipBoardDTO(player.getShipBoard());

        // Salva il razzo
        dto.rocketDTO = createRocketDTO(player.getRocket());

        // Salva il componente gestito
        if (player.getHandledComponent() != null) {
            dto.handledComponentDTO = createShipComponentDTO(player.getHandledComponent());
        }

        // Salva l'ultimo componente gestito
        if (player.getLastHandledComponent() != null) {
            dto.lastHandledComponentDTO = createShipComponentDTO(player.getLastHandledComponent());
        }

        return dto;
    }

    /**
     * Crea un DTO per un razzo.
     */
    private RocketDTO createRocketDTO(Rocket rocket) {
        RocketDTO dto = new RocketDTO();

        dto.name = rocket.getName();
        dto.description = rocket.getDescription();
        dto.color = rocket.getColor();
        dto.lap = rocket.getLap();

        return dto;
    }

    /**
     * Crea un DTO per una plancia della nave.
     */
    private ShipBoardDTO createShipBoardDTO(ShipBoard shipBoard) {
        ShipBoardDTO dto = new ShipBoardDTO();

        dto.width = shipBoard.getWidth();
        dto.height = shipBoard.getHeight();
        dto.xCellsOfSet = shipBoard.getXCellsOfSet();
        dto.yCellsOfSet = shipBoard.getYCellsOfSet();
        dto.totalBattery = shipBoard.getTotalBattery();
        dto.assemblingTerminated = shipBoard.getAssemblingTerminated();
        dto.noConstructionErrors = shipBoard.getNoConstructionErrors();

        // Salva la griglia utilizzabile
        dto.usableGrid = new boolean[dto.width][dto.height];
        for (int x = 0; x < dto.width; x++) {
            for (int y = 0; y < dto.height; y++) {
                dto.usableGrid[x][y] = shipBoard.isUsableCoordinates(x, y);
            }
        }

        // Salva i componenti sulla griglia
        dto.componentsGrid = new ArrayList<>();
        for (int x = 0; x < dto.width; x++) {
            for (int y = 0; y < dto.height; y++) {
                if (shipBoard.isUsableCoordinates(x, y) && shipBoard.getComponent(x, y) != null) {
                    ShipComponentDTO compDTO = createShipComponentDTO(shipBoard.getComponent(x, y));
                    compDTO.x = x;
                    compDTO.y = y;
                    dto.componentsGrid.add(compDTO);
                }
            }
        }

        // Salva la pila di scarto
        dto.slushPileComponents = new ArrayList<>();
        for (ShipComponent component : shipBoard.getSlushPile()) {
            dto.slushPileComponents.add(createShipComponentDTO(component));
        }

        // Salva i componenti prenotati
        dto.bookedComponents = new ArrayList<>();
        for (ShipComponent component : shipBoard.getBookedComponents()) {
            dto.bookedComponents.add(createShipComponentDTO(component));
        }

        return dto;
    }

    /**
     * Crea un DTO per un componente della nave.
     */
    private ShipComponentDTO createShipComponentDTO(ShipComponent component) {
        ShipComponentDTO dto = new ShipComponentDTO();

        dto.type = component.getType().name();
        dto.flipped = component.isFlipped();
        dto.welded = component.isWelded();

        // Salva i connettori
        dto.connectors = new HashMap<>();
        for (Side side : Side.values()) {
            dto.connectors.put(side, component.getConnectors(side));
        }

        // Gestione delle sottoclassi di ShipComponent
        if (component instanceof CabinComponent) {
            CabinComponent cabin = (CabinComponent) component;

            // Salva gli abitanti
            dto.inhabitants = new ArrayList<>();
            for (InhabitantsType inhabitant : cabin.getInhabitants()) {
                dto.inhabitants.add(inhabitant);
            }

            // Controlla se è una cabina centrale
            if (component instanceof CentralCabinComponent) {
                CentralCabinComponent centralCabin = (CentralCabinComponent) component;
                dto.isCentralCabin = true;
                dto.color = centralCabin.getColor();
            }
        } else if (component instanceof EnergyHolderComponent) {
            EnergyHolderComponent energyHolder = (EnergyHolderComponent) component;

            dto.batterySize = energyHolder.getSize();
            dto.numOfBatteries = energyHolder.getNumOfBatteries();
        } else if (component instanceof CannonComponent) {
            CannonComponent cannon = (CannonComponent) component;

            dto.pointing = cannon.getPointing();

            // Controlla se è un cannone doppio
            if (component instanceof DoubleCannonComponent) {
                dto.isDouble = true;
            }
        } else if (component instanceof EngineComponent) {
            EngineComponent engine = (EngineComponent) component;

            // Controlla se è un motore doppio
            if (component instanceof DoubleEngineComponent) {
                dto.isDouble = true;
            }
        } else if (component instanceof ShieldComponent) {
            ShieldComponent shield = (ShieldComponent) component;

            dto.pointingArray = shield.getPointingArray();
        } else if (component instanceof HoldComponent) {
            HoldComponent hold = (HoldComponent) component;

            dto.holdSize = hold.getSize();
            dto.isSpecial = hold.isSpecial();

            // Salva la mappa delle risorse
            dto.resourceMap = new HashMap<>(hold.getResourceMap());
        } else if (component instanceof VitalSupportComponent) {
            VitalSupportComponent vitalSupport = (VitalSupportComponent) component;

            dto.alienType = vitalSupport.getColor();
        }

        return dto;
    }

    /**
     * Applica un DTO dello stato del gioco all'istanza del gioco.
     */
    private void applyGameStateDTO(GameStateDTO dto) throws Exception {
        // Ripristina lo stato del gioco
        if (dto.gameState != null) {
            State newState = game.getStatesMap().get(dto.gameState);
            if (newState != null) {
                game.setState(newState);
                System.out.println("Ripristinato stato del gioco: " + dto.gameState);
            } else {
                System.err.println("Non è stato possibile trovare lo stato: " + dto.gameState);
            }
        }

        // Ripristina lo stato interno
        game.setInternalState(dto.internalState);
        System.out.println("Ripristinato stato interno: " + dto.internalState);

        // Ripristina le risorse disponibili
        for (Map.Entry<ResourceType, Integer> entry : dto.availableResourceMap.entrySet()) {
            // Potrebbe essere necessario un metodo setAvailableResource in Game
            // game.setAvailableResource(entry.getKey(), entry.getValue());
        }

        // Ripristina il mazzo
        applyDeckDTO(game.getDeck(), dto.deckDTO);

        // Ripristina i mazzi di pile
        for (int i = 0; i < dto.pileDeckDTOs.size(); i++) {
            try {
                applyPileDeckDTO(game.getPileDeck(i + 1), dto.pileDeckDTOs.get(i));
            } catch (Exception e) {
                System.err.println("Errore nel ripristino del mazzo di pile " + (i + 1) + ": " + e.getMessage());
            }
        }

        // Ripristina la tabella di volo
        applyFlightBoardDTO(game.getFlightBoard(), dto.flightBoardDTO);

        // Ripristina la tabella di assemblaggio
        applyAssemblingBoardDTO(game.getAssemblingBoard(), dto.assemblingBoardDTO);

        // Ripristina i giocatori
        for (PlayerDTO playerDTO : dto.playersDTO) {
            Player player = findPlayerByName(playerDTO.name);
            if (player != null) {
                applyPlayerDTO(player, playerDTO);
            } else {
                // Se il giocatore non esiste, potrebbe essere necessario crearlo
                // Questo dipende dalla logica del tuo gioco
            }
        }

        // Ripristina i giocatori nella classifica prima del disegno
        List<Player> playerRankingBeforeDrawing = new ArrayList<>();
        for (String playerName : dto.playerRankingBeforeDrawingNames) {
            Player player = findPlayerByName(playerName);
            if (player != null) {
                playerRankingBeforeDrawing.add(player);
            }
        }
        game.setPlayerRankingBeforeDrawing(playerRankingBeforeDrawing);

        // Ripristina i componenti flippati e non flippati
        // Potrebbe essere necessario un metodo setFlippedComponents e setUnFlippedComponents in Game

        // Ripristina i componenti gestiti
        // Potrebbe essere necessario un metodo per impostare i componenti gestiti in Game

        // Ripristina il giocatore corrente
        if (dto.currentPlayerName != null) {
            Player currentPlayer = findPlayerByName(dto.currentPlayerName);
            if (currentPlayer != null) {
                game.setCurrentPlayer(currentPlayer);
                System.out.println("Ripristinato giocatore corrente: " + currentPlayer.getName());
            }
        }

        // Ripristina la carta corrente
        if (dto.currentCardName != null) {
            Card currentCard = findCardByName(dto.currentCardName);
            if (currentCard != null) {
                game.setCurrentCard(currentCard);
                System.out.println("Ripristinata carta corrente: " + currentCard.getName());
            }
        }

        // Notifica observer
        ObserverManager observerManager = game.getObserverManager();
        if (observerManager != null && game.getState() != null) {
            Player currentPlayer = game.getCurrentPlayer();
            Card currentCard = game.getCurrentCard();
            observerManager.updateAllStates(
                    game.getState(),
                    currentPlayer != null ? currentPlayer.getName() : "null",
                    currentCard != null ? currentCard.getName() : "null",
                    game.getInternalState()
            );
        }
    }

    /**
     * Applica un DTO del mazzo al mazzo.
     */
    private void applyDeckDTO(Deck deck, DeckDTO dto) {
        if (dto == null) return;

        // Qui dovresti implementare la logica per ripristinare il mazzo
        // Questo dipende dalla struttura della tua classe Deck
        // Potrebbe essere necessario un metodo setCards o simile
    }

    /**
     * Applica un DTO del mazzo di pile al mazzo di pile.
     */
    private void applyPileDeckDTO(PileDeck pileDeck, PileDeckDTO dto) {
        if (dto == null) return;

        // Qui dovresti implementare la logica per ripristinare il mazzo di pile
        // Questo dipende dalla struttura della tua classe PileDeck
        // Potrebbe essere necessario un metodo setCards o simile
    }

    /**
     * Applica un DTO della tabella di volo alla tabella di volo.
     */
    private void applyFlightBoardDTO(FlightBoard flightBoard, FlightBoardDTO dto) {
        if (dto == null) return;

        // Ripristina le posizioni dei razzi
        for (Map.Entry<String, Integer> entry : dto.rocketPositions.entrySet()) {
            Player player = findPlayerByName(entry.getKey());
            if (player != null) {
                try {
                    flightBoard.initRocketPositions(player.getRocket(), entry.getValue());
                } catch (Exception e) {
                    System.err.println("Errore nel ripristino della posizione del razzo: " + e.getMessage());
                }
            }
        }

        // Qui dovresti implementare la logica per ripristinare altri aspetti della tabella di volo
        // Ad esempio, potresti dover ripristinare la posizione della clessidra
    }

    /**
     * Applica un DTO della tabella di assemblaggio alla tabella di assemblaggio.
     */
    private void applyAssemblingBoardDTO(AssemblingBoard assemblingBoard, AssemblingBoardDTO dto) {
        if (dto == null) return;

        // Pulisci la tabella di assemblaggio
        // Questo dipende dalla struttura della tua classe AssemblingBoard

        // Ripristina i componenti sulla griglia
        for (ShipComponentDTO compDTO : dto.componentsGrid) {
            ShipComponent component = createShipComponentFromDTO(compDTO);
            try {
                // Dovresti avere un metodo per posizionare un componente a coordinate specifiche
                assemblingBoard.setComponent(compDTO.x, compDTO.y, component);
            } catch (Exception e) {
                System.err.println("Errore nel posizionamento del componente: " + e.getMessage());
            }
        }
    }

    /**
     * Applica un DTO del giocatore al giocatore.
     */
    private void applyPlayerDTO(Player player, PlayerDTO dto) {
        if (dto == null) return;

        // Ripristina crediti cosmici
        player.setNumCosmicCredits(dto.numCosmicCredits);

        // Ripristina plancia della nave
        applyShipBoardDTO(player.getShipBoard(), dto.shipBoardDTO);

        // Ripristina razzo
        applyRocketDTO(player.getRocket(), dto.rocketDTO);

        // Ripristina componente gestito
        if (dto.handledComponentDTO != null) {
            ShipComponent component = createShipComponentFromDTO(dto.handledComponentDTO);
            player.setHandledComponent(component);
        }

        // Ripristina ultimo componente gestito
        if (dto.lastHandledComponentDTO != null) {
            ShipComponent component = createShipComponentFromDTO(dto.lastHandledComponentDTO);
            player.setLastHandledComponent(component);
        }
    }

    /**
     * Applica un DTO del razzo al razzo.
     */
    private void applyRocketDTO(Rocket rocket, RocketDTO dto) {
        if (dto == null) return;

        // Ripristina giro
        // Dovresti avere un metodo per impostare direttamente il giro
        // rocket.setLap(dto.lap);
    }

    /**
     * Applica un DTO della plancia della nave alla plancia della nave.
     */
    private void applyShipBoardDTO(ShipBoard shipBoard, ShipBoardDTO dto) {
        if (dto == null) return;

        // Ripristina proprietà
        shipBoard.setAssemblingTerminated(dto.assemblingTerminated);
        shipBoard.setNoConstructionErrors(dto.noConstructionErrors);

        // Pulisci la plancia
        for (int x = 0; x < shipBoard.getWidth(); x++) {
            for (int y = 0; y < shipBoard.getHeight(); y++) {
                if (shipBoard.isUsableCoordinates(x, y) && shipBoard.getComponent(x, y) != null) {
                    try {
                        shipBoard.removeComponent(x, y);
                    } catch (Exception e) {
                        System.err.println("Errore nella pulizia della plancia: " + e.getMessage());
                    }
                }
            }
        }

        // Ripristina componenti sulla griglia
        for (ShipComponentDTO compDTO : dto.componentsGrid) {
            ShipComponent component = createShipComponentFromDTO(compDTO);
            try {
                shipBoard.placeComponent(component, compDTO.x, compDTO.y);
            } catch (Exception e) {
                System.err.println("Errore nel posizionamento del componente: " + e.getMessage());
            }
        }

        // Ripristina componenti nella pila di scarto
        shipBoard.getSlushPile().clear();
        for (ShipComponentDTO compDTO : dto.slushPileComponents) {
            ShipComponent component = createShipComponentFromDTO(compDTO);
            try {
                shipBoard.addComponentToSlushPile(component);
            } catch (Exception e) {
                System.err.println("Errore nell'aggiunta del componente alla pila di scarto: " + e.getMessage());
            }
        }

        // Ripristina componenti prenotati
        for (ShipComponentDTO compDTO : dto.bookedComponents) {
            ShipComponent component = createShipComponentFromDTO(compDTO);
            shipBoard.setBookedComponents(component);
        }
    }

    /**
     * Crea un componente della nave dal suo DTO.
     */
    private ShipComponent createShipComponentFromDTO(ShipComponentDTO dto) {
        ShipComponent component = null;

        // Crea mappa dei connettori
        Map<Side, Integer> connectorsMap = new HashMap<>();
        for (Map.Entry<Side, Integer> entry : dto.connectors.entrySet()) {
            connectorsMap.put(entry.getKey(), entry.getValue());
        }

        // Crea il tipo di componente appropriato in base al tipo
        switch (ShipComponentType.valueOf(dto.type)) {
            case CABIN:
                if (dto.isCentralCabin) {
                    component = new CentralCabinComponent(connectorsMap, dto.color);
                } else {
                    component = new CabinComponent(connectorsMap, new ArrayList<>());
                }

                // Aggiungi abitanti se necessario
                if (dto.inhabitants != null) {
                    for (InhabitantsType inhabitant : dto.inhabitants) {
                        try {
                            ((CabinComponent) component).addAnAstroDude(inhabitant);
                        } catch (Exception e) {
                            System.err.println("Errore nell'aggiunta di abitanti: " + e.getMessage());
                        }
                    }
                }
                break;

            case ENERGY_HOLDER:
                component = new EnergyHolderComponent(connectorsMap, dto.batterySize, dto.batterySize);

                // Imposta livello della batteria
                for (int i = 0; i < dto.numOfBatteries; i++) {
                    ((EnergyHolderComponent) component).addBattery();
                }
                break;

            case CANNON:
                if (dto.isDouble) {
                    component = new DoubleCannonComponent(connectorsMap);
                } else {
                    component = new CannonComponent(connectorsMap);
                }

                // Imposta direzione
                ((CannonComponent) component).setPointing(dto.pointing);
                break;

            case ENGINE:
                if (dto.isDouble) {
                    component = new DoubleEngineComponent(connectorsMap);
                } else {
                    component = new EngineComponent(connectorsMap);
                }
                break;

            case SHIELD:
                component = new ShieldComponent(connectorsMap);

                // Imposta array di direzioni
                // Potrebbe essere necessario un metodo setPointingArray in ShieldComponent
                break;

            case HOLD:
                component = new HoldComponent(connectorsMap, dto.holdSize, dto.isSpecial);

                // Ripristina risorse
                for (Map.Entry<ResourceType, Integer> entry : dto.resourceMap.entrySet()) {
                    ((HoldComponent) component).addResources(entry.getKey(), entry.getValue());
                }
                break;

            case VITAL_SUPPORT:
                component = new VitalSupportComponent(connectorsMap, dto.alienType);
                break;

            default:
                component = new ShipComponent(connectorsMap);
                break;
        }

        // Imposta proprietà comuni
        if (dto.flipped) {
            component.flip();
        }
        if (dto.welded) {
            component.weld();
        }

        return component;
    }

    /**
     * Trova un giocatore per nome.
     */
    private Player findPlayerByName(String name) {
        for (Player player : game.getPlayers()) {
            if (player.getName().equals(name)) {
                return player;
            }
        }
        return null;
    }

    /**
     * Trova una carta per nome.
     */
    private Card findCardByName(String name) {
        for (Card card : game.getDeck().getCards()) {
            if (card.getName().equals(name)) {
                return card;
            }
        }
        return null;
    }

    // DTO (Data Transfer Object) per rappresentare lo stato del gioco
    private static class GameStateDTO {
        public String stateName;
        public String timestamp;
        public String gameState;
        public int internalState;
        public int gameLevel;
        public String currentPlayerName;
        public String currentCardName;
        public DeckDTO deckDTO;
        public List<PileDeckDTO> pileDeckDTOs;
        public FlightBoardDTO flightBoardDTO;
        public AssemblingBoardDTO assemblingBoardDTO;
        public List<PlayerDTO> playersDTO;
        public List<PlayerDTO> allPlayersDTO;
        public List<String> playerRankingBeforeDrawingNames;
        public Map<ResourceType, Integer> availableResourceMap;
        public List<ShipComponentDTO> flippedComponentsDTO;
        public List<ShipComponentDTO> unFlippedComponentsDTO;
        public Map<String, ShipComponentDTO> handledComponentsMap;
    }

    private static class DeckDTO {
        public List<CardDTO> cardDTOs;
    }

    private static class PileDeckDTO {
        public List<CardDTO> cardDTOs;
    }

    private static class CardDTO {
        public String name;
        public int dayToUse;
        public boolean usableOnce;
        public boolean used;
        public int level;
        public List<String> usedByPlayerNames;
        public String cardType;

        // Per PlanetsCard
        public Map<PlanetDTO, String> planetsMap;

        // Per AbandonedStationCard
        public int crewNumberNeeded;
        public Map<ResourceType, Integer> resources;

        // Per AbandonedShipCard
        public int priceInCrew;
        public int numCosmicCredits;

        // Per SmugglersCard
        public int penaltyPoints;
        public int firepower;
        public boolean defeated;
        public Map<ResourceType, Integer> reward;

        // Per MeteorShowerCard
        public List<MeteorDTO> meteorDTOs;

        // Per WarZoneCard
        public WarZoneLine[] warZoneLines;
        public PenaltyLine[] penaltyLines;
        public int[] penaltyValues;
        public List<ShotDTO> shotDTOs;

        // Per PiratesCard e SlaversCard
        public List<String> defeatedPlayerNames;

        // Per SlaversCard
        public int crewNumberToRemove;
    }

    private static class PlanetDTO {
        public Map<ResourceType, Integer> resources;
    }

    private static class MeteorDTO {
        public int size;
        public Side side;
    }

    private static class ShotDTO {
        public int size;
        public Side side;
    }

    private static class FlightBoardDTO {
        public int positionPerLap;
        public int hourGlassPosition;
        public int numHourGlassPositions;
        public Map<String, Integer> rocketPositions;
        public List<Integer> startingPositions;
        public HourGlassDTO hourGlassDTO;
        public List<Integer> rewardForWinners;
        public int rewardForBestShip;
        public Map<ResourceType, Integer> rewardForResources;
    }

    private static class HourGlassDTO {
        public String name;
        public String description;
        public int timeLimit;
        public int timePassed;
        public boolean expired;
    }

    private static class AssemblingBoardDTO {
        public List<ShipComponentDTO> componentsGrid;
    }

    private static class PlayerDTO {
        public String name;
        public int numCosmicCredits;
        public ShipBoardDTO shipBoardDTO;
        public RocketDTO rocketDTO;
        public ShipComponentDTO handledComponentDTO;
        public ShipComponentDTO lastHandledComponentDTO;
    }

    private static class RocketDTO {
        public String name;
        public String description;
        public RocketColor color;
        public int lap;
    }

    private static class ShipBoardDTO {
        public int width;
        public int height;
        public int xCellsOfSet;
        public int yCellsOfSet;
        public int totalBattery;
        public boolean assemblingTerminated;
        public boolean noConstructionErrors;
        public boolean[][] usableGrid;
        public List<ShipComponentDTO> componentsGrid;
        public List<ShipComponentDTO> slushPileComponents;
        public List<ShipComponentDTO> bookedComponents;
    }

    private static class ShipComponentDTO {
        public String type;
        public boolean flipped;
        public boolean welded;
        public Map<Side, Integer> connectors;
        public int x;
        public int y;

        // Per CabinComponent
        public List<InhabitantsType> inhabitants;
        public boolean isCentralCabin;
        public RocketColor color;

        // Per EnergyHolderComponent
        public int batterySize;
        public int numOfBatteries;

        // Per CannonComponent e EngineComponent
        public boolean isDouble;
        public Side pointing;

        // Per ShieldComponent
        public Side[] pointingArray;

        // Per HoldComponent
        public int holdSize;
        public boolean isSpecial;
        public Map<ResourceType, Integer> resourceMap;

        // Per VitalSupportComponent
        public AlienType alienType;
    }
}