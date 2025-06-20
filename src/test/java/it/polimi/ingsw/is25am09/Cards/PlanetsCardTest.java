package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.Card;
import it.polimi.ingsw.is25am09.Model.Cards.PlanetsCard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.ShipComponents.CabinComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.HoldComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.Side;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Planet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

public class PlanetsCardTest {
    Game game;
    Player player1;
    Player player2;
    ShipBoard board1;
    Card planetsCard;
    Planet planet1;
    Planet planet2;
    Map<Planet, Player> planetsMap;
    Map<Side, Integer> connectorsMap;

    @BeforeEach
    void setUp() {
        game = new Game("", null, 2);
        try {
            player1 = new Player("Tommaso", game, RocketColor.BLUE, game.getFlightBoard());
            player2 = new Player("Riccardo", game, RocketColor.RED, game.getFlightBoard());
        } catch(Exception e)
        {
            System.out.println(e);
        }

        try {
            game.getFlightBoard().initRocketPositions(player1.getRocket());
            game.getFlightBoard().initRocketPositions(player2.getRocket());
        } catch(Exception e)
        {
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
        planetsCard = new PlanetsCard("Planets", 2, true, game, 1, "");
        planetsMap = new HashMap<>();
        planet1 = new Planet(new HashMap<>());
        planet2 = new Planet(new HashMap<>());
        planetsMap.put(planet1, null);
        planetsMap.put(planet2, null);
        planetsCard.setPlanetsMap(planetsMap);
        game.setCurrentCard(planetsCard);
        game.setCurrentPlayer(player1);

        try {
            planetsCard.applyEffectCard();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldChoosePlanet() {
        int posBefore = 0;

        try {
            posBefore = game.getFlightBoard().getRocketPosition(player1.getRocket());
        } catch(Exception e)
        {
            System.out.println(e);
        }

        try {
            this.game.getCurrentCard().choosePlanet(player1, 1);
        }
        catch(Exception e)
        {
            System.out.println(e);
        }

        assertEquals(player1, this.game.getCurrentCard().isBusy(planet1));

        try {
            int posAfter = game.getFlightBoard().getRocketPosition(player1.getRocket());
            assertEquals(5, posAfter);
        }
        catch(Exception e)
        {
            System.out.println(e);
        }
        assertEquals(2, game.getInternalState());
    }

    @Test
    void shouldChoosePlanetNotInMap() {
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.choosePlanet(player1, -1);
        });
        assertEquals("Invalid planet index", ex.getMessage());
    }

    @Test
    void shouldChoosePlanetAlreadyOccupied() {
        planetsMap.put(planet1, player2);
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.choosePlanet(player1, 0);
        });
        assertEquals("The selected planet is already occupied by another player", ex.getMessage());
    }

    @Test
    void shouldDecline() {
        try { planetsCard.decline(player1); } catch(Exception e){ System.out.println(e); }
        assertEquals(0, game.getInternalState());
    }

    @Test
    void shouldRemoveResources() {
        try {
            planetsCard.choosePlanet(player1, 0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        game.setInternalState(2);
        Map<ResourceType, Integer> compRes = new HashMap<>();
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false, 4, compRes);

        try {
            holdComp.addResources(ResourceType.BLUE, 3);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        try {
            if(board1.isUsableCoordinates(8,8)) {
                board1.placeComponent(holdComp, 8,8);
                assertEquals(holdComp, board1.getComponent(8,8));
            }
        } catch(Exception e){ System.out.println(e); }
        try {
            planetsCard.removeResources(8,8, ResourceType.BLUE, 2, player1);
        } catch(Exception e)
            { System.out.println(e);
            }
        assertEquals(1, holdComp.getResourceMap().get(ResourceType.BLUE));
        assertEquals(2, planet1.getResourceMap().getOrDefault(ResourceType.BLUE, 0));
    }

    @Test
    void shouldRemoveResourcesWrongComponent() {
        ShipComponent cabin = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        try {
            if(board1.isUsableCoordinates(8,8)) {
                board1.placeComponent(cabin, 8,8);
                assertEquals(cabin, board1.getComponent(8,8));
            }
        } catch(Exception e){ System.out.println(e); }
        game.setInternalState(2);
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.removeResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Cannot remove resources to a non-hold component", ex.getMessage());
    }

    @Test
    void shouldRemoveResourcesWrongResource() {
        Map<ResourceType, Integer> compRes = new HashMap<>();
        compRes.put(ResourceType.RED, 3);
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false,4, compRes);
        try {
            if(board1.isUsableCoordinates(8,8)) {
                board1.placeComponent(holdComp, 8,8);
                assertEquals(holdComp, board1.getComponent(8,8));
            }
        } catch(Exception e){ System.out.println(e); }
        game.setInternalState(2);
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.removeResources(8,8, ResourceType.RED, 1, player1);
        });
        assertEquals("Cannot remove red resources to a non-special component", ex.getMessage());
    }

    @Test
    void shouldAddResources() {
        try {
            planetsCard.choosePlanet(player1, 0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        game.setInternalState(2);
        Map<ResourceType, Integer> compRes = new HashMap<>();
        compRes.put(ResourceType.BLUE, 1);
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false,4, compRes);
        try {
            planet1.addResources(ResourceType.BLUE, 2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            if(board1.isUsableCoordinates(8,8)) {
                board1.placeComponent(holdComp, 8,8);
                assertEquals(holdComp, board1.getComponent(8,8));
            }
        } catch(Exception e){ System.out.println(e); }
        try { planetsCard.addResources(8,8, ResourceType.BLUE, 2,player1); } catch(Exception e){ System.out.println(e); }
        assertEquals(3, holdComp.getResourceMap().get(ResourceType.BLUE));
        assertEquals(2, planet1.getResourceMap().get(ResourceType.BLUE));
    }

    @Test
    void shouldAddResourcesWrongComponent() {
        ShipComponent cabin = new CabinComponent(connectorsMap, "", false,new ArrayList<>());
        try {
            if(board1.isUsableCoordinates(8,8)) {
                board1.placeComponent(cabin, 8,8);
                assertEquals(cabin, board1.getComponent(8,8));
            }
        } catch(Exception e){ System.out.println(e); }
        game.setInternalState(2);
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.addResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Cannot add resources to a non-hold component", ex.getMessage());
    }

    @Test
    void shouldAddResourcesWrongResource() {
        Map<ResourceType, Integer> compRes = new HashMap<>();
        compRes.put(ResourceType.RED, 3);
        ShipComponent holdComp = new HoldComponent(connectorsMap, "", false,4, compRes);
        try {
            if(board1.isUsableCoordinates(8,8)) {
                board1.placeComponent(holdComp, 8,8);
                assertEquals(holdComp, board1.getComponent(8,8));
            }
        } catch(Exception e){ System.out.println(e); }
        game.setInternalState(2);
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.addResources(8,8, ResourceType.RED, 1, player1);
        });
        assertEquals("Cannot add red resources to a non-special component", ex.getMessage());
    }

    @Test
    void shouldStopEffect() {
        game.setInternalState(2);
        try { planetsCard.stopEffect(player1); } catch(Exception e){ System.out.println(e); }
        assertEquals(0, game.getInternalState());
    }

    @Test
    void shouldRemoveResourcesInvalidAction() {
        game.setInternalState(0);
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.removeResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Invalid action", ex.getMessage());
    }

    @Test
    void shouldAddResourcesInvalidAction() {
        game.setInternalState(0);
        Exception ex = assertThrows(Exception.class, () -> {
            planetsCard.addResources(8,8, ResourceType.BLUE, 1, player1);
        });
        assertEquals("Invalid action", ex.getMessage());
    }
}
