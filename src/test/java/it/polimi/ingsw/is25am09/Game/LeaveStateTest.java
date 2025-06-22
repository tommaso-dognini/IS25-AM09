package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Game.ShipCheckingState;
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

public class LeaveStateTest {
    Game game;
    State shipCheckingState;
    Player player1;
    Player player2;
    ShipBoard shipBoard1;
    ShipBoard shipBoard2;
    ShipBoard shipBoard;
    Map<Side, Integer> connectorsMap;
    int width = 7;
    int height = 5;
    int xCellOfSet = 4;
    int yCellOfSet = 5;

    State currentState;
    //components
    Map<Side,Integer> map49;
    Map<Side,Integer> map59;
    Map<Side,Integer> map69;
    Map<Side,Integer> map89;
    Map<Side,Integer> map99;
    Map<Side,Integer> map109;
    Map<Side,Integer> map48;
    Map<Side,Integer> map58;
    Map<Side,Integer> map68;
    Map<Side,Integer> map78;
    Map<Side,Integer> map88;
    Map<Side,Integer> map98;
    Map<Side,Integer> map108;
    Map<Side,Integer> map47;
    Map<Side,Integer> map57;
    Map<Side,Integer> map67;
    Map<Side,Integer> map77;
    Map<Side,Integer> map87;
    Map<Side,Integer> map97;
    Map<Side,Integer> map107;
    Map<Side,Integer> map56;
    Map<Side,Integer> map66;
    Map<Side,Integer> map76;
    Map<Side,Integer> map86;
    Map<Side,Integer> map96;
    Map<Side,Integer> map65;
    Map<Side,Integer> map85;

    ShipComponent c49;
    ShipComponent c59;
    ShipComponent c69;
    ShipComponent c89;
    ShipComponent c99;
    ShipComponent c109;
    ShipComponent c48;
    ShipComponent c58;
    ShipComponent c68;
    ShipComponent c78;
    ShipComponent c88;
    ShipComponent c98;
    ShipComponent c108;
    ShipComponent c47;
    ShipComponent c57;
    ShipComponent c67;
    ShipComponent c77;
    ShipComponent c87;
    ShipComponent c97;
    ShipComponent c107;
    ShipComponent c56;
    ShipComponent c66;
    ShipComponent c76;
    ShipComponent c86;
    ShipComponent c96;
    ShipComponent c65;
    ShipComponent c85;

