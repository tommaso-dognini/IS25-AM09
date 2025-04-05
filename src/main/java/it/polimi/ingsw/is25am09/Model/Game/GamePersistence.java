package it.polimi.ingsw.is25am09.Model.Game;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.*;
import it.polimi.ingsw.is25am09.Model.Boards.*;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import it.polimi.ingsw.is25am09.Model.Cards.*;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Classe che gestisce la persistenza dei dati del gioco.
 * Si occupa di salvare e caricare lo stato del gioco in un file JSON.
 */
public class GamePersistence {

    private static final String SAVE_FILE_PATH = "src/game_save.json";

    /**
     * Salva lo stato corrente del gioco in un file JSON.
     * Viene chiamato ad ogni cambio di stato per garantire la persistenza.
     *
     * @param game L'istanza del gioco da salvare
     * @throws IOException Se si verifica un errore durante la scrittura del file
     */
    public static void saveGameState(Game game) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        JsonObject gameState = new JsonObject();

        // Salva informazioni di base del gioco
        gameState.addProperty("internalState", game.getInternalState());
        gameState.addProperty("gameLevel", game.getGameLevel());
        if (game.getState() != null) {
            gameState.addProperty("currentStateName", game.getState().getClass().getSimpleName());
        }

        // Salva il giocatore corrente
        if (game.getCurrentPlayer() != null) {
            gameState.addProperty("currentPlayerName", game.getCurrentPlayer().getName());
        }

        // Salva informazioni sui giocatori attivi
        JsonArray playersArray = new JsonArray();
        for (Player player : game.getPlayers()) {
            JsonObject playerObj = new JsonObject();
            savePlayer(player, playerObj);
            playersArray.add(playerObj);
        }
        gameState.add("players", playersArray);

        // Salva tutti i giocatori (inclusi quelli usciti)
        JsonArray allPlayersArray = new JsonArray();
        for (Player player : game.getAllPlayers()) {
            JsonObject playerObj = new JsonObject();
            playerObj.addProperty("playerId", player.getPlayerId());
            playerObj.addProperty("name", player.getName());
            allPlayersArray.add(playerObj);
        }
        gameState.add("allPlayers", allPlayersArray);

        // Salva la classifica dei giocatori prima del drawing
        JsonArray rankingArray = new JsonArray();
        List<Player> rankings = game.getPlayerRankingBeforeDrawing();
        if (rankings != null) {
            for (Player player : rankings) {
                rankingArray.add(player.getName());
            }
        }
        gameState.add("playerRankingBeforeDrawing", rankingArray);

        // Salva la carta corrente
        if (game.getCurrentCard() != null) {
            JsonObject currentCardObj = new JsonObject();
            saveCard(game.getCurrentCard(), currentCardObj);
            gameState.add("currentCard", currentCardObj);
        }

        // Salva il deck
        if (game.getDeck() != null) {
            JsonObject deckObj = new JsonObject();
            saveDeck(game.getDeck(), deckObj);
            gameState.add("deck", deckObj);
        }

        // Salva i pile decks
        JsonArray pileDecksArray = new JsonArray();
        List<Card> pileCards = game.getPileCards();
        if (pileCards != null) {
            Set<PileDeck> uniquePileDecks = new HashSet<>();
            for (Card card : pileCards) {
                if (card.getPileDeck() != null) {
                    uniquePileDecks.add(card.getPileDeck());
                }
            }

            for (PileDeck pileDeck : uniquePileDecks) {
                JsonObject pileDeckObj = new JsonObject();
                savePileDeck(pileDeck, pileDeckObj);
                pileDecksArray.add(pileDeckObj);
            }
        }
        gameState.add("pileDecks", pileDecksArray);

        // Salva le risorse disponibili
        JsonObject availableResourcesObj = new JsonObject();
        Map<ResourceType, Integer> availableResources = game.getAvailableResources();
        if (availableResources != null) {
            for (Map.Entry<ResourceType, Integer> entry : availableResources.entrySet()) {
                availableResourcesObj.addProperty(entry.getKey().toString(), entry.getValue());
            }
        }
        gameState.add("availableResources", availableResourcesObj);

