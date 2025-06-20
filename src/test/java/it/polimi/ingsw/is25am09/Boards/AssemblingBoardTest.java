package it.polimi.ingsw.is25am09.Boards;

import it.polimi.ingsw.is25am09.Model.Boards.AssemblingBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class AssemblingBoardTest {

    Game game;
    Player player1, player2, player3, player4;
    AssemblingBoard assemblingBoard;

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

        assemblingBoard=game.getAssemblingBoard();
    }

    @Test
    void shouldGetFlightBoard(){
        assertNotNull(assemblingBoard.getUnflippedComponents());
    }

    @Test
    void shouldRemoveAndPlaceComponent(){
        try {
            ShipComponent component = assemblingBoard.removeComponent();
            assertNotNull(component);
            assemblingBoard.placeComponent(component, 0, 0);
            assertEquals(assemblingBoard.getFlippedGridSize(), 1);
            assertEquals(component, assemblingBoard.pickComponent(0, 0));
            assertEquals(assemblingBoard.getFlippedGridSize(), 0);
        } catch (Exception e) {
            System.out.println(e);
        }
        try {
            ShipComponent component = assemblingBoard.removeComponent();
            assertNotNull(component);
            assemblingBoard.placeComponent(component, -7, 0);
        } catch (Exception e) {
            System.out.println(e);
            assertNotNull(e);
        }
        try {
            ShipComponent component = assemblingBoard.removeComponent();
            assertNotNull(component);
            assemblingBoard.placeComponent(component, 0, 100);
        } catch (Exception e) {
            System.out.println(e);
            assertNotNull(e);
        }
    }

}