    @BeforeEach
    void setUp() {
        this.game = new Game("", null, 2);
        this.shipCheckingState = new ShipCheckingState(game);
        {
            try {
                this.game.addPlayer("Tommaso");
                this.game.addPlayer("Riccardo");
                this.player1 = new Player("Tommaso",game, RocketColor.BLUE,game.getFlightBoard());
                this.player2 = new Player("Riccardo",game, RocketColor.RED,game.getFlightBoard());
                this.game.getFlightBoard().initRocketPositions(player1.getRocket());
                this.game.getFlightBoard().initRocketPositions(player2.getRocket());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        this.shipBoard1 = player1.getShipBoard();
        this.shipBoard2 = player1.getShipBoard();
        shipBoard = shipBoard1;
        defaultShipBoard();
        shipBoard2 = shipBoard;
        this.game.setState(game.getStatesMap().get("SHIP_CHECKING"));
        currentState= game.getState();
    }

    void defaultShipBoard(){
        // COSTRUISCO NAVE DI DEFAULT
        map49 = new HashMap<>();
        map49.put(Side.NORTH, 3);
        map49.put(Side.EAST, 1);
        map49.put(Side.SOUTH, 0);
        map49.put(Side.WEST, 0);
        c49 = new DoubleEngineComponent(map49, "", false);
        try {
            shipBoard.placeComponent(c49, 4, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map59 = new HashMap<>();
        map59.put(Side.NORTH, 0);
        map59.put(Side.WEST, 1);
        map59.put(Side.SOUTH, 0);
        map59.put(Side.EAST, 1);
        c59 = new HoldComponent(map59,"", false,3,null);
        try {
            shipBoard.placeComponent(c59, 5, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map69 = new HashMap<>();
        map69.put(Side.NORTH, 1);
        map69.put(Side.WEST, 3);
        map69.put(Side.EAST, 2);
        map69.put(Side.SOUTH, 1);
        c69 = new HoldComponent(map69,"", false,2,null);
        try {
            shipBoard.placeComponent(c69, 6, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map89 = new HashMap<>();
        map89.put(Side.NORTH, 3);
        map89.put(Side.EAST, 0);
        map89.put(Side.WEST, 1);
        map89.put(Side.SOUTH, 0);
        c89 = new EnergyHolderComponent(map89,"", false,2,0);
        try {
            shipBoard.placeComponent(c89, 8, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map99 = new HashMap<>();
        map99.put(Side.NORTH, 2);
        map99.put(Side.EAST, 0);
        map99.put(Side.SOUTH, 0);
        map99.put(Side.WEST, 0);
        c99 = new DoubleEngineComponent(map99,"", false);
        try {
            shipBoard.placeComponent(c99, 9, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map109 = new HashMap<>();
        map109.put(Side.NORTH, 3);
        map109.put(Side.EAST, 2);
        map109.put(Side.SOUTH, 0);
        map109.put(Side.WEST, 0);
        c109 = new EngineComponent(map109, "", false);
        try {
            shipBoard.placeComponent(c109, 10, 9);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map48 = new HashMap<>();
        map48.put(Side.NORTH, 0);
        map48.put(Side.WEST, 0);
        map48.put(Side.EAST, 0);
        map48.put(Side.SOUTH, 3);
        c48 = new EnergyHolderComponent(map48,"", false,2,0);
        try {
            shipBoard.placeComponent(c48, 4, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map58 = new HashMap<>();
        map58.put(Side.NORTH, 1);
        map58.put(Side.WEST, 0);
        map58.put(Side.SOUTH, 0);
        map58.put(Side.EAST, 3);
        c58 = new ShieldComponent(map58,"", false,Side.SOUTH);
        try {
            shipBoard.placeComponent(c58, 5, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map68 = new HashMap<>();
        map68.put(Side.WEST, 2);
        map68.put(Side.EAST, 0);
        map68.put(Side.NORTH, 0);
        map68.put(Side.SOUTH, 1);
        c68 = new SpecialHoldComponent(map68,"", false,2,null);
        try {
            shipBoard.placeComponent(c68, 6, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map78 = new HashMap<>();
        map78.put(Side.NORTH, 3);
        map78.put(Side.SOUTH, 0);
        map78.put(Side.EAST, 0);
        map78.put(Side.WEST, 0);
        List<InhabitantsType> list78 = new ArrayList<>();
        list78.add(InhabitantsType.BROWN_ALIEN);
        c78 = new CabinComponent(map78,"", false,list78);
        try {
            shipBoard.placeComponent(c78, 7, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map88 = new HashMap<>();
        map88.put(Side.NORTH, 3);
        map88.put(Side.SOUTH, 3);
        map88.put(Side.EAST, 1);
        map88.put(Side.WEST, 0);
        c88 = new ShipComponent(map88, "", false);
        try {
            shipBoard.placeComponent(c88, 8, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map98 = new HashMap<>();
        map98.put(Side.NORTH, 3);
        map98.put(Side.SOUTH, 3);
        map98.put(Side.EAST, 0);
        map98.put(Side.WEST, 1);
        c98 = new SpecialHoldComponent(map98,"", false,1,null);
        try {
            shipBoard.placeComponent(c98, 9, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map108 = new HashMap<>();
        map108.put(Side.NORTH, 2);
        map108.put(Side.SOUTH, 1);
        map108.put(Side.EAST, 0);
        map108.put(Side.WEST, 0);
        c108 = new EnergyHolderComponent(map108,"", false,3,0);
        try {
            shipBoard.placeComponent(c108, 10, 8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map47 = new HashMap<>();
        map47.put(Side.EAST, 0);
        map47.put(Side.NORTH, 0);
        map47.put(Side.SOUTH, 2);
        map47.put(Side.WEST, 0);
        c47 = new CannonComponent(map47,"", false);
        try {
            shipBoard.placeComponent(c47, 4, 7);
            c47.leftRotate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map57 = new HashMap<>();
        map57.put(Side.WEST, 3);
        map57.put(Side.EAST, 1);
        map57.put(Side.SOUTH, 3);
        map57.put(Side.NORTH, 0);
        c57 = new ShipComponent(map57,"", false );
        try {
            shipBoard.placeComponent(c57, 5, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map67 = new HashMap<>();
        map67.put(Side.WEST, 1);
        map67.put(Side.EAST, 2);
        map67.put(Side.NORTH, 2);
        map67.put(Side.SOUTH, 0);
        c67 = new HoldComponent(map67,"", false,2,null);
        try {
            shipBoard.placeComponent(c67, 6, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map77 = new HashMap<>();
        map77.put(Side.WEST, 3);
        map77.put(Side.EAST, 3);
        map77.put(Side.NORTH, 3);
        map77.put(Side.SOUTH, 3);
        List<InhabitantsType> list77 = new ArrayList<>();
        list77.add(InhabitantsType.NORMAL);
        list77.add(InhabitantsType.NORMAL);
        c77 = new CentralCabinComponent(map77,"", false,list77,null);
        try {
            shipBoard.placeComponent(c77, 7, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map87 = new HashMap<>();
        map87.put(Side.WEST, 3);
        map87.put(Side.NORTH, 1);
        map87.put(Side.SOUTH, 2);
        map87.put(Side.EAST, 0);
        List<InhabitantsType> list87 = new ArrayList<>();
        list87.add(InhabitantsType.NORMAL);
        list87.add(InhabitantsType.NORMAL);
        c87 = new CabinComponent(map87,"", false,list87);
        try {
            shipBoard.placeComponent(c87, 8, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map97 = new HashMap<>();
        map97.put(Side.WEST, 0);
        map97.put(Side.EAST, 3);
        map97.put(Side.NORTH, 2);
        map97.put(Side.SOUTH, 3);
        c97 = new ShipComponent(map97,"", false );
        try {
            shipBoard.placeComponent(c97, 9, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map107 = new HashMap<>();
        map107.put(Side.WEST, 2);
        map107.put(Side.SOUTH, 3);
        map107.put(Side.NORTH, 0);
        map107.put(Side.EAST, 0);
        c107 = new ShieldComponent(map107,"", false,Side.NORTH);
        try {
            shipBoard.placeComponent(c107, 10, 7);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map56 = new HashMap<>();
        map56.put(Side.EAST, 3);
        map56.put(Side.NORTH, 0);
        map56.put(Side.SOUTH, 0);
        map56.put(Side.WEST, 0);
        c56 = new DoubleCannonComponent(map56,"", false);
        try {
            shipBoard.placeComponent(c56, 5, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map66 = new HashMap<>();
        map66.put(Side.WEST, 2);
        map66.put(Side.SOUTH, 2);
        map66.put(Side.NORTH, 1);
        map66.put(Side.EAST, 0);
        c66 = new EnergyHolderComponent(map66,"", false,3,0);
        try {
            shipBoard.placeComponent(c66, 6, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map76 = new HashMap<>();
        map76.put(Side.SOUTH, 1);
        map76.put(Side.NORTH, 0);
        map76.put(Side.WEST, 0);
        map76.put(Side.EAST, 0);
        c76 = new EnergyHolderComponent(map76,"", false,3,0);
        try {
            shipBoard.placeComponent(c76, 7, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map86 = new HashMap<>();
        map86.put(Side.SOUTH, 1);
        map86.put(Side.NORTH, 2);
        map86.put(Side.WEST, 0);
        map86.put(Side.EAST, 0);
        c86 = new SpecialHoldComponent(map86,"", false,2,null);
        try {
            shipBoard.placeComponent(c86, 8, 6);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        map96 = new HashMap<>();
        map96.put(Side.SOUTH, 0);
        map96.put(Side.NORTH, 0);
        map96.put(Side.WEST, 0);
        map96.put(Side.EAST, 2);
        c96 = new CannonComponent(map96,"", false);
        try {
            shipBoard.placeComponent(c96, 9, 6);
            c96.rightRotate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        map65 = new HashMap<>();
        map65.put(Side.SOUTH, 1);
        map65.put(Side.NORTH, 0);
        map65.put(Side.WEST, 0);
        map65.put(Side.EAST, 0);
        c65 = new CannonComponent(map65,"", false);
        try {
            shipBoard.placeComponent(c65, 6, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.map85 = new HashMap<>();
        map85.put(Side.SOUTH, 2);
        map85.put(Side.NORTH, 0);
        map85.put(Side.WEST, 0);
        map85.put(Side.EAST, 0);
        this.c85 = new CannonComponent(map85,"", false);
        try {
            shipBoard.placeComponent(c85, 8, 5);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void shouldCheckInvalidActions(){
        try{
            shipCheckingState.pickComponent(player1, 5,5);
        } catch (Exception e) {
            assertEquals("Invalid action!", e.getMessage());
        }
        try{
            shipCheckingState.addPlayer("tommaso");
        } catch (Exception e) {
            assertEquals("Invalid action!", e.getMessage());
        }
        try{
            shipCheckingState.startGame();
        } catch (Exception e) {
            assertEquals("Invalid action!", e.getMessage());
        }
        try{
            shipCheckingState.setBookedComponent(player1);
        } catch (Exception e) {
            assertEquals("Invalid action!", e.getMessage());
        }
        try{
            shipCheckingState.placeComponent(player1, 5, 5);
        } catch (Exception e) {
            assertEquals("Invalid action!", e.getMessage());
        }
        // e cosi via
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
    void removeComponent() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.removeComponent(player1, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void placeInhabitant() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.placeInhabitant(player1, null, 0, 0));
        assertTrue(thrown.getMessage().contains("Invalid action!"));
    }

    @Test
    void finishPlacingInhabitants() {
        Exception thrown = assertThrowsExactly(Exception.class, () -> currentState.finishPlacingInhabitants(player1));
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

    @Test
    void leaveGame() {
        this.game.setState(this.game.getStatesMap().get("LEAVE"));
        this.game.leaveGame(player1);
        this.game.leaveGame(player2);
        System.out.println(game.getPlayers().stream().map(p -> p.getName()).toList());
        assertEquals(this.game.getStatesMap().get("DRAWING"), this.game.getState());
    }

    @Test
    void continueGame() {
        this.game.setState(this.game.getStatesMap().get("LEAVE"));
        this.game.continueGame(player1);
        this.game.continueGame(player2);
        System.out.println(game.getPlayers().stream().map(p -> p.getName()).toList());
        assertEquals(2, this.game.getPlayers().size());
    }
}