        // Salva componenti maneggiati dai giocatori
        JsonObject handledComponentsObj = new JsonObject();
        Map<Player, ShipComponent> handledComponents = game.getHandledComponents();
        if (handledComponents != null) {
            for (Map.Entry<Player, ShipComponent> entry : handledComponents.entrySet()) {
                Player player = entry.getKey();
                ShipComponent component = entry.getValue();
                if (player != null && component != null) {
                    JsonObject componentObj = new JsonObject();
                    saveShipComponent(component, componentObj);
                    handledComponentsObj.add(player.getName(), componentObj);
                }
            }
        }
        gameState.add("handledComponents", handledComponentsObj);

        // Salva i componenti flippati e non flippati
        JsonArray flippedComponentsArray = new JsonArray();
        List<ShipComponent> flippedComponents = game.getFlippedComponents();
        if (flippedComponents != null) {
            for (ShipComponent component : flippedComponents) {
                JsonObject componentObj = new JsonObject();
                saveShipComponent(component, componentObj);
                flippedComponentsArray.add(componentObj);
            }
        }
        gameState.add("flippedComponents", flippedComponentsArray);

        JsonArray unFlippedComponentsArray = new JsonArray();
        List<ShipComponent> unFlippedComponents = game.getUnFlippedComponents();
        if (unFlippedComponents != null) {
            for (ShipComponent component : unFlippedComponents) {
                JsonObject componentObj = new JsonObject();
                saveShipComponent(component, componentObj);
                unFlippedComponentsArray.add(componentObj);
            }
        }
        gameState.add("unFlippedComponents", unFlippedComponentsArray);

        // Salva il FlightBoard
        if (game.getFlightBoard() != null) {
            JsonObject flightBoardObj = new JsonObject();
            saveFlightBoard(game.getFlightBoard(), flightBoardObj);
            gameState.add("flightBoard", flightBoardObj);
        }

        // Salva l'AssemblingBoard
        if (game.getAssemblingBoard() != null) {
            JsonObject assemblingBoardObj = new JsonObject();
            saveAssemblingBoard(game.getAssemblingBoard(), assemblingBoardObj);
            gameState.add("assemblingBoard", assemblingBoardObj);
        }

