package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.SmugglersCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.ShipComponents.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class SmugglersCardTest {
    Game game;
    Player player1;
    Player player2;
    ShipBoard board1;
    Card smugglersCard;
    Map<ResourceType, Integer> rewardMap;
    Map<Side, Integer> connectorsMap;

    @BeforeEach
    void setUp() {
        game = new Game("", null, 2);
        try {
            player1 = new Player("Tommaso", game, RocketColor.BLUE, game.getFlightBoard());
            player2 = new Player("Riccardo", game, RocketColor.RED, game.getFlightBoard());
        } catch(Exception e) {
            System.out.println(e);
        }
        try {
            game.getFlightBoard().initRocketPositions(player1.getRocket());
            game.getFlightBoard().initRocketPositions(player2.getRocket());
        } catch(Exception e) {
            System.out.println(e);
        }
        board1 = player1.getShipBoard();
        game.setState(game.getStatesMap().get("TURN"));
        game.setInternalState(0);

        connectorsMap = new HashMap<>();
        connectorsMap.put(Side.NORTH, 1);
        connectorsMap.put(Side.SOUTH, 1);
        connectorsMap.put(Side.EAST, 1);
        connectorsMap.put(Side.WEST, 1);

        rewardMap = new HashMap<>();
        rewardMap.put(ResourceType.BLUE, 0);
        rewardMap.put(ResourceType.RED, 0);
        rewardMap.put(ResourceType.GREEN, 0);
        rewardMap.put(ResourceType.YELLOW, 0);

        // Creazione della carta con penaltyPoints=5, firePower=4, dayToUse=2
        smugglersCard = new SmugglersCard("Smugglers", 2, true, game, 1, "",5, 4, rewardMap);
        game.setCurrentCard(smugglersCard);
        game.setCurrentPlayer(player1);
    }

    // attackResult shoulds
    @Test
    void shouldAttackResultVictory() throws Exception {
        game.setInternalState(0);
        // Simula potenza superiore a firePower
        smugglersCard = new SmugglersCard("Smugglers", 2, true, game, 1, "",5, 4, rewardMap);
        smugglersCard.increaseFireOrEngine(5);
        game.setCurrentCard(smugglersCard);
        smugglersCard.attackResult(player1);
        assertEquals(1, game.getInternalState());
        assertTrue(smugglersCard.getDefeated());
    }

    @Test
    void shouldAttackResultTie() throws Exception {
        game.setInternalState(0);
        smugglersCard = new SmugglersCard("Smugglers", 2, true, game, 1, "",5, 4, rewardMap);
        smugglersCard.increaseFireOrEngine(4);
        game.setCurrentCard(smugglersCard);
        smugglersCard.attackResult(player1);
        assertEquals(0, game.getInternalState());
    }

    @Test
    void shouldAttackResultDefeatAndLoseResources() throws Exception {
        game.setInternalState(0);
        // Simula potenza inferiore: il metodo loseResources verrà chiamato.
        smugglersCard = new SmugglersCard("Smugglers", 2, true, game, 1, "",5, 4, rewardMap);
        smugglersCard.increaseFireOrEngine(3);
        game.setCurrentCard(smugglersCard);
        // Posiziona un componente HOLD contenente risorse YELLOW
        Map<ResourceType, Integer> compRes = new HashMap<>();
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false, 4, compRes);
        holdComp.addResources(ResourceType.YELLOW, 2);
        if(board1.isUsableCoordinates(7,7)) {
            board1.placeComponent(holdComp, 7,7);
        }
        smugglersCard.attackResult(player1);
        // Dopo loseResources, lo stato interno dovrebbe essere 2 e la rarest impostata su YELLOW
        assertEquals(2, game.getInternalState());
        assertEquals(ResourceType.YELLOW, smugglersCard.getRarest());
    }

    // accept shoulds
    @Test
    void shouldAcceptNotDefeatedException() {
        game.setInternalState(1);
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.accept(player1);
        });
        assertEquals("Not defeated yet", ex.getMessage());
    }

    @Test
    void shouldAcceptInvalidInternalState() {
        game.setInternalState(0);
        smugglersCard.setDefeated();
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.accept(player1);
        });
        assertEquals("Invalid action", ex.getMessage());
    }

    @Test
    void shouldAcceptWrongPlayer() {
        game.setInternalState(1);
        smugglersCard.setDefeated();
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.accept(player2);
        });
        assertEquals("The player selected cannot execute the requested action", ex.getMessage());
    }

    @Test
    void shouldAcceptSuccess() throws Exception {
        game.setInternalState(1);
        smugglersCard.setDefeated();
        int posBefore = game.getFlightBoard().getRocketPosition(player1.getRocket());
        smugglersCard.accept(player1);
        int posAfter = game.getFlightBoard().getRocketPosition(player1.getRocket());
        assertEquals(5, posAfter);
        assertEquals(4, game.getInternalState());
    }

    // decline shoulds
    @Test
    void shouldDeclineInvalidState() {
        game.setInternalState(0);
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.decline(player1);
        });
        assertEquals("Invalid action", ex.getMessage());
    }

    @Test
    void shouldDeclineWrongPlayer() {
        game.setInternalState(1);
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.decline(player2);
        });
        assertEquals("The selected player cannot execute the requested action", ex.getMessage());
    }

    @Test
    void shouldDeclineSuccess() throws Exception {
        game.setInternalState(1);
        smugglersCard.decline(player1);
        assertEquals(0, game.getInternalState());
    }

    // loseResources shoulds
    @Test
    void shouldLoseResourcesNoResourcesToRemove() {
        smugglersCard.setRemainingToRemove(0);
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.loseResources(player1);
        });
        assertEquals("There are no resources to remove", ex.getMessage());
    }

    @Test
    void shouldLoseResourcesWrongPlayer() {
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.loseResources(player2);
        });
        assertEquals("The player selected cannot execute the requested action", ex.getMessage());
    }

    // removeBattery shoulds
    @Test
    void shouldRemoveBatteryWrongPlayer() {
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.removeBattery(3, player2);
        });
        assertEquals("The player selected cannot execute the requested action", ex.getMessage());
    }

    // removeBatteryFromComponent shoulds
    @Test
    void shouldRemoveBatteryFromComponentInvalidState() {
        game.setInternalState(2);
        try {
            this.game.removeBatteryFromComponent(10,10, player1);
        } catch (Exception e) {
            assertEquals("Invalid action", e.getMessage());
        }

    }

    @Test
    void shouldRemoveBatteryFromComponentWrongComponentType() {
        game.setInternalState(3);
        // Posiziona un componente HOLD (non ENERGY_HOLDER)
        ShipComponent comp = new HoldComponent(connectorsMap, "", false,4, new HashMap<>());
        if(board1.isUsableCoordinates(8,6)) {
            try {
                board1.placeComponent(comp, 8,6);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.removeBatteryFromComponent(8,8, player1);
        });
        assertEquals("Cannot remove battery from a non-energy holder component", ex.getMessage());
    }

    // removeRare shoulds
    @Test
    void shouldRemoveRareQuantityExceeds() {
        game.setInternalState(2);
        this.game.setCurrentCard(smugglersCard);
        smugglersCard.setRemainingToRemove(3);
        smugglersCard.setRarest(ResourceType.RED);
        try {
            this.game.removeRare(8,8, 4, player1);
        } catch (Exception e) {
            assertEquals("You cannot remove more resources than the remaining amount", e.getMessage());
        }
    }

    @Test
    void shouldRemoveRareAlreadyDefeated() {
        game.setInternalState(2);
        smugglersCard.setRemainingToRemove(3);
        smugglersCard.setRarest(ResourceType.YELLOW);
        smugglersCard.setDefeated();
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.removeRare(8,8, 2, player1);
        });
        assertEquals("The smugglers have already been defeated, you cannot remove resources anymore", ex.getMessage());
    }

    @Test
    void shouldRemoveRareWrongComponent() {
        game.setInternalState(2);
        smugglersCard.setRemainingToRemove(3);
        smugglersCard.setRarest(ResourceType.YELLOW);
        // Posiziona un CabinComponent invece di un HOLD
        ShipComponent comp = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        if(board1.isUsableCoordinates(8,8)) {
            try {
                board1.placeComponent(comp, 8,8);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.removeRare(8,8, 1,player1);
        });
        assertEquals("java.lang.Exception: The selected component is not a hold", ex.getMessage());
    }

    // removeResources (stato 4) shoulds
    @Test
    void shouldRemoveResourcesInvalidState() {
        game.setInternalState(0);
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.removeResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Invalid action", ex.getMessage());
    }

    @Test
    void shouldRemoveResourcesWrongComponent() {
        game.setInternalState(4);
        // Posiziona un CabinComponent invece di un HOLD
        ShipComponent comp = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        if(board1.isUsableCoordinates(8,8)) {
            try {
                board1.placeComponent(comp, 8,8);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.removeResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Cannot remove resources to a non-hold component", ex.getMessage());
    }

    // addResources (stato 4) shoulds
    @Test
    void shouldAddResourcesNotDefeated() {
        game.setInternalState(4);
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.addResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Smugglers have not been defeated yet", ex.getMessage());
    }

    @Test
    void shouldAddResourcesWrongComponent() {
        game.setInternalState(4);
        smugglersCard.setDefeated();
        // Posiziona un CabinComponent invece di un HOLD
        ShipComponent comp = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        if(board1.isUsableCoordinates(8,8)) {
            try {
                board1.placeComponent(comp, 8,8);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.addResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Cannot add resources to a non-hold component", ex.getMessage());
    }

    @Test
    void shouldAddResourcesWrongResource() {
        game.setInternalState(4);
        smugglersCard.setDefeated();
        Map<ResourceType, Integer> compRes = new HashMap<>();
        compRes.put(ResourceType.RED, 1);
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false,4, compRes);
        if(board1.isUsableCoordinates(8,8)) {
            try {
                board1.placeComponent(holdComp, 8,8);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.addResources(8,8, ResourceType.RED, 1,player1);
        });
        assertEquals("Cannot add red resources to a non-special component", ex.getMessage());
    }

    // stopEffect shoulds
    @Test
    void shouldStopEffectInvalidState() {
        game.setInternalState(4);
        // Per stopEffect ci aspettiamo stato 4, ma se non si rispettano le condizioni viene sollevata eccezione
        game.setInternalState(0);
        Exception ex = assertThrows(Exception.class, () -> {
            smugglersCard.stopEffect(player1);
        });
        assertEquals("Invalid action", ex.getMessage());
    }

    @Test
    void shouldStopEffectWrongPlayer() {
        game.setInternalState(4);
        Exception ex = assertThrows(RuntimeException.class, () -> {
            smugglersCard.stopEffect(player2);
        });
        assertEquals("The player selected cannot execute the requested action", ex.getMessage());
    }

    @Test
    void shouldStopEffectAlreadyDefeated() {
        game.setInternalState(4);
        smugglersCard.setDefeated();
        Exception ex = assertThrows(RuntimeException.class, () -> {
            smugglersCard.stopEffect(player1);
        });
        assertEquals("The smugglers have already been defeated, you cannot remove resources anymore", ex.getMessage());
    }

//    @Test
//    void shouldSimulateFullPenaltyChain() throws Exception {
//        smugglersCard.setRemainingToRemove(7);
//
//        Map<ResourceType, Integer> hold1Res = new HashMap<>();
//        hold1Res.put(ResourceType.RED, 2);
//        ShipComponent hold1 = new SpecialHoldComponent(connectorsMap,"", false, 4, hold1Res);
//        if(board1.isUsableCoordinates(5,6)) {
//            board1.placeComponent(hold1, 5,6);
//        }
//
//        Map<ResourceType, Integer> hold2Res = new HashMap<>();
//        hold2Res.put(ResourceType.YELLOW, 2);
//        hold2Res.put(ResourceType.GREEN, 1);
//        ShipComponent hold2 = new HoldComponent(connectorsMap, "", false,4, hold2Res);
//        if(board1.isUsableCoordinates(6,6)) {
//            board1.placeComponent(hold2, 6,6);
//        }
//
//        ShipComponent energyHolder = new EnergyHolderComponent(connectorsMap, "", false,2, 2);
//        energyHolder.fillBattery();
//        if(board1.isUsableCoordinates(7,7)) {
//            board1.placeComponent(energyHolder, 7,7);
//        }
//
//        // Simula la sconfitta (fire power inferiore) per attivare loseResources
//        // Per questo test, chiamiamo direttamente loseResources
//        smugglersCard.loseResources(player1);
//
//        // Dato l'ordinamento [RED, YELLOW, GREEN, BLUE] e che hold1 ha RED,
//        // ci aspettiamo che rarest sia impostato su RED e lo stato diventi 2
//        assertEquals(ResourceType.RED, smugglersCard.getRarest());
//
//        // Rimuovi 2 unità di RED da hold1 (removeRare richiede che il componente sia un hold)
//        smugglersCard.removeRare(5,6, 2,player1);
//
//        // remainingToRemove deve essere 7 - 2 = 5
//        assertEquals(5, smugglersCard.getRemainingToRemove());
//
//        // Ora, chiamiamo loseResources nuovamente.
//        // hold1 non ha più RED; verrà controllato YELLOW, disponibile in hold2.
//        smugglersCard.loseResources(player1);
//        assertEquals(ResourceType.YELLOW, smugglersCard.getRarest());
//
//        // Rimuovi 2 unità di YELLOW da hold2
//        smugglersCard.removeRare(6,6, 2,player1);
//
//        // remainingToRemove: 5 - 2 = 3
//        assertEquals(3, smugglersCard.getRemainingToRemove());
//
//        // Chiamata successiva a loseResources: RED e YELLOW esauriti, controlla GREEN in hold2
//        smugglersCard.loseResources(player1);
//        assertEquals(ResourceType.GREEN, smugglersCard.getRarest());
//
//        // Rimuovi 1 unità di GREEN da hold2
//        smugglersCard.removeRare(6,6, 1,player1);
//
//        // remainingToRemove: 3 - 1 = 2
//        assertEquals(2, smugglersCard.getRemainingToRemove());
//
//        // Ora, loseResources non trova RED, YELLOW, GREEN disponibili; passa a BLUE.
//        // Per BLUE, se non ci sono hold che lo contengono, viene chiamato removeBattery.
//        smugglersCard.loseResources(player1);
//
//        // Dovrebbe aver invocato removeBattery, impostando lo stato a 3.
//        assertEquals(3, game.getInternalState());
//
//        smugglersCard.removeBatteryFromComponent(7,7, player1);
//        assertEquals(1, smugglersCard.getRemainingToRemove());
//
//        // Rimuovi l'ultima batteria.
//        smugglersCard.removeBatteryFromComponent(7,7, player1);
//
//        // Ora remainingToRemove deve essere 0 e lo stato deve essere -1 (penitenza completata)
//        assertEquals(0, smugglersCard.getRemainingToRemove());
//        assertEquals(0, game.getInternalState());
//    }

    @Test
    void shouldHandleVictoryResourceOperations() throws Exception {
        // Simula la vittoria: aumenta la potenza in modo che superi firePower (4)
        game.setInternalState(0);
        smugglersCard.increaseFireOrEngine(5);
        game.setCurrentCard(smugglersCard);
        smugglersCard.attackResult(player1);
        assertEquals(1, game.getInternalState());
        assertTrue(smugglersCard.getDefeated());

        // Accept per passare allo stato 4 (operazioni sulle risorse)
        int posBefore = game.getFlightBoard().getRocketPosition(player1.getRocket());
        smugglersCard.accept(player1);
        int posAfter = game.getFlightBoard().getRocketPosition(player1.getRocket());
        // Il razzo si sposta di -getDayToUse (2)
        assertEquals(5, posAfter);
        assertEquals(4, game.getInternalState());

        // Simula le operazioni di risorse in stato 4:
        // Posiziona un HoldComponent con 1 unità di ResourceType.BLUE
        Map<ResourceType, Integer> compRes = new HashMap<>();
        compRes.put(ResourceType.BLUE, 1);
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false,4, compRes);
        holdComp.addResources(ResourceType.BLUE, 3);
        if(board1.isUsableCoordinates(8,8)) {
            board1.placeComponent(holdComp, 8,8);
            assertEquals(holdComp, board1.getComponent(8,8));
        }

        smugglersCard.removeResources(8, 8, ResourceType.BLUE, 4, player1);

        // Aggiunge 2 unità di BLUE: il metodo addResources riduce il reward per BLUE di 2
        smugglersCard.addResources(8,8, ResourceType.BLUE, 2, player1);
        // Il componente ora ha 1+2 = 3 unità
        assertEquals(2, holdComp.getResourceMap().get(ResourceType.BLUE).intValue());
        // Reward per BLUE: 0 - 2 = -2
        assertEquals(2, smugglersCard.getReward().get(ResourceType.BLUE).intValue());

        // Rimuove 1 unità di BLUE: il metodo removeResources incrementa il reward per BLUE di 1
        smugglersCard.removeResources(8,8, ResourceType.BLUE, 1, player1);
        // Il componente ora ha 3 - 1 = 2 unità
        assertEquals(1, holdComp.getResourceMap().get(ResourceType.BLUE).intValue());
        // Reward per BLUE: -2 + 1 = -1
        assertEquals(3, smugglersCard.getReward().get(ResourceType.BLUE).intValue());
    }
}