        // Scrivi il file JSON
        try (FileWriter writer = new FileWriter(SAVE_FILE_PATH)) {
            gson.toJson(gameState, writer);
        }
    }

    /**
     * Salva le informazioni di un giocatore
     */
    private static void savePlayer(Player player, JsonObject playerObj) {
        playerObj.addProperty("playerId", player.getPlayerId());
        playerObj.addProperty("name", player.getName());
        playerObj.addProperty("numCosmicCredits", player.getNumCosmicCredits());

        // Salva il razzo del giocatore
        if (player.getRocket() != null) {
            JsonObject rocketObj = new JsonObject();
            rocketObj.addProperty("color", player.getRocket().getColor().toString());
            rocketObj.addProperty("position", player.getRocket().getPosition());
            rocketObj.addProperty("lap", player.getRocket().getLap());
            playerObj.add("rocket", rocketObj);
        }

        // Salva la ShipBoard del giocatore
        if (player.getShipBoard() != null) {
            JsonObject shipBoardObj = new JsonObject();
            saveShipBoard(player.getShipBoard(), shipBoardObj);
            playerObj.add("shipBoard", shipBoardObj);
        }

        // Salva il componente maneggiato
        if (player.getHandledComponent() != null) {
            JsonObject handledComponentObj = new JsonObject();
            saveShipComponent(player.getHandledComponent(), handledComponentObj);
            playerObj.add("handledComponent", handledComponentObj);
        }

        // Salva l'ultimo componente maneggiato
        if (player.getLastHandledComponent() != null) {
            JsonObject lastHandledComponentObj = new JsonObject();
            saveShipComponent(player.getLastHandledComponent(), lastHandledComponentObj);
            playerObj.add("lastHandledComponent", lastHandledComponentObj);
        }
    }

    /**
     * Salva le informazioni della ShipBoard di un giocatore
     */
    private static void saveShipBoard(ShipBoard shipBoard, JsonObject shipBoardObj) {
        // Salva informazioni di base della shipboard
        shipBoardObj.addProperty("width", shipBoard.getWidth());
        shipBoardObj.addProperty("height", shipBoard.getHeight());
        shipBoardObj.addProperty("xCellsOfSet", shipBoard.getXCellsOfSet());
        shipBoardObj.addProperty("yCellsOfSet", shipBoard.getYCellsOfSet());
        shipBoardObj.addProperty("totalBattery", shipBoard.getTotalBattery());
        shipBoardObj.addProperty("assemblingTerminated", shipBoard.getAssemblingTerminated());
        shipBoardObj.addProperty("noConstructionErrors", shipBoard.getNoConstructionErrors());

        // Salva i componenti posizionati
        JsonArray componentsArray = new JsonArray();
        for (int y = 0; y < shipBoard.getHeight(); y++) {
            for (int x = 0; x < shipBoard.getWidth(); x++) {
                try {
                    ShipComponent component = shipBoard.getComponent(x + shipBoard.getXCellsOfSet(), y + shipBoard.getYCellsOfSet());
                    if (component != null) {
                        JsonObject componentObj = new JsonObject();
                        componentObj.addProperty("x", x);
                        componentObj.addProperty("y", y);
                        saveShipComponent(component, componentObj);
                        componentsArray.add(componentObj);
                    }
                } catch (Exception e) {
                    // Componente non presente in questa posizione
                }
            }
        }
        shipBoardObj.add("components", componentsArray);

        // Salva i componenti prenotati
        JsonArray bookedComponentsArray = new JsonArray();
        List<ShipComponent> bookedComponents = shipBoard.getBookedComponents();
        if (bookedComponents != null) {
            for (ShipComponent component : bookedComponents) {
                JsonObject componentObj = new JsonObject();
                saveShipComponent(component, componentObj);
                bookedComponentsArray.add(componentObj);
            }
        }
        shipBoardObj.add("bookedComponents", bookedComponentsArray);

        // Salva i componenti nel slush pile
        JsonArray slushPileArray = new JsonArray();
        // Qui dovresti accedere ai componenti nel slush pile, ma sembra che non ci sia un getter pubblico
        // Quindi dovresti aggiungere un getter nella classe ShipBoard se vuoi salvare questi componenti
        shipBoardObj.add("slushPile", slushPileArray);
    }

    /**
     * Salva le informazioni di un componente della nave
     */
    private static void saveShipComponent(ShipComponent component, JsonObject componentObj) {
        componentObj.addProperty("type", component.getType().toString());
        componentObj.addProperty("flipped", component.isFlipped());
        componentObj.addProperty("welded", component.isWelded());

        // Salva i connettori
        JsonObject connectorsObj = new JsonObject();
        for (Side side : Side.values()) {
            connectorsObj.addProperty(side.toString(), component.getConnectors(side));
        }
        componentObj.add("connectors", connectorsObj);

        // Salva informazioni specifiche in base al tipo di componente
        if (component.getType() == ShipComponentType.CABIN) {
            // Salva gli abitanti della cabina
            JsonArray inhabitantsArray = new JsonArray();
            List<InhabitantsType> inhabitants = component.getInhabitants();
            if (inhabitants != null) {
                for (InhabitantsType inhabitant : inhabitants) {
                    inhabitantsArray.add(inhabitant.toString());
                }
            }
            componentObj.add("inhabitants", inhabitantsArray);
        } else if (component.getType() == ShipComponentType.CANNON) {
            // Salva la direzione del cannone e se è doppio
            if (component.getPointing() != null) {
                componentObj.addProperty("pointing", component.getPointing().toString());
            }
            componentObj.addProperty("isDouble", component.isDouble());
            componentObj.addProperty("firePower", component.getFirePower());
        } else if (component.getType() == ShipComponentType.ENERGY_HOLDER) {
            // Salva il numero di batterie
            componentObj.addProperty("numOfBatteries", component.getNumOfBatteries());
        } else if (component.getType() == ShipComponentType.ENGINE) {
            // Salva la direzione del motore e se è doppio
            if (component.getPointing() != null) {
                componentObj.addProperty("pointing", component.getPointing().toString());
            }
            componentObj.addProperty("isDouble", component.isDouble());
        } else if (component.getType() == ShipComponentType.HOLD) {
            // Salva le risorse
            JsonObject resourcesObj = new JsonObject();
            Map<ResourceType, Integer> resources = component.getResourceMap();
            if (resources != null) {
                for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
                    resourcesObj.addProperty(entry.getKey().toString(), entry.getValue());
                }
            }
            componentObj.add("resources", resourcesObj);
            componentObj.addProperty("isSpecial", component.isSpecial());
        } else if (component.getType() == ShipComponentType.SHIELD) {
            // Salva le direzioni protette
            JsonArray protectedSidesArray = new JsonArray();
            for (Side side : Side.values()) {
                if (component.isSideProtected(side)) {
                    protectedSidesArray.add(side.toString());
                }
            }
            componentObj.add("protectedSides", protectedSidesArray);
        } else if (component.getType() == ShipComponentType.VITAL_SUPPORT) {
            // Salva il colore del supporto vitale
            if (component.getVitalColor() != null) {
                componentObj.addProperty("vitalColor", component.getVitalColor().toString());
            }
        }
    }

    /**
     * Salva le informazioni di una carta
     */
    private static void saveCard(Card card, JsonObject cardObj) {
        cardObj.addProperty("name", card.getName());
        cardObj.addProperty("dayToUse", card.getDayToUse());
        cardObj.addProperty("usableOnce", card.getUsableOnce());
        cardObj.addProperty("used", card.getUsed());
        cardObj.addProperty("level", card.getLevel());

        // Salva i giocatori che hanno usato la carta
        JsonArray usedByArray = new JsonArray();
        List<Player> usedBy = card.getUsedBy();
        if (usedBy != null) {
            for (Player player : usedBy) {
                usedByArray.add(player.getName());
            }
        }
        cardObj.add("usedBy", usedByArray);

        // Salva il valore fireOrCannonPower
        cardObj.addProperty("fireOrCannonPower", card.getFireOrCannonPower());

        // Salva i componenti nella lista fireOrCannonList
        JsonArray fireOrCannonListArray = new JsonArray();
        // Questo è un campo protected, quindi potrebbe essere necessario aggiungere un getter
        // Se hai accesso ai componenti, puoi salvarli qui
        cardObj.add("fireOrCannonList", fireOrCannonListArray);

        // Informazioni specifiche in base al tipo di carta
        // Qui dovresti controllare il tipo effettivo della carta e salvare le informazioni specifiche
        // Questo è un esempio e dovresti adattarlo in base alle tue classi di carte
        if (card.getClass().getSimpleName().equals("PlanetCard")) {
            // Salva la mappa dei pianeti
            JsonObject planetsMapObj = new JsonObject();
            Map<Planet, Player> planetsMap = card.getPlanetsMap();
            if (planetsMap != null) {
                for (Map.Entry<Planet, Player> entry : planetsMap.entrySet()) {
                    Planet planet = entry.getKey();
                    Player player = entry.getValue();
                    if (planet != null && player != null) {
                        planetsMapObj.addProperty(planet.toString(), player.getName());
                    }
                }
            }
            cardObj.add("planetsMap", planetsMapObj);
        } else if (card.getClass().getSimpleName().equals("MeteorCard")) {
            // Salva informazioni specifiche delle carte meteora
            // ...
        } else if (card.getClass().getSimpleName().equals("ShotCard")) {
            // Salva informazioni specifiche delle carte sparo
            // ...
        }
        // Aggiungi altri tipi di carte secondo necessità
    }

    /**
     * Salva le informazioni del mazzo
     */
    private static void saveDeck(it.polimi.ingsw.is25am09.Cards.Deck deck, JsonObject deckObj) {
        JsonArray cardsArray = new JsonArray();
        List<Card> cards = deck.getCards();
        if (cards != null) {
            for (Card card : cards) {
                JsonObject cardObj = new JsonObject();
                saveCard(card, cardObj);
                cardsArray.add(cardObj);
            }
        }
        deckObj.add("cards", cardsArray);
    }

    /**
     * Salva le informazioni di un PileDeck
     */
    private static void savePileDeck(PileDeck pileDeck, JsonObject pileDeckObj) {
        pileDeckObj.addProperty("isHidden", pileDeck.isHidden());

        JsonArray cardsArray = new JsonArray();
        List<Card> cards = pileDeck.getCards();
        if (cards != null) {
            for (Card card : cards) {
                JsonObject cardObj = new JsonObject();
                saveCard(card, cardObj);
                cardsArray.add(cardObj);
            }
        }
        pileDeckObj.add("cards", cardsArray);
    }

    /**
     * Salva le informazioni del FlightBoard
     */
    private static void saveFlightBoard(FlightBoard flightBoard, JsonObject flightBoardObj) {
        flightBoardObj.addProperty("positionPerLap", flightBoard.getPositionPerLap());
        flightBoardObj.addProperty("hourGlassPosition", flightBoard.getHourGlassPosition());
        flightBoardObj.addProperty("numHourGlassPositions", flightBoard.getNumHourGlassPositions());

        // Salva le posizioni di partenza
        JsonArray startingPositionsArray = new JsonArray();
        List<Integer> startingPositions = flightBoard.getStartingPositions();
        if (startingPositions != null) {
            for (Integer position : startingPositions) {
                startingPositionsArray.add(position);
            }
        }
        flightBoardObj.add("startingPositions", startingPositionsArray);

        // Salva posizioni dei razzi
        JsonArray rocketsArray = new JsonArray();
        Map<Integer, Rocket> positions = flightBoard.getFlightBoardPositions();
        if (positions != null) {
            for (Map.Entry<Integer, Rocket> entry : positions.entrySet()) {
                Integer position = entry.getKey();
                Rocket rocket = entry.getValue();
                if (rocket != null) {
                    JsonObject rocketObj = new JsonObject();
                    rocketObj.addProperty("position", position);
                    rocketObj.addProperty("playerName", rocket.getOwner().getName());
                    rocketObj.addProperty("color", rocket.getColor().toString());
                    rocketObj.addProperty("lap", rocket.getLap());
                    rocketsArray.add(rocketObj);
                }
            }
        }
        flightBoardObj.add("rockets", rocketsArray);

        // Salva le ricompense per i vincitori
        JsonArray rewardsArray = new JsonArray();
        List<Integer> rewards = flightBoard.getRewardForWinners();
        if (rewards != null) {
            for (Integer reward : rewards) {
                rewardsArray.add(reward);
            }
        }
        flightBoardObj.add("rewardForWinners", rewardsArray);

        // Salva la ricompensa per la nave migliore
        flightBoardObj.addProperty("rewardForBestShip", flightBoard.getRewardForBestShip());

        // Salva le ricompense per le risorse
        JsonObject resourceRewardsObj = new JsonObject();
        Map<ResourceType, Integer> resourceRewards = flightBoard.getRewardForResources();
        if (resourceRewards != null) {
            for (Map.Entry<ResourceType, Integer> entry : resourceRewards.entrySet()) {
                resourceRewardsObj.addProperty(entry.getKey().toString(), entry.getValue());
            }
        }
        flightBoardObj.add("rewardForResources", resourceRewardsObj);
    }

    /**
     * Salva le informazioni dell'AssemblingBoard
     */
    private static void saveAssemblingBoard(AssemblingBoard assemblingBoard, JsonObject assemblingBoardObj) {
        // Salva i componenti nella griglia
        JsonArray componentsArray = new JsonArray();

        // Qui dovresti iterare su tutti i componenti nella griglia dell'assemblingBoard
        // Ma non vedo un metodo pubblico per ottenere la dimensione della griglia
        // Suppongo che ci siano metodi come getWidth() e getHeight() o una struttura dati accessibile

        // Esempio:
        /*
        for (int y = 0; y < assemblingBoard.getHeight(); y++) {
            for (int x = 0; x < assemblingBoard.getWidth(); x++) {
                try {
                    ShipComponent component = assemblingBoard.getComponent(x, y);
                    if (component != null) {
                        JsonObject componentObj = new JsonObject();
                        componentObj.addProperty("x", x);
                        componentObj.addProperty("y", y);
                        saveShipComponent(component, componentObj);
                        componentsArray.add(componentObj);
                    }
                } catch (Exception e) {
                    // Componente non presente in questa posizione
                }
            }
        }
        */

        assemblingBoardObj.add("components", componentsArray);
    }

    /**
     * Carica lo stato del gioco da un file JSON.
     *
     * @return Un'istanza del gioco con lo stato ripristinato o null se il file non esiste
     * @throws Exception Se si verifica un errore durante il caricamento
     */
    public static Game loadGameState() throws Exception {
        if (!Files.exists(Paths.get(SAVE_FILE_PATH))) {
            return null; // Nessun salvataggio disponibile
        }

        // Qui si implementerebbe la logica per ricreare l'oggetto Game
        // a partire dal file JSON salvato.
        // È un processo complesso che richiede la creazione di tutti gli oggetti
        // e il ripristino delle loro relazioni.

        throw new UnsupportedOperationException("Metodo di caricamento non ancora implementato");
    }
}